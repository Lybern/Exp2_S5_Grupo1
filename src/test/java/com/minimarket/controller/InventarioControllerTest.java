package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Inventario;
import com.minimarket.service.InventarioService;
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
public class InventarioControllerTest {

    private MockMvc mockMvc;

    @Mock
    private InventarioService inventarioService;

    @InjectMocks
    private InventarioController inventarioController;

    private ObjectMapper objectMapper;

    private Inventario inventario;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(inventarioController).build();
        inventario = new Inventario();
    }

    @Test
    void testListarMovimientosDeInventario() throws Exception {
        List<Inventario> inventarios = Arrays.asList(inventario);
        Mockito.when(inventarioService.findAll()).thenReturn(inventarios);

        mockMvc.perform(get("/api/inventario"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testObtenerMovimientoPorId_Found() throws Exception {
        Mockito.when(inventarioService.findById(1L)).thenReturn(inventario);

        mockMvc.perform(get("/api/inventario/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testObtenerMovimientoPorId_NotFound() throws Exception {
        Mockito.when(inventarioService.findById(1L)).thenReturn(null);

        mockMvc.perform(get("/api/inventario/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testRegistrarMovimiento() throws Exception {
        Mockito.when(inventarioService.save(any(Inventario.class))).thenReturn(inventario);

        mockMvc.perform(post("/api/inventario")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventario)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarMovimiento_Found() throws Exception {
        Mockito.when(inventarioService.findById(1L)).thenReturn(inventario);
        Mockito.when(inventarioService.save(any(Inventario.class))).thenReturn(inventario);

        mockMvc.perform(put("/api/inventario/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventario)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarMovimiento_NotFound() throws Exception {
        Mockito.when(inventarioService.findById(1L)).thenReturn(null);

        mockMvc.perform(put("/api/inventario/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(inventario)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testEliminarMovimiento_Found() throws Exception {
        Mockito.when(inventarioService.findById(1L)).thenReturn(inventario);

        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isNoContent());
        
        Mockito.verify(inventarioService, Mockito.times(1)).deleteById(1L);
    }

    @Test
    void testEliminarMovimiento_NotFound() throws Exception {
        Mockito.when(inventarioService.findById(1L)).thenReturn(null);

        mockMvc.perform(delete("/api/inventario/1"))
                .andExpect(status().isNotFound());
    }
}
