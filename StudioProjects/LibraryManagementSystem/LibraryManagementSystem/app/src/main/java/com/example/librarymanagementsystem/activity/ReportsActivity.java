package com.example.librarymanagementsystem.activity;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.db.DBHelper;

/**
 * FR-10 Reports.
 * Displays Total Books, Total Issued, Total Returned and Available Books.
 */
public class ReportsActivity extends AppCompatActivity {

    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reports);

        dbHelper = new DBHelper(this);

        TextView tvTotalBooks = findViewById(R.id.tvTotalBooks);
        TextView tvAvailableBooks = findViewById(R.id.tvAvailableBooks);
        TextView tvIssuedBooks = findViewById(R.id.tvIssuedBooks);
        TextView tvReturnedBooks = findViewById(R.id.tvReturnedBooks);

        tvTotalBooks.setText(String.format("Total Books: %d", dbHelper.getTotalBookCount()));
        tvAvailableBooks.setText(String.format("Available Books: %d", dbHelper.getAvailableBookCount()));
        tvIssuedBooks.setText(String.format("Total Issued: %d", dbHelper.getIssuedBookCount()));
        tvReturnedBooks.setText(String.format("Total Returned: %d", dbHelper.getReturnedBookCount()));
    }
}
