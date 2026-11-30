package pt.upt.projetolp.controller;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.upt.projetolp.entity.MovimentacaoRecurso;
import pt.upt.projetolp.service.MovimentacaoRecursoService;

@RestController
@RequestMapping("/api/movimentacoes")
public class MovimentacaoRecursoController {

    private final MovimentacaoRecursoService service;

    public MovimentacaoRecursoController(
            MovimentacaoRecursoService service) {
        this.service = service;
    }

    //Registar levantamento
    @PostMapping("/levantamento/{reservaId}/{equipamentoId}")
    public ResponseEntity<Map<String, Object>> registarLevantamento(
            @PathVariable Long reservaId,
            @PathVariable Long equipamentoId) {

        MovimentacaoRecurso movimentacao =
                service.registarLevantamento(reservaId, equipamentoId);

        return ResponseEntity.status(HttpStatus.CREATED).body(
                Map.of(
                    "id", movimentacao.getId(),
                    "mensagem", "Levantamento registado",
                    "dataLevantamento", movimentacao.getDataLevantamento()
                )
        );
    }

    //Registar devolucao
    @PostMapping("/devolucao/{reservaId}/{equipamentoId}")
    public ResponseEntity<Map<String, Object>> registarDevolucao(
            @PathVariable Long reservaId,
            @PathVariable Long equipamentoId) {

        MovimentacaoRecurso movimentacao =
                service.registarDevolucao(reservaId, equipamentoId);

        return ResponseEntity.ok(
                Map.of(
                    "id", movimentacao.getId(),
                    "mensagem", "Devolucao registada",
                    "dataDevolucao", movimentacao.getDataDevolucao()
                )
        );
    }
}
