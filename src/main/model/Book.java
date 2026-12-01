package main.model;

public class Book {
    private int id, year, totalCopies, availableCopies;
    private String isbn, title, author, publisher, category;

    public Book() {}
    public Book(int id, String isbn, String title, String author, String publisher, int year, int totalCopies, int availableCopies, String category) {
        this.id=id; this.isbn=isbn; this.title=title; this.author=author; this.publisher=publisher; 
        this.year=year; this.totalCopies=totalCopies; this.availableCopies=availableCopies; this.category=category;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id=id; }
    public String getIsbn() { return isbn; }
    public void setIsbn(String isbn) { this.isbn=isbn; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title=title; }
    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author=author; }
    public String getPublisher() { return publisher; }
    public void setPublisher(String publisher) { this.publisher=publisher; }
    public int getYear() { return year; }
    public void setYear(int year) { this.year=year; }
    public int getTotalCopies() { return totalCopies; }
    public void setTotalCopies(int totalCopies) { this.totalCopies=totalCopies; }
    public int getAvailableCopies() { return availableCopies; }
    public void setAvailableCopies(int availableCopies) { this.availableCopies=availableCopies; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category=category; }
}
