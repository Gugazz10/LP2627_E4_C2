package pt.upt.projetolp.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record UtilizadorPedidoDTO(
        @NotBlank(message = "Nome obrigatorio") String nome,
        @NotBlank (message = "Email obrigatorio")
        @Email(message = "Email invalido") String email,
        @NotBlank (message = "Tipo obrigatorio") String tipo
) {
}
