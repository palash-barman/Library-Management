package com.example.librarymanagementsystem.activity;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.db.DBHelper;
import com.example.librarymanagementsystem.model.Book;
import com.example.librarymanagementsystem.model.IssueBook;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

/**
 * FR-08 Issue Book.
 * Validates that the book is available and quantity > 0 before issuing.
 * On success, decreases the book's available quantity by 1.
 */
public class IssueBookActivity extends AppCompatActivity {

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private EditText etStudentName, etStudentId;
    private Spinner spinnerBooks;
    private TextView tvIssueDate, tvReturnDate;

    private DBHelper dbHelper;
    private List<Book> availableBooks = new ArrayList<>();

    private String issueDate = "";
    private String returnDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_issue_book);

        dbHelper = new DBHelper(this);

        etStudentName = findViewById(R.id.etStudentName);
        etStudentId = findViewById(R.id.etStudentId);
        spinnerBooks = findViewById(R.id.spinnerBooks);
        tvIssueDate = findViewById(R.id.tvIssueDate);
        tvReturnDate = findViewById(R.id.tvReturnDate);
        Button btnIssue = findViewById(R.id.btnIssue);

        loadAvailableBooks();

        // Default issue date is today.
        Calendar today = Calendar.getInstance();
        issueDate = DATE_FORMAT.format(today.getTime());
        tvIssueDate.setText("Issue Date: " + issueDate);

        tvIssueDate.setOnClickListener(v -> showDatePicker(true));
        tvReturnDate.setOnClickListener(v -> showDatePicker(false));

        btnIssue.setOnClickListener(v -> issueBook());
    }

    private void loadAvailableBooks() {
        availableBooks.clear();
        for (Book book : dbHelper.getAllBooks()) {
            if (book.getQuantity() > 0) {
                availableBooks.add(book);
            }
        }

        List<String> displayNames = new ArrayList<>();
        for (Book book : availableBooks) {
            displayNames.add(book.getTitle() + " (" + book.getQuantity() + " available)");
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, displayNames);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBooks.setAdapter(adapter);
    }

    private void showDatePicker(boolean isIssueDate) {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, year, month, day) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, day);
            String formatted = DATE_FORMAT.format(selected.getTime());
            if (isIssueDate) {
                issueDate = formatted;
                tvIssueDate.setText("Issue Date: " + issueDate);
            } else {
                returnDate = formatted;
                tvReturnDate.setText("Return Date: " + returnDate);
            }
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        dialog.show();
    }

    private void issueBook() {
        String studentName = etStudentName.getText().toString().trim();
        String studentId = etStudentId.getText().toString().trim();

        if (TextUtils.isEmpty(studentName) || TextUtils.isEmpty(studentId)) {
            Toast.makeText(this, "Student name and ID are required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (availableBooks.isEmpty()) {
            Toast.makeText(this, "No books available to issue", Toast.LENGTH_SHORT).show();
            return;
        }

        int selectedPosition = spinnerBooks.getSelectedItemPosition();
        if (selectedPosition < 0 || selectedPosition >= availableBooks.size()) {
            Toast.makeText(this, "Please select a book", Toast.LENGTH_SHORT).show();
            return;
        }

        if (TextUtils.isEmpty(returnDate)) {
            Toast.makeText(this, "Please select a return date", Toast.LENGTH_SHORT).show();
            return;
        }

        Book selectedBook = availableBooks.get(selectedPosition);

        // Re-check availability (defensive, in case of stale spinner state).
        Book freshBook = dbHelper.getBookById(selectedBook.getId());
        if (freshBook == null || freshBook.getQuantity() <= 0) {
            Toast.makeText(this, "Selected book is no longer available", Toast.LENGTH_SHORT).show();
            loadAvailableBooks();
            return;
        }

        IssueBook issueBook = new IssueBook(studentName, studentId, selectedBook.getId(),
                issueDate, returnDate, IssueBook.STATUS_ISSUED);

        long id = dbHelper.issueBook(issueBook);
        if (id != -1) {
            Toast.makeText(this, "Book issued successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to issue book", Toast.LENGTH_SHORT).show();
        }
    }
}
