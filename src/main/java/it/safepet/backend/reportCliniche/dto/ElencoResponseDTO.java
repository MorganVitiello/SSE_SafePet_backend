package it.safepet.backend.reportCliniche.dto;

public class ElencoResponseDTO {
    private Long idVeterinario;
    private String nomeVeterinario;
    private String cognomeVeterinario;
    private Long idClinica;
    private String nomeClinica;
    private String indirizzoClinica;
    private String telefonoClinica;
    private Double mediaRecensioni;

    public ElencoResponseDTO(final Long idVeterinario, final String nomeVeterinario, final String cognomeVeterinario, final Long idClinica,
                             final String nomeClinica, final String indirizzoClinica, final String telefonoClinica, final Double mediaRecensioni) {
        this.idVeterinario = idVeterinario;
        this.nomeVeterinario = nomeVeterinario;
        this.cognomeVeterinario = cognomeVeterinario;
        this.idClinica = idClinica;
        this.nomeClinica = nomeClinica;
        this.indirizzoClinica = indirizzoClinica;
        this.telefonoClinica = telefonoClinica;
        this.mediaRecensioni = mediaRecensioni;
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

    public String getCognomeVeterinario() {
        return cognomeVeterinario;
    }

    public void setCognomeVeterinario(final String cognomeVeterinario) {
        this.cognomeVeterinario = cognomeVeterinario;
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

    public String getTelefonoClinica() {
        return telefonoClinica;
    }

    public void setTelefonoClinica(final String telefonoClinica) {
        this.telefonoClinica = telefonoClinica;
    }

    public Double getMediaRecensioni() {
        return mediaRecensioni;
    }

    public void setMediaRecensioni(final Double mediaRecensioni) {
        this.mediaRecensioni = mediaRecensioni;
    }
}
