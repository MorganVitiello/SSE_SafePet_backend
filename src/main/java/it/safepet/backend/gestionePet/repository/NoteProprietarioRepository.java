package it.safepet.backend.gestionePet.repository;

import it.safepet.backend.gestionePet.dto.InserimentoNoteResponseDTO;
import it.safepet.backend.gestionePet.model.NoteProprietario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NoteProprietarioRepository extends JpaRepository<NoteProprietario, Long> {
    List<NoteProprietario> findByPetId(Long petId);

    @Query("""
        SELECT new it.safepet.backend.gestionePet.dto.InserimentoNoteResponseDTO(
            n.id,
            n.titolo,
            n.descrizione,
            p.id,
            p.nome,
            pr.id,
            CONCAT(pr.nome, ' ', pr.cognome)
        )
        FROM NoteProprietario n
        JOIN n.pet p
        JOIN p.proprietario pr
        WHERE p.id = :petId
    """)
    List<InserimentoNoteResponseDTO> findNoteDTOByPetId(@Param("petId") Long petId);
}
