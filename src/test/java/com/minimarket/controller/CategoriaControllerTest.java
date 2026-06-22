package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Categoria;
import com.minimarket.service.CategoriaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class CategoriaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CategoriaService categoriaService;

    @InjectMocks
    private CategoriaController categoriaController;

    private ObjectMapper objectMapper;

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(categoriaController).build();
        categoria = new Categoria(); // Solución al error del constructor Object
    }

    @Test
    void testListarCategorias() throws Exception {
        List<Categoria> categorias = Arrays.asList(categoria);
        Mockito.when(categoriaService.findAll()).thenReturn(categorias);

        mockMvc.perform(get("/api/categorias"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testObtenerCategoriaPorId_Found() throws Exception {
        Mockito.when(categoriaService.findById(1L)).thenReturn(categoria);

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testObtenerCategoriaPorId_NotFound() throws Exception {
        Mockito.when(categoriaService.findById(1L)).thenReturn(null);

        mockMvc.perform(get("/api/categorias/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGuardarCategoria() throws Exception {
        Mockito.when(categoriaService.save(any(Categoria.class))).thenReturn(categoria);

        mockMvc.perform(post("/api/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(categoria)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarCategoria_Found() throws Exception {
        Mockito.when(categoriaService.findById(1L)).thenReturn(categoria);
        Mockito.when(categoriaService.save(any(Categoria.class))).thenReturn(categoria);

        mockMvc.perform(put("/api/categorias/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(categoria)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarCategoria_NotFound() throws Exception {
        Mockito.when(categoriaService.findById(1L)).thenReturn(null);

        mockMvc.perform(put("/api/categorias/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(categoria)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testEliminarCategoria_Found() throws Exception {
        Mockito.when(categoriaService.findById(1L)).thenReturn(categoria);

        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isNoContent());
        
        Mockito.verify(categoriaService, Mockito.times(1)).deleteById(1L);
    }

    @Test
    void testEliminarCategoria_NotFound() throws Exception {
        Mockito.when(categoriaService.findById(1L)).thenReturn(null);

        mockMvc.perform(delete("/api/categorias/1"))
                .andExpect(status().isNotFound());
    }
}
