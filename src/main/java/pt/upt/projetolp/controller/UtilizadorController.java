package pt.upt.projetolp.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.upt.projetolp.dto.UtilizadorDadosDTO;
import pt.upt.projetolp.dto.UtilizadorPedidoDTO;
import pt.upt.projetolp.service.UtilizadorService;

@RestController
@RequestMapping("/api/utilizadores")
public class UtilizadorController {

    private final UtilizadorService utilizadorService;

    public UtilizadorController(UtilizadorService utilizadorService) {
        this.utilizadorService = utilizadorService;
    }

    @GetMapping
    public List<UtilizadorDadosDTO> listar() {
        return utilizadorService.listar();
    }

    @GetMapping("/{id}")
    public UtilizadorDadosDTO procurar(@PathVariable Long id) {
        return utilizadorService.procurar(id);
    }

    @PostMapping
    public ResponseEntity<UtilizadorDadosDTO> criar(@Valid @RequestBody UtilizadorPedidoDTO pedido) {
        UtilizadorDadosDTO criado = utilizadorService.criar(pedido.nome(), pedido.email(), pedido.tipo());

        URI location = URI.create("/api/utilizadores/" + criado.id());
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    public UtilizadorDadosDTO atualizar(@RequestBody UtilizadorPedidoDTO pedido, @PathVariable Long id) {
        return utilizadorService.atualizar(id, pedido.nome(), pedido.email(), pedido.tipo());
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar(@PathVariable Long id) {
        utilizadorService.inativar(id);
    }
}