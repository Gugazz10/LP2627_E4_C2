package pt.upt.projetolp.controller;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.EntityNotFoundException;

import pt.upt.projetolp.service.ReservaService;
import pt.upt.projetolp.service.ReservaService.ReservaDados;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // Listar reservas ativas
    @GetMapping
    public List<ReservaDados> listarReservas() {

        return reservaService.listarReservas();
    }

    // Listar todas as reservas
    @GetMapping("/todas")
    public List<ReservaDados> listarTodasReservas() {

        return reservaService.listarTodasReservas();
    }

    // Obter reserva por ID
    @GetMapping("/{id}")
    public ReservaDados obterReserva(@PathVariable("id") Long id) {

        return reservaService.obterReserva(id);
    }

    // Criar reserva
    @PostMapping
    public ResponseEntity<ReservaDados> criarReserva(
            @RequestBody ReservaPedido pedido) {

        ReservaDados reserva = reservaService.criarReserva(
                pedido.idUtilizador(),
                pedido.idEspaco(),
                pedido.idsEquipamentos(),
                pedido.dataInicio(),
                pedido.dataFim());

        return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
    }

    // Atualizar reserva
    @PutMapping("/{id}")
    public ResponseEntity<ReservaDados> atualizarReserva(
            @PathVariable("id") Long id,
            @RequestBody ReservaPedido pedido) {

        ReservaDados reserva = reservaService.atualizarReserva(
                id,
                pedido.idUtilizador(),
                pedido.idEspaco(),
                pedido.idsEquipamentos(),
                pedido.dataInicio(),
                pedido.dataFim());

        return ResponseEntity.ok(reserva);
    }

    // Cancelar reserva
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelarReserva(
            @PathVariable("id") Long id) {

        reservaService.cancelarReserva(id);

        return ResponseEntity.noContent().build();
    }

    // US10 - Reatribuir reserva
    @PostMapping("/{id}/reatribuicao")
    public ResponseEntity<ReservaDados> reatribuirReserva(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                reservaService.reatribuirReserva(id));
    }
    
    

	 // US15 - Listar devolucoes em atraso
	 @GetMapping("/atrasos")
	 public List<ReservaDados> listarDevolucoesEmAtraso() {
	
	     return reservaService.listarDevolucoesEmAtraso();
	 }


    // Dados recebidos no pedido
    public record ReservaPedido(
            Long idUtilizador,
            Long idEspaco,
            List<Long> idsEquipamentos,
            LocalDateTime dataInicio,
            LocalDateTime dataFim) {
    }

    // Tratar dados invalidos
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> erroValidacao(
            IllegalArgumentException erro) {

        return ResponseEntity.badRequest()
                .body(Map.of("erro", erro.getMessage()));
    }

    // Tratar registos inexistentes
    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<Map<String, String>> erroNaoEncontrado(
            EntityNotFoundException erro) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(Map.of("erro", erro.getMessage()));
    }

    // Tratar conflitos
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, String>> erroConflito(
            IllegalStateException erro) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(Map.of("erro", erro.getMessage()));
    }
    
	// US11 - Anular reserva por nao comparencia
	@PostMapping("/{id}/nao-comparencia")
	public ResponseEntity<ReservaDados> anularPorNaoComparencia(@PathVariable("id") Long id) {

		return ResponseEntity.ok(reservaService.anularPorNaoComparencia(id));
	}

}
