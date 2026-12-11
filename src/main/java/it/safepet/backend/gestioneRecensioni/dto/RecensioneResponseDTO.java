package it.safepet.backend.gestioneRecensioni.dto;

public class RecensioneResponseDTO {
    private Long idRecensione;
    private int punteggio;
    private String descrizione;
    private Long idVeterinario;
    private Long idProprietario;
    private String nomeProprietario;
    private String cognomeProprietario;

    public RecensioneResponseDTO(final Long idRecensione, final int punteggio, final String descrizione, final Long idVeterinario,
                                 final Long idProprietario, final String nomeProprietario, final String cognomeProprietario) {
        this.idRecensione = idRecensione;
        this.punteggio = punteggio;
        this.descrizione = descrizione;
        this.idVeterinario = idVeterinario;
        this.idProprietario = idProprietario;
        this.nomeProprietario = nomeProprietario;
        this.cognomeProprietario = cognomeProprietario;
    }

    public Long getIdRecensione() {
        return idRecensione;
    }

    public void setIdRecensione(final Long idRecensione) {
        this.idRecensione = idRecensione;
    }

    public int getPunteggio() {
        return punteggio;
    }

    public void setPunteggio(final int punteggio) {
        this.punteggio = punteggio;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(final String descrizione) {
        this.descrizione = descrizione;
    }

    public Long getIdVeterinario() {
        return idVeterinario;
    }

    public void setIdVeterinario(final Long idVeterinario) {
        this.idVeterinario = idVeterinario;
    }

    public Long getIdProprietario() {
        return idProprietario;
    }

    public void setIdProprietario(final Long idProprietario) {
        this.idProprietario = idProprietario;
    }

    public String getNomeProprietario() {
        return nomeProprietario;
    }

    public void setNomeProprietario(final String nomeProprietario) {
        this.nomeProprietario = nomeProprietario;
    }

    public String getCognomeProprietario() {
        return cognomeProprietario;
    }

    public void setCognomeProprietario(final String cognomeProprietario) {
        this.cognomeProprietario = cognomeProprietario;
    }
}
