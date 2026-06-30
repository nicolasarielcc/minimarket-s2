package com.minimarket.security;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.security.model.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Pruebas Unitarias - CustomUserDetails")
class CustomUserDetailsTest {

    private Usuario admin;
    private Usuario multiRol;

    @BeforeEach
    void setUp() {
        admin = new Usuario();
        admin.setId(1L);
        admin.setUsername("admin");
        admin.setPassword("admin123");
        admin.setRoles(Set.of(new Rol("ADMIN")));

        multiRol = new Usuario();
        multiRol.setId(2L);
        multiRol.setUsername("supervisor");
        multiRol.setPassword("pass123");
        multiRol.setRoles(Set.of(new Rol("ADMIN"), new Rol("CAJERO")));
    }

    @Test
    @DisplayName("getAuthorities debe retornar la autoridad con prefijo ROLE_")
    void testGetAuthorities() {
        CustomUserDetails userDetails = new CustomUserDetails(admin);
        Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

        assertEquals(1, authorities.size());
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    @DisplayName("getAuthorities debe incluir todos los roles del usuario")
    void testGetAuthoritiesMultiplesRoles() {
        CustomUserDetails userDetails = new CustomUserDetails(multiRol);
        Collection<? extends GrantedAuthority> authorities = userDetails.getAuthorities();

        assertEquals(2, authorities.size());
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(authorities.stream().anyMatch(a -> a.getAuthority().equals("ROLE_CAJERO")));
    }

    @Test
    @DisplayName("getUsername debe retornar el username del usuario")
    void testGetUsername() {
        CustomUserDetails userDetails = new CustomUserDetails(admin);
        assertEquals("admin", userDetails.getUsername());
    }

    @Test
    @DisplayName("getPassword debe retornar el password del usuario")
    void testGetPassword() {
        CustomUserDetails userDetails = new CustomUserDetails(admin);
        assertEquals("admin123", userDetails.getPassword());
    }

    @Test
    @DisplayName("Las cuentas deben estar habilitadas por defecto")
    void testAccountStatus() {
        CustomUserDetails userDetails = new CustomUserDetails(admin);
        assertTrue(userDetails.isAccountNonExpired());
        assertTrue(userDetails.isAccountNonLocked());
        assertTrue(userDetails.isCredentialsNonExpired());
        assertTrue(userDetails.isEnabled());
    }
}
