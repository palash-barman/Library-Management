package com.example.librarymanagementsystem.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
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

public class ReturnFragment extends Fragment implements IssuedBookAdapter.OnReturnListener {

    private static final SimpleDateFormat DATE_FORMAT =
            new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    private DBHelper dbHelper;
    private IssuedBookAdapter adapter;
    private RecyclerView rvIssuedBooks;
    private TextView tvEmpty;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_return, container, false);

        dbHelper = new DBHelper(requireContext());

        rvIssuedBooks = view.findViewById(R.id.rvIssuedBooks);
        tvEmpty = view.findViewById(R.id.tvEmpty);

        adapter = new IssuedBookAdapter(this, true);
        rvIssuedBooks.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvIssuedBooks.setAdapter(adapter);

        return view;
    }

    @Override
    public void onResume() {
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
        new AlertDialog.Builder(requireContext())
                .setTitle("Return Book")
                .setMessage("Mark \"" + issueBook.getBookTitle() + "\" as returned?")
                .setPositiveButton("Return", (dialog, which) -> {
                    String today = DATE_FORMAT.format(Calendar.getInstance().getTime());
                    boolean success = dbHelper.returnBook(issueBook.getId(), today);
                    if (success) {
                        Toast.makeText(requireContext(), "Book returned successfully", Toast.LENGTH_SHORT).show();
                        loadIssuedBooks();
                    } else {
                        Toast.makeText(requireContext(), "Failed to return book", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
