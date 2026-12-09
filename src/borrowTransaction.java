import java.time.LocalDate;

public class borrowTransaction extends transaction {

    public borrowTransaction(String name, String id, String affiliation, String institute,
                             String bookId, String bookTitle, LocalDate date) {
        super(name, id, affiliation, institute, bookId, bookTitle, date, "Borrowed", "-");
    }

    @Override 
    public String getSummary() {
        return getName() + " borrowed \"" + getBookTitle() + "\" on " + getDate();
    }
}