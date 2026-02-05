package com.smarttraffic.traffic_violation_system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import com.smarttraffic.traffic_violation_system.entity.AppUser;
import com.smarttraffic.traffic_violation_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;

@SpringBootApplication
public class TrafficViolationSystemApplication {

	public static void main(String[] args) {
		SpringApplication.run(TrafficViolationSystemApplication.class, args);
	}
	@Bean
	CommandLineRunner initAdmin(UserRepository userRepository,
								BCryptPasswordEncoder encoder, // This will use the bean from SecurityConfig
								@Value("${app.admin.email}") String adminEmail,
								@Value("${app.admin.password}") String adminPassword,
								@Value("${app.admin.name}") String adminName) {
		return args -> {
			if (userRepository.findByEmail(adminEmail).isEmpty()) {
				AppUser admin = new AppUser();
				admin.setName(adminName);
				admin.setEmail(adminEmail);
				admin.setPasswordHash(encoder.encode(adminPassword));
				admin.setRole("ROLE_ADMIN");
				userRepository.save(admin);
				System.out.println("Created default admin: " + adminEmail);
			} else {
				System.out.println("Admin already exists: " + adminEmail);
			}
		};
	}
}