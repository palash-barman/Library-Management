package com.example.librarymanagementsystem.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.db.DBHelper;

public class ReportsFragment extends Fragment {

    private DBHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_reports, container, false);

        dbHelper = new DBHelper(requireContext());

        TextView tvTotalBooks = view.findViewById(R.id.tvTotalBooks);
        TextView tvAvailableBooks = view.findViewById(R.id.tvAvailableBooks);
        TextView tvIssuedBooks = view.findViewById(R.id.tvIssuedBooks);
        TextView tvReturnedBooks = view.findViewById(R.id.tvReturnedBooks);

        tvTotalBooks.setText(String.format("Total Books: %d", dbHelper.getTotalBookCount()));
        tvAvailableBooks.setText(String.format("Available Books: %d", dbHelper.getAvailableBookCount()));
        tvIssuedBooks.setText(String.format("Total Issued: %d", dbHelper.getIssuedBookCount()));
        tvReturnedBooks.setText(String.format("Total Returned: %d", dbHelper.getReturnedBookCount()));

        return view;
    }
}
