package org.zuzukov.soapauthorization.validate;

import org.zuzukov.soapauthorization.entity.Role;
import org.zuzukov.soapauthorization.soap.gen.RoleType;

public class RoleMapper {
    public static Role toEntity(RoleType roleType) {
        return Role.valueOf(roleType.name());
    }

    public static RoleType toSoap(Role role) {
        return RoleType.valueOf(role.name());
    }
}
