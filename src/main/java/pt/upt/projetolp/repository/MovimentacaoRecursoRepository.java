package pt.upt.projetolp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import pt.upt.projetolp.entity.MovimentacaoRecurso;

public interface MovimentacaoRecursoRepository
        extends JpaRepository<MovimentacaoRecurso, Long> {

    Optional<MovimentacaoRecurso>findByReservaIdAndEquipamentoIdAndDataDevolucaoIsNull( Long reservaId, Long equipamentoId);
    
    boolean existsByReservaId(Long reservaId);
    
    boolean existsByEquipamentoIdAndDataDevolucaoIsNull(
            Long equipamentoId);
}
