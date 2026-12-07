import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Iterator;

public class library {

    private ArrayList<book> books;
    private ArrayList<transaction> transactions = new ArrayList<>();
    private Queue<borrowTransaction> borrowedBooks = new LinkedList<>();
    
    public library() {
        books = bookStorage.load();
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

    public void borrowBook(String name, String id, String institute,
                           String bookTitle) {

        borrowTransaction borrow = new borrowTransaction(
            name, id, institute, bookTitle
        );

        transactions.add(borrow);
        borrowedBooks.add(borrow);
    }

    public boolean returnBook(String id, String bookTitle, String condition) {

        Iterator<borrowTransaction> iterator = borrowedBooks.iterator();

        while (iterator.hasNext()) {

            borrowTransaction borrow = iterator.next();

            if (borrow.getId().equalsIgnoreCase(id.trim()) &&
                borrow.getBookTitle().equalsIgnoreCase(bookTitle.trim())) {

                returnTransaction returned = new returnTransaction(
                    borrow.getName(),
                    borrow.getId(),
                    borrow.getInstitute(),
                    borrow.getBookTitle(),
                    condition
                );

                borrow.setStatus(returned.getStatus());
                borrow.setCondition(returned.getCondition());

                iterator.remove();

                return true;
            }
        }

        return false;
    }

    public ArrayList<transaction> searchTransactions(String keyword) {

        ArrayList<transaction> results = new ArrayList<>();

        keyword = keyword.trim().toLowerCase();

        for (transaction transaction : transactions) {

            if (transaction.getId().toLowerCase().contains(keyword) ||
                transaction.getName().toLowerCase().contains(keyword) ||
                transaction.getBookTitle().toLowerCase().contains(keyword)) {

                results.add(transaction);
            }
        }

        return results;
    }

    public ArrayList<transaction> getTransactions() {
        return new ArrayList<>(transactions);
    }
}