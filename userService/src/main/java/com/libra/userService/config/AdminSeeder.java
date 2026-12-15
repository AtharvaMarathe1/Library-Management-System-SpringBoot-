package com.libra.userService.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.libra.userService.model.Role;
import com.libra.userService.model.Users;
import com.libra.userService.repo.UserRepository;

/**
 * Creates the first ADMIN account on startup if it does not exist yet.
 *
 * Without it nobody could ever become an admin: /register always creates
 * a USER, and changing a role needs an admin to be logged in already.
 * The account is set by the libra.admin.* properties in application.properties.
 */
@Component
public class AdminSeeder implements CommandLineRunner {

	private final UserRepository userRepository;
	private final String name;
	private final String email;
	private final String password;

	public AdminSeeder(UserRepository userRepository,
			@Value("${libra.admin.name:Administrator}") String name,
			@Value("${libra.admin.email:}") String email,
			@Value("${libra.admin.password:}") String password) {
		this.userRepository = userRepository;
		this.name = name;
		this.email = email;
		this.password = password;
	}

	@Override
	public void run(String... args) {
		if (email.isBlank() || password.isBlank()) {
			System.out.println("AdminSeeder: libra.admin.email/password not set, no admin created");
			return;
		}
		if (userRepository.findUserByEmail(email).isPresent()) {
			return;
		}
		Users admin = new Users(name, email, password, "0000000000");
		admin.setRole(Role.ADMIN);
		userRepository.save(admin);
		System.out.println("AdminSeeder: created admin account " + email);
	}
}
