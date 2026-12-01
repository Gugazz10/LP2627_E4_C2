
package pt.upt.projetolp.service;

import java.time.LocalDateTime;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import pt.upt.projetolp.entity.Equipamento;
import pt.upt.projetolp.entity.Reserva;
import pt.upt.projetolp.entity.MovimentacaoRecurso;

import pt.upt.projetolp.repository.EquipamentoRepository;
import pt.upt.projetolp.repository.ReservaRepository;
import pt.upt.projetolp.repository.MovimentacaoRecursoRepository;

@Service
public class MovimentacaoRecursoService {

    private final MovimentacaoRecursoRepository movimentacaoRepository;
    private final ReservaRepository reservaRepository;
    private final EquipamentoRepository equipamentoRepository;

    public MovimentacaoRecursoService(
            MovimentacaoRecursoRepository movimentacaoRepository,
            ReservaRepository reservaRepository,
            EquipamentoRepository equipamentoRepository) {

        this.movimentacaoRepository = movimentacaoRepository;
        this.reservaRepository = reservaRepository;
        this.equipamentoRepository = equipamentoRepository;
    }

    //Registar levantamento de equipamento
    @Transactional
    public MovimentacaoRecurso registarLevantamento(
            Long reservaId, Long equipamentoId) {

        Reserva reserva = reservaRepository.findById(reservaId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reserva nao encontrada"));

        Equipamento equipamento = equipamentoRepository.findById(equipamentoId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Equipamento nao encontrado"));

        if (!"ATIVA".equals(reserva.getEstado())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Reserva nao esta ativa");
        }

        boolean pertenceReserva = reserva.getEquipamentos()
                .stream()
                .anyMatch(e -> e.getId().equals(equipamentoId));

        if (!pertenceReserva) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Equipamento nao pertence a esta reserva");
        }

        if (!"DISPONIVEL".equals(equipamento.getEstado())) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Equipamento nao esta disponivel");
        }

        boolean jaLevantado = movimentacaoRepository
                .findByReservaIdAndEquipamentoIdAndDataDevolucaoIsNull(
                        reservaId, equipamentoId)
                .isPresent();

        if (jaLevantado) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,"Este equipamento ja foi levantado");
        }

        MovimentacaoRecurso movimentacao =
                new MovimentacaoRecurso(
                        reserva, equipamento, LocalDateTime.now());

        equipamento.setEstado("LEVANTADO");

        return movimentacaoRepository.save(movimentacao);
    }

    // Registar devolucao de equipamento
    @Transactional
    public MovimentacaoRecurso registarDevolucao(
            Long reservaId, Long equipamentoId) {

        MovimentacaoRecurso movimentacao = movimentacaoRepository
                .findByReservaIdAndEquipamentoIdAndDataDevolucaoIsNull(reservaId, equipamentoId).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
                        "Nao existe levantamento por devolver"));

        movimentacao.setDataDevolucao(LocalDateTime.now());

        Equipamento equipamento = movimentacao.getEquipamento();

        if ("LEVANTADO".equals(equipamento.getEstado())) {
            equipamento.setEstado("DISPONIVEL");
        }

        return movimentacaoRepository.save(movimentacao);
    }

    @Transactional
    public MovimentacaoRecurso confirmarEstado(Long idMovimentacao,
                                               String danos, boolean confirmado) {

        MovimentacaoRecurso movimentacao = movimentacaoRepository.findById(idMovimentacao)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Levantamento nao encontrado: " + idMovimentacao));


        if (movimentacao.getDataDevolucao() != null) {
            throw new IllegalStateException("O recurso ja foi devolvido");
        }

        if (movimentacao.isEstadoConfirmado()) {
            throw new IllegalStateException("O estado ja foi confirmado");
        }

        if (danos != null && !danos.isBlank()) {
            movimentacao.setDanosPreExistentes(danos);
        }


        movimentacao.setEstadoConfirmado(confirmado);

        return movimentacao;
    }
}
