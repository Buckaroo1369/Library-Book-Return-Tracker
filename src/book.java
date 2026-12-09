import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class book {

    private String id;
    private String title;
    private String author;
    private String status;
    private LocalDate borrowDate;
    
    public book(String id, String title, String author,
            String status, LocalDate borrowDate) {
    this.id = id;
    this.title = title;
    this.author = author;
    this.status = status;
    this.borrowDate = borrowDate;
    }
    
    public String getId() {
      return id;
    }
    public String getTitle() {
    return title;
    }
    public String getAuthor() {
    return author;
    } 
    public String getStatus() {
    return status;
    }
    public LocalDate getBorrowDate() {
    return borrowDate;
    }
    public void setStatus(String status) {
    this.status = status;
    }
    public void setBorrowDate(LocalDate borrowDate) {
    this.borrowDate = borrowDate;
    }
    public boolean isAvailable() {
    return status.equalsIgnoreCase("Available");
    }
    public boolean isBorrowed() {
    return status.equalsIgnoreCase("Borrowed");
    }
    public boolean isUnreturned() {
    if (!isBorrowed() || borrowDate == null) {
        return false;
    }

    long days = ChronoUnit.DAYS.between(borrowDate, LocalDate.now());
    return days > 30;
    }

}
