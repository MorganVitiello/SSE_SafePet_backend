package it.safepet.backend.gestioneUtente.dto;

import it.safepet.backend.gestioneRecensioni.dto.RecensioneResponseDTO;
import it.safepet.backend.reportCliniche.dto.OrariClinicaResponseDTO;

import java.time.LocalDate;
import java.util.List;

public class VisualizzaDettagliVeterinariResponseDTO {
    private Long idVeterinario;
    private String nomeVeterinario;
    private String cognome;
    private LocalDate dataNascita;
    private String genere; // es: "M" o "F"
    private String email;
    private String numeroTelefonoVeterinario;
    private String specializzazioniAnimali;

    private Long idClinica;
    private String nomeClinica;
    private String indirizzoClinica;
    private String numeroTelefonoClinica;
    private Double latitudineClinica;
    private Double longitudineClinica;
    private List<OrariClinicaResponseDTO> orarioDiAperturaClinica;

    private List<RecensioneResponseDTO> listaRecensioniVeterinario;
    private Double mediaRecensione;

    public VisualizzaDettagliVeterinariResponseDTO(final Long idVeterinario, final String nomeVeterinario, final String cognome,
                                                   final LocalDate dataNascita, final String genere, final String email,
                                                   final String numeroTelefonoVeterinario, final String specializzazioniAnimali,
                                                   final Long idClinica, final String nomeClinica, final String indirizzoClinica,
                                                   final String numeroTelefonoClinica, final Double latitudineClinica,
                                                   final Double longitudineClinica,
                                                   final List<OrariClinicaResponseDTO> orarioDiAperturaClinica,
                                                   final List<RecensioneResponseDTO> listaRecensioniVeterinario,
                                                   final Double mediaRecensione) {
        this.idVeterinario = idVeterinario;
        this.nomeVeterinario = nomeVeterinario;
        this.cognome = cognome;
        this.dataNascita = dataNascita;
        this.genere = genere;
        this.email = email;
        this.numeroTelefonoVeterinario = numeroTelefonoVeterinario;
        this.specializzazioniAnimali = specializzazioniAnimali;
        this.idClinica = idClinica;
        this.nomeClinica = nomeClinica;
        this.indirizzoClinica = indirizzoClinica;
        this.numeroTelefonoClinica = numeroTelefonoClinica;
        this.latitudineClinica = latitudineClinica;
        this.longitudineClinica = longitudineClinica;
        this.orarioDiAperturaClinica = orarioDiAperturaClinica;
        this.listaRecensioniVeterinario = listaRecensioniVeterinario;
        this.mediaRecensione = mediaRecensione;
    }

    public Long getIdVeterinario() {
        return idVeterinario;
    }

    public void setIdVeterinario(final Long idVeterinario) {
        this.idVeterinario = idVeterinario;
    }

    public String getNomeVeterinario() {
        return nomeVeterinario;
    }

    public void setNomeVeterinario(final String nomeVeterinario) {
        this.nomeVeterinario = nomeVeterinario;
    }

    public String getCognome() {
        return cognome;
    }

    public void setCognome(final String cognome) {
        this.cognome = cognome;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public void setDataNascita(final LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }

    public String getGenere() {
        return genere;
    }

    public void setGenere(final String genere) {
        this.genere = genere;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public String getNumeroTelefonoVeterinario() {
        return numeroTelefonoVeterinario;
    }

    public void setNumeroTelefonoVeterinario(final String numeroTelefonoVeterinario) {
        this.numeroTelefonoVeterinario = numeroTelefonoVeterinario;
    }

    public String getSpecializzazioniAnimali() {
        return specializzazioniAnimali;
    }

    public void setSpecializzazioniAnimali(final String specializzazioniAnimali) {
        this.specializzazioniAnimali = specializzazioniAnimali;
    }

    public Long getIdClinica() {
        return idClinica;
    }

    public void setIdClinica(final Long idClinica) {
        this.idClinica = idClinica;
    }

    public String getNomeClinica() {
        return nomeClinica;
    }

    public void setNomeClinica(final String nomeClinica) {
        this.nomeClinica = nomeClinica;
    }

    public String getIndirizzoClinica() {
        return indirizzoClinica;
    }

    public void setIndirizzoClinica(final String indirizzoClinica) {
        this.indirizzoClinica = indirizzoClinica;
    }

    public String getNumeroTelefonoClinica() {
        return numeroTelefonoClinica;
    }

    public void setNumeroTelefonoClinica(final String numeroTelefonoClinica) {
        this.numeroTelefonoClinica = numeroTelefonoClinica;
    }

    public Double getLatitudineClinica() {
        return latitudineClinica;
    }

    public void setLatitudineClinica(final Double latitudineClinica) {
        this.latitudineClinica = latitudineClinica;
    }

    public Double getLongitudineClinica() {
        return longitudineClinica;
    }

    public void setLongitudineClinica(final Double longitudineClinica) {
        this.longitudineClinica = longitudineClinica;
    }

    public List<OrariClinicaResponseDTO> getOrarioDiAperturaClinica() {
        return orarioDiAperturaClinica;
    }

    public void setOrarioDiAperturaClinica(final List<OrariClinicaResponseDTO> orarioDiAperturaClinica) {
        this.orarioDiAperturaClinica = orarioDiAperturaClinica;
    }

    public List<RecensioneResponseDTO> getListaRecensioniVeterinario() {
        return listaRecensioniVeterinario;
    }

    public void setListaRecensioniVeterinario(final List<RecensioneResponseDTO> listaRecensioniVeterinario) {
        this.listaRecensioniVeterinario = listaRecensioniVeterinario;
    }

    public Double getMediaRecensione() {
        return mediaRecensione;
    }

    public void setMediaRecensione(final Double mediaRecensione) {
        this.mediaRecensione = mediaRecensione;
    }
}
