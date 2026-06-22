package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.DetalleVenta;
import com.minimarket.service.DetalleVentaService;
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
public class DetalleVentaControllerTest {

    private MockMvc mockMvc;

    @Mock
    private DetalleVentaService detalleVentaService;

    @InjectMocks
    private DetalleVentaController detalleVentaController;

    private ObjectMapper objectMapper;

    private DetalleVenta detalleVenta;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(detalleVentaController).build();
        detalleVenta = new DetalleVenta();
    }

    @Test
    void testListarDetalleVentas() throws Exception {
        List<DetalleVenta> detalles = Arrays.asList(detalleVenta);
        Mockito.when(detalleVentaService.findAll()).thenReturn(detalles);

        mockMvc.perform(get("/api/detalle-ventas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testObtenerDetalleVentaPorId_Found() throws Exception {
        Mockito.when(detalleVentaService.findById(1L)).thenReturn(detalleVenta);

        mockMvc.perform(get("/api/detalle-ventas/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testObtenerDetalleVentaPorId_NotFound() throws Exception {
        Mockito.when(detalleVentaService.findById(1L)).thenReturn(null);

        mockMvc.perform(get("/api/detalle-ventas/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGuardarDetalleVenta() throws Exception {
        Mockito.when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(detalleVenta);

        mockMvc.perform(post("/api/detalle-ventas")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(detalleVenta)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarDetalleVenta_Found() throws Exception {
        Mockito.when(detalleVentaService.findById(1L)).thenReturn(detalleVenta);
        Mockito.when(detalleVentaService.save(any(DetalleVenta.class))).thenReturn(detalleVenta);

        mockMvc.perform(put("/api/detalle-ventas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(detalleVenta)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarDetalleVenta_NotFound() throws Exception {
        Mockito.when(detalleVentaService.findById(1L)).thenReturn(null);

        mockMvc.perform(put("/api/detalle-ventas/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(detalleVenta)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testEliminarDetalleVenta_Found() throws Exception {
        Mockito.when(detalleVentaService.findById(1L)).thenReturn(detalleVenta);

        mockMvc.perform(delete("/api/detalle-ventas/1"))
                .andExpect(status().isNoContent());
        
        Mockito.verify(detalleVentaService, Mockito.times(1)).deleteById(1L);
    }

    @Test
    void testEliminarDetalleVenta_NotFound() throws Exception {
        Mockito.when(detalleVentaService.findById(1L)).thenReturn(null);

        mockMvc.perform(delete("/api/detalle-ventas/1"))
                .andExpect(status().isNotFound());
    }
}
