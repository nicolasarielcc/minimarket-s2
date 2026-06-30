package com.minimarket.service;

import com.minimarket.entity.Carrito;
import com.minimarket.entity.Producto;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.CarritoRepository;
import com.minimarket.service.impl.CarritoServiceImpl;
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
@DisplayName("Pruebas Unitarias - CarritoService")
class CarritoServiceImplTest {

    @Mock
    private CarritoRepository carritoRepository;

    @InjectMocks
    private CarritoServiceImpl carritoService;

    private Carrito item;

    @BeforeEach
    void setUp() {
        Usuario usuario = new Usuario();
        usuario.setId(1L);
        Producto producto = new Producto();
        producto.setId(1L);

        item = new Carrito();
        item.setId(1L);
        item.setUsuario(usuario);
        item.setProducto(producto);
        item.setCantidad(2);
    }

    @Test
    @DisplayName("findAll debe retornar todos los items del carrito")
    void testFindAll() {
        when(carritoRepository.findAll()).thenReturn(List.of(item));
        assertEquals(1, carritoService.findAll().size());
    }

    @Test
    @DisplayName("findById debe retornar item cuando existe")
    void testFindByIdCuandoExiste() {
        when(carritoRepository.findById(1L)).thenReturn(Optional.of(item));
        Carrito resultado = carritoService.findById(1L);
        assertNotNull(resultado);
        assertEquals(2, resultado.getCantidad());
    }

    @Test
    @DisplayName("findById debe retornar null cuando no existe")
    void testFindByIdCuandoNoExiste() {
        when(carritoRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(carritoService.findById(99L));
    }

    @Test
    @DisplayName("save debe persistir el item")
    void testSave() {
        when(carritoRepository.save(item)).thenReturn(item);
        Carrito resultado = carritoService.save(item);
        assertNotNull(resultado);
    }

    @Test
    @DisplayName("deleteById debe eliminar el item")
    void testDeleteById() {
        doNothing().when(carritoRepository).deleteById(1L);
        carritoService.deleteById(1L);
        verify(carritoRepository, times(1)).deleteById(1L);
    }

    @Test
    @DisplayName("findByUsuarioId debe retornar items del usuario")
    void testFindByUsuarioId() {
        when(carritoRepository.findByUsuarioId(1L)).thenReturn(List.of(item));
        List<Carrito> resultado = carritoService.findByUsuarioId(1L);
        assertEquals(1, resultado.size());
    }
}
