package com.example.librarymanagementsystem.model;

/**
 * Abstract base class representing a generic person in the system.
 * Demonstrates Abstraction and is the parent of Librarian (Inheritance).
 */
public abstract class Person {

    private String name;
    private String id;

    public Person() {
    }

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    /**
     * Abstract method - each subclass must provide its own implementation.
     * Demonstrates Polymorphism (method overriding) when subclasses implement it.
     */
    public abstract String displayInfo();
}
