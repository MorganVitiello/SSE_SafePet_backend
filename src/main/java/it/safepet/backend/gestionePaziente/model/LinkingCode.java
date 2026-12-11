package it.safepet.backend.gestionePaziente.model;

import it.safepet.backend.gestionePet.model.Pet;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;

@Entity
@Table(name = "linking_codes")
public class LinkingCode {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false)
    private Long id;

    @Column(name = "codice", nullable = false, unique = true)
    private String codice;

    @Column(name = "data_scadenza", nullable = false)
    private LocalDate dataScadenza;

    @Column(name = "usato", nullable = false)
    private Boolean isUsato;

    @OneToOne
    @JoinColumn(name = "pet_id", unique = true)
    private Pet pet;

    public LinkingCode() {
    }

    public LinkingCode(final String codice, final LocalDate dataScadenza, final Pet pet) {
        this.codice = codice;
        this.dataScadenza = dataScadenza;
        this.pet = pet;
        this.isUsato = false;
    }

    public Long getId() {
        return id;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(final String codice) {
        this.codice = codice;
    }

    public LocalDate getDataScadenza() {
        return dataScadenza;
    }

    public void setDataScadenza(final LocalDate dataScadenza) {
        this.dataScadenza = dataScadenza;
    }

    public Boolean getUsato() {
        return isUsato;
    }

    public void setUsato(final Boolean usato) {
        isUsato = usato;
    }

    public Pet getPet() {
        return pet;
    }

    public void setPet(final Pet pet) {
        this.pet = pet;
    }

    public boolean isScaduto() {
        return dataScadenza.isBefore(LocalDate.now());
    }
}
