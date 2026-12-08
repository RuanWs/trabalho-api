package com.jogos.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jogos.exception.JogoNaoEncontradoException;
import com.jogos.model.Jogo;
import com.jogos.service.JogoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// @WebMvcTest sobe só a camada web (Controller + handler de erros), sem banco.
@WebMvcTest(JogoController.class)
class JogoControllerTest {

    @Autowired
    private MockMvc mockMvc;            // simula requisições HTTP

    @Autowired
    private ObjectMapper objectMapper;  // converte objeto <-> JSON

    @MockBean
    private JogoService service;        // Service falso: aqui só testamos HTTP

    @Test
    void deveRetornar201AoCadastrarJogoValido() throws Exception {
        Jogo entrada = new Jogo(null, "Chrono Trigger", "RPG", "SNES", 1995);
        Jogo salvo = new Jogo(1L, "Chrono Trigger", "RPG", "SNES", 1995);
        when(service.cadastrar(any(Jogo.class))).thenReturn(salvo);

        mockMvc.perform(post("/jogos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(entrada)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.titulo").value("Chrono Trigger"));
    }

    @Test
    void deveRetornar404AoBuscarJogoInexistente() throws Exception {
        when(service.buscarPorId(99L)).thenThrow(new JogoNaoEncontradoException(99L));

        mockMvc.perform(get("/jogos/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.erro").value("Jogo não encontrado com id 99"));
    }

    @Test
    void deveRetornar400AoCadastrarJogoSemTitulo() throws Exception {
        Jogo invalido = new Jogo(null, "", "RPG", "SNES", 1995);

        mockMvc.perform(post("/jogos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.titulo").value("O título é obrigatório"));
    }
}
