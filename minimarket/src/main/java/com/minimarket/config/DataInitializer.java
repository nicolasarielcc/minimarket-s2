package com.minimarket.config;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UsuarioRepository usuarioRepository, RolRepository rolRepository, PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (rolRepository.count() > 0) return;

        Rol adminRol = rolRepository.save(new Rol("ADMIN"));
        Rol cajeroRol = rolRepository.save(new Rol("CAJERO"));
        Rol clienteRol = rolRepository.save(new Rol("CLIENTE"));

        Usuario admin = new Usuario();
        admin.setUsername("admin");
        admin.setPassword(passwordEncoder.encode("admin123"));
        admin.setRoles(Set.of(adminRol));
        usuarioRepository.save(admin);

        Usuario cajero = new Usuario();
        cajero.setUsername("cajero");
        cajero.setPassword(passwordEncoder.encode("cajero123"));
        cajero.setRoles(Set.of(cajeroRol));
        usuarioRepository.save(cajero);

        Usuario cliente = new Usuario();
        cliente.setUsername("cliente");
        cliente.setPassword(passwordEncoder.encode("cliente123"));
        cliente.setRoles(Set.of(clienteRol));
        usuarioRepository.save(cliente);
    }
}