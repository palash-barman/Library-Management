package com.example.librarymanagementsystem.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.librarymanagementsystem.model.Book;
import com.example.librarymanagementsystem.model.IssueBook;
import com.example.librarymanagementsystem.model.Searchable;

import java.util.ArrayList;
import java.util.List;

/**
 * Central SQLite database helper.
 * Handles creation of the Books and IssuedBooks tables and provides
 * all CRUD operations required by the Functional Requirements (FR-03 .. FR-10).
 *
 * Implements Searchable to demonstrate use of Interfaces (FR-07 Search Book).
 */
public class DBHelper extends SQLiteOpenHelper implements Searchable {

    private static final String DATABASE_NAME = "library.db";
    private static final int DATABASE_VERSION = 1;

    // Books table
    public static final String TABLE_BOOKS = "Books";
    public static final String COL_BOOK_ID = "id";
    public static final String COL_TITLE = "title";
    public static final String COL_AUTHOR = "author";
    public static final String COL_ISBN = "isbn";
    public static final String COL_CATEGORY = "category";
    public static final String COL_QUANTITY = "quantity";

    // IssuedBooks table
    public static final String TABLE_ISSUED = "IssuedBooks";
    public static final String COL_ISSUE_ID = "id";
    public static final String COL_STUDENT_NAME = "studentName";
    public static final String COL_STUDENT_ID = "studentId";
    public static final String COL_BOOK_ID_FK = "bookId";
    public static final String COL_ISSUE_DATE = "issueDate";
    public static final String COL_RETURN_DATE = "returnDate";
    public static final String COL_STATUS = "status";

    public DBHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createBooks = "CREATE TABLE " + TABLE_BOOKS + " ("
                + COL_BOOK_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_TITLE + " TEXT NOT NULL, "
                + COL_AUTHOR + " TEXT NOT NULL, "
                + COL_ISBN + " TEXT UNIQUE NOT NULL, "
                + COL_CATEGORY + " TEXT NOT NULL, "
                + COL_QUANTITY + " INTEGER NOT NULL DEFAULT 0)";

        String createIssued = "CREATE TABLE " + TABLE_ISSUED + " ("
                + COL_ISSUE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_STUDENT_NAME + " TEXT NOT NULL, "
                + COL_STUDENT_ID + " TEXT NOT NULL, "
                + COL_BOOK_ID_FK + " INTEGER NOT NULL, "
                + COL_ISSUE_DATE + " TEXT NOT NULL, "
                + COL_RETURN_DATE + " TEXT, "
                + COL_STATUS + " TEXT NOT NULL, "
                + "FOREIGN KEY(" + COL_BOOK_ID_FK + ") REFERENCES " + TABLE_BOOKS + "(" + COL_BOOK_ID + "))";

