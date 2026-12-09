import java.time.LocalDate;

public class transaction {

    private String name;
    private String id;
    private String affiliation;
    private String institute;
    private String bookId;
    private String bookTitle;
    private LocalDate date;
    private String status;
    private String condition;

    public transaction(String name, String id, String affiliation, String institute,
                       String bookId, String bookTitle, LocalDate date,
                       String status, String condition) {

        this.name = name;
        this.id = id;
        this.affiliation = affiliation;
        this.institute = institute;
        this.bookId = bookId;
        this.bookTitle = bookTitle;
        this.date = date;
        this.status = status;
        this.condition = condition;
    }

    public String getName() {
        return name;
    }

    public String getId() {
        return id;
    }

    public String getAffiliation() {
        return affiliation;
    }

    public String getInstitute() {
        return institute;
    }

    public String getBookId() {
        return bookId;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public LocalDate getDate() { 
        return date;
    }

    public String getStatus() {
        return status;
    }

    public String getCondition() {
        return condition;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setCondition(String condition) {
        this.condition = condition;
    }
}