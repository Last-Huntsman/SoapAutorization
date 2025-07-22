package org.zuzukov.soapauthorization.entity;


import java.util.List;

public class User {
    String name;
    String password;
    String login;
    List<Role> roles;

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public String getLogin() {
        return login;
    }

    public List<Role> getRoles() {
        return roles;
    }
}
