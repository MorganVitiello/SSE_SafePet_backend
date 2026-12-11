package it.safepet.backend.gestionePaziente.service;

import it.safepet.backend.autenticazione.jwt.AuthContext;
import it.safepet.backend.autenticazione.jwt.AuthenticatedUser;
import it.safepet.backend.autenticazione.jwt.Role;
import it.safepet.backend.exception.ConflictException;
import it.safepet.backend.exception.NotFoundException;
import it.safepet.backend.exception.UnauthorizedException;
import it.safepet.backend.gestionePaziente.dto.LinkingCodeRequestDTO;
import it.safepet.backend.gestionePaziente.dto.PazienteRequestDTO;
import it.safepet.backend.gestionePaziente.dto.LinkingCodeResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.service.GestioneCartellaClinicaService;
import it.safepet.backend.gestionePaziente.dto.DettagliResponseDTO;
import it.safepet.backend.gestionePaziente.dto.PazienteResponseDTO;
import it.safepet.backend.gestionePaziente.model.LinkingCode;
import it.safepet.backend.gestionePaziente.repository.LinkingCodeRepository;
import it.safepet.backend.gestionePet.dto.InserimentoNoteResponseDTO;
import it.safepet.backend.gestionePet.repository.NoteProprietarioRepository;
import it.safepet.backend.gestionePet.model.Pet;
import it.safepet.backend.gestionePet.repository.PetRepository;
import it.safepet.backend.gestioneUtente.model.Veterinario;
import it.safepet.backend.gestioneUtente.repository.VeterinarioRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@Validated
public class GestionePazienteServiceImpl implements GestionePazienteService {
    @Autowired
    private VeterinarioRepository veterinarioRepository;
    @Autowired
    private LinkingCodeRepository linkingCodeRepository;
    @Autowired
    private PetRepository petRepository;
    @Autowired
    private NoteProprietarioRepository noteRepository;
    @Autowired
    private GestioneCartellaClinicaService gestioneCartellaClinicaService;

    @Transactional
    public void aggiungiPaziente(final PazienteRequestDTO paziente) {
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();

        if (currentUser == null || !Role.VETERINARIO.equals(currentUser.getRole())) {
            throw new UnauthorizedException("Accesso non autorizzato");
        }

        final Veterinario veterinario = veterinarioRepository.findById(currentUser.getId())
                .orElseThrow(() -> new NotFoundException("Veterinario non trovato"));

        final LinkingCode linkingCode = linkingCodeRepository.findByCodice(paziente.getLinkingCode())
                .orElseThrow(() -> new NotFoundException("Linking code non trovato"));

        if (linkingCode.getUsato()) {
            throw new RuntimeException("Linking code già utilizzato");
        }

        if (linkingCode.isScaduto()) {
            throw new RuntimeException("Linking code scaduto in data "
                    + linkingCode.getDataScadenza().format(DateTimeFormatter.ofPattern("dd-MM-yyyy"))
            );
        }

        final Pet pet = linkingCode.getPet();
        if (veterinario.getPetsAssociati().contains(pet)) {
            throw new ConflictException(
                    "Pet {" + pet.getId() + "} già associato al veterinario {" + veterinario.getId() + "}"
            );
        }

        veterinario.getPetsAssociati().add(pet);
        pet.getVeterinariAssociati().add(veterinario);
        linkingCode.setUsato(true);
        linkingCodeRepository.save(linkingCode);
        veterinarioRepository.save(veterinario);
    }

    @Override
    public LinkingCodeResponseDTO generaLinkingCode(final LinkingCodeRequestDTO linkingCodeRequestDTO) {
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();

        if (currentUser == null || !Role.PROPRIETARIO.equals(currentUser.getRole())) {
            throw new UnauthorizedException("Accesso non autorizzato");
        }

        final Long petId =  linkingCodeRequestDTO.getPetId();
        final Pet pet = petRepository.findById(petId).orElseThrow(() -> new NotFoundException("Pet non trovato"));

        if (!pet.getProprietario().getId().equals(currentUser.getId())) {
            throw new UnauthorizedException("Non sei il proprietario di questo pet");
        }

        final Optional<LinkingCode> linkingCodeOpt = linkingCodeRepository.findByPetId(pet.getId());
        linkingCodeOpt.ifPresent(code -> linkingCodeRepository.delete(code));

        final LinkingCode linkingCode = linkingCodeOpt.orElseGet(LinkingCode::new);
        linkingCode.setUsato(false);
        linkingCode.setDataScadenza(LocalDate.now().plusMonths(6));
        linkingCode.setPet(pet);

        String nuovoCodice;
        do {
            nuovoCodice = generaCodice();
        } while (linkingCodeRepository.findByCodice(nuovoCodice).isPresent());

        linkingCode.setCodice(generaCodice());
        pet.setLinkingCode(linkingCode);
        linkingCodeRepository.save(linkingCode);
        return LinkingCodeResponseDTO.from(linkingCode);
    }

