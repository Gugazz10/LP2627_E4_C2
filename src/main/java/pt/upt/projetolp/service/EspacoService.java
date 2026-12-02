package pt.upt.projetolp.service;

import java.time.LocalTime;
import java.util.List;

import jakarta.persistence.EntityNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import pt.upt.projetolp.entity.Espaco;
import pt.upt.projetolp.repository.EspacoRepository;

@Service
@Transactional
public class EspacoService {

    private final EspacoRepository espacoRepository;

    public EspacoService(EspacoRepository espacoRepository) {
        this.espacoRepository = espacoRepository;
    }

    // Listar todos os espacos
    @Transactional(readOnly = true)
    public List<EspacoDados> listarEspacos() {
        return espacoRepository.findAll()
                .stream()
                .map(this::converterDados)
                .toList();
    }

    // Procurar espaco pelo ID
    private Espaco procurarEntidade(Long id) {
        return espacoRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Espaco nao encontrado: " + id));
    }

    @Transactional(readOnly = true)
    public EspacoDados procurarEspaco(Long id) {
        return converterDados(procurarEntidade(id));
    }

    // Criar espaco
    public EspacoDados criarEspaco(EspacoPedido dados) {

        Espaco espaco = new Espaco(
                dados.nome(),
                dados.tipo(),
                dados.descricao(),
                dados.lotacaoMaxima(),
                dados.horaAbertura(),
                dados.horaFecho());

        return converterDados(espacoRepository.save(espaco));
    }

    // Atualizar espaco
    public EspacoDados atualizarEspaco(
            Long id, EspacoPedido dados) {

        Espaco espaco = procurarEntidade(id);

        if ("INATIVO".equals(espaco.getEstado())) {
            throw new IllegalStateException(
                    "O espaco encontra-se inativo");
        }

        if (dados.horaAbertura() == null
                || dados.horaFecho() == null
                || !dados.horaAbertura().isBefore(
                        dados.horaFecho())) {

            throw new IllegalArgumentException(
                    "Horario invalido");
        }

        espaco.setNome(dados.nome());
        espaco.setTipo(dados.tipo());
        espaco.setDescricao(dados.descricao());
        espaco.setLotacaoMaxima(dados.lotacaoMaxima());
        espaco.setHoraAbertura(dados.horaAbertura());
        espaco.setHoraFecho(dados.horaFecho());

        return converterDados(espacoRepository.save(espaco));
    }

    // Inativar espaco
    public void inativarEspaco(Long id) {

        Espaco espaco = procurarEntidade(id);

        boolean temReservas = espaco.getReservas()
                .stream()
                .anyMatch(r ->
                        "ATIVA".equals(r.getEstado())
                        || "EM_UTILIZACAO".equals(r.getEstado())
                        || "EM_ATRASO".equals(r.getEstado())
                        || "EM_CONFLITO".equals(r.getEstado()));

        if (temReservas) {
            throw new IllegalStateException(
                    "O espaco possui reservas por resolver");
        }

        espaco.setEstado("INATIVO");
        espacoRepository.save(espaco);
    }

    private EspacoDados converterDados(Espaco e) {
        return new EspacoDados(
                e.getId(),
                e.getNome(),
                e.getTipo(),
                e.getDescricao(),
                e.getLotacaoMaxima(),
                e.getHoraAbertura(),
                e.getHoraFecho(),
                e.getEstado());
    }

    public record EspacoPedido(
            String nome,
            String tipo,
            String descricao,
            int lotacaoMaxima,
            LocalTime horaAbertura,
            LocalTime horaFecho) {
    }

    public record EspacoDados(
            Long id,
            String nome,
            String tipo,
            String descricao,
            int lotacaoMaxima,
            LocalTime horaAbertura,
            LocalTime horaFecho,
            String estado) {
    }
}
