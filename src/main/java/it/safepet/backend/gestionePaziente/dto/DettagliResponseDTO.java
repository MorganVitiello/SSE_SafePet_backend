package it.safepet.backend.gestionePaziente.dto;

import it.safepet.backend.gestioneCartellaClinica.dto.CartellaClinicaResponseDTO;
import it.safepet.backend.gestionePet.dto.InserimentoNoteResponseDTO;

import java.time.LocalDate;
import java.util.Base64;
import java.util.List;

public class DettagliResponseDTO {

    // =========================
    //     ANAGRAFICA PET
    // =========================
    private Long id;
    private String nome;
    private String sesso;
    private String specie;
    private String razza;
    private LocalDate dataNascita;
    private Double peso;
    private String coloreMantello;
    private String microchip;
    private Boolean sterilizzato;
    private String proprietarioCompleto;
    private String fotoBase64;

    // =========================
    //     CARTELLA CLINICA
    // =========================
    private CartellaClinicaResponseDTO cartellaClinica;

    // =========================
    //     NOTE PROPRIETARIO
    // =========================
    private List<InserimentoNoteResponseDTO> noteProprietario;


    // ======== COSTRUTTORE COMPLETO ========
    public DettagliResponseDTO(final Long id,
                               final String nome,
                               final String sesso,
                               final String specie,
                               final String razza,
                               final LocalDate dataNascita,
                               final Double peso,
                               final String coloreMantello,
                               final String microchip,
                               final Boolean sterilizzato,
                               final String proprietarioCompleto,
                               final byte[] foto,
                               final CartellaClinicaResponseDTO cartellaClinica,
                               final List<InserimentoNoteResponseDTO> noteProprietario) {

        this.id = id;
        this.nome = nome;
        this.sesso = sesso;
        this.specie = specie;
        this.razza = razza;
        this.dataNascita = dataNascita;
        this.peso = peso;
        this.coloreMantello = coloreMantello;
        this.microchip = microchip;
        this.sterilizzato = sterilizzato;
        this.proprietarioCompleto = proprietarioCompleto;
        this.cartellaClinica = cartellaClinica;
        this.noteProprietario = noteProprietario;

        if (foto != null && foto.length > 0) {
            this.fotoBase64 = Base64.getEncoder().encodeToString(foto);
        }
    }


    // ======== GETTER & SETTER ========

    public Long getId() { return id; }
    public void setId(final Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(final String nome) { this.nome = nome; }

    public String getSesso() { return sesso; }
    public void setSesso(final String sesso) { this.sesso = sesso; }

    public String getSpecie() { return specie; }
    public void setSpecie(final String specie) { this.specie = specie; }

    public String getRazza() { return razza; }
    public void setRazza(final String razza) { this.razza = razza; }

    public LocalDate getDataNascita() { return dataNascita; }
    public void setDataNascita(final LocalDate dataNascita) { this.dataNascita = dataNascita; }

    public Double getPeso() { return peso; }
    public void setPeso(final Double peso) { this.peso = peso; }

    public String getColoreMantello() { return coloreMantello; }
    public void setColoreMantello(final String coloreMantello) { this.coloreMantello = coloreMantello; }

    public String getMicrochip() { return microchip; }
    public void setMicrochip(final String microchip) { this.microchip = microchip; }

    public Boolean getSterilizzato() { return sterilizzato; }
    public void setSterilizzato(final Boolean sterilizzato) { this.sterilizzato = sterilizzato; }

    public String getProprietarioCompleto() { return proprietarioCompleto; }
    public void setProprietarioCompleto(final String proprietarioCompleto) { this.proprietarioCompleto = proprietarioCompleto; }

    public String getFotoBase64() { return fotoBase64; }
    public void setFotoBase64(final String fotoBase64) { this.fotoBase64 = fotoBase64; }

    public CartellaClinicaResponseDTO getCartellaClinica() { return cartellaClinica; }
    public void setCartellaClinica(final CartellaClinicaResponseDTO cartellaClinica) { this.cartellaClinica = cartellaClinica; }

    public List<InserimentoNoteResponseDTO> getNoteProprietario() { return noteProprietario; }
    public void setNoteProprietario(final List<InserimentoNoteResponseDTO> noteProprietario) { this.noteProprietario = noteProprietario; }
}
