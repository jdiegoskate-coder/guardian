package com.example.guardian;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataInitializer {

    @Bean
    public CommandLineRunner seedAdminUser(
            UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            @Value("${guardian.admin.nombre:Administrador Guardián}") String adminNombre,
            @Value("${guardian.admin.email:admin@guardian.local}") String adminEmail,
            @Value("${guardian.admin.password:Admin1234!}") String adminPassword) {

        return args -> {
            if (usuarioRepository.findByEmail(adminEmail).isEmpty()) {
                Usuario admin = new Usuario();
                admin.setNombreCompleto(adminNombre);
                admin.setEmail(adminEmail);
                admin.setPassword(passwordEncoder.encode(adminPassword));
                admin.setRol(Rol.ADMIN);
                usuarioRepository.save(admin);
            }
        };
    }
}
