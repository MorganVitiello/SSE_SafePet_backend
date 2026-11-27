package it.safepet.backend.reportCliniche.repository;

import it.safepet.backend.reportCliniche.model.Clinica;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ClinicaRepository extends JpaRepository<Clinica, Long> {
    @Override
    @EntityGraph(attributePaths = {"orariApertura", "veterinario"})
    List<Clinica> findAll();
}
