package com.minimarket;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - Categor\u00eda")
class CategoriaTest {

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("L\u00e1cteos");
    }

    @Test
    @DisplayName("Debe crear una categor\u00eda correctamente")
    void testCrearCategoria() {
        assertNotNull(categoria);
        assertEquals(1L, categoria.getId());
        assertEquals("L\u00e1cteos", categoria.getNombre());
    }

    @Test
    @DisplayName("Una categor\u00eda puede tener productos asociados")
    void testCategoriaConProductos() {
        Producto p1 = new Producto();
        p1.setId(1L);
        p1.setNombre("Leche");
        p1.setCategoria(categoria);

        Producto p2 = new Producto();
        p2.setId(2L);
        p2.setNombre("Yogur");
        p2.setCategoria(categoria);

        categoria.setProductos(List.of(p1, p2));

        assertNotNull(categoria.getProductos());
        assertEquals(2, categoria.getProductos().size());
        assertTrue(categoria.getProductos().stream()
                .anyMatch(p -> p.getNombre().equals("Leche")));
    }

    @Test
    @DisplayName("Categor\u00eda sin productos debe tener lista vac\u00eda")
    void testCategoriaSinProductos() {
        categoria.setProductos(new ArrayList<>());
        assertNotNull(categoria.getProductos());
        assertTrue(categoria.getProductos().isEmpty());
    }

    @Test
    @DisplayName("Se puede modificar el nombre de la categor\u00eda")
    void testModificarNombre() {
        categoria.setNombre("Bebidas");
        assertEquals("Bebidas", categoria.getNombre());
    }
}
