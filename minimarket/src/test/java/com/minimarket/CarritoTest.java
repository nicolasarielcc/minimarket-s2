package com.minimarket;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Carrito")
class CarritoTest {

    private Carrito carrito;
    private Usuario usuario;
    private Producto producto;

    @BeforeEach
    void setUp() {
        usuario = new Usuario();
        usuario.setId(1L);
        usuario.setUsername("cliente1");

        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Jugo Natural");
        producto.setPrecio(1500.0);
        producto.setStock(10);
        producto.setCategoria(categoria);

        carrito = new Carrito();
        carrito.setId(1L);
        carrito.setUsuario(usuario);
        carrito.setProducto(producto);
        carrito.setCantidad(3);
    }

    @Test
    @DisplayName("Debe crear un item en el carrito correctamente")
    void testCrearCarrito() {
        assertNotNull(carrito);
        assertEquals(1L, carrito.getId());
        assertEquals(usuario, carrito.getUsuario());
        assertEquals(producto, carrito.getProducto());
        assertEquals(3, carrito.getCantidad());
    }

    @Test
    @DisplayName("La cantidad en el carrito debe ser positiva")
    void testCantidadPositiva() {
        assertTrue(carrito.getCantidad() > 0, "La cantidad debe ser positiva");
    }

    @Test
    @DisplayName("El carrito debe estar asociado a un usuario v\u00e1lido")
    void testCarritoAsociadoAUsuario() {
        assertNotNull(carrito.getUsuario());
        assertEquals("cliente1", carrito.getUsuario().getUsername());
    }

    @Test
    @DisplayName("El carrito debe estar asociado a un producto v\u00e1lido")
    void testCarritoAsociadoAProducto() {
        assertNotNull(carrito.getProducto());
        assertEquals("Jugo Natural", carrito.getProducto().getNombre());
        assertEquals(1500.0, carrito.getProducto().getPrecio());
    }

    @Test
    @DisplayName("Se puede modificar la cantidad en el carrito")
    void testModificarCantidad() {
        carrito.setCantidad(5);
        assertEquals(5, carrito.getCantidad(), "La cantidad debe actualizarse a 5");
    }
}
