package org.zuzukov.soapauthorization.dto;


public class UserWithoutRolesDto extends UserDtoBase {
    public UserWithoutRolesDto(long id, String name, String login) {
        super(id,name,login);
    }

}
