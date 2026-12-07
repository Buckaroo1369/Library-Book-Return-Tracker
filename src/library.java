import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class library {

    private ArrayList<book> books;
    private ArrayList<transaction> transactions;

    private Queue<book> borrowQueue = new LinkedList<>();

    public library() {
        books = bookStorage.load();
        transactions = transactionStorage.load();
    }

    public ArrayList<book> getBooks() {
        return new ArrayList<>(books);
    }

    public int countTotal() {
        return books.size();
    }

    public int countAvailable() {
        int count = 0;
        for (book b : books) {
            if (b.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public int countBorrowed() {
        int count = 0;
        for (book b : books) {
            if (b.isBorrowed()) {
                count++;
            }
        }
        return count;
    }

    public int countUnreturned() {
        int count = 0;
        for (book b : books) {
            if (b.isUnreturned()) {
                count++;
            }
        }
        return count;
    }

    public ArrayList<book> searchBooks(String keyword) {
        ArrayList<book> results = new ArrayList<>();
        keyword = keyword.trim().toLowerCase();

        for (book b : books) {
            if (b.getId().equalsIgnoreCase(keyword)) {
                results.add(b);
                return results;
            }
        }

        for (book b : books) {
            if (b.getTitle().toLowerCase().contains(keyword)) {
                results.add(b);
            }
        }

        return results;
    }

    public boolean isQueued(book b) {
        return borrowQueue.contains(b);
    }

    public void addToQueue(book b) {
        borrowQueue.add(b);
    }

    public ArrayList<book> getQueue() {
        return new ArrayList<>(borrowQueue);
    }

    public void clearQueue() {
        borrowQueue.clear();
    }

    public int borrowQueuedBooks(String name, String id,
                                 String affiliation, String institute) {
        int count = 0;
        LocalDate today = LocalDate.now();

        while (!borrowQueue.isEmpty()) {
            book b = borrowQueue.poll();   

            b.setStatus("Borrowed");
            b.setBorrowDate(today);

            transactions.add(new borrowTransaction(
                name, id, affiliation, institute,
                b.getId(), b.getTitle(), today
            ));

            count++;
        }

        bookStorage.save(books);
        transactionStorage.save(transactions);

        return count;
    }

    public boolean returnBook(String borrowerId, String bookId, String condition) {

        for (transaction t : transactions) {

            if (t.getStatus().equals("Borrowed")
                    && t.getId().equalsIgnoreCase(borrowerId.trim())
                    && t.getBookId().equalsIgnoreCase(bookId.trim())) {

                returnTransaction returned = new returnTransaction(
                    t.getName(), t.getId(), t.getAffiliation(), t.getInstitute(),
                    t.getBookId(), t.getBookTitle(), t.getDate(), condition
                );

                t.setStatus(returned.getStatus());
                t.setCondition(returned.getCondition());

                for (book b : books) {
                    if (b.getId().equalsIgnoreCase(bookId.trim())) {
                        b.setStatus("Available");
                        b.setBorrowDate(null);
                    }
                }

                bookStorage.save(books);
                transactionStorage.save(transactions);

                return true;
            }
        }

        return false;
    }

    public ArrayList<transaction> searchTransactions(String keyword) {

        ArrayList<transaction> results = new ArrayList<>();

        keyword = keyword.trim().toLowerCase();

        for (transaction t : transactions) {

            if (t.getId().toLowerCase().contains(keyword) ||
                t.getName().toLowerCase().contains(keyword) ||
                t.getBookTitle().toLowerCase().contains(keyword)) {

                results.add(t);
            }
        }

        return results;
    }

    public ArrayList<transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }
}