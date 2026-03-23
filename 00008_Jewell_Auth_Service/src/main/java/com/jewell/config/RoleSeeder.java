package com.jewell.config;

import java.util.List;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.jewell.entity.Role;
import com.jewell.repo.RoleRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class RoleSeeder implements CommandLineRunner {

    private final RoleRepository roleRepository;

    @Override
    public void run(String... args) {

        List<String> roles = List.of(
                "ROLE_APP_OWNER",
                "ROLE_SHOP_OWNER",
                "ROLE_KARIGAR"
        );

        roles.forEach(roleName -> {
            roleRepository.findByName(roleName)
                    .orElseGet(() -> {
                        Role role = new Role();
                        role.setName(roleName);
                        System.out.println("Created role: " + roleName);
                        return roleRepository.save(role);
                    });
        });
    }
}
