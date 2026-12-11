package it.safepet.backend.gestionePet.service;

import it.safepet.backend.autenticazione.jwt.AuthContext;
import it.safepet.backend.autenticazione.jwt.AuthenticatedUser;
import it.safepet.backend.autenticazione.jwt.Role;
import it.safepet.backend.gestionePet.dto.InserimentoNoteRequestDTO;
import it.safepet.backend.gestionePet.dto.InserimentoNoteResponseDTO;
import it.safepet.backend.gestionePet.dto.NewPetDTO;
import it.safepet.backend.gestionePet.dto.PetResponseDTO;
import it.safepet.backend.gestionePet.dto.VisualizzaPetResponseDTO;
import it.safepet.backend.gestionePet.model.NoteProprietario;
import it.safepet.backend.gestionePet.model.Pet;
import it.safepet.backend.gestionePet.repository.NoteProprietarioRepository;
import it.safepet.backend.gestionePet.repository.PetRepository;
import it.safepet.backend.gestioneUtente.model.Proprietario;
import it.safepet.backend.gestioneUtente.repository.ProprietarioRepository;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Service
@Validated
public class GestionePetServiceImpl implements GestionePetService {

    @Autowired
    private PetRepository petRepository;

    @Autowired
    private ProprietarioRepository proprietarioRepository;

    @Autowired
    private NoteProprietarioRepository noteProprietarioRepository;

