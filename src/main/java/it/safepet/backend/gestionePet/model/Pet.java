package it.safepet.backend.gestionePet.model;

import it.safepet.backend.gestioneUtente.model.Proprietario;
import it.safepet.backend.gestioneUtente.model.Veterinario;
import it.safepet.backend.gestionePaziente.model.LinkingCode;
import it.safepet.backend.gestioneCartellaClinica.model.RecordMedico;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "pets")
public class Pet {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "nome", nullable = false)
    private String nome;

    @Column(name = "sesso", nullable = false, length = 1)
    private String sesso;

    @Column(name = "specie", nullable = false)
    private String specie;

    @Column(name = "razza")
    private String razza;

    @Column(name = "data_nascita", nullable = false)
    private LocalDate dataNascita;

    @Column(name = "peso")
    private Double peso;

    @Column(name = "colore_mantello")
    private String coloreMantello;

    @Column(name = "microchip", unique = true)
    private String microchip;

    @Column(name = "sterilizzato")
    private Boolean isSterilizzato;

    @Lob
    @Column(name = "foto", columnDefinition = "LONGBLOB")
    private byte[] foto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "proprietario_id", nullable = false)
    private Proprietario proprietario;

    @ManyToMany(mappedBy = "petsAssociati")
    private List<Veterinario> veterinariAssociati = new ArrayList<>();

    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<NoteProprietario> note = new ArrayList<>();

    @OneToOne(mappedBy = "pet", cascade = CascadeType.ALL)
    private LinkingCode linkingCode;

    @OneToMany(mappedBy = "pet", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RecordMedico> recordMedici = new ArrayList<>();


    public Pet() {
    }

    public Pet(final String nome, final String sesso, final String specie, final String razza, final LocalDate dataNascita,
               final Double peso, final String coloreMantello, final String microchip, final Boolean isSterilizzato, final byte[] foto) {
        this.nome = nome;
        this.sesso = sesso;
        this.specie = specie;
        this.razza = razza;
        this.dataNascita = dataNascita;
        this.peso = peso;
        this.coloreMantello = coloreMantello;
        this.microchip = microchip;
        this.isSterilizzato = isSterilizzato;
        this.foto = foto;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(final String nome) {
        this.nome = nome;
    }

    public String getSesso() {
        return sesso;
    }

    public void setSesso(final String sesso) {
        this.sesso = sesso;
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

    public String getRazza() {
        return razza;
    }

    public void setRazza(final String razza) {
        this.razza = razza;
    }

    public Double getPeso() {
        return peso;
    }

    public void setPeso(final Double peso) {
        this.peso = peso;
    }

    public String getColoreMantello() {
        return coloreMantello;
    }

    public void setColoreMantello(final String coloreMantello) {
        this.coloreMantello = coloreMantello;
    }

    public String getMicrochip() {
        return microchip;
    }

    public void setMicrochip(final String nMicrochip) {
        this.microchip = nMicrochip;
    }

    public Boolean getSterilizzato() {
        return isSterilizzato;
    }

    public void setSterilizzato(final Boolean sterilizzato) {
        isSterilizzato = sterilizzato;
    }

    public byte[] getFoto() {
        return foto;
    }

    public void setFoto(final byte[] foto) {
        this.foto = foto;
    }

    public Proprietario getProprietario() {
        return proprietario;
    }

    public void setProprietario(final Proprietario proprietario) {
        this.proprietario = proprietario;
    }

    public List<Veterinario> getVeterinariAssociati() {
        return veterinariAssociati;
    }

    public void setVeterinariAssociati(final List<Veterinario> veterinariAssociati) {
        this.veterinariAssociati = veterinariAssociati;
    }

    public List<NoteProprietario> getNote() {
        return note;
    }

    public void setNote(final List<NoteProprietario> note) {
        this.note = note;
    }

    public LinkingCode getLinkingCode() {
        return linkingCode;
    }

    public void setLinkingCode(final LinkingCode linkingCode) {
        this.linkingCode = linkingCode;
    }

    public List<RecordMedico> getRecordMedici() {
        return recordMedici;
    }

    public void setRecordMedici(final List<RecordMedico> recordMedici) {
        this.recordMedici = recordMedici;
    }

    @Override
    public boolean equals(final Object o) {
        if (!(o instanceof final Pet pet)) {
            return false;
        }
        return Objects.equals(id, pet.id);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }
}
