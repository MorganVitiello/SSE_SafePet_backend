package it.safepet.backend.gestioneCondivisioneDati.dto;

import it.safepet.backend.gestionePet.dto.PetResponseDTO;
import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestioneUtente.dto.ProprietarioResponseDTO;

public class CondivisioneDatiPetResponseDTO {
    private ProprietarioResponseDTO proprietario;
    private PetResponseDTO pet;
    private CartellaClinicaResponseDTO cartellaClinica;

    public CondivisioneDatiPetResponseDTO() {
    }

    public CondivisioneDatiPetResponseDTO(final ProprietarioResponseDTO proprietario, final PetResponseDTO pet, final CartellaClinicaResponseDTO cartellaClinica) {
        this.proprietario = proprietario;
        this.pet = pet;
        this.cartellaClinica = cartellaClinica;
    }

    public ProprietarioResponseDTO getProprietario() {
        return proprietario;
    }

    public void setProprietario(final ProprietarioResponseDTO proprietario) {
        this.proprietario = proprietario;
    }

    public PetResponseDTO getPet() {
        return pet;
    }

    public void setPet(final PetResponseDTO pet) {
        this.pet = pet;
    }

    public CartellaClinicaResponseDTO getCartellaClinica() {
        return cartellaClinica;
    }

    public void setCartellaClinica(final CartellaClinicaResponseDTO cartellaClinica) {
        this.cartellaClinica = cartellaClinica;
    }
}
