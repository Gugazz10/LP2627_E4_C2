package pt.upt.projetolp.service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;

import pt.upt.projetolp.entity.Equipamento;
import pt.upt.projetolp.entity.Espaco;
import pt.upt.projetolp.entity.Reserva;
import pt.upt.projetolp.entity.Utilizador;
import pt.upt.projetolp.repository.ReservaRepository;
import pt.upt.projetolp.repository.MovimentacaoRecursoRepository;

@Service
@Transactional
public class ReservaService {

    private final ReservaRepository reservaRepository;
    
    private final MovimentacaoRecursoRepository movimentacaoRepository;
    
    @PersistenceContext
    private EntityManager entityManager;

    public ReservaService(
            ReservaRepository reservaRepository,
            MovimentacaoRecursoRepository movimentacaoRepository) {

        this.reservaRepository = reservaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }
    
    // Criar reserva
    public ReservaDados criarReserva(Long idUtilizador,
            Long idEspaco, List<Long> idsEquipamentos,
            LocalDateTime inicio, LocalDateTime fim) {

        validarDatas(inicio, fim);

        Utilizador utilizador = procurarUtilizador(idUtilizador);
        Espaco espaco = procurarEspaco(idEspaco);
        List<Equipamento> equipamentos = procurarEquipamentos(idsEquipamentos);

        verificarDisponibilidade(espaco, equipamentos, inicio, fim, null);

        Reserva reserva = new Reserva(inicio, fim, utilizador, espaco);

        for (Equipamento equipamento : equipamentos) {
            reserva.addEquipamento(equipamento);
        }

        return converterDados(reservaRepository.save(reserva));
    }

    // Listar reservas ativas
    @Transactional(readOnly = true)
    public List<ReservaDados> listarReservas() {

        return reservaRepository.findByEstado("ATIVA")
                .stream()
                .sorted((a, b) -> a.getId().compareTo(b.getId()))
                .map(this::converterDados)
                .toList();
    }

    // Listar todas as reservas
    @Transactional(readOnly = true)
    public List<ReservaDados> listarTodasReservas() {

        return reservaRepository.findAll(Sort.by("id"))
                .stream()
                .map(this::converterDados)
                .toList();
    }

    // Obter reserva por ID
    @Transactional(readOnly = true)
    public ReservaDados obterReserva(Long id) {

        return converterDados(procurarReserva(id));
    }

    // Atualizar reserva
    public ReservaDados atualizarReserva(Long id,
            Long idUtilizador, Long idEspaco,
            List<Long> idsEquipamentos,
            LocalDateTime inicio, LocalDateTime fim) {

        Reserva reserva = procurarReserva(id);

        if (!"ATIVA".equals(reserva.getEstado())) {
            throw new IllegalStateException(
                    "Apenas reservas ativas podem ser atualizadas!");
        }

        // Manter as datas se nao forem alteradas
        LocalDateTime inicioFinal = inicio != null
                ? inicio : reserva.getDataInicio();

        LocalDateTime fimFinal = fim != null
                ? fim : reserva.getDataFim();

        validarDatas(inicioFinal, fimFinal);

        Utilizador utilizador = reserva.getUtilizador();

        if (idUtilizador != null) {
            utilizador = procurarUtilizador(idUtilizador);
        }

        Espaco espaco = reserva.getEspaco();

        if (idEspaco != null) {

            if (idEspaco == 0L) {
                espaco = null;
            } else {
                espaco = procurarEspaco(idEspaco);
            }
        }

        List<Equipamento> equipamentos;

        if (idsEquipamentos == null) {
            equipamentos = new ArrayList<>(reserva.getEquipamentos());
        } else {
            equipamentos = procurarEquipamentos(idsEquipamentos);
        }

        verificarDisponibilidade(
                espaco, equipamentos, inicioFinal, fimFinal, id);

        reserva.setDatas(inicioFinal, fimFinal);
        reserva.setUtilizador(utilizador);
        reserva.setEspaco(espaco);

        if (idsEquipamentos != null) {
            reserva.setEquipamentos(equipamentos);
        }

        return converterDados(reservaRepository.save(reserva));
    }

