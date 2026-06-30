package com.minimarket.service;

import com.minimarket.entity.Categoria;
import com.minimarket.repository.CategoriaRepository;
import com.minimarket.service.impl.CategoriaServiceImpl;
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
@DisplayName("Pruebas Unitarias - CategoriaService")
class CategoriaServiceImplTest {

    @Mock
    private CategoriaRepository categoriaRepository;

    @InjectMocks
    private CategoriaServiceImpl categoriaService;

    private Categoria categoria;

    @BeforeEach
    void setUp() {
        categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNombre("Bebidas");
    }

    @Test
    @DisplayName("findAll debe retornar todas las categor\u00edas")
    void testFindAll() {
        when(categoriaRepository.findAll()).thenReturn(List.of(categoria));
        assertEquals(1, categoriaService.findAll().size());
    }

    @Test
    @DisplayName("findById debe retornar categor\u00eda cuando existe")
    void testFindByIdCuandoExiste() {
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        Categoria resultado = categoriaService.findById(1L);
        assertNotNull(resultado);
        assertEquals("Bebidas", resultado.getNombre());
    }

    @Test
    @DisplayName("findById debe retornar null cuando no existe")
    void testFindByIdCuandoNoExiste() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());
        assertNull(categoriaService.findById(99L));
    }

    @Test
    @DisplayName("save debe persistir la categor\u00eda")
    void testSave() {
        when(categoriaRepository.save(categoria)).thenReturn(categoria);
        Categoria resultado = categoriaService.save(categoria);
        assertNotNull(resultado);
        assertEquals("Bebidas", resultado.getNombre());
    }

    @Test
    @DisplayName("deleteById debe eliminar la categor\u00eda")
    void testDeleteById() {
        doNothing().when(categoriaRepository).deleteById(1L);
        categoriaService.deleteById(1L);
        verify(categoriaRepository, times(1)).deleteById(1L);
    }
}
