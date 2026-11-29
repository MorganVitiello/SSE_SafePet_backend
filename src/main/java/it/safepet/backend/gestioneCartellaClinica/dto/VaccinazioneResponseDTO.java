package it.safepet.backend.gestioneCartellaClinica.dto;

import it.safepet.backend.gestioneCartellaClinica.model.Vaccinazione;

import java.time.LocalDate;

public class VaccinazioneResponseDTO {

    private Long vaccinazioneId;
    private String nomeVaccino;
    private Long petId;
    private Long veterinarioId;

    private String tipologia;
    private LocalDate dataDiSomministrazione;
    private Float doseSomministrata;
    private String viaDiSomministrazione;
    private String effettiCollaterali;
    private LocalDate richiamoPrevisto;

    private String nomeVeterinarioCompleto;

    public VaccinazioneResponseDTO() {
    }

    public VaccinazioneResponseDTO(
            final Long vaccinazioneId,
            final String nomeVaccino,
            final Long petId,
            final Long veterinarioId,
            final String tipologia,
            final LocalDate dataDiSomministrazione,
            final Float doseSomministrata,
            final String viaDiSomministrazione,
            final String effettiCollaterali,
            final LocalDate richiamoPrevisto,
            final String nomeVeterinarioCompleto) {

        this.vaccinazioneId = vaccinazioneId;
        this.nomeVaccino = nomeVaccino;
        this.petId = petId;
        this.veterinarioId = veterinarioId;
        this.tipologia = tipologia;
        this.dataDiSomministrazione = dataDiSomministrazione;
        this.doseSomministrata = doseSomministrata;
        this.viaDiSomministrazione = viaDiSomministrazione;
        this.effettiCollaterali = effettiCollaterali;
        this.richiamoPrevisto = richiamoPrevisto;
        this.nomeVeterinarioCompleto = nomeVeterinarioCompleto;
    }

    public Long getVaccinazioneId() {
        return vaccinazioneId;
    }

    public void setVaccinazioneId(final Long vaccinazioneId) {
        this.vaccinazioneId = vaccinazioneId;
    }

    public String getNomeVaccino() {
        return nomeVaccino;
    }

    public void setNomeVaccino(final String nomeVaccino) {
        this.nomeVaccino = nomeVaccino;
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

    public String getTipologia() {
        return tipologia;
    }

    public void setTipologia(final String tipologia) {
        this.tipologia = tipologia;
    }

    public LocalDate getDataDiSomministrazione() {
        return dataDiSomministrazione;
    }

    public void setDataDiSomministrazione(final LocalDate dataDiSomministrazione) {
        this.dataDiSomministrazione = dataDiSomministrazione;
    }

    public Float getDoseSomministrata() {
        return doseSomministrata;
    }

    public void setDoseSomministrata(final Float doseSomministrata) {
        this.doseSomministrata = doseSomministrata;
    }

    public String getViaDiSomministrazione() {
        return viaDiSomministrazione;
    }

    public void setViaDiSomministrazione(final String viaDiSomministrazione) {
        this.viaDiSomministrazione = viaDiSomministrazione;
    }

    public String getEffettiCollaterali() {
        return effettiCollaterali;
    }

    public void setEffettiCollaterali(final String effettiCollaterali) {
        this.effettiCollaterali = effettiCollaterali;
    }

    public LocalDate getRichiamoPrevisto() {
        return richiamoPrevisto;
    }

    public void setRichiamoPrevisto(final LocalDate richiamoPrevisto) {
        this.richiamoPrevisto = richiamoPrevisto;
    }

    public String getNomeVeterinarioCompleto() {
        return nomeVeterinarioCompleto;
    }

    public void setNomeVeterinarioCompleto(final String nomeVeterinarioCompleto) {
        this.nomeVeterinarioCompleto = nomeVeterinarioCompleto;
    }

    public static VaccinazioneResponseDTO from(final Vaccinazione vaccinazione) {
        return new VaccinazioneResponseDTO(
                vaccinazione.getId(),
                vaccinazione.getNome(),
                vaccinazione.getPet().getId(),
                vaccinazione.getVeterinario().getId(),
                vaccinazione.getTipologia(),
                vaccinazione.getDataDiSomministrazione(),
                vaccinazione.getDoseSomministrata(),
                vaccinazione.getViaDiSomministrazione().name(),
                vaccinazione.getEffettiCollaterali(),
                vaccinazione.getRichiamoPrevisto(),
                vaccinazione.getVeterinario().getNome() + " " + vaccinazione.getVeterinario().getCognome()
        );
    }
}
