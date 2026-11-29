package pt.upt.projetolp.repository;

import java.util.List;
import java.time.LocalDateTime;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import pt.upt.projetolp.entity.Reserva;

@Repository
public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    List<Reserva> findByEstado(String estado);

    List<Reserva> findByUtilizadorId(Long utilizadorId);

    List<Reserva> findByEspacoId(Long espacoId);

    List<Reserva> findByEquipamentos_Id(Long equipamentoId);

    List<Reserva> findByEstadoInAndDataFimBeforeOrderByDataFimAsc(List<String> estados, LocalDateTime agora);

}
