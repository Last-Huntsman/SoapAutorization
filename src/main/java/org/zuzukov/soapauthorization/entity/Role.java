package org.zuzukov.soapauthorization.entity;

import jakarta.persistence.*;

import java.util.stream.Stream;

@Entity

public class Role {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String name;

    public Role(String name) {
        this.name = name;
    }

    public Role() {

    }
    public static String getStringFromStream(Stream<String> stringStream) {
        stringStream.map(string -> string + " ").forEach(x -> System.out.println(x));
        return "";
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}