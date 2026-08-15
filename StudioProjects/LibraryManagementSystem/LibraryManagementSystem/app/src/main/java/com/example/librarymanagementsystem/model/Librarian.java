package com.example.librarymanagementsystem.model;

/**
 * Librarian (Admin) - the only user role in the system.
 * Demonstrates Inheritance (extends Person) and Polymorphism (overrides displayInfo()).
 */
public class Librarian extends Person {

    private String username;

    public Librarian() {
        super();
    }

    public Librarian(String id, String name, String username) {
        super(id, name);
        this.username = username;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    @Override
    public String displayInfo() {
        return "Librarian: " + getName() + " (Username: " + username + ")";
    }
}
