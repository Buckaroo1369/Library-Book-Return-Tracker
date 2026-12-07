import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class bookStorage {
    
    private static final String FOLDER = "data";
    private static final String FILE = "data/books.txt";
    
    public static ArrayList<book> load() {
        ArrayList<book> books = new ArrayList<>();
        File file = new File(FILE);

        if (!file.exists()) {
            return books;   // first run: nothing saved yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|");

                if (parts.length < 5) {
                    System.out.println("Skipping incomplete line: " + line);
                    continue;
                }

                try {
                    LocalDate date = null;
                    if (!parts[4].equals("-")) {
                        date = LocalDate.parse(parts[4]);
                    }
                    books.add(new book(parts[0], parts[1], parts[2], parts[3], date));
                } catch (DateTimeParseException e) {
                    System.out.println("Skipping line with bad date: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + FILE + ": " + e.getMessage());
        }

        return books;
    }
    
    public static void save(ArrayList<book> books) {
        new File(FOLDER).mkdirs();   // makes the data folder if it's missing

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (book b : books) {
                String date = "-";
                if (b.getBorrowDate() != null) {
                    date = b.getBorrowDate().toString();
                }

                writer.println(b.getId() + "|" + b.getTitle() + "|"
                        + b.getAuthor() + "|" + b.getStatus() + "|" + date);
            }
        } catch (IOException e) {
            System.out.println("Could not save " + FILE + ": " + e.getMessage());
        }
    }
    
    public static String getPath() {
        return new File(FILE).getAbsolutePath();
    }
}
    



