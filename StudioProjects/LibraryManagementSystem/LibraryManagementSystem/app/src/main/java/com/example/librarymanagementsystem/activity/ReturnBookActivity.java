package com.example.librarymanagementsystem.activity;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.adapter.IssuedBookAdapter;
import com.example.librarymanagementsystem.db.DBHelper;
import com.example.librarymanagementsystem.model.IssueBook;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * FR-09 Return Book.
 * Admin selects a currently-issued book; the system marks it Returned,
 * saves the actual return date, and increases the book's available quantity.
 */
public class ReturnBookActivity extends AppCompatActivity implements IssuedBookAdapter.OnReturnListener {

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private DBHelper dbHelper;
    private IssuedBookAdapter adapter;
    private RecyclerView rvIssuedBooks;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_return_book);

        dbHelper = new DBHelper(this);

        rvIssuedBooks = findViewById(R.id.rvIssuedBooks);
        tvEmpty = findViewById(R.id.tvEmpty);

        adapter = new IssuedBookAdapter(this, true);
        rvIssuedBooks.setLayoutManager(new LinearLayoutManager(this));
        rvIssuedBooks.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadIssuedBooks();
    }

    private void loadIssuedBooks() {
        List<IssueBook> issued = dbHelper.getIssuedBooks();
        adapter.setIssuedBooks(issued);
        tvEmpty.setVisibility(issued.isEmpty() ? View.VISIBLE : View.GONE);
        rvIssuedBooks.setVisibility(issued.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onReturn(IssueBook issueBook) {
        new AlertDialog.Builder(this)
                .setTitle("Return Book")
                .setMessage("Mark \"" + issueBook.getBookTitle() + "\" as returned?")
                .setPositiveButton("Return", (dialog, which) -> {
                    String today = DATE_FORMAT.format(Calendar.getInstance().getTime());
                    boolean success = dbHelper.returnBook(issueBook.getId(), today);
                    if (success) {
                        Toast.makeText(this, "Book returned successfully", Toast.LENGTH_SHORT).show();
                        loadIssuedBooks();
                    } else {
                        Toast.makeText(this, "Failed to return book", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
