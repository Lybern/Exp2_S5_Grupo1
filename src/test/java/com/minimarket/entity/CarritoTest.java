package com.minimarket.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import static org.junit.jupiter.api.Assertions.*;

class CarritoTest {

    private Carrito carrito;
    private Producto producto;
    private Usuario usuario;

    @BeforeEach
    void setUp() {
        carrito = new Carrito();

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Arroz");
        producto.setPrecio(1500.0);
        producto.setStock(10);

        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente01");
        usuario.setPassword("123456");
    }


    @Test
    void agregarProducto_debeAgregarCuandoHayStockSuficiente() {
        carrito.agregarProducto(producto, usuario, 4);

        assertEquals(producto, carrito.getProducto());
        assertEquals(usuario, carrito.getUsuario());
        assertEquals(4, carrito.getCantidad());
    }

    // --- PRUEBAS DE EXCEPCIONES (VALIDACIONES) ---

    @Test
    void agregarProducto_noDebeAgregarCuandoProductoEsNulo() {
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> carrito.agregarProducto(null, usuario, 4)
        );

        assertEquals("El producto no puede ser nulo", excepcion.getMessage());
        assertNull(carrito.getProducto());
    }

    @Test
    void agregarProducto_noDebeAgregarCuandoUsuarioEsNulo() {
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> carrito.agregarProducto(producto, null, 4)
        );

        assertEquals("El usuario no puede ser nulo", excepcion.getMessage());
        assertNull(carrito.getUsuario());
    }

    @Test
    void agregarProducto_noDebeAgregarCuandoCantidadEsNula() {
        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> carrito.agregarProducto(producto, usuario, null)
        );

        assertEquals("La cantidad debe ser mayor que cero", excepcion.getMessage());
        assertNull(carrito.getCantidad());
    }

    @Test
    void agregarProducto_noDebeAgregarCuandoCantidadEsMenorOMegalACero() {
        // Probamos con 0
        IllegalArgumentException excepcionCero = assertThrows(
                IllegalArgumentException.class,
                () -> carrito.agregarProducto(producto, usuario, 0)
        );
        assertEquals("La cantidad debe ser mayor que cero", excepcionCero.getMessage());

        // Probamos con un número negativo (-2)
        IllegalArgumentException excepcionNegativo = assertThrows(
                IllegalArgumentException.class,
                () -> carrito.agregarProducto(producto, usuario, -2)
        );
        assertEquals("La cantidad debe ser mayor que cero", excepcionNegativo.getMessage());
    }

    @Test
    void agregarProducto_noDebeAgregarCuandoStockEsInsuficiente() {
        producto.setStock(3); // Stock menor a la cantidad solicitada (5)

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> carrito.agregarProducto(producto, usuario, 5)
        );

        assertEquals("Stock insuficiente", excepcion.getMessage());
    }

    @Test
    void agregarProducto_noDebeAgregarCuandoStockEsNulo() {
        producto.setStock(null); // Validamos la condición 'producto.getStock() == null'

        IllegalArgumentException excepcion = assertThrows(
                IllegalArgumentException.class,
                () -> carrito.agregarProducto(producto, usuario, 2)
        );

        assertEquals("Stock insuficiente", excepcion.getMessage());
    }

    // --- PRUEBAS DE ASOCIACIÓN DE INSTANCIAS ---

    @Test
    void agregarProducto_debeAsociarUsuarioCorrecto() {
        usuario.setId(10L);
        usuario.setUsername("maria");

        carrito.agregarProducto(producto, usuario, 2);

        assertNotNull(carrito.getUsuario());
        assertSame(usuario, carrito.getUsuario());
        assertEquals(10L, carrito.getUsuario().getId());
        assertEquals("maria", carrito.getUsuario().getUsername());
    }

    @Test
    void agregarProducto_debeAsociarProductoCorrecto() {
        producto.setId(5L);
        producto.setNombre("Azúcar");

        carrito.agregarProducto(producto, usuario, 3);

        assertSame(producto, carrito.getProducto());
        assertEquals(5L, carrito.getProducto().getId());
    }
}