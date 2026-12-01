package pt.upt.projetolp.controller;

import java.util.HashMap;
import java.util.Map;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.upt.projetolp.entity.MovimentacaoRecurso;
import pt.upt.projetolp.service.MovimentacaoRecursoService;
import jakarta.validation.constraints.NotNull;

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

    @PutMapping("/{id}/confirmacao")
    public ResponseEntity<Map<String, Object>> confirmarEstado(
            @PathVariable Long id,
            @Valid @RequestBody ConfirmacaoPedido pedido) {

        MovimentacaoRecurso movimentacao = service.confirmarEstado(
                id, pedido.danosPreExistentes(), pedido.confirmado());

        Map<String, Object> resposta = new HashMap<>();
        resposta.put("id", movimentacao.getId());
        resposta.put("estadoConfirmado", movimentacao.isEstadoConfirmado());
        resposta.put("danosPreExistentes", movimentacao.getDanosPreExistentes());

        return ResponseEntity.ok(resposta);
    }

    public record ConfirmacaoPedido(
            String danosPreExistentes,
            @NotNull(message = "Confirmacao obrigatoria") Boolean confirmado) {
    }
}
