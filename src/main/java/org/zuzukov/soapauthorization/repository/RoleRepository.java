package org.zuzukov.soapauthorization.repository;


import org.springframework.data.jpa.repository.JpaRepository;
import org.zuzukov.soapauthorization.entity.Role;

public interface RoleRepository extends JpaRepository<Role, Long> {
    Role findByName(String name);
}