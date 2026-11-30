package pt.upt.projetolp.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import pt.upt.projetolp.entity.Avaria;
import pt.upt.projetolp.entity.Equipamento;
import pt.upt.projetolp.entity.Espaco;
import pt.upt.projetolp.entity.Utilizador;
import pt.upt.projetolp.repository.AvariaRepository;
import pt.upt.projetolp.repository.EquipamentoRepository;
import pt.upt.projetolp.repository.EspacoRepository;
import pt.upt.projetolp.repository.UtilizadorRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class AvariaService {

    private final AvariaRepository avariaRepository;
    private final UtilizadorRepository utilizadorRepository;
    private final EspacoRepository espacoRepository;
    private final EquipamentoRepository equipamentoRepository;

    public AvariaService(AvariaRepository avariaRepository, UtilizadorRepository utilizadorRepository,
                         EspacoRepository espacoRepository, EquipamentoRepository equipamentoRepository){
        this.avariaRepository =avariaRepository;
        this.utilizadorRepository = utilizadorRepository;
        this.espacoRepository = espacoRepository;
        this.equipamentoRepository = equipamentoRepository;

    }

    public AvariaDados registrar (String descricao, Long idUtilizador, Long idEspaco, Long idEquipamento){
        Utilizador utilizador = utilizadorRepository.findById(idUtilizador)
                .orElseThrow(() -> new EntityNotFoundException ("Utilizador nao encontrado: " + idUtilizador));

        Espaco espaco = null;
        if (idEspaco!=null) {
            espaco = espacoRepository.findById(idEspaco)
                    .orElseThrow(() -> new EntityNotFoundException("Espaco nao encontrado :" + idEspaco));
        }

        Equipamento equipamento = null;
        if (idEquipamento != null) {
            equipamento = equipamentoRepository.findById(idEquipamento)
                    .orElseThrow(() -> new EntityNotFoundException("Equipamento nao encontrado: " + idEquipamento));
        }

        Avaria avaria = new Avaria(descricao, espaco, equipamento, utilizador);
        return converterDados(avariaRepository.save(avaria));
    }

    private AvariaDados converterDados(Avaria a) {
        return new AvariaDados(
                a.getId(),
                a.getDescricao(),
                a.getEstado(),
                a.getDataRegisto(),
                a.getDataFecho(),
                a.getUtilizador().getId(),
                a.getEspaco() == null ? null : a.getEspaco().getId(),
                a.getEquipamento() == null ? null : a.getEquipamento().getId());
    }

    public List<AvariaDados> listar(){
        return avariaRepository.findAll()
                .stream()
                .map(this::converterDados)
                .toList();
    }

    private Avaria procurarEntidade (Long id){
        return avariaRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(" Avaria neo encontrada: " + id));
    }

    public AvariaDados procurar (Long id){
        return converterDados(procurarEntidade(id));
    }

    public record AvariaDados(
            Long id,
            String descricao,
            String estado,
            LocalDateTime dataRegisto,
            LocalDateTime dataFecho,
            Long idUtilizador,
            Long idEspaco,
            Long idEquipamento
    ){}
}
