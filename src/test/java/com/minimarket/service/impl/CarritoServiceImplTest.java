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

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CarritoRepository;

@ExtendWith(MockitoExtension.class)
public class CarritoServiceImplTest {

    @Mock
    private CarritoRepository carritoRepository;

    @InjectMocks
    private CarritoServiceImpl carritoService;

    private Usuario usuario;
    private Producto producto;
    private Carrito carrito;
    private List<Carrito> listaCarritos;
    private Optional<Carrito> optionalCarrito;
    private Optional<Carrito> optionalVacio;

    @BeforeEach
    void setUp(){
        usuario = new Usuario();
        usuario.setId(7L);

        producto = new Producto();
        producto.setId(4L);

        carrito = new Carrito();
        carrito.setId(1L);
        carrito.setCantidad(5);
        carrito.setUsuario(usuario);

        listaCarritos = List.of(carrito);
        optionalCarrito = Optional.of(carrito);
        optionalVacio = Optional.empty();
    }

    @Test
    void findById_debeRetornarCarritoCuandoIdExiste() {
        when(carritoRepository.findById(1L)).thenReturn(optionalCarrito);

        Carrito carritoEsperado = carritoService.findById(1L);
        
        assertNotNull(carritoEsperado);
        assertEquals(1L, carritoEsperado.getId());
        assertEquals(7L, carritoEsperado.getUsuario().getId()); 
        verify(carritoRepository, times(1)).findById(1L);
    }

    @Test
    void findById_debeRetornarNullCuandoIdNoExiste() {
        when(carritoRepository.findById(99L)).thenReturn(optionalVacio);

        Carrito carritoEsperado = carritoService.findById(99L);
        
        assertNull(carritoEsperado);
        verify(carritoRepository, times(1)).findById(99L);
    }

    @Test
    void save_debeGuardarYRetornarCarrito() {
        when(carritoRepository.save(carrito)).thenReturn(carrito);

        Carrito carritoGuardado = carritoService.save(carrito);

        assertNotNull(carritoGuardado);
        assertEquals(1L, carritoGuardado.getId());
        assertEquals(5, carritoGuardado.getCantidad());
        verify(carritoRepository, times(1)).save(carrito);
    }

    @Test
    void deleteById_debeEliminarCuandoIdExiste() {
        doNothing().when(carritoRepository).deleteById(1L);

        carritoService.deleteById(1L);

        verify(carritoRepository, times(1)).deleteById(1L);
    }

    @Test
    void findByUsuarioId_debeRetornarListaCuandoUsuarioTieneCarritos() {
        when(carritoRepository.findByUsuarioId(7L)).thenReturn(listaCarritos);

        List<Carrito> resultado = carritoService.findByUsuarioId(7L);

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        assertEquals(7L, resultado.get(0).getUsuario().getId());
        verify(carritoRepository, times(1)).findByUsuarioId(7L);
    }

    @Test
    void findByUsuarioId_debeRetornarListaVaciaCuandoUsuarioNoTieneCarritos() {
        when(carritoRepository.findByUsuarioId(99L)).thenReturn(List.of());

        List<Carrito> resultado = carritoService.findByUsuarioId(99L);

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(carritoRepository, times(1)).findByUsuarioId(99L);
    }

    @Test
    void findAll_debeRetornarListaDeCarritos() {
        when(carritoRepository.findAll()).thenReturn(listaCarritos);

        List<Carrito> resultado = carritoService.findAll();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(carritoRepository, times(1)).findAll();
    }

    @Test
    void findAll_debeRetornarListaVaciaCuandoNoHayCarritos() {
        when(carritoRepository.findAll()).thenReturn(List.of());

        List<Carrito> resultado = carritoService.findAll();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(carritoRepository, times(1)).findAll();
    }
}