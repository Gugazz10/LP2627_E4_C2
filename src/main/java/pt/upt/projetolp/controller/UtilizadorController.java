package pt.upt.projetolp.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import pt.upt.projetolp.service.UtilizadorService;
import pt.upt.projetolp.service.UtilizadorService.UtilizadorDados;

@RestController
@RequestMapping("/api/utilizadores")
public class UtilizadorController {
    private final UtilizadorService utilizadorService;

    public UtilizadorController(UtilizadorService utilizadorService){
        this.utilizadorService = utilizadorService;
    }

    @GetMapping
    public List<UtilizadorDados> listar() {
        return utilizadorService.listar();
    }

    @GetMapping("/{id}")
    public UtilizadorDados procurar(@PathVariable Long id){
        return utilizadorService.procurar(id);
    }

    @PostMapping
    public ResponseEntity<UtilizadorDados> criar(@Valid @RequestBody UtilizadorPedido pedido) {
        UtilizadorDados criado = utilizadorService.criar(pedido.nome(), pedido.email(), pedido.tipo());

        URI location = URI.create("/api/utilizadores/" + criado.id());
        return ResponseEntity.created(location).body(criado);
    }

    @PutMapping("/{id}")
    public UtilizadorDados atualizar (@RequestBody UtilizadorPedido pedido, @PathVariable Long id) {
        return utilizadorService.atualizar(id, pedido.nome(), pedido.email(), pedido.tipo());

    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void inativar (@PathVariable Long id){
        utilizadorService.inativar(id);
    }

    public record UtilizadorPedido (
            @NotBlank (message = "Nome obrigatorio") String nome,
            @NotBlank (message = "Email obrigatorio")
            @Email (message = "Email invalido") String email,
            @NotBlank (message = "Tipo obrigatorio") String tipo){


    }



}
