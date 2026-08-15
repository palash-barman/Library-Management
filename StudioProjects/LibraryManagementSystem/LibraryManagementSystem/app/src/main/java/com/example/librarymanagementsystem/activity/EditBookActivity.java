package com.example.librarymanagementsystem.activity;

import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.db.DBHelper;
import com.example.librarymanagementsystem.model.Book;

/**
 * FR-04 Update Book.
 * Admin can edit Title, Author, Category and Quantity. ISBN is immutable once created.
 */
public class EditBookActivity extends AppCompatActivity {

    public static final String EXTRA_BOOK_ID = "extra_book_id";

    private EditText etIsbn, etTitle, etAuthor, etCategory, etQuantity;
    private DBHelper dbHelper;
    private Book currentBook;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_book);

        dbHelper = new DBHelper(this);

        etIsbn = findViewById(R.id.etIsbn);
        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etCategory = findViewById(R.id.etCategory);
        etQuantity = findViewById(R.id.etQuantity);

        Button btnUpdate = findViewById(R.id.btnUpdateBook);
        btnUpdate.setOnClickListener(v -> updateBook());

        long bookId = getIntent().getLongExtra(EXTRA_BOOK_ID, -1);
        if (bookId == -1) {
            Toast.makeText(this, "Invalid book", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentBook = dbHelper.getBookById(bookId);
        if (currentBook == null) {
            Toast.makeText(this, "Book not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        populateFields();
    }

    private void populateFields() {
        etIsbn.setText(currentBook.getIsbn());
        etTitle.setText(currentBook.getTitle());
        etAuthor.setText(currentBook.getAuthor());
        etCategory.setText(currentBook.getCategory());
        etQuantity.setText(String.valueOf(currentBook.getQuantity()));
    }

    private void updateBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(author)
                || TextUtils.isEmpty(category) || TextUtils.isEmpty(quantityStr)) {
            Toast.makeText(this, "All fields are required", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity;
        try {
            quantity = Integer.parseInt(quantityStr);
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Quantity must be a valid number", Toast.LENGTH_SHORT).show();
            return;
        }

        if (quantity < 0) {
            Toast.makeText(this, "Quantity cannot be negative", Toast.LENGTH_SHORT).show();
            return;
        }

        currentBook.setTitle(title);
        currentBook.setAuthor(author);
        currentBook.setCategory(category);
        currentBook.setQuantity(quantity);

        int rows = dbHelper.updateBook(currentBook);
        if (rows > 0) {
            Toast.makeText(this, "Book updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to update book", Toast.LENGTH_SHORT).show();
        }
    }
}
