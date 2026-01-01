package com.example.security;

import org.springframework.boot.CommandLineRunner;
import com.example.model.ERole;
import com.example.model.Role;
import com.example.repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

	@Autowired
    private RoleRepository roleRepository;
	@Override
	public void run(String... args) throws Exception {
		try {
            // Initialize roles if they don't exist
            if (roleRepository.findByName(ERole.ROLE_USER).isEmpty()) {
                roleRepository.save(new Role(null, ERole.ROLE_USER));
                System.out.println("ROLE_USER created successfully");
            } else {
                System.out.println("ROLE_USER already exists");
            }

            if (roleRepository.findByName(ERole.ROLE_ADMIN).isEmpty()) {
                roleRepository.save(new Role(null, ERole.ROLE_ADMIN));
                System.out.println("ROLE_ADMIN created successfully");
            } else {
                System.out.println("ROLE_ADMIN already exists");
            }

            System.out.println("Database initialization completed successfully!");
            
            // Show total roles count
            long roleCount = roleRepository.count();
            System.out.println("Total roles in database: " + roleCount);
            
        } catch (Exception e) {
            System.err.println("Error during data initialization: " + e.getMessage());
            e.printStackTrace();
        }
	}

}
