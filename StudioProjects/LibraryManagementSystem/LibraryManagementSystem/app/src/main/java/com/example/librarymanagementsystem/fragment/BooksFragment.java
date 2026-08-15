package com.example.librarymanagementsystem.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.activity.EditBookActivity;
import com.example.librarymanagementsystem.adapter.BookAdapter;
import com.example.librarymanagementsystem.db.DBHelper;
import com.example.librarymanagementsystem.model.Book;

import java.util.List;

public class BooksFragment extends Fragment implements BookAdapter.OnBookActionListener {

    private DBHelper dbHelper;
    private BookAdapter adapter;
    private RecyclerView rvBooks;
    private TextView tvEmpty;
    private EditText etSearch;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_books, container, false);

        dbHelper = new DBHelper(requireContext());

        rvBooks = view.findViewById(R.id.rvBooks);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        etSearch = view.findViewById(R.id.etSearch);

        adapter = new BookAdapter(this);
        rvBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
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

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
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
        Intent intent = new Intent(requireContext(), EditBookActivity.class);
        intent.putExtra(EditBookActivity.EXTRA_BOOK_ID, book.getId());
        startActivity(intent);
    }

    @Override
    public void onDelete(Book book) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Book")
                .setMessage("Are you sure you want to delete \"" + book.getTitle() + "\"?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    boolean deleted = dbHelper.deleteBook(book.getId());
                    if (deleted) {
                        Toast.makeText(requireContext(), "Book deleted", Toast.LENGTH_SHORT).show();
                        onResume();
                    } else {
                        Toast.makeText(requireContext(), "Cannot delete: book is currently issued",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
