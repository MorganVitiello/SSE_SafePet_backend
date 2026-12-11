package it.safepet.backend.gestioneCartellaClinica.service;

import it.safepet.backend.autenticazione.jwt.AuthContext;
import it.safepet.backend.autenticazione.jwt.AuthenticatedUser;
import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.PatologiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.TerapiaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VaccinazioneResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.VisitaMedicaResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.model.Patologia;
import it.safepet.backend.gestioneCartellaClinica.model.RecordMedico;
import it.safepet.backend.gestioneCartellaClinica.model.Terapia;
import it.safepet.backend.gestioneCartellaClinica.model.Vaccinazione;
import it.safepet.backend.gestioneCartellaClinica.model.VisitaMedica;
import it.safepet.backend.gestioneCartellaClinica.repository.PatologiaRepository;
import it.safepet.backend.gestioneCartellaClinica.repository.RecordMedicoRepository;
import it.safepet.backend.gestioneCartellaClinica.repository.TerapiaRepository;
import it.safepet.backend.gestioneCartellaClinica.repository.VaccinazioneRepository;
import it.safepet.backend.gestioneCartellaClinica.repository.VisitaMedicaRepository;
import it.safepet.backend.gestionePet.repository.PetRepository;
import it.safepet.backend.gestioneUtente.repository.ProprietarioRepository;
import it.safepet.backend.gestioneUtente.repository.VeterinarioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.List;

@Service
@Validated
public class GestioneCartellaClinicaServiceImpl implements GestioneCartellaClinicaService {
    @Autowired
    private PetRepository petRepository;

    @Autowired
    private ProprietarioRepository proprietarioRepository;

    @Autowired
    private PatologiaRepository patologiaRepository;

    @Autowired
    private RecordMedicoRepository recordMedicoRepository;

    @Autowired
    private TerapiaRepository terapiaRepository;

    @Autowired
    private VaccinazioneRepository vaccinazioneRepository;

    @Autowired
    private VisitaMedicaRepository visitaMedicaRepository;

    @Autowired
    private VeterinarioRepository veterinarioRepository;

    @Transactional(readOnly = true)
    public CartellaClinicaResponseDTO getCartellaClinica(final Long petId) {
        final AuthenticatedUser currentUser = AuthContext.getCurrentUser();
        if (currentUser == null) {
            throw new RuntimeException("Accesso non autorizzato: utente non autenticato");
        }

        if (!petRepository.existsById(petId)) {
            throw new RuntimeException("Pet non trovato");
        }

        if (!isAuthorized(currentUser, petId)) {
            throw new RuntimeException("Accesso negato: utente non autorizzato per questo pet");
        }

        final List<RecordMedico> records = recordMedicoRepository.findByPetId(petId);
        return buildCartellaClinicaDTO(records);
    }

    /**
     * Verifica se l'utente autenticato è autorizzato ad accedere alla cartella clinica di un pet
     * tramite query mirate, senza caricare le entità Pet (e i relativi BLOB) in memoria.
     */
    private boolean isAuthorized(final AuthenticatedUser user, final Long petId) {
        return switch (user.getRole()) {
            case PROPRIETARIO -> petRepository.existsByIdAndProprietarioId(petId, user.getId());
            case VETERINARIO -> petRepository.verificaAssociazionePetVeterinario(petId, user.getId());
            default -> false;
        };
    }

    private CartellaClinicaResponseDTO buildCartellaClinicaDTO(final List<RecordMedico> records) {
        final CartellaClinicaResponseDTO dto = new CartellaClinicaResponseDTO(
                new ArrayList<>(), new ArrayList<>(), new ArrayList<>(), new ArrayList<>()
        );

        for (final RecordMedico record : records) {
            if (record instanceof Vaccinazione) {
                dto.getVaccinazioni().add(VaccinazioneResponseDTO.from((Vaccinazione) record));
            } else if (record instanceof VisitaMedica) {
                dto.getVisiteMediche().add(VisitaMedicaResponseDTO.from((VisitaMedica) record));
            } else if (record instanceof Patologia) {
                dto.getPatologie().add(PatologiaResponseDTO.from((Patologia) record));
            } else if (record instanceof Terapia) {
                dto.getTerapie().add(TerapiaResponseDTO.from((Terapia) record));
            }
        }
        return dto;
    }
}
