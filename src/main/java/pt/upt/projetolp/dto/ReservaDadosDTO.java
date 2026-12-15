package pt.upt.projetolp.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReservaDadosDTO(
        Long id,
        LocalDateTime dataInicio,
        LocalDateTime dataFim,
        String estado,
        String motivoCancelamento,
        Long idUtilizador,
        Long idEspaco,
        List<Long> idsEquipamentos) {
}
