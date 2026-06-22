package com.minimarket.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.minimarket.entity.Producto;
import com.minimarket.service.ProductoService;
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
public class ProductoControllerTest {

    private MockMvc mockMvc;

    @Mock
    private ProductoService productoService;

    @InjectMocks
    private ProductoController productoController;

    private ObjectMapper objectMapper;

    private Producto producto;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        mockMvc = MockMvcBuilders.standaloneSetup(productoController).build();
        producto = new Producto();
    }

    @Test
    void testListarProductos() throws Exception {
        List<Producto> productos = Arrays.asList(producto);
        Mockito.when(productoService.findAll()).thenReturn(productos);

        mockMvc.perform(get("/api/productos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void testObtenerProductoPorId_Found() throws Exception {
        Mockito.when(productoService.findById(1L)).thenReturn(producto);

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isOk());
    }

    @Test
    void testObtenerProductoPorId_NotFound() throws Exception {
        Mockito.when(productoService.findById(1L)).thenReturn(null);

        mockMvc.perform(get("/api/productos/1"))
                .andExpect(status().isNotFound());
    }

    @Test
    void testGuardarProducto() throws Exception {
        Mockito.when(productoService.save(any(Producto.class))).thenReturn(producto);

        mockMvc.perform(post("/api/productos")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarProducto_Found() throws Exception {
        Mockito.when(productoService.findById(1L)).thenReturn(producto);
        Mockito.when(productoService.save(any(Producto.class))).thenReturn(producto);

        mockMvc.perform(put("/api/productos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isOk());
    }

    @Test
    void testActualizarProducto_NotFound() throws Exception {
        Mockito.when(productoService.findById(1L)).thenReturn(null);

        mockMvc.perform(put("/api/productos/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(producto)))
                .andExpect(status().isNotFound());
    }

    @Test
    void testEliminarProducto_Found() throws Exception {
        Mockito.when(productoService.findById(1L)).thenReturn(producto);

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNoContent());
        
        Mockito.verify(productoService, Mockito.times(1)).deleteById(1L);
    }

    @Test
    void testEliminarProducto_NotFound() throws Exception {
        Mockito.when(productoService.findById(1L)).thenReturn(null);

        mockMvc.perform(delete("/api/productos/1"))
                .andExpect(status().isNotFound());
    }
}
