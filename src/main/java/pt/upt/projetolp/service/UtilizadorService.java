package pt.upt.projetolp.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import pt.upt.projetolp.repository.UtilizadorRepository;

import org.springframework.stereotype.Service;

import pt.upt.projetolp.entity.Utilizador;

import java.util.List;

@Service
public class UtilizadorService {

    private final UtilizadorRepository utilizadorRepository;

    public UtilizadorService (UtilizadorRepository utilizadorRepository) {
        this.utilizadorRepository = utilizadorRepository;
    }

    private UtilizadorDados converterDados (Utilizador u) {
        return new UtilizadorDados(
                u.getId(),
                u.getNome(),
                u.getEmail(),
                u.getTipo(),
                u.getEstado()
        );
    }

    public List<UtilizadorDados> listar () {
        return utilizadorRepository.findByEstado("ATIVO")
                .stream()
                .map(this::converterDados)
                .toList();
    }

    private Utilizador procurarEntidade (Long id) {
        return utilizadorRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Utilizador nao encontrado:  " + id));
    }

    public UtilizadorDados procurar (Long id){
        return converterDados(procurarEntidade(id));

    }

    public UtilizadorDados criar (String nome, String email, String tipo){
        if (utilizadorRepository.existsByEmail(email)) {
            throw new IllegalStateException(" Email ja registrado: " + email);
        }
        Utilizador utilizador = new Utilizador(nome, email, tipo);
        return converterDados(utilizadorRepository.save(utilizador));
    }

    @Transactional
    public UtilizadorDados atualizar (Long id, String nome, String email, String tipo) {
        Utilizador utilizador = procurarEntidade(id);

        if(nome!=null) {
            utilizador.setNome(nome);
        }

        if(email!=null &&  !email.equals(utilizador.getEmail())) {
            if (utilizadorRepository.existsByEmail(email)){
                throw new IllegalStateException("Email ja registrado: " + email);
            }
            utilizador.setEmail(email);
        }

        if (tipo!= null){
            utilizador.setTipo(tipo);

        }

        return converterDados(utilizador);
    }

    @Transactional
    public void inativar (Long id) {
        Utilizador utilizador = procurarEntidade(id);

        if(utilizador.getEstado().equals("INATIVO")) {
            throw new IllegalStateException("Utilizador ja inativo");
        } else {
            utilizador.setEstado("INATIVO");
        }

    }
    public record UtilizadorDados(
            Long id,
            String nome,
            String email,
            String tipo,
            String estado

    ) {}
}
