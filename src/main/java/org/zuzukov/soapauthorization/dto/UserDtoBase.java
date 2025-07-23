package org.zuzukov.soapauthorization.dto;

public abstract class UserDtoBase {
    long id;
    String name;
    String login;
    String password;

    public UserDtoBase(long id, String name, String login, String password) {
        this.id = id;
        this.name = name;
        this.login = login;
        this.password = password;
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

    public String getPassword() {
        return password;
    }
}
