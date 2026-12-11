package it.safepet.backend.gestionePet.dto;

public class InserimentoNoteResponseDTO {
    private Long idNota;
    private String titolo;
    private String descrizione;
    private Long idPet;
    private String nomePet;
    private Long idProprietario;
    private String nomeCompletoProprietario;

    public InserimentoNoteResponseDTO(final Long idNota, final String titolo, final String descrizione,
                                      final Long idPet, final String nomePet, final Long idProprietario, final String nomeCompletoProprietario) {
        this.idNota = idNota;
        this.titolo = titolo;
        this.descrizione = descrizione;
        this.idPet = idPet;
        this.nomePet = nomePet;
        this.idProprietario = idProprietario;
        this.nomeCompletoProprietario = nomeCompletoProprietario;
    }

    public Long getIdNota() {
        return idNota;
    }

    public void setIdNota(final Long idNota) {
        this.idNota = idNota;
    }

    public String getTitolo() {
        return titolo;
    }

    public void setTitolo(final String titolo) {
        this.titolo = titolo;
    }

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(final String descrizione) {
        this.descrizione = descrizione;
    }

    public Long getIdPet() {
        return idPet;
    }

    public void setIdPet(final Long idPet) {
        this.idPet = idPet;
    }

    public String getNomePet() {
        return nomePet;
    }

    public void setNomePet(final String nomePet) {
        this.nomePet = nomePet;
    }

    public Long getIdProprietario() {
        return idProprietario;
    }

    public void setIdProprietario(final Long idProprietario) {
        this.idProprietario = idProprietario;
    }

    public String getNomeCompletoProprietario() {
        return nomeCompletoProprietario;
    }

    public void setNomeCompletoProprietario(final String nomeCompletoProprietario) {
        this.nomeCompletoProprietario = nomeCompletoProprietario;
    }
}
