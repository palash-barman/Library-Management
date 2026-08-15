package com.example.librarymanagementsystem.model;

/**
 * Book entity - maps to the "Books" table.
 * Demonstrates Encapsulation (private fields + getters/setters) and Constructor overloading.
 */
public class Book {

    private long id;
    private String title;
    private String author;
    private String isbn;
    private String category;
    private int quantity; // current available quantity

    public Book() {
    }

    // Constructor used when adding a new book (no id yet)
    public Book(String title, String author, String isbn, String category, int quantity) {
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.quantity = quantity;
    }

    // Constructor used when reading a book back from the database (id included)
    public Book(long id, String title, String author, String isbn, String category, int quantity) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.isbn = isbn;
        this.category = category;
        this.quantity = quantity;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthor() {
        return author;
    }

    public void setAuthor(String author) {
        this.author = author;
    }

    public String getIsbn() {
        return isbn;
    }

    public void setIsbn(String isbn) {
        this.isbn = isbn;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    /** Status shown in the Book List screen (FR-06). */
    public String getStatus() {
        return quantity > 0 ? "Available" : "Not Available";
    }
}
