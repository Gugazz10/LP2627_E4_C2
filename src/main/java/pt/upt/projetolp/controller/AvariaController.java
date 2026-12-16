package pt.upt.projetolp.controller;

import java.net.URI;
import java.util.List;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import pt.upt.projetolp.dto.AvariaDadosDTO;
import pt.upt.projetolp.dto.AvariaPedidoDTO;
import pt.upt.projetolp.dto.ManutencaoDadosDTO;
import pt.upt.projetolp.service.AvariaService;

@RestController
@RequestMapping("/api/avarias")
public class AvariaController {

    private final AvariaService avariaService;

    public AvariaController(AvariaService avariaService) {
        this.avariaService = avariaService;
    }

    @GetMapping
    public List<AvariaDadosDTO> listar() {
        return avariaService.listar();
    }

    @GetMapping("/{id}")
    public AvariaDadosDTO procurar(@PathVariable Long id) {
        return avariaService.procurar(id);
    }


    @PostMapping
    public ResponseEntity<AvariaDadosDTO> registrar(@Valid @RequestBody AvariaPedidoDTO pedido) {

        AvariaDadosDTO criada = avariaService.registrar(
                pedido.descricao(),
                pedido.idUtilizador(),
                pedido.idEspaco(),
                pedido.idEquipamento());

        URI location = URI.create("/api/avarias/" + criada.id());

        return ResponseEntity.created(location).body(criada);
    }


    @PostMapping("/{id}/manutencao")
    public ManutencaoDadosDTO colocarEmManutencao(@PathVariable Long id) {
        return avariaService.colocarEmManutencao(id);
    }


    @PostMapping("/{id}/encerramento")
    public ResponseEntity<AvariaDadosDTO> encerrarAvaria(@PathVariable("id") Long id) {
        return ResponseEntity.ok(avariaService.encerrarAvaria(id));
    }
}