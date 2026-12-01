package pt.upt.projetolp.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import pt.upt.projetolp.entity.Utilizador;

import java.util.List;

public interface UtilizadorRepository extends JpaRepository <Utilizador, Long> {

    boolean existsByEmail (String email);
    List<Utilizador> findByEstado (String estado);

}
