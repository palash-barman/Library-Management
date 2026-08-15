package com.example.librarymanagementsystem.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.librarymanagementsystem.R;
import com.example.librarymanagementsystem.model.Book;

import java.util.ArrayList;
import java.util.List;

/**
 * RecyclerView adapter for the Book List screen (FR-06).
 * Supports Edit and Delete actions per row.
 */
public class BookAdapter extends RecyclerView.Adapter<BookAdapter.BookViewHolder> {

    public interface OnBookActionListener {
        void onEdit(Book book);
        void onDelete(Book book);
    }

    private List<Book> books = new ArrayList<>();
    private final OnBookActionListener listener;

    public BookAdapter(OnBookActionListener listener) {
        this.listener = listener;
    }

    public void setBooks(List<Book> books) {
        this.books = books;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public BookViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_book, parent, false);
        return new BookViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookViewHolder holder, int position) {
        Book book = books.get(position);
        holder.title.setText(book.getTitle());
        holder.author.setText(holder.itemView.getContext().getString(R.string.by_author, book.getAuthor()));
        holder.category.setText(book.getCategory());
        holder.quantity.setText(holder.itemView.getContext()
                .getString(R.string.qty_label, book.getQuantity()));
        holder.status.setText(book.getStatus());

        holder.btnEdit.setOnClickListener(v -> listener.onEdit(book));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(book));
    }

    @Override
    public int getItemCount() {
        return books.size();
    }

    static class BookViewHolder extends RecyclerView.ViewHolder {
        TextView title, author, category, quantity, status;
        ImageButton btnEdit, btnDelete;

        BookViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            author = itemView.findViewById(R.id.tvAuthor);
            category = itemView.findViewById(R.id.tvCategory);
            quantity = itemView.findViewById(R.id.tvQuantity);
            status = itemView.findViewById(R.id.tvStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}
