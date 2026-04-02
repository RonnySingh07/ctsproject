package com.financegov.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.financegov.enums.RoleType;
import com.financegov.model.Role;
import com.financegov.model.User;
import com.financegov.repository.RoleRepository;
import com.financegov.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Configuration
@RequiredArgsConstructor
@Slf4j
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {

        createRoleIfMissing(RoleType.ROLE_ADMIN);
        createRoleIfMissing(RoleType.ROLE_COMPLIANCE_OFFICER);
        createRoleIfMissing(RoleType.ROLE_FINANCIAL_OFFICER);
        createRoleIfMissing(RoleType.ROLE_GOVERNMENT_AUDITOR);
        createRoleIfMissing(RoleType.ROLE_PROGRAM_MANAGER);
        createRoleIfMissing(RoleType.ROLE_CITIZEN);
    	
    	
        String adminEmail = "admin@financegov.com";

        // ✅ If admin already exists → skip
        if (userRepository.existsByEmail(adminEmail)) {
            log.info("Admin already exists. Skipping creation.");
            return;
        }

        // ✅ Fetch ROLE_ADMIN safely
        Role adminRole = roleRepository.findByRoleName(RoleType.ROLE_ADMIN)
                .orElseThrow(() -> new RuntimeException("ROLE_ADMIN missing even after initialization"));

        // ✅ Create Admin User
        User admin = new User();
        admin.setUsername("Admin");
        admin.setEmail(adminEmail);
        admin.setPhone("9146237978");
        admin.setPassword(passwordEncoder.encode("Admin@1234"));
        admin.setRole(adminRole);
        admin.setStatus("ACTIVE");
        admin.setVerified(true);

        userRepository.save(admin);

        log.info("🔥 ADMIN CREATED SUCCESSFULLY!");
        log.info("Email: {}", adminEmail);
        log.info("Password: Admin@1234");
    }

    // ----------------------------------------
    // Helper method: Create role if missing
    // ----------------------------------------
    private void createRoleIfMissing(RoleType roleType) {
        roleRepository.findByRoleName(roleType)
                .orElseGet(() -> {
                    Role role = new Role();
                    role.setRoleName(roleType);
                    roleRepository.save(role);
                    log.info("✅ Created role: {}", roleType.name());
                    return role;
                });
    }
}