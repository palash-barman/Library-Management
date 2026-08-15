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
 * FR-03 Add Book.
 * Validates: all fields required, ISBN must be unique, quantity cannot be negative.
 */
public class AddBookActivity extends AppCompatActivity {

    private EditText etTitle, etAuthor, etIsbn, etCategory, etQuantity;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_book);

        dbHelper = new DBHelper(this);

        etTitle = findViewById(R.id.etTitle);
        etAuthor = findViewById(R.id.etAuthor);
        etIsbn = findViewById(R.id.etIsbn);
        etCategory = findViewById(R.id.etCategory);
        etQuantity = findViewById(R.id.etQuantity);

        Button btnSave = findViewById(R.id.btnSaveBook);
        btnSave.setOnClickListener(v -> saveBook());
    }

    private void saveBook() {
        String title = etTitle.getText().toString().trim();
        String author = etAuthor.getText().toString().trim();
        String isbn = etIsbn.getText().toString().trim();
        String category = etCategory.getText().toString().trim();
        String quantityStr = etQuantity.getText().toString().trim();

        if (TextUtils.isEmpty(title) || TextUtils.isEmpty(author) || TextUtils.isEmpty(isbn)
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

        if (dbHelper.isIsbnExists(isbn)) {
            Toast.makeText(this, "A book with this ISBN already exists", Toast.LENGTH_SHORT).show();
            return;
        }

        Book book = new Book(title, author, isbn, category, quantity);
        long id = dbHelper.addBook(book);

        if (id != -1) {
            Toast.makeText(this, "Book added successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to add book", Toast.LENGTH_SHORT).show();
        }
    }
}
