package com.example.librarymanagementsystem.model;

/**
 * IssueBook entity - maps to the "IssuedBooks" table.
 */
public class IssueBook {

    public static final String STATUS_ISSUED = "Issued";
    public static final String STATUS_RETURNED = "Returned";

    private long id;
    private String studentName;
    private String studentId;
    private long bookId;
    private String bookTitle; // transient, populated via JOIN for display purposes
    private String issueDate;
    private String returnDate;
    private String status;

    public IssueBook() {
    }

    public IssueBook(String studentName, String studentId, long bookId,
                      String issueDate, String returnDate, String status) {
        this.studentName = studentName;
        this.studentId = studentId;
        this.bookId = bookId;
        this.issueDate = issueDate;
        this.returnDate = returnDate;
        this.status = status;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public long getBookId() {
        return bookId;
    }

    public void setBookId(long bookId) {
        this.bookId = bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public void setBookTitle(String bookTitle) {
        this.bookTitle = bookTitle;
    }

    public String getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(String issueDate) {
        this.issueDate = issueDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
