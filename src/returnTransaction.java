import java.time.LocalDate;

public class returnTransaction extends transaction {

    public returnTransaction(String name, String id, String affiliation, String institute,
                             String bookId, String bookTitle, LocalDate date, String condition) {
        super(name, id, affiliation, institute, bookId, bookTitle, date, "Returned", condition);
    }

    @Override
    public String getSummary() {
        return getName() + " returned \"" + getBookTitle() + "\" (condition: " + getCondition() + ")"; 
    }
}