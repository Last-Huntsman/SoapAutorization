package org.zuzukov.soapauthorization.dto;

public abstract class UserDtoBase {
    long id;
    String name;
    String login;

    public UserDtoBase(long id, String name, String login) {
        this.id = id;
        this.name = name;
        this.login = login;
    }

    public long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getLogin() {
        return login;
    }

}
