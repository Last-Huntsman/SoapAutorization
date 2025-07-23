package org.zuzukov.soapauthorization.dto;

import org.zuzukov.soapauthorization.entity.Role;

import java.util.Set;

public class UserWithRolesDto extends UserDtoBase {
    Set<Role> roles;


    public UserWithRolesDto(long id, String name, String login, String password, Set<Role> roles) {
        super(id, name, login, password);
        this.roles = roles;
    }

    public Set<Role> getRoles() {
        return roles;
    }
}
