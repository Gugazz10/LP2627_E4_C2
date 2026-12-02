package pt.upt.projetolp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.upt.projetolp.entity.Avaria;

public interface AvariaRepository extends JpaRepository <Avaria,Long> {
	
	boolean existsByEquipamentoIdAndEstado(
	        Long equipamentoId, String estado);

	boolean existsByEspacoIdAndEstado(
	        Long espacoId, String estado);
	
}
