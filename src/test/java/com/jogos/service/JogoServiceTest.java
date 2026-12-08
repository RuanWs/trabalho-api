package com.jogos.service;

import com.jogos.exception.JogoNaoEncontradoException;
import com.jogos.model.Jogo;
import com.jogos.repository.JogoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// MockitoExtension: o JUnit cria os mocks sem subir o Spring (teste unitário rápido).
@ExtendWith(MockitoExtension.class)
class JogoServiceTest {

    @Mock                       // repositório falso: não acessa o PostgreSQL
    private JogoRepository repository;

    @InjectMocks                // service REAL, recebendo o mock no construtor
    private JogoService service;

    // ---------- SUCESSO ----------

    @Test
    void deveCadastrarJogoValido() {
        // Arrange: prepara o cenário e ensina o mock a responder
        Jogo entrada = new Jogo(null, "Chrono Trigger", "RPG", "SNES", 1995);
        Jogo salvo = new Jogo(1L, "Chrono Trigger", "RPG", "SNES", 1995);
        when(repository.save(any(Jogo.class))).thenReturn(salvo);

        // Act: executa o método testado
        Jogo resultado = service.cadastrar(entrada);

        // Assert: confere o resultado e a interação com o Repository
        assertEquals(1L, resultado.getId());
        assertEquals("Chrono Trigger", resultado.getTitulo());
        verify(repository, times(1)).save(entrada);
    }

    @Test
    void deveBuscarJogoExistentePorId() {
        Jogo jogo = new Jogo(2L, "Pocky & Rocky", "Shooter", "SNES", 1992);
        when(repository.findById(2L)).thenReturn(Optional.of(jogo));

        Jogo resultado = service.buscarPorId(2L);

        assertSame(jogo, resultado);
        verify(repository).findById(2L);
    }

    @Test
    void deveListarJogos() {
        when(repository.findAll()).thenReturn(List.of(
                new Jogo(1L, "A", "RPG", "SNES", 1995),
                new Jogo(2L, "B", "Shooter", "SNES", 1992)));

        List<Jogo> lista = service.listar();

        assertEquals(2, lista.size());
        verify(repository).findAll();
    }

    // ---------- ERRO ----------

    @Test
    void deveLancarExcecaoAoBuscarIdInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(JogoNaoEncontradoException.class, () -> service.buscarPorId(99L));

        verify(repository).findById(99L);
    }

    @Test
    void naoDeveAtualizarJogoInexistente() {
        when(repository.findById(99L)).thenReturn(Optional.empty());
        Jogo dados = new Jogo(null, "X", "RPG", "PC", 2000);

        assertThrows(JogoNaoEncontradoException.class, () -> service.atualizar(99L, dados));

        // Se não achou, não pode ter salvado nada
        verify(repository, never()).save(any());
    }

    @Test
    void naoDeveExcluirJogoInexistente() {
        when(repository.existsById(99L)).thenReturn(false);

        assertThrows(JogoNaoEncontradoException.class, () -> service.excluir(99L));

        verify(repository, never()).deleteById(anyLong());
    }
}