    // Cancelar reserva
    public ReservaDados cancelarReserva(Long id) {

        Reserva reserva = procurarReserva(id);

        if (!"ATIVA".equals(reserva.getEstado())) {
            throw new IllegalStateException(
                    "Apenas reservas ativas podem ser canceladas!");
        }

        reserva.setEstado("CANCELADA");
        reserva.setMotivoCancelamento("Cancelamento manual");

        return converterDados(reservaRepository.save(reserva));
    }
    

    // US10 - Reatribuir reserva
    public ReservaDados reatribuirReserva(Long idReserva) {

        Reserva reserva = procurarReserva(idReserva);

        if (!"ATIVA".equals(reserva.getEstado())) {
            throw new IllegalStateException(
                    "Apenas reservas ativas podem ser reatribuidas!");
        }

        LocalDateTime inicio = reserva.getDataInicio();
        LocalDateTime fim = reserva.getDataFim();

        Espaco espaco = reserva.getEspaco();

        List<Equipamento> equipamentos =
                new ArrayList<>(reserva.getEquipamentos());

        Espaco novoEspaco = espaco;

        List<Equipamento> novosEquipamentos =
                new ArrayList<>();

        // Verificar recursos indisponiveis
        boolean espacoIndisponivel = espaco != null
                && !"DESOCUPADO".equals(espaco.getEstado());

        boolean equipamentoIndisponivel = equipamentos.stream()
                .anyMatch(e -> !"DISPONIVEL".equals(e.getEstado()));

        if (!espacoIndisponivel && !equipamentoIndisponivel) {
            throw new IllegalStateException(
                    "Todos os recursos da reserva estao disponiveis!");
        }

        // Procurar espaco alternativo
        if (espacoIndisponivel) {

            novoEspaco = null;

            List<Espaco> alternativas = entityManager.createQuery(
                    "SELECT e FROM Espaco e WHERE e.id <> :id "
                    + "AND e.tipo = :tipo "
                    + "AND e.lotacaoMaxima >= :lotacao "
                    + "AND e.estado = 'DESOCUPADO' "
                    + "ORDER BY e.id", Espaco.class)
                    .setParameter("id", espaco.getId())
                    .setParameter("tipo", espaco.getTipo())
                    .setParameter("lotacao", espaco.getLotacaoMaxima())
                    .getResultList();

            for (Espaco alternativa : alternativas) {

                // Verificar horario de funcionamento
                if (!inicio.toLocalDate().equals(fim.toLocalDate())
                        || inicio.toLocalTime().isBefore(
                                alternativa.getHoraAbertura())
                        || fim.toLocalTime().isAfter(
                                alternativa.getHoraFecho())) {
                    continue;
                }

                // Verificar conflitos
                boolean conflito = reservaRepository
                        .findByEspacoId(alternativa.getId())
                        .stream()
                        .anyMatch(r -> existeConflito(
                                r, inicio, fim, idReserva));

                if (!conflito) {
                    novoEspaco = alternativa;
                    break;
                }
            }

            // Cancelar se nao existir alternativa
            if (novoEspaco == null) {

                reserva.setEstado("CANCELADA");

                reserva.setMotivoCancelamento(
                        "Espaco indisponivel sem alternativa");

                return converterDados(
                        reservaRepository.save(reserva));
            }
        }

        // Verificar equipamentos
        for (Equipamento equipamento : equipamentos) {

            if ("DISPONIVEL".equals(equipamento.getEstado())) {
                novosEquipamentos.add(equipamento);
                continue;
            }

            Equipamento substituto = null;

            // Procurar equipamentos da mesma categoria
            List<Equipamento> alternativas = entityManager.createQuery(
                    "SELECT e FROM Equipamento e WHERE e.id <> :id "
                    + "AND e.categoria = :categoria "
                    + "AND e.estado = 'DISPONIVEL' "
                    + "ORDER BY e.id", Equipamento.class)
                    .setParameter("id", equipamento.getId())
                    .setParameter("categoria", equipamento.getCategoria())
                    .getResultList();

            for (Equipamento alternativa : alternativas) {

                // Evitar equipamentos duplicados
                if (equipamentos.contains(alternativa)
                        || novosEquipamentos.contains(alternativa)) {
                    continue;
                }

                // Verificar conflitos
                boolean conflito = reservaRepository
                        .findByEquipamentos_Id(alternativa.getId())
                        .stream()
                        .anyMatch(r -> existeConflito(
                                r, inicio, fim, idReserva));

                if (!conflito) {
                    substituto = alternativa;
                    break;
                }
            }

            // Cancelar se nao existir alternativa
            if (substituto == null) {

                reserva.setEstado("CANCELADA");

                reserva.setMotivoCancelamento(
                        "Equipamento indisponivel sem alternativa");

                return converterDados(
                        reservaRepository.save(reserva));
            }

            novosEquipamentos.add(substituto);
        }

        // Validar recursos finais
        verificarDisponibilidade(
                novoEspaco, novosEquipamentos,
                inicio, fim, idReserva);

        // Atualizar reserva
        reserva.setEspaco(novoEspaco);
        reserva.setEquipamentos(novosEquipamentos);
        reserva.setMotivoCancelamento(null);

        return converterDados(reservaRepository.save(reserva));
    }



