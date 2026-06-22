package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Carrito;
import com.minimarket.service.CarritoService;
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
public class CarritoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private CarritoService carritoService;

    @InjectMocks
    private CarritoController carritoController;

    private ObjectMapper objectMapper;

    private Carrito carrito;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(carritoController).build();
        carrito = new Carrito();
    }

    @Test
    void testListarCarrito() throws Exception {
        List<Carrito> carritos = Arrays.asList(carrito);
        Mockito.when(carritoService.findAll()).thenReturn(carritos);

        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testObtenerCarritoPorId_Found() throws Exception {
        Mockito.when(carritoService.findById(1L)).thenReturn(carrito);

        mockMvc.perform(get("/api/carrito/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testObtenerCarritoPorId_NotFound() throws Exception {
        Mockito.when(carritoService.findById(1L)).thenReturn(null);

        mockMvc.perform(get("/api/carrito/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testAgregarProductoAlCarrito() throws Exception {
        Mockito.when(carritoService.save(any(Carrito.class))).thenReturn(carrito);

        mockMvc.perform(post("/api/carrito")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(carrito)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarCarrito_Found() throws Exception {
        Mockito.when(carritoService.findById(1L)).thenReturn(carrito);
        Mockito.when(carritoService.save(any(Carrito.class))).thenReturn(carrito);

        mockMvc.perform(put("/api/carrito/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(carrito)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarCarrito_NotFound() throws Exception {
        Mockito.when(carritoService.findById(1L)).thenReturn(null);

        mockMvc.perform(put("/api/carrito/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(carrito)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testEliminarProductoDelCarrito_Found() throws Exception {
        Mockito.when(carritoService.findById(1L)).thenReturn(carrito);

        mockMvc.perform(delete("/api/carrito/1"))
                .andExpect(status().isNoContent());
        
        Mockito.verify(carritoService, Mockito.times(1)).deleteById(1L);
    }

    @Test
    void testEliminarProductoDelCarrito_NotFound() throws Exception {
        Mockito.when(carritoService.findById(1L)).thenReturn(null);

        mockMvc.perform(delete("/api/carrito/1"))
                .andExpect(status().isNotFound());
    }
}
