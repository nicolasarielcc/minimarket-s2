package com.minimarket.repository;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("Pruebas de Repositorio - ProductoRepository")
class ProductoRepositoryTest {

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private CategoriaRepository categoriaRepository;

    private Categoria categoria;
    private Producto producto;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setNombre("Bebidas");
        categoria = categoriaRepository.save(categoria);

        producto = new Producto();
        producto.setNombre("Agua Mineral");
        producto.setPrecio(500.0);
        producto.setStock(100);
        producto.setCategoria(categoria);
        producto = productoRepository.save(producto);
    }

    @Test
    @DisplayName("Debe guardar y recuperar un producto")
    void testSaveAndFindById() {
        Producto encontrado = productoRepository.findById(producto.getId()).orElse(null);
        assertNotNull(encontrado);
        assertEquals("Agua Mineral", encontrado.getNombre());
        assertEquals(500.0, encontrado.getPrecio());
        assertEquals(100, encontrado.getStock());
    }

    @Test
    @DisplayName("findByCategoriaId debe retornar productos de la categor\u00eda")
    void testFindByCategoriaId() {
        List<Producto> productos = productoRepository.findByCategoriaId(categoria.getId());
        assertEquals(1, productos.size());
    }

    @Test
    @DisplayName("findByCategoriaId debe retornar lista vac\u00eda si no hay productos")
    void testFindByCategoriaIdSinResultados() {
        List<Producto> productos = productoRepository.findByCategoriaId(999L);
        assertTrue(productos.isEmpty());
    }

    @Test
    @DisplayName("Debe eliminar un producto")
    void testDelete() {
        productoRepository.delete(producto);
        assertTrue(productoRepository.findById(producto.getId()).isEmpty());
    }

    @Test
    @DisplayName("findAll debe retornar todos los productos")
    void testFindAll() {
        List<Producto> productos = productoRepository.findAll();
        assertEquals(1, productos.size());
    }
}
