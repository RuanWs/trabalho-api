package com.jogos.service;

import com.jogos.exception.JogoNaoEncontradoException;
import com.jogos.model.Jogo;
import com.jogos.repository.JogoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JogoService {

    private static final Logger log = LoggerFactory.getLogger(JogoService.class);

    private final JogoRepository repository;

    // Injeção por construtor: facilita injetar um Mock nos testes.
    public JogoService(JogoRepository repository) {
        this.repository = repository;
    }

    public Jogo cadastrar(Jogo jogo) {
        Jogo salvo = repository.save(jogo);
        log.info("Jogo cadastrado com id {}", salvo.getId());
        return salvo;
    }

    public List<Jogo> listar() {
        return repository.findAll();
    }

    public Jogo buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> {
            log.warn("Jogo {} não encontrado", id);
            return new JogoNaoEncontradoException(id);
        });
    }

    public Jogo atualizar(Long id, Jogo dados) {
        Jogo existente = buscarPorId(id);
        existente.setTitulo(dados.getTitulo());
        existente.setGenero(dados.getGenero());
        existente.setPlataforma(dados.getPlataforma());
        existente.setAnoLancamento(dados.getAnoLancamento());
        log.info("Jogo {} atualizado", id);
        return repository.save(existente);
    }

    public void excluir(Long id) {
        if (!repository.existsById(id)) {
            throw new JogoNaoEncontradoException(id);
        }
        repository.deleteById(id);
        log.info("Jogo {} excluído", id);
    }
}
