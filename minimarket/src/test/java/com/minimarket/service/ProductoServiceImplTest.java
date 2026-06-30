package com.minimarket.service;

import com.minimarket.entity.Categoria;
import com.minimarket.entity.Producto;
import com.minimarket.repository.ProductoRepository;
import com.minimarket.service.impl.ProductoServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - ProductoService")
class ProductoServiceImplTest {

    @Mock
    private ProductoRepository productoRepository;

    @InjectMocks
    private ProductoServiceImpl productoService;

    private Producto producto;

    @BeforeEach
    void setUp() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");

        producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Agua Mineral");
        producto.setPrecio(500.0);
        producto.setStock(100);
        producto.setCategoria(categoria);
    }

    @Test
    @DisplayName("findAll debe retornar todos los productos")
    void testFindAll() {
        when(productoRepository.findAll()).thenReturn(List.of(producto));
        List<Producto> resultado = productoService.findAll();
        assertEquals(1, resultado.size());
        assertEquals("Agua Mineral", resultado.get(0).getNombre());
    }

    @Test
    @DisplayName("findById debe retornar producto cuando existe")
    void testFindByIdCuandoExiste() {
        when(productoRepository.findById(1L)).thenReturn(Optional.of(producto));
        Producto resultado = productoService.findById(1L);
        assertNotNull(resultado);
        assertEquals(500.0, resultado.getPrecio());
    }

    @Test
    @DisplayName("findById debe retornar null cuando no existe")
    void testFindByIdCuandoNoExiste() {
        when(productoRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(productoService.findById(99L));
    }

    @Test
    @DisplayName("save debe persistir el producto")
    void testSave() {
        when(productoRepository.save(producto)).thenReturn(producto);
        Producto resultado = productoService.save(producto);
        assertNotNull(resultado);
        assertEquals("Agua Mineral", resultado.getNombre());
    }

    @Test
    @DisplayName("deleteById debe eliminar el producto")
    void testDeleteById() {
        doNothing().when(productoRepository).deleteById(1L);
        productoService.deleteById(1L);
        verify(productoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("findByCategoriaId debe retornar productos por categor\u00eda")
    void testFindByCategoriaId() {
        when(productoRepository.findByCategoriaId(1L)).thenReturn(List.of(producto));
        List<Producto> resultado = productoService.findByCategoriaId(1L);
        assertEquals(1, resultado.size());
    }
}
