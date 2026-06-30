package com.minimarket;

import com.minimarket.entity.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - DetalleVenta")
class DetalleVentaTest {

    private DetalleVenta detalle;
    private Producto producto;
    private Venta venta;

    @BeforeEach
    void setUp() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Snacks");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Papas Fritas");
        producto.setPrecio(1200.0);
        producto.setStock(30);
        producto.setCategoria(categoria);

        Usuario usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cajero1");

        venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(usuario);
        venta.setFecha(new Date());

        detalle = new DetalleVenta();
        detalle.setId(1L);
        detalle.setVenta(venta);
        detalle.setProducto(producto);
        detalle.setCantidad(2);
        detalle.setPrecio(producto.getPrecio());
    }

    @Test
    @DisplayName("Debe crear un detalle de venta correctamente")
    void testCrearDetalleVenta() {
        assertNotNull(detalle);
        assertEquals(1L, detalle.getId());
        assertEquals(venta, detalle.getVenta());
        assertEquals(producto, detalle.getProducto());
        assertEquals(2, detalle.getCantidad());
        assertEquals(1200.0, detalle.getPrecio());
    }

    @Test
    @DisplayName("El subtotal del detalle debe calcularse correctamente")
    void testSubtotal() {
        double subtotal = detalle.getCantidad() * detalle.getPrecio();
        assertEquals(2400.0, subtotal, 0.01, "2 * 1200 = 2400");
    }

    @Test
    @DisplayName("La cantidad en el detalle debe ser positiva")
    void testCantidadPositiva() {
        assertTrue(detalle.getCantidad() > 0, "La cantidad debe ser positiva");
    }

    @Test
    @DisplayName("El precio del detalle debe ser positivo")
    void testPrecioPositivo() {
        assertTrue(detalle.getPrecio() > 0, "El precio debe ser positivo");
    }

    @Test
    @DisplayName("El detalle debe estar asociado a una venta v\u00e1lida")
    void testDetalleAsociadoAVenta() {
        assertNotNull(detalle.getVenta());
        assertNotNull(detalle.getVenta().getFecha());
    }
}
