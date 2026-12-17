package pt.upt.projetolp.dto;

public record UtilizadorDadosDTO(
        Long id,
        String nome,
        String email,
        String tipo,
        String estado

) {
}
