package com.minimarket.service.impl;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class VentaServiceImplTest {

    @Mock private VentaRepository ventaRepository;
    @Mock private ProductoRepository productoRepository;
    @Mock private UsuarioRepository usuarioRepository;
    @InjectMocks private VentaServiceImpl ventaService;

    private Usuario validUser;
    private Producto validProduct;
    private Venta venta;
    private List<Venta> listaVentas;
    private Optional<Venta> optionalVenta;
    private Optional<Venta> optionalVacio;
    private Optional<Usuario> optionalUser;
    private Optional<Producto> optionalProduct;

    @BeforeEach
    void setUp() {
        validUser = crearUsuario(1L, "Juan", "Perez", "juan@test.com", "Calle 123");
        
        validProduct = new Producto();
        validProduct.setId(1L);
        validProduct.setNombre("Galletas");
        validProduct.setPrecio(5.0);
        validProduct.setStock(10);

        venta = new Venta();
        venta.setUsuario(validUser);
        
        DetalleVenta detalle = new DetalleVenta();
        detalle.setProducto(validProduct);
        detalle.setCantidad(2);
        venta.setDetalles(new ArrayList<>(List.of(detalle)));

        listaVentas = List.of(venta);
        optionalVenta = Optional.of(venta);
        optionalVacio = Optional.empty();
        optionalUser = Optional.of(validUser);
        optionalProduct = Optional.of(validProduct);
    }

    @Test
    void save_debeGuardarYCalcularTotalCuandoVentaEsExitosa() {
        when(usuarioRepository.findById(1L)).thenReturn(optionalUser);
        when(productoRepository.findById(1L)).thenReturn(optionalProduct);
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta savedVenta = ventaService.save(venta);

        assertNotNull(savedVenta);
        assertEquals(10.0, savedVenta.getTotal());
        assertEquals(8, validProduct.getStock());
        verify(productoRepository, times(1)).save(validProduct);
        verify(ventaRepository, times(1)).save(any(Venta.class));
    }

    @Test
    void save_debeGuardarConTotalCeroCuandoDetallesSonNulos() {
        venta.setFecha(new Date());
        venta.setDetalles(null);

        when(usuarioRepository.findById(1L)).thenReturn(optionalUser);
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta savedVenta = ventaService.save(venta);
        
        assertNotNull(savedVenta);
        assertEquals(0.0, savedVenta.getTotal());
        verify(ventaRepository, times(1)).save(any(Venta.class));
    }

    @Test
    void save_debeGuardarConTotalCeroCuandoListaDetallesEstaVacia() {
        venta.setDetalles(new ArrayList<>()); 

        when(usuarioRepository.findById(1L)).thenReturn(optionalUser);
        when(ventaRepository.save(any(Venta.class))).thenAnswer(inv -> inv.getArgument(0));

        Venta savedVenta = ventaService.save(venta);
        
        assertNotNull(savedVenta);
        assertEquals(0.0, savedVenta.getTotal());
        verify(ventaRepository, times(1)).save(any(Venta.class));
    }

    @ParameterizedTest
    @MethodSource("provideInvalidVentasForValidation")
    void save_debeLanzarIllegalArgumentExceptionCuandoVentaEsInvalida(VentaTestCase testCase) {
        if (testCase.usuarioMock != null) {
            when(usuarioRepository.findById(1L)).thenReturn(testCase.usuarioMock);
        }

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ventaService.save(testCase.venta));
        assertEquals(testCase.expectedMessage, ex.getMessage());
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    private static Stream<VentaTestCase> provideInvalidVentasForValidation() {
        Venta vVentaNull = null;
        
        Venta vUsuarioNull = new Venta();
        vUsuarioNull.setUsuario(null);
        
        Venta vUsuarioIdNull = new Venta();
        vUsuarioIdNull.setUsuario(new Usuario());

        Venta vBase = new Venta();
        Usuario uId = new Usuario(); uId.setId(1L);
        vBase.setUsuario(uId);

        String msgIncompleto = "El usuario debe tener información completa (nombre, apellido, email y dirección).";

        Usuario uNombreNull = crearUsuario(1L, null, "Perez", "j@t.com", "Calle 123");
        Usuario uNombreVacio = crearUsuario(1L, "", "Perez", "j@t.com", "Calle 123");
        
        Usuario uApellidoNull = crearUsuario(1L, "Juan", null, "j@t.com", "Calle 123");
        Usuario uApellidoVacio = crearUsuario(1L, "Juan", "   ", "j@t.com", "Calle 123");
        
        Usuario uEmailNull = crearUsuario(1L, "Juan", "Perez", null, "Calle 123");
        Usuario uEmailVacio = crearUsuario(1L, "Juan", "Perez", "", "Calle 123");
        
        Usuario uDireccionNull = crearUsuario(1L, "Juan", "Perez", "j@t.com", null);
        Usuario uDireccionVacio = crearUsuario(1L, "Juan", "Perez", "j@t.com", "   ");

        return Stream.of(
            new VentaTestCase(vVentaNull, "La venta debe estar vinculada a un usuario.", null),
            new VentaTestCase(vUsuarioNull, "La venta debe estar vinculada a un usuario.", null),
            new VentaTestCase(vUsuarioIdNull, "La venta debe estar vinculada a un usuario.", null),
            
            new VentaTestCase(vBase, "Usuario no encontrado con ID: 1", Optional.empty()),
            
            new VentaTestCase(vBase, msgIncompleto, Optional.of(uNombreNull)),
            new VentaTestCase(vBase, msgIncompleto, Optional.of(uNombreVacio)),
            new VentaTestCase(vBase, msgIncompleto, Optional.of(uApellidoNull)),
            new VentaTestCase(vBase, msgIncompleto, Optional.of(uApellidoVacio)),
            new VentaTestCase(vBase, msgIncompleto, Optional.of(uEmailNull)),
            new VentaTestCase(vBase, msgIncompleto, Optional.of(uEmailVacio)),
            new VentaTestCase(vBase, msgIncompleto, Optional.of(uDireccionNull)),
            new VentaTestCase(vBase, msgIncompleto, Optional.of(uDireccionVacio))
        );
    }

    @Test
    void save_debeLanzarIllegalArgumentExceptionCuandoProductoNoExiste() {
        when(usuarioRepository.findById(1L)).thenReturn(optionalUser);
        when(productoRepository.findById(1L)).thenReturn(Optional.empty());
        
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ventaService.save(venta));
        assertEquals("Producto no encontrado con ID: 1", ex.getMessage());
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void save_debeLanzarIllegalArgumentExceptionCuandoStockEsInsuficiente() {
        when(usuarioRepository.findById(1L)).thenReturn(optionalUser);
        validProduct.setStock(1);
        when(productoRepository.findById(1L)).thenReturn(optionalProduct);
        
        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> ventaService.save(venta));
        assertEquals("Stock insuficiente para el producto: Galletas", ex.getMessage());
        verify(ventaRepository, never()).save(any(Venta.class));
    }

    @Test
    void findAll_debeRetornarListaDeVentas() {
        when(ventaRepository.findAll()).thenReturn(listaVentas);
        
        List<Venta> resultado = ventaService.findAll();
        
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(ventaRepository, times(1)).findAll();
    }

    @Test
    void findAll_debeRetornarListaVaciaCuandoNoHayVentas() {
        when(ventaRepository.findAll()).thenReturn(List.of());
        
        List<Venta> resultado = ventaService.findAll();
        
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(ventaRepository, times(1)).findAll();
    }

    @Test
    void findById_debeRetornarVentaCuandoIdExiste() {
        when(ventaRepository.findById(1L)).thenReturn(optionalVenta);
        
        Venta result = ventaService.findById(1L);
        
        assertNotNull(result);
        assertEquals(1L, result.getUsuario().getId());
        verify(ventaRepository, times(1)).findById(1L);
    }

    @Test
    void findById_debeRetornarNullCuandoIdNoExiste() {
        when(ventaRepository.findById(2L)).thenReturn(optionalVacio);
        
        Venta result = ventaService.findById(2L);
        
        assertNull(result);
        verify(ventaRepository, times(1)).findById(2L);
    }

    @Test
    void findByUsuarioId_debeRetornarListaCuandoUsuarioTieneVentas() {
        when(ventaRepository.findByUsuarioId(1L)).thenReturn(listaVentas);
        
        List<Venta> resultado = ventaService.findByUsuarioId(1L);
        
        assertNotNull(resultado);
        assertEquals(1, resultado.size());
        verify(ventaRepository, times(1)).findByUsuarioId(1L);
    }

    @Test
    void findByUsuarioId_debeRetornarListaVaciaCuandoUsuarioNoTieneVentas() {
        when(ventaRepository.findByUsuarioId(99L)).thenReturn(List.of());
        
        List<Venta> resultado = ventaService.findByUsuarioId(99L);
        
        assertNotNull(resultado);
        assertTrue(resultado.isEmpty());
        verify(ventaRepository, times(1)).findByUsuarioId(99L);
    }

    private static Usuario crearUsuario(Long id, String nombre, String apellido, String email, String direccion) {
        Usuario u = new Usuario();
        u.setId(id);
        u.setNombre(nombre);
        u.setApellido(apellido);
        u.setEmail(email);
        u.setDireccion(direccion);
        return u;
    }

    private static class VentaTestCase {
        Venta venta; 
        String expectedMessage; 
        Optional<Usuario> usuarioMock;

        VentaTestCase(Venta v, String msg, Optional<Usuario> mock) { 
            this.venta = v; 
            this.expectedMessage = msg; 
            this.usuarioMock = mock; 
        }
    }
}