package com.minimarket.repository;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("Pruebas de Repositorio - UsuarioRepository")
class UsuarioRepositoryTest {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private RolRepository rolRepository;

    private Usuario usuario;

    @BeforeEach
    void setUp() {
        Rol rol = new Rol("ADMIN");
        rol = rolRepository.save(rol);

        usuario = new Usuario();
        usuario.setUsername("admin");
        usuario.setPassword("admin123");
        usuario.setRoles(Set.of(rol));
        usuario = usuarioRepository.save(usuario);
    }

    @Test
    @DisplayName("findByUsername debe retornar usuario cuando existe")
    void testFindByUsernameCuandoExiste() {
        Optional<Usuario> encontrado = usuarioRepository.findByUsername("admin");
        assertTrue(encontrado.isPresent());
        assertEquals("admin", encontrado.get().getUsername());
    }

    @Test
    @DisplayName("findByUsername debe retornar empty cuando no existe")
    void testFindByUsernameCuandoNoExiste() {
        Optional<Usuario> encontrado = usuarioRepository.findByUsername("noexiste");
        assertTrue(encontrado.isEmpty());
    }

    @Test
    @DisplayName("Debe guardar y recuperar un usuario con roles")
    void testSaveAndFindById() {
        Usuario encontrado = usuarioRepository.findById(usuario.getId()).orElse(null);
        assertNotNull(encontrado);
        assertEquals("admin", encontrado.getUsername());
        assertFalse(encontrado.getRoles().isEmpty());
    }

    @Test
    @DisplayName("El username debe ser \u00fanico")
    void testUsernameUnico() {
        Usuario duplicado = new Usuario();
        duplicado.setUsername("admin");
        duplicado.setPassword("other123");
        assertThrows(Exception.class, () -> usuarioRepository.save(duplicado));
    }
}