	 // US15 - Identificar devolucoes em atraso
	 @Transactional(readOnly = true)
	 public List<ReservaDados> listarDevolucoesEmAtraso() {
	
	     LocalDateTime agora = LocalDateTime.now();
	
	     List<String> estados = List.of(
	             "EM_UTILIZACAO", "EM_ATRASO");
	
	     return reservaRepository
	             .findByEstadoInAndDataFimBeforeOrderByDataFimAsc(
	                     estados, agora)
	             .stream()
	             .map(this::converterDados)
	             .toList();
	 }

    

    // Procurar reserva
    private Reserva procurarReserva(Long id) {

        return reservaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Reserva nao encontrada: " + id));
    }

    // Procurar utilizador
    private Utilizador procurarUtilizador(Long id) {

        if (id == null) {
            throw new IllegalArgumentException(
                    "Utilizador obrigatorio!");
        }

        Utilizador utilizador = entityManager.find(Utilizador.class, id);

        if (utilizador == null) {
            throw new EntityNotFoundException(
                    "Utilizador nao encontrado: " + id);
        }

        return utilizador;
    }

    // Procurar espaco
    private Espaco procurarEspaco(Long id) {

        if (id == null) {
            return null;
        }

        Espaco espaco = entityManager.find(Espaco.class, id);

        if (espaco == null) {
            throw new EntityNotFoundException(
                    "Espaco nao encontrado: " + id);
        }

        return espaco;
    }

    // Procurar equipamentos
    private List<Equipamento> procurarEquipamentos(
            List<Long> idsEquipamentos) {

        List<Equipamento> equipamentos = new ArrayList<>();

        if (idsEquipamentos == null) {
            return equipamentos;
        }

        for (Long id : new LinkedHashSet<>(idsEquipamentos)) {

            if (id == null) {
                throw new IllegalArgumentException(
                        "ID de equipamento invalido!");
            }

            Equipamento equipamento = entityManager.find(Equipamento.class, id);

            if (equipamento == null) {
                throw new EntityNotFoundException(
                        "Equipamento nao encontrado: " + id);
            }

            equipamentos.add(equipamento);
        }

        return equipamentos;
    }

    // Validar datas da reserva
    private void validarDatas(LocalDateTime inicio, LocalDateTime fim) {

        if (inicio == null || fim == null || !inicio.isBefore(fim)) {

            throw new IllegalArgumentException(
                    "Datas da reserva invalidas!");
        }
    }

