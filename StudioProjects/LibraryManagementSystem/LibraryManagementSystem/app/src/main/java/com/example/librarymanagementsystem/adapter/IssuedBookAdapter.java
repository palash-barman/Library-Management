package com.example.librarymanagementsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.model.IssueBook;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for the Return Book screen (FR-09).
 */
public class IssuedBookAdapter extends RecyclerView.Adapter<IssuedBookAdapter.IssuedViewHolder> {

    public interface OnReturnListener {
        void onReturn(IssueBook issueBook);
    }

    private List<IssueBook> issuedBooks = new ArrayList<>();
    private final OnReturnListener listener;
    private final boolean showReturnButton;

    public IssuedBookAdapter(OnReturnListener listener, boolean showReturnButton) {
        this.listener = listener;
        this.showReturnButton = showReturnButton;
    }

    public void setIssuedBooks(List<IssueBook> issuedBooks) {
        this.issuedBooks = issuedBooks;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public IssuedViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_issued_book, parent, false);
        return new IssuedViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull IssuedViewHolder holder, int position) {
        IssueBook ib = issuedBooks.get(position);
        holder.bookTitle.setText(ib.getBookTitle() != null ? ib.getBookTitle() : "Unknown Book");
        holder.studentInfo.setText(holder.itemView.getContext()
                .getString(R.string.student_info, ib.getStudentName(), ib.getStudentId()));
        holder.dates.setText(holder.itemView.getContext()
                .getString(R.string.date_info, ib.getIssueDate(), ib.getReturnDate()));
        holder.statusText.setText(ib.getStatus());

        if (showReturnButton) {
            holder.btnReturn.setVisibility(View.VISIBLE);
            holder.btnReturn.setOnClickListener(v -> listener.onReturn(ib));
        } else {
            holder.btnReturn.setVisibility(View.GONE);
        }
    }

    @Override
    public int getItemCount() {
        return issuedBooks.size();
    }

    static class IssuedViewHolder extends RecyclerView.ViewHolder {
        TextView bookTitle, studentInfo, dates, statusText;
        Button btnReturn;

        IssuedViewHolder(@NonNull View itemView) {
            super(itemView);
            bookTitle = itemView.findViewById(R.id.tvBookTitle);
            studentInfo = itemView.findViewById(R.id.tvStudentInfo);
            dates = itemView.findViewById(R.id.tvDates);
            statusText = itemView.findViewById(R.id.tvIssueStatus);
            btnReturn = itemView.findViewById(R.id.btnReturn);
        }
    }
}
