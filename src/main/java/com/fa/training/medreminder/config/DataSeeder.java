package com.fa.training.medreminder.config;

import com.fa.training.medreminder.entity.Account;
import com.fa.training.medreminder.entity.Role;
import com.fa.training.medreminder.repository.contract.IAccountRepository;
import com.fa.training.medreminder.repository.contract.IRoleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final IRoleRepository roleRepository;
    private final IAccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        seedRoles();
        seedAdminAccount();
    }

    private void seedRoles() {
        if (roleRepository.count() == 0) {
            List<Role> roles = List.of(
                    Role.builder().name("ADMIN").description("Administrator").build(),
                    Role.builder().name("USER").description("Regular user").build()
            );
            roleRepository.saveAll(roles);
            log.info("Seeded {} roles", roles.size());
        }
    }

    private void seedAdminAccount() {
        if (accountRepository.count() == 0) {
            Role adminRole = roleRepository.findByName("ADMIN")
                    .orElseThrow(() -> new RuntimeException("ADMIN role not found"));
            Account admin = Account.builder()
                    .username("admin")
                    .password(passwordEncoder.encode("admin123"))
                    .email("admin@medreminder.com")
                    .active(true)
                    .role(adminRole)
                    .build();
            accountRepository.save(admin);
            log.info("Seeded admin account: username=admin, password=admin123");
        }
    }
}
