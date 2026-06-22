package com.minimarket.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.minimarket.entity.DetalleVenta;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.entity.Venta;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.VentaService;

@Service
public class VentaServiceImpl implements VentaService {

    @Autowired
    private VentaRepository ventaRepository;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public List<Venta> findAll() {
        return ventaRepository.findAll();
    }

    @Override
    public Venta findById(Long id) {
        return ventaRepository.findById(id).orElse(null);
    }

    @Override
    public List<Venta> findByUsuarioId(Long usuarioId) {
        return ventaRepository.findByUsuarioId(usuarioId);
    }

    @Override
    @Transactional
    public Venta save(Venta venta) {
        // 1. Validar que la venta tenga un usuario asociado
        if (venta == null || venta.getUsuario() == null || venta.getUsuario().getId() == null) {
            throw new IllegalArgumentException("La venta debe estar vinculada a un usuario.");
        }

        // 2. Buscar y validar existencia del usuario
        Usuario usuario = usuarioRepository.findById(venta.getUsuario().getId())
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado con ID: " + venta.getUsuario().getId()));

        // 3. Validar consistencia de los datos del usuario (Reemplaza usuario.tieneInformacionIncompleta())
        if (usuario.getNombre() == null || usuario.getNombre().trim().isEmpty() ||
            usuario.getApellido() == null || usuario.getApellido().trim().isEmpty() ||
            usuario.getEmail() == null || usuario.getEmail().trim().isEmpty() ||
            usuario.getDireccion() == null || usuario.getDireccion().trim().isEmpty()) {
            throw new IllegalArgumentException("El usuario debe tener información completa (nombre, apellido, email y dirección).");
        }
    
        venta.setUsuario(usuario);
        
        // Garantizar fecha de forma local
        if (venta.getFecha() == null) {
            venta.setFecha(new Date());
        }

        double total = 0.0;

       
        if (venta.getDetalles() != null && !venta.getDetalles().isEmpty()) {
            for (DetalleVenta detalle : venta.getDetalles()) {
                Producto producto = productoRepository.findById(detalle.getProducto().getId())
                        .orElseThrow(() -> new IllegalArgumentException("Producto no encontrado con ID: " + detalle.getProducto().getId()));
            
                if (producto.getStock() < detalle.getCantidad()) {
                    throw new IllegalArgumentException("Stock insuficiente para el producto: " + producto.getNombre());
                }
            
                producto.setStock(producto.getStock() - detalle.getCantidad());
                productoRepository.save(producto);
            
                detalle.setPrecio(producto.getPrecio());
                detalle.setVenta(venta);
            
                total += producto.getPrecio() * detalle.getCantidad();
            }
        }
    
        venta.setTotal(total);
        return ventaRepository.save(venta);
    }
}