    private String generaCodice() {
        final SecureRandom random = new SecureRandom();
        final String LETTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZ";
        final StringBuilder sb = new StringBuilder(8);

        for (int i = 0; i < 3; ++i) {
            final int index = random.nextInt(LETTERS.length());
            sb.append(LETTERS.charAt(index));
        }

        for (int i = 0; i < 5; ++i) {
            final int digit = random.nextInt(10); // 0-9
            sb.append(digit);
        }

        return sb.toString();
    }

    // ================================================================
    //   LISTA PAZIENTI (UGUALE A PRIMA)
    // ================================================================
    @Override
    @Transactional(readOnly = true)
    public List<PazienteResponseDTO> visualizzaListaPazienti() {
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();

        if (currentUser == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utente non autenticato.");
        }

        final Long idVeterinario = currentUser.getId();

        final Veterinario vet = veterinarioRepository.findById(idVeterinario)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Veterinario non trovato."
                ));

        final List<Pet> pets = vet.getPetsAssociati();

        if (pets.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Nessun paziente associato a questo veterinario."
            );
        }

        return pets.stream()
                .map(this::convertPetToDTO)
                .collect(Collectors.toList());
    }

    private PazienteResponseDTO convertPetToDTO(final Pet pet) {
        final String proprietario = pet.getProprietario() != null
                ? pet.getProprietario().getNome() + " " + pet.getProprietario().getCognome()
                : "Sconosciuto";

        return new PazienteResponseDTO(
                pet.getId(),
                pet.getSpecie(),
                pet.getNome(),
                pet.getDataNascita(),
                proprietario,
                pet.getSesso(),
                pet.getFoto()
        );
    }


    @Override
    @Transactional(readOnly = true)
    public DettagliResponseDTO visualizzaDettagliPaziente(final Long petId) {

        // 1. Utente loggato
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();
        if (currentUser == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Utente non autenticato.");
        }

        // 2. Recupero pet
        final Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Pet non trovato."
                ));

        // 3. Controllo autorizzazione
        final boolean autorizzato = pet.getVeterinariAssociati().stream()
                .anyMatch(v -> v.getId().equals(currentUser.getId()));

        if (!autorizzato) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Non puoi visualizzare un animale che non segui."
            );
        }

        // 4. Nome proprietario
        final String proprietario = pet.getProprietario() != null
                ? pet.getProprietario().getNome() + " " + pet.getProprietario().getCognome()
                : "Sconosciuto";

        // 5. Cartella clinica completa
        final CartellaClinicaResponseDTO cartellaClinica =
                gestioneCartellaClinicaService.getCartellaClinica(petId);

        // 6. Note del proprietario
        final List<InserimentoNoteResponseDTO> note =
                noteRepository.findByPetId(petId).stream()
                        .map(n -> new InserimentoNoteResponseDTO(
                                n.getId(),
                                n.getTitolo(),
                                n.getDescrizione(),
                                pet.getId(),
                                pet.getNome(),
                                pet.getProprietario().getId(),
                                proprietario
                        )).collect(Collectors.toList());

        // 7. Restituzione DTO completo
        return new DettagliResponseDTO(
                pet.getId(),
                pet.getNome(),
                pet.getSesso(),
                pet.getSpecie(),
                pet.getRazza(),
                pet.getDataNascita(),
                pet.getPeso(),
                pet.getColoreMantello(),
                pet.getMicrochip(),
                pet.getSterilizzato(),
                proprietario,
                pet.getFoto(),
                cartellaClinica,
                note
        );
    }
}
