package pt.upt.projetolp.service;

import jakarta.persistence.EntityNotFoundException;
import org.springframework.transaction.annotation.Transactional;
import pt.upt.projetolp.dto.UtilizadorDadosDTO;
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

    private UtilizadorDadosDTO converterDados (Utilizador u) {
        return new UtilizadorDadosDTO(
                u.getId(),
                u.getNome(),
                u.getEmail(),
                u.getTipo(),
                u.getEstado()
        );
    }

    public List<UtilizadorDadosDTO> listar () {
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

    public UtilizadorDadosDTO procurar (Long id){
        return converterDados(procurarEntidade(id));

    }

    public UtilizadorDadosDTO criar (String nome, String email, String tipo){
        if (utilizadorRepository.existsByEmail(email)) {
            throw new IllegalStateException(" Email ja registrado: " + email);
        }
        Utilizador utilizador = new Utilizador(nome, email, tipo);
        return converterDados(utilizadorRepository.save(utilizador));
    }

    @Transactional
    public UtilizadorDadosDTO atualizar(Long id, String nome, String email, String tipo) {
        Utilizador utilizador = procurarEntidade(id);

        if (nome != null) {
            if (nome.isBlank()) {
                throw new IllegalArgumentException("Nome invalido!");
            }
            utilizador.setNome(nome);
        }

        if (email != null && !email.equals(utilizador.getEmail())) {
            if (email.isBlank() || !email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")) {
                throw new IllegalArgumentException("Email invalido!");
            }
            if (utilizadorRepository.existsByEmail(email)) {
                throw new IllegalStateException("Email ja registado: " + email);
            }
            utilizador.setEmail(email);
        }

        if (tipo != null) {
            if (tipo.isBlank()) {
                throw new IllegalArgumentException("Tipo invalido!");
            }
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

}
