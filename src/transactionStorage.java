import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;

public class transactionStorage {

    private static final String FOLDER = "data";
    private static final String FILE = "data/transactions.txt";

    public static ArrayList<transaction> load() {
        ArrayList<transaction> transactions = new ArrayList<>();
        File file = new File(FILE);

        if (!file.exists()) {
            return transactions;   // first run: no history yet
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);

                if (parts.length < 9) {
                    System.out.println("Skipping incomplete line: " + line);
                    continue;
                }

                                try {
                    LocalDate date = LocalDate.parse(parts[0]);
                    String status = parts[7];
                    String condition = parts[8];

                    if (status.equalsIgnoreCase("Returned")) {
                        transactions.add(new returnTransaction(
                            parts[2], parts[1], parts[3], parts[4],
                            parts[5], parts[6], date, condition
                        ));
                    } else {
                        transactions.add(new borrowTransaction(
                            parts[2], parts[1], parts[3], parts[4],
                            parts[5], parts[6], date
                        ));
                    }

                } catch (DateTimeParseException e) {
                    System.out.println("Skipping line with bad date: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Could not read " + FILE + ": " + e.getMessage());
        }

        return transactions;
    }

    public static void save(ArrayList<transaction> transactions) {
        new File(FOLDER).mkdirs();

        try (PrintWriter writer = new PrintWriter(new FileWriter(FILE))) {
            for (transaction t : transactions) {
                writer.println(t.getDate() + "|" + t.getId() + "|" + t.getName() + "|"
                        + t.getAffiliation() + "|" + t.getInstitute() + "|"
                        + t.getBookId() + "|" + t.getBookTitle() + "|"
                        + t.getStatus() + "|" + t.getCondition());
            }
        } catch (IOException e) {
            System.out.println("Could not save " + FILE + ": " + e.getMessage());
        }
    }
}