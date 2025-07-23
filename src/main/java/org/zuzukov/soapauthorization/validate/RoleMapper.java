package org.zuzukov.soapauthorization.validate;

import org.zuzukov.soapauthorization.entity.Role;


// RoleMapper.java
public class RoleMapper {
    public static Role toEntity(String roleName) {
        Role role = new Role();
        role.setName(roleName);
        return role;
    }

    public static String toSoap(Role role) {
        return role.getName();
    }
}
