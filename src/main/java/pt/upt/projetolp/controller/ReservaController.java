package pt.upt.projetolp.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.persistence.EntityNotFoundException;

import pt.upt.projetolp.service.ReservaService;
import pt.upt.projetolp.dto.ReservaPedidoDTO;
import pt.upt.projetolp.dto.ReservaDadosDTO;

@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservaService;

    public ReservaController(ReservaService reservaService) {
        this.reservaService = reservaService;
    }

    // Listar reservas ativas
    @GetMapping
    public List<ReservaDadosDTO> listarReservas() {

        return reservaService.listarReservas();
    }

    // Listar todas as reservas
    @GetMapping("/todas")
    public List<ReservaDadosDTO> listarTodasReservas() {

        return reservaService.listarTodasReservas();
    }

    // Obter reserva por ID
    @GetMapping("/{id}")
    public ReservaDadosDTO obterReserva(@PathVariable("id") Long id) {

        return reservaService.obterReserva(id);
    }

    // Criar reserva
    @PostMapping
    public ResponseEntity<ReservaDadosDTO> criarReserva(
            @RequestBody ReservaPedidoDTO pedido) {

        ReservaDadosDTO reserva = reservaService.criarReserva(
                pedido.idUtilizador(),
                pedido.idEspaco(),
                pedido.idsEquipamentos(),
                pedido.dataInicio(),
                pedido.dataFim());

        return ResponseEntity.status(HttpStatus.CREATED).body(reserva);
    }

    // Atualizar reserva
    @PutMapping("/{id}")
    public ResponseEntity<ReservaDadosDTO> atualizarReserva(
            @PathVariable("id") Long id,
            @RequestBody ReservaPedidoDTO pedido) {

        ReservaDadosDTO reserva = reservaService.atualizarReserva(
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
    public ResponseEntity<ReservaDadosDTO> reatribuirReserva(
            @PathVariable("id") Long id) {

        return ResponseEntity.ok(
                reservaService.reatribuirReserva(id));
    }
    
    

	 // US15 - Listar devolucoes em atraso
	 @GetMapping("/atrasos")
	 public List<ReservaDadosDTO> listarDevolucoesEmAtraso() {
	
	     return reservaService.listarDevolucoesEmAtraso();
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
	public ResponseEntity<ReservaDadosDTO> anularPorNaoComparencia(@PathVariable("id") Long id) {

		return ResponseEntity.ok(reservaService.anularPorNaoComparencia(id));
	}

}