    // Verificar disponibilidade dos recursos
    private void verificarDisponibilidade(
            Espaco espaco, List<Equipamento> equipamentos,
            LocalDateTime inicio, LocalDateTime fim,
            Long idIgnorar) {

        if (espaco == null && equipamentos.isEmpty()) {
            throw new IllegalArgumentException(
                    "A reserva precisa de pelo menos um recurso!");
        }

        // Verificar disponibilidade do espaco
        if (espaco != null) {

            if ("INATIVO".equals(espaco.getEstado())) {
                throw new IllegalStateException(
                        "O espaco esta inativo!");
            }

            if ("EM_MANUTENCAO".equals(espaco.getEstado())) {
                throw new IllegalStateException(
                        "O espaco esta em manutencao!");
            }


            for (Reserva reserva :
                    reservaRepository.findByEspacoId(espaco.getId())) {

                if (existeConflito(reserva, inicio, fim, idIgnorar)) {
                    throw new IllegalStateException(
                            "Espaco ja reservado nesse horario!");
                }
            }
        }

        // Verificar disponibilidade dos equipamentos
        for (Equipamento equipamento : equipamentos) {

            if ("INATIVO".equals(equipamento.getEstado())) {
                throw new IllegalStateException(
                        "Equipamento inativo: " + equipamento.getId());
            }

            if ("EM_MANUTENCAO".equals(equipamento.getEstado())) {
                throw new IllegalStateException(
                        "O equipamento esta em manutencao!");
            }

            for (Reserva reserva : reservaRepository
                    .findByEquipamentos_Id(equipamento.getId())) {

                if (existeConflito(reserva, inicio, fim, idIgnorar)) {
                    throw new IllegalStateException(
                            "Equipamento ja reservado: "
                            + equipamento.getId());
                }
            }
        }
    }

    // Verificar conflitos de horarios
    private boolean existeConflito(Reserva reserva,
            LocalDateTime inicio, LocalDateTime fim,
            Long idIgnorar) {

        if (Objects.equals(reserva.getId(), idIgnorar)) {
            return false;
        }

        boolean ocupaRecurso =
                "ATIVA".equals(reserva.getEstado())
                || "EM_UTILIZACAO".equals(reserva.getEstado())
                || "EM_ATRASO".equals(reserva.getEstado());

        return ocupaRecurso
                && reserva.getDataInicio().isBefore(fim)
                && reserva.getDataFim().isAfter(inicio);
    }

    // Dados da reserva para a API
    public record ReservaDados(
            Long id,
            LocalDateTime dataInicio,
            LocalDateTime dataFim,
            String estado,
            String motivoCancelamento,
            Long idUtilizador,
            Long idEspaco,
            List<Long> idsEquipamentos) {
    }

    // Converter reserva para DTO
    private ReservaDados converterDados(Reserva reserva) {

        return new ReservaDados(
                reserva.getId(),
                reserva.getDataInicio(),
                reserva.getDataFim(),
                reserva.getEstado(),
                reserva.getMotivoCancelamento(),
                reserva.getUtilizador().getId(),
                reserva.getEspaco() == null
                        ? null : reserva.getEspaco().getId(),
                reserva.getEquipamentos().stream()
                        .map(Equipamento::getId)
                        .toList());
    }

	// US11 anular por n comparencia
	public ReservaDados anularPorNaoComparencia(Long id) {

		Reserva reserva = procurarReserva(id);

		if (!"ATIVA".equals(reserva.getEstado())) {
			throw new IllegalStateException("A reserva nao esta ativa");
		}

		if (LocalDateTime.now().isBefore(reserva.getDataInicio().plusMinutes(15))) {

			throw new IllegalStateException("O periodo de tolerancia ainda nao terminou");
		}

		if (movimentacaoRepository.existsByReservaId(id)) {
			throw new IllegalStateException("Ja existe um levantamento associado a reserva");
		}

		reserva.setEstado("CANCELADA");
		reserva.setMotivoCancelamento("Nao comparencia");

		return converterDados(reservaRepository.save(reserva));
	}

}
