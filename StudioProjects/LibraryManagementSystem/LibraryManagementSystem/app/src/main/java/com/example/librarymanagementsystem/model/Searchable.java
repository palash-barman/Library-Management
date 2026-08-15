package com.example.librarymanagementsystem.model;

import java.util.List;

/**
 * Interface implemented by classes that support searching books.
 * Demonstrates use of Interfaces in the project's OOP design.
 */
public interface Searchable {
    List<Book> search(String keyword);
}
