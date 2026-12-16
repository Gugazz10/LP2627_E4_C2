package pt.upt.projetolp.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Service;

import pt.upt.projetolp.dto.AvariaDadosDTO;
import pt.upt.projetolp.dto.ManutencaoDadosDTO;
import pt.upt.projetolp.entity.*;
import pt.upt.projetolp.repository.AvariaRepository;
import pt.upt.projetolp.repository.ReservaRepository;
import pt.upt.projetolp.repository.EquipamentoRepository;
import pt.upt.projetolp.repository.EspacoRepository;
import pt.upt.projetolp.repository.UtilizadorRepository;
import pt.upt.projetolp.repository.MovimentacaoRecursoRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AvariaService {

    private final AvariaRepository avariaRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final EspacoRepository espacoRepository;
    private final EquipamentoRepository equipamentoRepository;
    private final ReservaRepository reservaRepository;
    private final MovimentacaoRecursoRepository movimentacaoRepository;

    public AvariaService(AvariaRepository avariaRepository, UtilizadorRepository utilizadorRepository,
                         EspacoRepository espacoRepository, EquipamentoRepository equipamentoRepository,
                         ReservaRepository reservaRepository, MovimentacaoRecursoRepository movimentacaoRepository) {

        this.avariaRepository = avariaRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.espacoRepository = espacoRepository;
        this.equipamentoRepository = equipamentoRepository;
        this.reservaRepository = reservaRepository;
        this.movimentacaoRepository = movimentacaoRepository;
    }


    public AvariaDadosDTO registrar(String descricao, Long idUtilizador, Long idEspaco, Long idEquipamento) {

        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("Descricao obrigatoria");
        }

        if ((idEspaco == null && idEquipamento == null)
                || (idEspaco != null && idEquipamento != null)) {
            throw new IllegalArgumentException("Indique um espaco ou um equipamento");
        }

        Utilizador utilizador = utilizadorRepository.findById(idUtilizador)
                .orElseThrow(() -> new EntityNotFoundException("Utilizador nao encontrado: " + idUtilizador));

        Espaco espaco = null;
        if (idEspaco != null) {
            espaco = espacoRepository.findById(idEspaco)
                    .orElseThrow(() -> new EntityNotFoundException("Espaco nao encontrado: " + idEspaco));
        }

        Equipamento equipamento = null;
        if (idEquipamento != null) {
            equipamento = equipamentoRepository.findById(idEquipamento)
                    .orElseThrow(() -> new EntityNotFoundException("Equipamento nao encontrado: " + idEquipamento));
        }

        Avaria avaria = new Avaria(descricao, espaco, equipamento, utilizador);
        return converterDados(avariaRepository.save(avaria));
    }


    @Transactional
    public ManutencaoDadosDTO colocarEmManutencao(Long idAvaria) {
        Avaria avaria = procurarEntidade(idAvaria);

        if (!"ABERTA".equals(avaria.getEstado())) {
            throw new IllegalStateException("Apenas avarias abertas podem bloquear o recurso");
        }

        List<Reserva> reservas;

        if (avaria.getEquipamento() != null) {
            Equipamento equipamento = avaria.getEquipamento();
            equipamento.setEstado("EM_MANUTENCAO");
            reservas = reservaRepository.findByEquipamentos_Id(equipamento.getId());
        } else {
            Espaco espaco = avaria.getEspaco();
            espaco.setEstado("EM_MANUTENCAO");
            reservas = reservaRepository.findByEspacoId(espaco.getId());
        }

        List<Long> emConflito = new ArrayList<>();
        LocalDateTime agora = LocalDateTime.now();

        for (Reserva reserva : reservas) {
            if ("ATIVA".equals(reserva.getEstado()) && reserva.getDataFim().isAfter(agora)) {
                reserva.setEstado("EM_CONFLITO");
                emConflito.add(reserva.getId());
            }
        }

        return new ManutencaoDadosDTO(avaria.getId(), "EM_MANUTENCAO", emConflito);
    }

    private AvariaDadosDTO converterDados(Avaria a) {
        return new AvariaDadosDTO(
                a.getId(),
                a.getDescricao(),
                a.getEstado(),
                a.getDataRegisto(),
                a.getDataFecho(),
                a.getUtilizador().getId(),
                a.getEspaco() == null ? null : a.getEspaco().getId(),
                a.getEquipamento() == null ? null : a.getEquipamento().getId());
    }

    public List<AvariaDadosDTO> listar() {
        return avariaRepository.findAll()
                .stream()
                .map(this::converterDados)
                .toList();
    }

    private Avaria procurarEntidade(Long id) {
        return avariaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Avaria nao encontrada: " + id));
    }

    public AvariaDadosDTO procurar(Long id) {
        return converterDados(procurarEntidade(id));
    }


    @Transactional
    public AvariaDadosDTO encerrarAvaria(Long id) {

        Avaria avaria = procurarEntidade(id);

        if (!"ABERTA".equals(avaria.getEstado())) {
            throw new IllegalStateException("A avaria ja se encontra fechada");
        }

        avaria.setEstado("FECHADA");
        avaria.setDataFecho(LocalDateTime.now());

        avariaRepository.saveAndFlush(avaria);

        if (avaria.getEquipamento() != null) {

            Equipamento equipamento = avaria.getEquipamento();

            boolean outrasAvarias = avariaRepository.existsByEquipamentoIdAndEstado(equipamento.getId(), "ABERTA");

            boolean porDevolver = movimentacaoRepository
                    .existsByEquipamentoIdAndDataDevolucaoIsNull(equipamento.getId());

            if (!outrasAvarias && "EM_MANUTENCAO".equals(equipamento.getEstado())) {
                equipamento.setEstado(porDevolver ? "LEVANTADO" : "DISPONIVEL");
                equipamentoRepository.save(equipamento);
            }

        } else {

            Espaco espaco = avaria.getEspaco();

            boolean outrasAvarias = avariaRepository.existsByEspacoIdAndEstado(espaco.getId(), "ABERTA");

            if (!outrasAvarias && "EM_MANUTENCAO".equals(espaco.getEstado())) {
                espaco.setEstado("DESOCUPADO");
                espacoRepository.save(espaco);
            }
        }

        return converterDados(avaria);
    }
}