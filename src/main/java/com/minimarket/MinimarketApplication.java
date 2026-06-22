package com.minimarket;

import com.minimarket.entity.Rol;
import com.minimarket.entity.Usuario;
import com.minimarket.repository.RolRepository;
import com.minimarket.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.Set;

@SpringBootApplication
public class MinimarketApplication {

	public static void main(String[] args) {
		SpringApplication.run(MinimarketApplication.class, args);
	}

	@Bean
	public CommandLineRunner initData(UsuarioRepository usuarioRepository, RolRepository rolRepository, PasswordEncoder passwordEncoder) {
		return args -> {
			if (usuarioRepository.findByUsername("testuser").isEmpty()) {
				Rol rolUser = rolRepository.findByNombre("ROLE_USER")
						.orElseGet(() -> rolRepository.save(new Rol("ROLE_USER")));
				
				Usuario testUser = new Usuario();
				testUser.setUsername("testuser");
				testUser.setPassword(passwordEncoder.encode("password123"));
				testUser.setNombre("Test");
				testUser.setApellido("User");
				testUser.setEmail("test@ejemplo.com");
				testUser.setDireccion("123 Calle Principal");
				
				Set<Rol> roles = new HashSet<>();
				roles.add(rolUser);
				testUser.setRoles(roles);
				
				usuarioRepository.save(testUser);
				System.out.println("==================================================");
				System.out.println("Usuario de prueba creado con éxito:");
				System.out.println("Username: testuser");
				System.out.println("Password: password123");
				System.out.println("==================================================");
			}
		};
	}

}
