package com.softtek.inventory.config;

import com.softtek.inventory.domain.Category;
import com.softtek.inventory.domain.Role;
import com.softtek.inventory.domain.User;
import com.softtek.inventory.repository.CategoryRepository;
import com.softtek.inventory.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Carga datos iniciales idempotentes: usuarios de prueba (ADMIN/USER) y
 * categorias base del catalogo maestro. Solo inserta lo que no exista.
 */
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedUsers();
        seedCategories();
    }

    private void seedUsers() {
        if (!userRepository.existsByUsername("admin")) {
            userRepository.save(User.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .build());
        }
        if (!userRepository.existsByUsername("user")) {
            userRepository.save(User.builder()
                    .username("user")
                    .password(passwordEncoder.encode("user123"))
                    .role(Role.USER)
                    .build());
        }
    }

    private void seedCategories() {
        if (categoryRepository.count() == 0) {
            categoryRepository.saveAll(List.of(
                    Category.builder().name("Laptop").prefixCode("LAP").build(),
                    Category.builder().name("Monitor").prefixCode("MON").build(),
                    Category.builder().name("Celular").prefixCode("CEL").build()
            ));
        }
    }
}
