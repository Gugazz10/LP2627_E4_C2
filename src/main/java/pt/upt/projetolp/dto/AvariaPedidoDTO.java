package pt.upt.projetolp.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AvariaPedidoDTO(
        @NotBlank(message = "Descricao obrigatoria") String descricao,
        @NotNull(message = "Utilizador obrigatorio") Long idUtilizador,
        Long idEspaco,
        Long idEquipamento) {
}