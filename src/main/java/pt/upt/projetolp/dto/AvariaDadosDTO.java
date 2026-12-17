package pt.upt.projetolp.dto;

import java.time.LocalDateTime;

public record AvariaDadosDTO(
        Long id,
        String descricao,
        String estado,
        LocalDateTime dataRegisto,
        LocalDateTime dataFecho,
        Long idUtilizador,
        Long idEspaco,
        Long idEquipamento) {
}