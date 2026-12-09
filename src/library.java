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

    
    public book findBookById(String id) {
        for (book b : books) {
            if (b.getId().equalsIgnoreCase(id.trim())) {
                return b;
            }
        }
        return null;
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

   

    public ArrayList<transaction> findBorrowedBy(String keyword) {
        ArrayList<transaction> results = new ArrayList<>();
        keyword = keyword.trim().toLowerCase();

        if (keyword.isEmpty()) {
            return results;
        }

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

    public ArrayList<transaction> getTransactionsNewestFirst() {
        ArrayList<transaction> sorted = new ArrayList<>(transactions);

        for (int i = 1; i < sorted.size(); i++) {
            transaction current = sorted.get(i);
            int j = i - 1;

            
            while (j >= 0 && sorted.get(j).getDate().isBefore(current.getDate())) {
                sorted.set(j + 1, sorted.get(j));
                j--;
            }

            sorted.set(j + 1, current);
        }

        return sorted;
    }
}