package com.minimarket.service;

import com.minimarket.entity.Inventario;
import com.minimarket.entity.Producto;
import com.minimarket.repository.InventarioRepository;
import com.minimarket.service.impl.InventarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - InventarioService")
class InventarioServiceImplTest {

    @Mock
    private InventarioRepository inventarioRepository;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    private Inventario movimiento;

    @BeforeEach
    void setUp() {
        Producto producto = new Producto();
        producto.setId(1L);
        producto.setNombre("Leche Entera");

        movimiento = new Inventario();
        movimiento.setId(1L);
        movimiento.setProducto(producto);
        movimiento.setCantidad(20);
        movimiento.setTipoMovimiento("Entrada");
        movimiento.setFechaMovimiento(new Date());
    }

    @Test
    @DisplayName("findAll debe retornar todos los movimientos")
    void testFindAll() {
        when(inventarioRepository.findAll()).thenReturn(List.of(movimiento));
        assertEquals(1, inventarioService.findAll().size());
    }

    @Test
    @DisplayName("findById debe retornar movimiento cuando existe")
    void testFindByIdCuandoExiste() {
        when(inventarioRepository.findById(1L)).thenReturn(Optional.of(movimiento));
        Inventario resultado = inventarioService.findById(1L);
        assertNotNull(resultado);
        assertEquals("Entrada", resultado.getTipoMovimiento());
    }

    @Test
    @DisplayName("findById debe retornar null cuando no existe")
    void testFindByIdCuandoNoExiste() {
        when(inventarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(inventarioService.findById(99L));
    }

    @Test
    @DisplayName("save debe persistir el movimiento")
    void testSave() {
        when(inventarioRepository.save(movimiento)).thenReturn(movimiento);
        Inventario resultado = inventarioService.save(movimiento);
        assertNotNull(resultado);
        assertEquals(20, resultado.getCantidad());
    }

    @Test
    @DisplayName("deleteById debe eliminar el movimiento")
    void testDeleteById() {
        doNothing().when(inventarioRepository).deleteById(1L);
        inventarioService.deleteById(1L);
        verify(inventarioRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("findByProductoId debe retornar movimientos del producto")
    void testFindByProductoId() {
        when(inventarioRepository.findByProductoId(1L)).thenReturn(List.of(movimiento));
        List<Inventario> resultado = inventarioService.findByProductoId(1L);
        assertEquals(1, resultado.size());
    }
}
