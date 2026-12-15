package pt.upt.projetolp.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ReservaPedidoDTO(
        Long idUtilizador,
        Long idEspaco,
        List<Long> idsEquipamentos,
        LocalDateTime dataInicio,
        LocalDateTime dataFim) {
}
