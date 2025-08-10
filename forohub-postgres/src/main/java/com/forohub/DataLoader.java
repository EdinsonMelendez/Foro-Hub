package com.forohub;

import com.forohub.model.Curso;
import com.forohub.model.Usuario;
import com.forohub.repository.CursoRepository;
import com.forohub.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataLoader {

    @Bean
    CommandLineRunner initData(UsuarioRepository usuarioRepository, CursoRepository cursoRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (usuarioRepository.count() == 0) {
                Usuario admin = new Usuario("Admin","admin@forohub.com", passwordEncoder.encode("admin123"), "ADMIN");
                usuarioRepository.save(admin);
            }
            if (cursoRepository.count() == 0) {
                cursoRepository.save(new Curso("Java","Backend"));
                cursoRepository.save(new Curso("Spring Boot","Backend"));
                cursoRepository.save(new Curso("Frontend Basics","Frontend"));
            }
        };
    }
}
