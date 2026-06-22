package com.minimarket.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.minimarket.entity.Inventario;
import com.minimarket.repository.InventarioRepository;

@ExtendWith(MockitoExtension.class)
public class InventarioServiceImplTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    private Inventario inventario;
    private List<Inventario> listaInventarios;
    private Optional<Inventario> optionalInventario;
    private Optional<Inventario> optionalVacio;

    @BeforeEach
    void setUp() {
        inventario = new Inventario();
        inventario.setId(5L);
        inventario.setCantidad(100);

        listaInventarios = List.of(inventario);
        optionalInventario = Optional.of(inventario);
        optionalVacio = Optional.empty();
    }

    @Test
    void findAll_debeRetornarListaDeInventarios() {
        when(inventarioRepository.findAll()).thenReturn(listaInventarios);

        List<Inventario> resultado = inventarioService.findAll();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(100, resultado.get(0).getCantidad());
        verify(inventarioRepository, times(1)).findAll();
    }

    @Test
    void findAll_debeRetornarListaVaciaCuandoNoHayInventarios() {
        when(inventarioRepository.findAll()).thenReturn(List.of());

        List<Inventario> resultado = inventarioService.findAll();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(inventarioRepository, times(1)).findAll();
    }

    @Test
    void findById_debeRetornarInventarioCuandoIdExiste() {
        when(inventarioRepository.findById(5L)).thenReturn(optionalInventario);

        Inventario inventarioBuscado = inventarioService.findById(5L);

        assertNotNull(inventarioBuscado);
        assertEquals(5L, inventarioBuscado.getId());
        assertEquals(100, inventarioBuscado.getCantidad());
        verify(inventarioRepository, times(1)).findById(5L);
    }

    @Test
    void findById_debeRetornarNullCuandoIdNoExiste() {
        when(inventarioRepository.findById(99L)).thenReturn(optionalVacio);

        Inventario inventarioBuscado = inventarioService.findById(99L);

        assertNull(inventarioBuscado);
        verify(inventarioRepository, times(1)).findById(99L);
    }

    @Test
    void save_debeGuardarYRetornarInventario() {
        when(inventarioRepository.save(inventario)).thenReturn(inventario);

        Inventario inventarioGuardado = inventarioService.save(inventario);

        assertNotNull(inventarioGuardado);
        assertEquals(5L, inventarioGuardado.getId());
        assertEquals(100, inventarioGuardado.getCantidad());
        verify(inventarioRepository, times(1)).save(inventario);
    }

    @Test
    void deleteById_debeEliminarCuandoIdExiste() {
        doNothing().when(inventarioRepository).deleteById(5L);

        inventarioService.deleteById(5L);

        verify(inventarioRepository, times(1)).deleteById(5L);
    }

    @Test
    void findByProductoId_debeRetornarListaCuandoProductoTieneInventario() {
        when(inventarioRepository.findByProductoId(12L)).thenReturn(listaInventarios);

        List<Inventario> resultado = inventarioService.findByProductoId(12L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(5L, resultado.get(0).getId());
        verify(inventarioRepository, times(1)).findByProductoId(12L);
    }

    @Test
    void findByProductoId_debeRetornarListaVaciaCuandoProductoNoTieneInventario() {
        when(inventarioRepository.findByProductoId(99L)).thenReturn(List.of());

        List<Inventario> resultado = inventarioService.findByProductoId(99L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(inventarioRepository, times(1)).findByProductoId(99L);
    }
}