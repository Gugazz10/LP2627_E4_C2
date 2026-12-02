package pt.upt.projetolp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.upt.projetolp.service.EspacoService;
import pt.upt.projetolp.service.EspacoService.EspacoDados;
import pt.upt.projetolp.service.EspacoService.EspacoPedido;

@RestController
@RequestMapping("/api/espacos")
public class EspacoController {

    private final EspacoService espacoService;

    public EspacoController(EspacoService espacoService) {
        this.espacoService = espacoService;
    }

    @GetMapping
    public List<EspacoDados> listar() {
        return espacoService.listarEspacos();
    }

    @GetMapping("/{id}")
    public EspacoDados procurar(@PathVariable("id") Long id) {
        return espacoService.procurarEspaco(id);
    }

    @PostMapping
    public ResponseEntity<EspacoDados> criar(
            @RequestBody EspacoPedido dados) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(espacoService.criarEspaco(dados));
    }

    @PutMapping("/{id}")
    public EspacoDados atualizar(
            @PathVariable("id") Long id,
            @RequestBody EspacoPedido dados) {

        return espacoService.atualizarEspaco(id, dados);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> inativar(
            @PathVariable("id") Long id) {

        espacoService.inativarEspaco(id);

        return ResponseEntity.noContent().build();
    }
}
