package com.minimarket.entity;

import jakarta.persistence.*;

@Entity
public class Carrito {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "usuario_id", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "producto_id", nullable = false)
    private Producto producto;

    @Column(nullable = false)
    private Integer cantidad;

    public void agregarProducto(
        Producto producto,
        Usuario usuario,
        Integer cantidad
    ) {
        if (producto == null) {
            throw new IllegalArgumentException(
                "El producto no puede ser nulo"
        );
    }

    if (usuario == null) {
        throw new IllegalArgumentException(
                "El usuario no puede ser nulo"
        );
    }

    if (cantidad == null || cantidad <= 0) {
        throw new IllegalArgumentException(
                "La cantidad debe ser mayor que cero"
        );
    }

    if (producto.getStock() == null ||
            producto.getStock() < cantidad) {
        throw new IllegalArgumentException(
                "Stock insuficiente"
        );
    }

    this.producto = producto;
    this.usuario = usuario;
    this.cantidad = cantidad;
}

    // Getters y Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Producto getProducto() {
        return producto;
    }

    public void setProducto(Producto producto) {
        this.producto = producto;
    }

    public Integer getCantidad() {
        return cantidad;
    }

    public void setCantidad(Integer cantidad) {
        this.cantidad = cantidad;
    }
}
