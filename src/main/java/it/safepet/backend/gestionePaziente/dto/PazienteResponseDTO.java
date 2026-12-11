package it.safepet.backend.gestionePaziente.dto;

import java.time.LocalDate;
import java.util.Base64;

public class PazienteResponseDTO {
    private Long id;
    private String nome;
    private String specie;
    private LocalDate dataNascita;
    private String proprietario;
    private String sesso;
    private String fotoBase64;

    public PazienteResponseDTO(final Long id, final String specie, final String nome, final LocalDate dataNascita, final String proprietario, final String sesso, final byte[] foto) {
        this.id = id;
        this.specie = specie;
        this.nome = nome;
        this.dataNascita = dataNascita;
        this.proprietario = proprietario;
        this.sesso = sesso;

        if (foto != null && foto.length > 0) {
            this.fotoBase64 = Base64.getEncoder().encodeToString(foto);
        }
    }

    public Long getId() { return id; }

    public void setId(final Long id) { this.id = id; }

    public String getNome() {
        return nome;
    }

    public void setNome(final String nome) {
        this.nome = nome;
    }

    public String getSpecie() {
        return specie;
    }

    public void setSpecie(final String specie) {
        this.specie = specie;
    }

    public LocalDate getDataNascita() {
        return dataNascita;
    }

    public void setDataNascita(final LocalDate dataNascita) {
        this.dataNascita = dataNascita;
    }

    public String getProprietario() {
        return proprietario;
    }

    public void setProprietario(final String proprietario) {
        this.proprietario = proprietario;
    }

    public String getSesso() {
        return sesso;
    }

    public void setSesso(final String sesso) {
        this.sesso = sesso;
    }

    public String getFotoBase64() {
        return fotoBase64;
    }

    public void setFotoBase64(final String fotoBase64) {
        this.fotoBase64 = fotoBase64;
    }
}
