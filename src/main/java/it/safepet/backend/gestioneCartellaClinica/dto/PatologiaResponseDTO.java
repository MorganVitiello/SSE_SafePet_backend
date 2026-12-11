package it.safepet.backend.gestioneCartellaClinica.dto;

import it.safepet.backend.gestioneCartellaClinica.model.Patologia;

import java.time.LocalDate;

public class PatologiaResponseDTO {
    private Long patologiaId;
    private String nome;
    private Long petId;
    private Long veterinarioId;

    private LocalDate dataDiDiagnosi;
    private String sintomiOsservati;
    private String diagnosi;
    private String terapiaAssociata;

    private String nomeVeterinarioCompleto;

    public PatologiaResponseDTO() {
    }

    public PatologiaResponseDTO(final Long patologiaId, final String nome, final LocalDate dataDiDiagnosi, final String sintomiOsservati,
                                final String diagnosi, final String terapiaAssociata, final Long petId, final Long veterinarioId, final String nomeVeterinarioCompleto) {
        this.patologiaId = patologiaId;
        this.nome = nome;
        this.dataDiDiagnosi = dataDiDiagnosi;
        this.sintomiOsservati = sintomiOsservati;
        this.diagnosi = diagnosi;
        this.terapiaAssociata = terapiaAssociata;
        this.petId = petId;
        this.veterinarioId = veterinarioId;
        this.nomeVeterinarioCompleto = nomeVeterinarioCompleto;
    }

    public Long getPatologiaId() { return patologiaId; }
    public void setPatologiaId(final Long patologiaId) { this.patologiaId = patologiaId; }

    public String getNome() { return nome; }
    public void setNome(final String nome) { this.nome = nome; }

    public LocalDate getDataDiDiagnosi() { return dataDiDiagnosi; }
    public void setDataDiDiagnosi(final LocalDate dataDiDiagnosi) { this.dataDiDiagnosi = dataDiDiagnosi; }

    public String getSintomiOsservati() { return sintomiOsservati; }
    public void setSintomiOsservati(final String sintomiOsservati) { this.sintomiOsservati = sintomiOsservati; }

    public String getDiagnosi() { return diagnosi; }
    public void setDiagnosi(final String diagnosi) { this.diagnosi = diagnosi; }

    public String getTerapiaAssociata() { return terapiaAssociata; }
    public void setTerapiaAssociata(final String terapiaAssociata) { this.terapiaAssociata = terapiaAssociata; }

    public Long getPetId() { return petId; }
    public void setPetId(final Long petId) { this.petId = petId; }

    public Long getVeterinarioId() { return veterinarioId; }
    public void setVeterinarioId(final Long veterinarioId) { this.veterinarioId = veterinarioId; }

    public String getNomeVeterinarioCompleto() { return nomeVeterinarioCompleto; }
    public void setNomeVeterinarioCompleto(final String nomeVeterinarioCompleto) { this.nomeVeterinarioCompleto = nomeVeterinarioCompleto; }

    public static PatologiaResponseDTO from(final Patologia patologia) {
        return new PatologiaResponseDTO(
                patologia.getId(),
                patologia.getNome(),
                patologia.getDataDiDiagnosi(),
                patologia.getSintomiOsservati(),
                patologia.getDiagnosi(),
                patologia.getTrattamento(),
                patologia.getPet().getId(),
                patologia.getVeterinario().getId(),
                patologia.getVeterinario().getNome() + " " + patologia.getVeterinario().getCognome()
        );
    }
}
