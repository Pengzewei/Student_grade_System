package com.sarms.model;

public abstract class Person {
    protected String id;
    protected String name;
    protected String password;

    public Person(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public abstract void showInfo();

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPassword() { return password; }
}