package org.zuzukov.soapauthorization.dto;

import org.zuzukov.soapauthorization.entity.Role;

import java.util.List;

public class UserWithRolesDto extends UserDtoBase {
    List<Role> roles;


    public UserWithRolesDto(long id, String name, String login, String password, List<Role> roles) {
        super(id, name, login,password);
        this.roles = roles;
    }

    public List<Role> getRoles() {
        return roles;
    }
}
