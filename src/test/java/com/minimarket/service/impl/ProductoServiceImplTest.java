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

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;

@ExtendWith(MockitoExtension.class)
public class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto;
    private Categoria categoria;
    private List<Producto> listaProductos;
    private Optional<Producto> optionalProducto;
    private Optional<Producto> optionalVacio;

    @BeforeEach
    void setUp(){
        categoria = new Categoria(null);
        categoria.setId(2L);
        categoria.setNombre("Edulcorantes");

        producto = new Producto();
        producto.setId(10L);
        producto.setNombre("Azucar");
        producto.setCategoria(categoria);

        listaProductos = List.of(producto);
        optionalProducto = Optional.of(producto);
        optionalVacio = Optional.empty();
    }

    @Test
    void findAll_debeRetornarListaDeProductos() {
        when(productoRepository.findAll()).thenReturn(listaProductos);

        List<Producto> resultado = productoService.findAll();

        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(productoRepository, times(1)).findAll();
    }

    @Test
    void findAll_debeRetornarListaVaciaCuandoNoHayProductos() {
        when(productoRepository.findAll()).thenReturn(List.of());

        List<Producto> resultado = productoService.findAll();

        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(productoRepository, times(1)).findAll();
    }
    
    @Test
    void findById_debeRetornarProductoCuandoIdExiste() {
        when(productoRepository.findById(10L)).thenReturn(optionalProducto);

        Producto productoBuscado = productoService.findById(10L);

        assertNotNull(productoBuscado);
        assertEquals(10L, productoBuscado.getId());
        assertEquals("Azucar", productoBuscado.getNombre());
        assertEquals("Edulcorantes", productoBuscado.getCategoria().getNombre());
        verify(productoRepository, times(1)).findById(10L);
    }

    @Test
    void findById_debeRetornarNullCuandoIdNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(optionalVacio);

        Producto productoBuscado = productoService.findById(99L);

        assertNull(productoBuscado);
        verify(productoRepository, times(1)).findById(99L);
    }

    @Test
    void save_debeGuardarYRetornarProducto() {
        when(productoRepository.save(producto)).thenReturn(producto);

        Producto productoGuardado = productoService.save(producto);

        assertNotNull(productoGuardado);
        assertEquals(10L, productoGuardado.getId());
        assertEquals("Azucar", productoGuardado.getNombre());
        assertEquals("Edulcorantes", productoGuardado.getCategoria().getNombre());
        verify(productoRepository, times(1)).save(producto);
    }

    @Test
    void deleteById_debeEliminarCuandoIdExiste() {
        doNothing().when(productoRepository).deleteById(10L);

        productoService.deleteById(10L);

        verify(productoRepository, times(1)).deleteById(10L);
    }

    @Test
    void findByCategoriaId_debeRetornarListaCuandoCategoriaTieneProductos() {
        when(productoRepository.findByCategoriaId(2L)).thenReturn(listaProductos);

        List<Producto> productos = productoService.findByCategoriaId(2L);

        assertNotNull(productos);
        assertEquals(1, productos.size());
        assertEquals(2L, productos.get(0).getCategoria().getId());
        verify(productoRepository, times(1)).findByCategoriaId(2L);
    }

    @Test
    void findByCategoriaId_debeRetornarListaVaciaCuandoCategoriaNoTieneProductos() {
        when(productoRepository.findByCategoriaId(99L)).thenReturn(List.of());

        List<Producto> productos = productoService.findByCategoriaId(99L);

        assertNotNull(productos);
        assertTrue(productos.isEmpty());
        verify(productoRepository, times(1)).findByCategoriaId(99L);
    }
}