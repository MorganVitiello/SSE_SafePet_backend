package it.safepet.backend.gestioneCartellaClinica.dto;

import java.time.LocalDate;
import it.safepet.backend.gestioneCartellaClinica.model.VisitaMedica;

public class VisitaMedicaResponseDTO {
    private Long visitaMedicaId;
    private String nome;
    private Long petId;
    private Long veterinarioId;

    private String descrizione;
    private String nomePet;
    private LocalDate data;
    private boolean isPresentReferto;

    private String nomeCompletoVeterinario;

    public VisitaMedicaResponseDTO() {
    }

    public VisitaMedicaResponseDTO(final Long visitaMedicaId, final String nome, final Long petId, final Long veterinarioId,
                                   final String descrizione, final String nomeCompletoVeterinario, final String nomePet,
                                   final LocalDate data) {
        this.visitaMedicaId = visitaMedicaId;
        this.nome = nome;
        this.petId = petId;
        this.veterinarioId = veterinarioId;
        this.descrizione = descrizione;
        this.nomeCompletoVeterinario = nomeCompletoVeterinario;
        this.nomePet = nomePet;
        this.data = data;
    }

    public Long getVisitaMedicaId() {
        return visitaMedicaId;
    }

    public void setVisitaMedicaId(final Long visitaMedicaId) {
        this.visitaMedicaId = visitaMedicaId;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(final String nome) {
        this.nome = nome;
    }

    public Long getPetId() {
        return petId;
    }

    public void setPetId(final Long petId) {
        this.petId = petId;
    }

    public Long getVeterinarioId() {
        return veterinarioId;
    }

    public void setVeterinarioId(final Long veterinarioId) {
        this.veterinarioId = veterinarioId;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(final String descrizione) {
        this.descrizione = descrizione;
    }

    public String getNomeCompletoVeterinario() {
        return nomeCompletoVeterinario;
    }

    public void setNomeCompletoVeterinario(final String nomeCompletoVeterinario) {
        this.nomeCompletoVeterinario = nomeCompletoVeterinario;
    }

    public String getNomePet() {
        return nomePet;
    }

    public void setNomePet(final String nomePet) {
        this.nomePet = nomePet;
    }

    public LocalDate getData() {
        return data;
    }

    public void setData(final LocalDate data) {
        this.data = data;
    }

    public boolean isPresentReferto() {
        return isPresentReferto;
    }

    public void setPresentReferto(final boolean presentReferto) {
        isPresentReferto = presentReferto;
    }

    public static VisitaMedicaResponseDTO from(final VisitaMedica visita) {
        final VisitaMedicaResponseDTO dto = new VisitaMedicaResponseDTO(
                visita.getId(),
                visita.getNome(),
                visita.getPet().getId(),
                visita.getVeterinario().getId(),
                visita.getDescrizione(),
                visita.getVeterinario().getNome() + " " + visita.getVeterinario().getCognome(),
                visita.getPet().getNome(),
                visita.getData()
        );

        // Gestione del referto: true se presente
        dto.setPresentReferto(visita.getReferto() != null);
        return dto;
    }
}
