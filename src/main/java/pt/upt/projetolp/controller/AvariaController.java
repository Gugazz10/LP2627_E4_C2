package pt.upt.projetolp.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.upt.projetolp.service.AvariaService;
import pt.upt.projetolp.service.AvariaService.AvariaDados;
import pt.upt.projetolp.service.AvariaService.ManutencaoDados;

@RestController
@RequestMapping("/api/avarias")
public class AvariaController {

    private final AvariaService avariaService;

    public AvariaController(AvariaService avariaService) {
        this.avariaService = avariaService;
    }

    @GetMapping
    public List<AvariaDados> listar() {
        return avariaService.listar();
    }

    @GetMapping("/{id}")
    public AvariaDados procurar(@PathVariable Long id) {
        return avariaService.procurar(id);
    }

    @PostMapping
    public ResponseEntity<AvariaDados> registrar(@Valid @RequestBody AvariaPedido pedido) {

        AvariaDados criada = avariaService.registrar(
                pedido.descricao(),
                pedido.idUtilizador(),
                pedido.idEspaco(),
                pedido.idEquipamento());

        URI location = URI.create("/api/avarias/" + criada.id());

        return ResponseEntity.created(location).body(criada);
    }

    @PostMapping("/{id}/manutencao")
    public ManutencaoDados colocarEmManutencao (@PathVariable Long id){
        return avariaService.colocarEmManutencao(id);
    }


    public record AvariaPedido(
            @NotBlank(message = "Descricao obrigatoria") String descricao,
            @NotNull(message = "Utilizador obrigatorio") Long idUtilizador,
            Long idEspaco,
            Long idEquipamento) {
    }
    // US18 encerrar avaria
	@PostMapping("/{id}/encerramento")
	public ResponseEntity<AvariaDados> encerrarAvaria(@PathVariable("id") Long id) {

		return ResponseEntity.ok(avariaService.encerrarAvaria(id));
	}

}