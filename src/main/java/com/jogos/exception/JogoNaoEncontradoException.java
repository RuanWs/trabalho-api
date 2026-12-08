package com.jogos.exception;

public class JogoNaoEncontradoException extends RuntimeException {
    public JogoNaoEncontradoException(Long id) {
        super("Jogo não encontrado com id " + id);
    }
}
