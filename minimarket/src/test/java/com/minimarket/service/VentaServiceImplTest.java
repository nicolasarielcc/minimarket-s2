package com.minimarket.service;

import com.minimarket.entity.*;
import com.minimarket.repository.VentaRepository;
import com.minimarket.service.impl.VentaServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - VentaService")
class VentaServiceImplTest {

    @Mock
    private VentaRepository ventaRepository;

    @InjectMocks
    private VentaServiceImpl ventaService;

    private Venta venta;

    @BeforeEach
    void setUp() {
        Usuario cajero = new Usuario();
        cajero.setId(1L);
        cajero.setUsername("cajero1");

        venta = new Venta();
        venta.setId(1L);
        venta.setUsuario(cajero);
        venta.setFecha(new Date());
        venta.setDetalles(new ArrayList<>());
    }

    @Test
    @DisplayName("findAll debe retornar todas las ventas")
    void testFindAll() {
        when(ventaRepository.findAll()).thenReturn(List.of(venta));
        List<Venta> resultado = ventaService.findAll();
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("findById debe retornar venta cuando existe")
    void testFindByIdCuandoExiste() {
        when(ventaRepository.findById(1L)).thenReturn(Optional.of(venta));
        Venta resultado = ventaService.findById(1L);
        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
    }

    @Test
    @DisplayName("findById debe retornar null cuando no existe")
    void testFindByIdCuandoNoExiste() {
        when(ventaRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(ventaService.findById(99L));
    }

    @Test
    @DisplayName("save debe persistir la venta")
    void testSave() {
        when(ventaRepository.save(venta)).thenReturn(venta);
        Venta resultado = ventaService.save(venta);
        assertNotNull(resultado);
        assertNotNull(resultado.getFecha());
    }

    @Test
    @DisplayName("deleteById debe eliminar la venta")
    void testDeleteById() {
        doNothing().when(ventaRepository).deleteById(1L);
        ventaService.deleteById(1L);
        verify(ventaRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("findByUsuarioId debe retornar ventas del usuario")
    void testFindByUsuarioId() {
        when(ventaRepository.findByUsuarioId(1L)).thenReturn(List.of(venta));
        List<Venta> resultado = ventaService.findByUsuarioId(1L);
        assertEquals(1, resultado.size());
    }
}
