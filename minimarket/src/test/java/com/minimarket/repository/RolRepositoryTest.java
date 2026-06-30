package com.minimarket.repository;

import com.minimarket.entity.Rol;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest
@DisplayName("Pruebas de Repositorio - RolRepository")
class RolRepositoryTest {

    @Autowired
    private RolRepository rolRepository;

    @Test
    @DisplayName("findByNombre debe retornar rol cuando existe")
    void testFindByNombreCuandoExiste() {
        Rol rol = new Rol("ADMIN");
        rol = rolRepository.save(rol);

        Optional<Rol> encontrado = rolRepository.findByNombre("ADMIN");
        assertTrue(encontrado.isPresent());
        assertEquals("ADMIN", encontrado.get().getNombre());
    }

    @Test
    @DisplayName("findByNombre debe retornar empty cuando no existe")
    void testFindByNombreCuandoNoExiste() {
        Optional<Rol> encontrado = rolRepository.findByNombre("NOEXISTE");
        assertTrue(encontrado.isEmpty());
    }

    @Test
    @DisplayName("El nombre del rol debe ser \u00fanico")
    void testNombreUnico() {
        rolRepository.save(new Rol("CAJERO"));
        assertThrows(Exception.class, () -> rolRepository.save(new Rol("CAJERO")));
    }
}
