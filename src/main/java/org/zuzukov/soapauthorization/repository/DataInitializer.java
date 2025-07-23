package org.zuzukov.soapauthorization.repository;

import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Component;
import org.zuzukov.soapauthorization.entity.Role;

import java.util.List;

// DataInitializer.java
@Component
public class DataInitializer {
    private final RoleRepository roleRepository;

    public DataInitializer(RoleRepository roleRepository) {
        this.roleRepository = roleRepository;
    }

    @PostConstruct
    public void init() {
        List<String> roleNames = List.of("ADMIN", "USER", "OPERATOR", "ANALYST");
        roleNames.forEach(name -> {
            if (roleRepository.findByName(name) == null) {
                roleRepository.save(new Role(name));
            }
        });
    }
}