    @Override
    public PetResponseDTO creaPet(@Valid final NewPetDTO newPetDTO) throws IOException {

        // Verifica autenticazione
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();
        if (checkUser(currentUser)) {
            throw new RuntimeException("Accesso non autorizzato");
        }

        // Recupera il proprietario dal DB
        final Proprietario proprietario = proprietarioRepository
                .findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Proprietario non trovato"));

        if (newPetDTO.getMicrochip() != null) {
            if (petRepository.findByMicrochip(newPetDTO.getMicrochip()).isPresent()) {
                throw new RuntimeException("Microchip già esistente");
            }
        }

        if (newPetDTO.getDataNascita() != null) {
            if (newPetDTO.getDataNascita().isAfter(LocalDate.now())) {
                throw new IllegalArgumentException("La data di nascita non può essere nel futuro");
            }
        }
        // Creazione pet
        final Pet pet = new Pet();
        pet.setNome(newPetDTO.getNome());
        pet.setMicrochip(newPetDTO.getMicrochip());
        pet.setRazza(newPetDTO.getRazza());
        pet.setDataNascita(newPetDTO.getDataNascita());
        pet.setSterilizzato(newPetDTO.getSterilizzato());
        pet.setSesso(newPetDTO.getSesso());
        pet.setSpecie(newPetDTO.getSpecie());
        pet.setColoreMantello(newPetDTO.getColoreMantello());
        pet.setPeso(newPetDTO.getPeso());

        // Associazione proprietario
        pet.setProprietario(proprietario);

        // Validazione foto
        final MultipartFile image = newPetDTO.getFoto();
        if (image != null && !image.isEmpty()) {
            if (!checkImageContentType(image.getContentType())) {
                throw new RuntimeException("Formato immagine non valido: sono ammessi JPG o PNG");
            }
            pet.setFoto(image.getBytes());
        }

        // Salvataggio
        final Pet savedPet = petRepository.save(pet);

        // Response DTO
        return new PetResponseDTO(
                savedPet.getId(),
                savedPet.getNome(),
                savedPet.getSpecie(),
                savedPet.getDataNascita(),
                savedPet.getPeso(),
                savedPet.getColoreMantello(),
                savedPet.getSterilizzato(),
                savedPet.getRazza(),
                savedPet.getMicrochip(),
                savedPet.getSesso(),
                savedPet.getFoto()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<VisualizzaPetResponseDTO> visualizzaMieiPet() {
        // Recupera l’utente autenticato
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("Accesso non autorizzato: nessun utente autenticato");
        }
        //controllo ruolo
        if (!"PROPRIETARIO".equals(currentUser.getRole().name())) {
            throw new RuntimeException("Accesso negato: solo i proprietari possono visualizzare i propri animali");
        }

        return petRepository.findByProprietarioId(currentUser.getId())
                .stream()
                .map(p -> new VisualizzaPetResponseDTO(
                        p.getId(),
                        p.getNome(),
                        p.getSpecie(),
                        p.getSesso(),
                        p.getFoto(),
                        p.getDataNascita()
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PetResponseDTO getAnagraficaPet(final Long petId) {
        // Recupera l’utente autenticato
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("Accesso non autorizzato: nessun utente autenticato");
        }
        //controllo ruolo
        if (!"PROPRIETARIO".equals(currentUser.getRole().name())) {
            throw new RuntimeException("Accesso negato: solo i proprietari possono visualizzare i propri animali");
        }
        // Recupera il pet dal repository
        final Pet pet = petRepository.findById(petId)
                .orElseThrow(() -> new RuntimeException("Pet non trovato"));

        return new PetResponseDTO(
                pet.getId(),
                pet.getNome(),
                pet.getSpecie(),
                pet.getDataNascita(),
                pet.getPeso(),
                pet.getColoreMantello(),
                pet.getSterilizzato(),
                pet.getRazza(),
                pet.getMicrochip(),
                pet.getSesso(),
                pet.getFoto()
        );
    }

    @Transactional
    public InserimentoNoteResponseDTO creaNota(@Valid final InserimentoNoteRequestDTO inserimentoNoteRequestDTO) {
        //utente autenticato
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();

        //controllo che l'utente sia un proprietario
        if (currentUser == null || !Role.PROPRIETARIO.equals(currentUser.getRole())) {
            throw new RuntimeException("Accesso non autorizzato");
        }
        final Proprietario proprietario = proprietarioRepository.findById(currentUser.getId())
                .orElseThrow(() -> new RuntimeException("Proprietario non trovato"));

        //controllo se esiste il pet
        final Optional<Pet> opPet = petRepository.findById(inserimentoNoteRequestDTO.getPetId());
        if (opPet.isEmpty()) {
            throw new RuntimeException("Pet non trovato");
        }

        //controllo che il pet appartenga al proprietario loggato
        if (!opPet.get().getProprietario().getId().equals(proprietario.getId())) {
            throw new RuntimeException("Il pet non appartiene all'utente corrente");
        }

        final NoteProprietario noteProprietario = new NoteProprietario();
        noteProprietario.setTitolo(inserimentoNoteRequestDTO.getTitolo());
        noteProprietario.setDescrizione(inserimentoNoteRequestDTO.getDescrizione());
        noteProprietario.setPet(opPet.get());

        final NoteProprietario newNota = noteProprietarioRepository.save(noteProprietario);

        return new InserimentoNoteResponseDTO(
                newNota.getId(),
                newNota.getTitolo(),
                newNota.getDescrizione(),
                newNota.getPet().getId(),
                newNota.getPet().getNome(),
                newNota.getPet().getProprietario().getId(),
                newNota.getPet().getProprietario().getNome() + " " +
                        newNota.getPet().getProprietario().getCognome()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<InserimentoNoteResponseDTO> getNoteProprietario(final Long petId) {
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("Accesso non autorizzato: nessun utente autenticato");
        }

        if (!"PROPRIETARIO".equals(currentUser.getRole().name())) {
            throw new RuntimeException("Accesso negato: solo i proprietari possono visualizzare le note");
        }

        // Verifica che il pet appartenga al proprietario
        final boolean autorizzato = petRepository.existsByIdAndProprietarioId(petId, currentUser.getId());
        if (!autorizzato) {
            throw new RuntimeException("Accesso negato: il pet non appartiene al proprietario autenticato");
        }

        return noteProprietarioRepository.findNoteDTOByPetId(petId);
    }

    private boolean checkUser(final AuthenticatedUser user) {
        return user == null || !Role.PROPRIETARIO.equals(user.getRole());
    }

    private boolean checkImageContentType(final String contentType) {
        return contentType != null &&
                (contentType.equalsIgnoreCase("image/jpg") ||
                        contentType.equalsIgnoreCase("image/png"));
    }
}
