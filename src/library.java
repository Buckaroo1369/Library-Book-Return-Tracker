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
        System.out.println("Books loaded: " + books.size() + " from " + bookStorage.getPath());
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

    // Finds one book by its ID (or null)
    public book findBookById(String id) {
        for (book b : books) {
            if (b.getId().equalsIgnoreCase(id.trim())) {
                return b;
            }
        }
        return null;
    }

    // Searches by book ID or title
    public ArrayList<book> searchBooks(String keyword) {
        ArrayList<book> results = new ArrayList<>();
        keyword = keyword.trim().toLowerCase();

        // An exact ID always wins
        for (book b : books) {
            if (b.getId().equalsIgnoreCase(keyword)) {
                results.add(b);
                return results;
            }
        }

        // Otherwise, any title that contains the keyword
        for (book b : books) {
            if (b.getTitle().toLowerCase().contains(keyword)) {
                results.add(b);
            }
        }

        return results;
    }

    // ---------- borrowing ----------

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

    // Borrows every queued book for one borrower, then saves both files
    public int borrowQueuedBooks(String name, String id,
                                 String affiliation, String institute) {
        int count = 0;
        LocalDate today = LocalDate.now();

        while (!borrowQueue.isEmpty()) {
            book b = borrowQueue.poll();   // takes the book at the front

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

    // ---------- returning ----------

    // Every unreturned transaction whose borrower matches the ID or the name
    public ArrayList<transaction> findBorrowedBy(String keyword) {
        ArrayList<transaction> results = new ArrayList<>();
        keyword = keyword.trim().toLowerCase();

        if (keyword.isEmpty()) {
            return results;
        }

        // Every typed word must appear in the name ("maria santos" finds "Santos, Maria")
        String[] words = keyword.split("[\\s,]+");

        for (transaction t : transactions) {

            if (!t.getStatus().equals("Borrowed")) {
                continue;
            }

            boolean sameId = t.getId().equalsIgnoreCase(keyword);

            boolean sameName = true;
            for (String word : words) {
                if (!t.getName().toLowerCase().contains(word)) {
                    sameName = false;
                }
            }

            if (sameId || sameName) {
                results.add(t);
            }
        }

        return results;
    }

    // Swaps a borrow record for a return record and puts the book back on the shelf
    public transaction returnBook(transaction borrowed, String condition) {
        int index = transactions.indexOf(borrowed);

        if (index < 0) {
            return null;
        }

        returnTransaction returned = new returnTransaction(
            borrowed.getName(), borrowed.getId(),
            borrowed.getAffiliation(), borrowed.getInstitute(),
            borrowed.getBookId(), borrowed.getBookTitle(),
            borrowed.getDate(), condition
        );

        transactions.set(index, returned);

        book b = findBookById(borrowed.getBookId());
        if (b != null) {
            b.setStatus("Available");
            b.setBorrowDate(null);
        }

        bookStorage.save(books);
        transactionStorage.save(transactions);

        return returned;
    }

    // ---------- transactions ----------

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

    // A copy of the records sorted newest first (insertion sort)
    public ArrayList<transaction> getTransactionsNewestFirst() {
        ArrayList<transaction> sorted = new ArrayList<>(transactions);

        for (int i = 1; i < sorted.size(); i++) {
            transaction current = sorted.get(i);
            int j = i - 1;

            // Shift older records one step to the right
            while (j >= 0 && sorted.get(j).getDate().isBefore(current.getDate())) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }

            sorted.set(j + 1, current);
        }

        return sorted;
    }
}