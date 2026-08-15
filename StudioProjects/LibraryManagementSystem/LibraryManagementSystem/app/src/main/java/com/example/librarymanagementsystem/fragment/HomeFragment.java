package com.example.librarymanagementsystem.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.activity.AboutActivity;
import com.example.librarymanagementsystem.activity.AddBookActivity;
import com.example.librarymanagementsystem.activity.IssueBookActivity;
import com.example.librarymanagementsystem.activity.LoginActivity;
import com.example.librarymanagementsystem.db.DBHelper;

public class HomeFragment extends Fragment {

    private DBHelper dbHelper;
    private TextView tvTotalBooks, tvAvailableBooks, tvIssuedBooks, tvReturnedBooks;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        dbHelper = new DBHelper(requireContext());

        tvTotalBooks = view.findViewById(R.id.tvTotalBooks);
        tvAvailableBooks = view.findViewById(R.id.tvAvailableBooks);
        tvIssuedBooks = view.findViewById(R.id.tvIssuedBooks);
        tvReturnedBooks = view.findViewById(R.id.tvReturnedBooks);

        view.findViewById(R.id.btnAddBook).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AddBookActivity.class)));

        view.findViewById(R.id.btnIssueBook).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), IssueBookActivity.class)));

        view.findViewById(R.id.btnAbout).setOnClickListener(v ->
                startActivity(new Intent(requireContext(), AboutActivity.class)));

        view.findViewById(R.id.btnLogout).setOnClickListener(v -> logout());

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshCounts();
    }

    private void refreshCounts() {
        tvTotalBooks.setText(String.format("Total Books: %d", dbHelper.getTotalBookCount()));
        tvAvailableBooks.setText(String.format("Available: %d", dbHelper.getAvailableBookCount()));
        tvIssuedBooks.setText(String.format("Issued: %d", dbHelper.getIssuedBookCount()));
        tvReturnedBooks.setText(String.format("Returned: %d", dbHelper.getReturnedBookCount()));
    }

    private void logout() {
        Intent intent = new Intent(requireContext(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        if (getActivity() != null) {
            getActivity().finish();
        }
    }
}
