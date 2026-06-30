package com.minimarket.service;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.UsuarioRepository;
import com.minimarket.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Pruebas Unitarias - UsuarioService")
class UsuarioServiceImplTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    private Usuario admin;

    @BeforeEach
    void setUp() {
        Rol rol = new Rol("ADMIN");
        admin = new Usuario();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setRoles(Set.of(rol));
    }

    @Test
    @DisplayName("findAll debe retornar todos los usuarios")
    void testFindAll() {
        when(usuarioRepository.findAll()).thenReturn(List.of(admin));
        List<Usuario> resultado = usuarioService.findAll();
        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("findById debe retornar usuario cuando existe")
    void testFindByIdCuandoExiste() {
        when(usuarioRepository.findById(1L)).thenReturn(Optional.of(admin));
        Optional<Usuario> resultado = usuarioService.findById(1L);
        assertTrue(resultado.isPresent());
        assertEquals("admin", resultado.get().getUsername());
    }

    @Test
    @DisplayName("findById debe retornar empty cuando no existe")
    void testFindByIdCuandoNoExiste() {
        when(usuarioRepository.findById(99L)).thenReturn(Optional.empty());
        assertTrue(usuarioService.findById(99L).isEmpty());
    }

    @Test
    @DisplayName("findByUsername debe retornar usuario cuando existe")
    void testFindByUsernameCuandoExiste() {
        when(usuarioRepository.findByUsername("admin")).thenReturn(Optional.of(admin));
        Optional<Usuario> resultado = usuarioService.findByUsername("admin");
        assertTrue(resultado.isPresent());
        assertEquals("admin", resultado.get().getUsername());
    }

    @Test
    @DisplayName("findByUsername debe retornar empty cuando no existe")
    void testFindByUsernameCuandoNoExiste() {
        when(usuarioRepository.findByUsername("unknown")).thenReturn(Optional.empty());
        assertTrue(usuarioService.findByUsername("unknown").isEmpty());
    }

    @Test
    @DisplayName("save debe persistir el usuario")
    void testSave() {
        when(usuarioRepository.save(admin)).thenReturn(admin);
        Usuario resultado = usuarioService.save(admin);
        assertNotNull(resultado);
        assertEquals("admin", resultado.getUsername());
    }

    @Test
    @DisplayName("deleteById debe eliminar el usuario")
    void testDeleteById() {
        doNothing().when(usuarioRepository).deleteById(1L);
        usuarioService.deleteById(1L);
        verify(usuarioRepository, times(1)).deleteById(1L);
    }
}
