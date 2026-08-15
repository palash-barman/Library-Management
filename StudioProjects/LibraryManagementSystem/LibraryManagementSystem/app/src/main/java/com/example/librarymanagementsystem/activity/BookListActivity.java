package com.example.librarymanagementsystem.activity;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.adapter.BookAdapter;
import com.example.librarymanagementsystem.db.DBHelper;
import com.example.librarymanagementsystem.model.Book;

import java.util.List;

/**
 * FR-06 View Book List (with Edit / Delete / Search per FR-05 and FR-07).
 */
public class BookListActivity extends AppCompatActivity implements BookAdapter.OnBookActionListener {

    private DBHelper dbHelper;
    private BookAdapter adapter;
    private RecyclerView rvBooks;
    private TextView tvEmpty;
    private EditText etSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_book_list);

        dbHelper = new DBHelper(this);

        rvBooks = findViewById(R.id.rvBooks);
        tvEmpty = findViewById(R.id.tvEmpty);
        etSearch = findViewById(R.id.etSearch);

        adapter = new BookAdapter(this);
        rvBooks.setLayoutManager(new LinearLayoutManager(this));
        rvBooks.setAdapter(adapter);

        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.toString().trim().isEmpty()) {
                    loadAllBooks();
                } else {
                    loadSearchResults(s.toString().trim());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh in case a book was added/edited/deleted while away.
        if (etSearch.getText().toString().trim().isEmpty()) {
            loadAllBooks();
        } else {
            loadSearchResults(etSearch.getText().toString().trim());
        }
    }

    private void loadAllBooks() {
        showBooks(dbHelper.getAllBooks());
    }

    private void loadSearchResults(String keyword) {
        showBooks(dbHelper.search(keyword));
    }

    private void showBooks(List<Book> books) {
        adapter.setBooks(books);
        tvEmpty.setVisibility(books.isEmpty() ? View.VISIBLE : View.GONE);
        rvBooks.setVisibility(books.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onEdit(Book book) {
        Intent intent = new Intent(this, EditBookActivity.class);
        intent.putExtra(EditBookActivity.EXTRA_BOOK_ID, book.getId());
        startActivity(intent);
    }

    @Override
    public void onDelete(Book book) {
        new AlertDialog.Builder(this)
                .setTitle("Delete Book")
                .setMessage("Are you sure you want to delete \"" + book.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteBook(book.getId());
                    if (deleted) {
                        Toast.makeText(this, "Book deleted", Toast.LENGTH_SHORT).show();
                        onResume();
                    } else {
                        Toast.makeText(this, "Cannot delete: book is currently issued",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