        db.execSQL(createBooks);
        db.execSQL(createIssued);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ISSUED);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKS);
        onCreate(db);
    }

    // ---------------------------------------------------------------------
    // FR-03 Add Book
    // ---------------------------------------------------------------------

    /** Returns the new row id, or -1 if the ISBN already exists / insert failed. */
    public long addBook(Book book) {
        if (isIsbnExists(book.getIsbn())) {
            return -1;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, book.getTitle());
        values.put(COL_AUTHOR, book.getAuthor());
        values.put(COL_ISBN, book.getIsbn());
        values.put(COL_CATEGORY, book.getCategory());
        values.put(COL_QUANTITY, book.getQuantity());
        return db.insert(TABLE_BOOKS, null, values);
    }

    public boolean isIsbnExists(String isbn) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BOOKS, new String[]{COL_BOOK_ID}, COL_ISBN + "=?",
                new String[]{isbn}, null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        return exists;
    }

    // ---------------------------------------------------------------------
    // FR-04 Update Book (Title, Author, Category, Quantity - ISBN kept as-is)
    // ---------------------------------------------------------------------

    public int updateBook(Book book) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_TITLE, book.getTitle());
        values.put(COL_AUTHOR, book.getAuthor());
        values.put(COL_CATEGORY, book.getCategory());
        values.put(COL_QUANTITY, book.getQuantity());
        return db.update(TABLE_BOOKS, values, COL_BOOK_ID + "=?",
                new String[]{String.valueOf(book.getId())});
    }

    // ---------------------------------------------------------------------
    // FR-05 Delete Book (blocked if currently issued)
    // ---------------------------------------------------------------------

    public boolean isBookCurrentlyIssued(long bookId) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ISSUED, new String[]{COL_ISSUE_ID},
                COL_BOOK_ID_FK + "=? AND " + COL_STATUS + "=?",
                new String[]{String.valueOf(bookId), IssueBook.STATUS_ISSUED}, null, null, null);
        boolean issued = c.getCount() > 0;
        c.close();
        return issued;
    }

    /** Returns true if deleted, false if blocked because the book is currently issued. */
    public boolean deleteBook(long bookId) {
        if (isBookCurrentlyIssued(bookId)) {
            return false;
        }
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_BOOKS, COL_BOOK_ID + "=?", new String[]{String.valueOf(bookId)});
        return true;
    }

    // ---------------------------------------------------------------------
    // FR-06 View Book List
    // ---------------------------------------------------------------------

    public List<Book> getAllBooks() {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BOOKS, null, null, null, null, null, COL_TITLE + " ASC");
        while (c.moveToNext()) {
            list.add(cursorToBook(c));
        }
        c.close();
        return list;
    }

    public Book getBookById(long id) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_BOOKS, null, COL_BOOK_ID + "=?",
                new String[]{String.valueOf(id)}, null, null, null);
        Book book = null;
        if (c.moveToFirst()) {
            book = cursorToBook(c);
        }
        c.close();
        return book;
    }

    private Book cursorToBook(Cursor c) {
        return new Book(
                c.getLong(c.getColumnIndexOrThrow(COL_BOOK_ID)),
                c.getString(c.getColumnIndexOrThrow(COL_TITLE)),
                c.getString(c.getColumnIndexOrThrow(COL_AUTHOR)),
                c.getString(c.getColumnIndexOrThrow(COL_ISBN)),
                c.getString(c.getColumnIndexOrThrow(COL_CATEGORY)),
                c.getInt(c.getColumnIndexOrThrow(COL_QUANTITY))
        );
    }

    // ---------------------------------------------------------------------
    // FR-07 Search Book (by title, author, isbn or category)
    // ---------------------------------------------------------------------

    @Override
    public List<Book> search(String keyword) {
        List<Book> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT * FROM " + TABLE_BOOKS + " WHERE "
                + COL_TITLE + " LIKE ? OR "
                + COL_AUTHOR + " LIKE ? OR "
                + COL_ISBN + " LIKE ? OR "
                + COL_CATEGORY + " LIKE ? ORDER BY " + COL_TITLE + " ASC";
        String like = "%" + keyword + "%";
        Cursor c = db.rawQuery(query, new String[]{like, like, like, like});
        while (c.moveToNext()) {
            list.add(cursorToBook(c));
        }
        c.close();
        return list;
    }

    // ---------------------------------------------------------------------
    // FR-08 Issue Book
    // ---------------------------------------------------------------------

    /** Returns the new issue row id, or -1 if the book has no available quantity. */
    public long issueBook(IssueBook issueBook) {
        Book book = getBookById(issueBook.getBookId());
        if (book == null || book.getQuantity() <= 0) {
            return -1;
        }
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        long newId = -1;
        try {
            ContentValues values = new ContentValues();
            values.put(COL_STUDENT_NAME, issueBook.getStudentName());
            values.put(COL_STUDENT_ID, issueBook.getStudentId());
            values.put(COL_BOOK_ID_FK, issueBook.getBookId());
            values.put(COL_ISSUE_DATE, issueBook.getIssueDate());
            values.put(COL_RETURN_DATE, issueBook.getReturnDate());
            values.put(COL_STATUS, IssueBook.STATUS_ISSUED);
            newId = db.insert(TABLE_ISSUED, null, values);

            if (newId != -1) {
                ContentValues bookValues = new ContentValues();
                bookValues.put(COL_QUANTITY, book.getQuantity() - 1);
                db.update(TABLE_BOOKS, bookValues, COL_BOOK_ID + "=?",
                        new String[]{String.valueOf(book.getId())});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return newId;
    }

    // ---------------------------------------------------------------------
    // FR-09 Return Book
    // ---------------------------------------------------------------------

    public boolean returnBook(long issueId, String actualReturnDate) {
        SQLiteDatabase db = getWritableDatabase();
        Cursor c = db.query(TABLE_ISSUED, null, COL_ISSUE_ID + "=?",
                new String[]{String.valueOf(issueId)}, null, null, null);
        if (!c.moveToFirst()) {
            c.close();
            return false;
        }
        long bookId = c.getLong(c.getColumnIndexOrThrow(COL_BOOK_ID_FK));
        c.close();

        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COL_STATUS, IssueBook.STATUS_RETURNED);
            values.put(COL_RETURN_DATE, actualReturnDate);
            db.update(TABLE_ISSUED, values, COL_ISSUE_ID + "=?",
                    new String[]{String.valueOf(issueId)});

            Book book = getBookById(bookId);
            if (book != null) {
                ContentValues bookValues = new ContentValues();
                bookValues.put(COL_QUANTITY, book.getQuantity() + 1);
                db.update(TABLE_BOOKS, bookValues, COL_BOOK_ID + "=?",
                        new String[]{String.valueOf(bookId)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        return true;
    }

    /** Books currently issued (status = Issued), joined with book titles. */
    public List<IssueBook> getIssuedBooks() {
        return getIssuedBooksByStatus(IssueBook.STATUS_ISSUED);
    }

    public List<IssueBook> getReturnedBooks() {
        return getIssuedBooksByStatus(IssueBook.STATUS_RETURNED);
    }

    public List<IssueBook> getAllIssueRecords() {
        return getIssuedBooksByStatus(null);
    }

    private List<IssueBook> getIssuedBooksByStatus(String status) {
        List<IssueBook> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        String query = "SELECT i.*, b." + COL_TITLE + " AS bookTitle FROM " + TABLE_ISSUED + " i "
                + "LEFT JOIN " + TABLE_BOOKS + " b ON i." + COL_BOOK_ID_FK + " = b." + COL_BOOK_ID
                + (status != null ? " WHERE i." + COL_STATUS + " = ?" : "")
                + " ORDER BY i." + COL_ISSUE_ID + " DESC";

        Cursor c = status != null ? db.rawQuery(query, new String[]{status}) : db.rawQuery(query, null);
        while (c.moveToNext()) {
            IssueBook ib = new IssueBook();
            ib.setId(c.getLong(c.getColumnIndexOrThrow(COL_ISSUE_ID)));
            ib.setStudentName(c.getString(c.getColumnIndexOrThrow(COL_STUDENT_NAME)));
            ib.setStudentId(c.getString(c.getColumnIndexOrThrow(COL_STUDENT_ID)));
            ib.setBookId(c.getLong(c.getColumnIndexOrThrow(COL_BOOK_ID_FK)));
            ib.setBookTitle(c.getString(c.getColumnIndexOrThrow("bookTitle")));
            ib.setIssueDate(c.getString(c.getColumnIndexOrThrow(COL_ISSUE_DATE)));
            ib.setReturnDate(c.getString(c.getColumnIndexOrThrow(COL_RETURN_DATE)));
            ib.setStatus(c.getString(c.getColumnIndexOrThrow(COL_STATUS)));
            list.add(ib);
        }
        c.close();
        return list;
    }

    // ---------------------------------------------------------------------
    // FR-02 Dashboard / FR-10 Reports
    // ---------------------------------------------------------------------

    public int getTotalBookCount() {
        return getCount("SELECT SUM(" + COL_QUANTITY + ") + (SELECT COUNT(*) FROM " + TABLE_ISSUED
                + " WHERE " + COL_STATUS + "='" + IssueBook.STATUS_ISSUED + "') FROM " + TABLE_BOOKS);
    }

    public int getAvailableBookCount() {
        return getCount("SELECT SUM(" + COL_QUANTITY + ") FROM " + TABLE_BOOKS);
    }

    public int getIssuedBookCount() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_ISSUED + " WHERE " + COL_STATUS + "='"
                + IssueBook.STATUS_ISSUED + "'");
    }

    public int getReturnedBookCount() {
        return getCount("SELECT COUNT(*) FROM " + TABLE_ISSUED + " WHERE " + COL_STATUS + "='"
                + IssueBook.STATUS_RETURNED + "'");
    }

    private int getCount(String rawQuery) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(rawQuery, null);
        int result = 0;
        if (c.moveToFirst()) {
            result = c.getInt(0);
        }
        c.close();
        return result;
    }
}
