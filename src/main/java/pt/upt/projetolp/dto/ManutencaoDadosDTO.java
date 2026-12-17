package pt.upt.projetolp.dto;

import java.util.List;

public record ManutencaoDadosDTO(
        Long idAvaria,
        String estadoRecurso,
        List<Long> reservasEmConflito) {
}