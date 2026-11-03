package com.example.demo;

import com.example.demo.models.ERole;
import com.example.demo.models.Role;
import com.example.demo.repository.login.RoleRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;


@SpringBootApplication
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Bean
    CommandLineRunner initRoles(RoleRepository roleRepository) {
        return args -> {

            Set<ERole> existingRoles = roleRepository.findAll()
                    .stream()
                    .map(Role::getName)
                    .collect(Collectors.toSet());

            List<Role> rolesToInsert = Stream.of(
                            ERole.ROLE_DATA_ENTRY,
                            ERole.ROLE_MANUFACTURING,
                            ERole.ROLE_STORE,
                            ERole.ROLE_PURCHASING,
                            ERole.ROLE_ADMIN,
                            ERole.ROLE_ENGINEER
                    )
                    .filter(role -> !existingRoles.contains(role))
                    .map(role -> {
                        Role r = new Role();
                        r.setName(role);
                        return r;
                    })
                    .toList();

            if (!rolesToInsert.isEmpty()) {
                roleRepository.saveAll(rolesToInsert);
            }
        };
    }

}
