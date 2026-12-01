package main.model;

import java.sql.Date;

/**
 * Model class for borrow_records table.
 */
public class BorrowRecord {

    private int id;              // Record ID
    private int userId;          // ID of the student/user
    private int bookId;          // ID of the borrowed book
    private Date borrowDate;     // Date when book was borrowed
    private Date dueDate;        // Date when book is due
    private Date returnDate;     // Date when book was returned
    private String status;       // borrowed / returned / overdue
    private double fine;         // Fine amount if overdue

    // Default constructor
    public BorrowRecord() {}

    // Parameterized constructor
    public BorrowRecord(int id, int userId, int bookId, Date borrowDate, Date dueDate, Date returnDate, String status, double fine) {
        this.id = id;
        this.userId = userId;
        this.bookId = bookId;
        this.borrowDate = borrowDate;
        this.dueDate = dueDate;
        this.returnDate = returnDate;
        this.status = status;
        this.fine = fine;
    }

    // Getters and setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getBookId() { return bookId; }
    public void setBookId(int bookId) { this.bookId = bookId; }

    public Date getBorrowDate() { return borrowDate; }
    public void setBorrowDate(Date borrowDate) { this.borrowDate = borrowDate; }

    public Date getDueDate() { return dueDate; }
    public void setDueDate(Date dueDate) { this.dueDate = dueDate; }

    public Date getReturnDate() { return returnDate; }
    public void setReturnDate(Date returnDate) { this.returnDate = returnDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public double getFine() { return fine; }
    public void setFine(double fine) { this.fine = fine; }

}
