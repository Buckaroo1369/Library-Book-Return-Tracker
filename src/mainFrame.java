import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Locale;
import javax.swing.JOptionPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerListModel;
import javax.swing.Timer;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class mainFrame extends javax.swing.JFrame {
    
    private library library = new library();
    
    private static final String LIBRARY_CARD = "card2";
    private static final String BORROW_CARD = "card3";
    private static final String RETURN_CARD = "card4";
    private static final String HISTORY_CARD = "card5";
    
    private final DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("hh:mm:ss a", Locale.ENGLISH);
    private final DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("MM - dd - yyyy", Locale.ENGLISH);
    private final DateTimeFormatter dayFormat = DateTimeFormatter.ofPattern("EEEE", Locale.ENGLISH);
    
    private static final String[] CONDITIONS = {"Excellent", "Good", "Slightly damaged", "Heavily damaged"};
    private ArrayList<transaction> returnList = new ArrayList<>();   
    private ArrayList<String> returnConditions = new ArrayList<>();  
    private String returnSearch = "";

    private String historyKeyword = "";
    private String activeAffiliation = "";
    private int activeInstituteIndex = 0;
    private int activeMonth = 0;
    private int activeDay = 0;
    private int activeYear = 0;
    
            public mainFrame() {
                initComponents();
                setupNavigation();
                setupLibraryTable();
                setupBorrowPane();
                setupReturnPane();
                setupHistoryPane();
                refreshLibraryPane();
                refreshBorrowPane();
                refreshHistoryTable();
                startClock();
                warnIfNoBooks();
                setTitle("NBSC LRC Book Tracker  |  " + library.countTotal() + " books loaded from data/books.txt");
            }
    
    private void showCard(String cardName) {
        CardLayout cards = (CardLayout) mainPanel.getLayout();
        cards.show(mainPanel, cardName);
    }
    
        private void setupNavigation() {
        libraryCardBtn.addActionListener(e -> showCard(LIBRARY_CARD));
        toBorrowCardBtn.addActionListener(e -> showCard(BORROW_CARD));
        returnCardBtn.addActionListener(e -> showCard(RETURN_CARD));
        historyCardBtn.addActionListener(e -> showCard(HISTORY_CARD));
    }
    
    private void startClock(){
        updateClock();
        Timer clock = new Timer(1000, e -> updateClock());
        clock.start();
    }
    
    private void updateClock() {
        LocalDateTime now = LocalDateTime.now();
        timeDisplay.setText(now.format(timeFormat));
        dateDisplay.setText(now.format(dateFormat));
        dayDisplay.setText(now.format(dayFormat));
    }
    
    private void setupLibraryTable() {
        bookLibrary.getColumnModel().getColumn(3).setCellRenderer(
            new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                        JTable table, Object value, boolean isSelected,
                        boolean hasFocus, int row, int column) {

                    super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                    String status = String.valueOf(value);

                    if (!isSelected) {
                        if (status.equalsIgnoreCase("Available")) {
                            setForeground(new Color(0, 150, 0));
                        } else if (status.equalsIgnoreCase("Borrowed")) {
                            setForeground(Color.BLUE);
                        } else {
                            setForeground(table.getForeground());
                        }
                    }

                    return this;
                }
            });
    }

    private void refreshLibraryPane() {
        DefaultTableModel model = (DefaultTableModel) bookLibrary.getModel();
        model.setRowCount(0); 

        for (book b : library.getBooks()) {
            model.addRow(new Object[]{
                b.getId(),
                b.getTitle(),
                b.getAuthor(),
                b.getStatus()
            });
        }

        totalBooks.setText(String.format("%04d", library.countTotal()));
        availableBooks.setText(String.format("%04d", library.countAvailable()));
        borrowedBooks.setText(String.format("%04d", library.countBorrowed()));
        unreturnedBooks.setText(String.format("%04d", library.countUnreturned()));
    }
    
    private void setupBorrowPane() {
        borrowerFirstName.setToolTipText("First name");
        borrowerLastName.setToolTipText("Last name");
        updateOfficeField();
    }

    private void updateOfficeField() {
        String picked = borrowerInstitute.getSelectedItem().toString();
        boolean isOther = picked.equalsIgnoreCase("others");

        officeDep.setVisible(isOther);
        jLabel12.setVisible(isOther);

        if (!isOther) {
            officeDep.setText("");
        }
    }
    
    private void refreshBorrowPane() {
        DefaultTableModel available = (DefaultTableModel) availableBook.getModel();
        available.setRowCount(0);

        for (book b : library.getBooks()) {
            if (b.isAvailable()) {
                available.addRow(new Object[]{b.getId(), b.getTitle(), b.getAuthor()});
            }
        }

        refreshQueueTable();
    }

    private void refreshQueueTable() {
        DefaultTableModel queued = (DefaultTableModel) queuedBook.getModel();
        queued.setRowCount(0);

        int number = 1;
        for (book b : library.getQueue()) {
            queued.addRow(new Object[]{number, b.getId(), b.getTitle(), b.getAuthor()});
            number++;
        }
    }
    
    private void queueBookFromInput() {
        String keyword = jTextField1.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter a book title or ID first.",
                    "Queue", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ArrayList<book> matches = library.searchBooks(keyword);

        if (matches.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No book in the library matches \"" + keyword + "\".",
                    "Not found", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (matches.size() > 1) {
            JOptionPane.showMessageDialog(this,
                    "More than one book matches \"" + keyword + "\". Try the book ID instead.",
                    "Too many matches", JOptionPane.WARNING_MESSAGE);
            return;
        }

        book match = matches.get(0);

        if (match.isBorrowed()) {
            String message = "\"" + match.getTitle() + "\" is currently borrowed.";

            if (match.isUnreturned()) {
                message = "\"" + match.getTitle() + "\" is borrowed and unreturned (over 30 days).";
            }

            JOptionPane.showMessageDialog(this, message,
                    "Not available", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (library.isQueued(match)) {
            JOptionPane.showMessageDialog(this,
                    "\"" + match.getTitle() + "\" is already in the queue.",
                    "Already queued", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        library.addToQueue(match);
        refreshQueueTable();
        jTextField1.setText("");
        jTextField1.requestFocus();
    }
    
    private String getBorrowFormProblem() {
        String first = borrowerFirstName.getText().trim();
        String last = borrowerLastName.getText().trim();
        String id = borrowerID.getText().trim();
        String office = officeDep.getText().trim();

        if (library.getQueue().isEmpty()) {
            return "Queue at least one book first.";
        }
        if (first.isEmpty() || last.isEmpty()) {
            return "Enter the borrower's first and last name.";
        }
        if (id.isEmpty()) {
            return "Enter the borrower's ID.";
        }
        if (borrowerAffiliation1.getSelectedIndex() == 0) {
            return "Choose the borrower's affiliation.";
        }
        if (borrowerInstitute.getSelectedIndex() == 0) {
            return "Choose the borrower's institute or department.";
        }
        if (officeDep.isVisible() && office.isEmpty()) {
            return "Enter the borrower's office or department.";
        }
        if ((first + last + id + office).contains("|")) {
            return "The \"|\" character can't be used (the record files use it as a separator)."; 
        }

        return null;
    }

    private void clearBorrowForm() {
        borrowerFirstName.setText("");
        borrowerLastName.setText("");
        borrowerID.setText("");
        borrowerAffiliation1.setSelectedIndex(0);
        borrowerInstitute.setSelectedIndex(0);
        officeDep.setText("");
        jTextField1.setText("");

        library.clearQueue();
        refreshQueueTable();
    }

    private void setupReturnPane() {
        jTextField2.addActionListener(e -> loadReturnTable());
        jButton3.addActionListener(e -> applyReturns());

        borrowedBooksRecord.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = borrowedBooksRecord.rowAtPoint(e.getPoint());
                int column = borrowedBooksRecord.columnAtPoint(e.getPoint());

                if (row >= 0 && column == 4) {
                    toggleReturnStatus(row);
                }
            }
        });

        borrowedBooksRecord.getColumnModel().getColumn(4).setCellRenderer(
            new DefaultTableCellRenderer() {

                @Override
                public Component getTableCellRendererComponent(
                        JTable table, Object value, boolean isSelected,
                        boolean hasFocus, int row, int column) {

                    super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                    setHorizontalAlignment(CENTER);

                    if (!isSelected) {
                        if (String.valueOf(value).equals("Returned")) {
                            setForeground(new Color(0, 150, 0));
                        } else {
                            setForeground(Color.BLUE);
                        }
                    }

                    return this;
                }
            });
    }

    private void loadReturnTable() {
        String keyword = jTextField2.getText().trim();

        if (keyword.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter the borrower's ID or name first.",
                    "Check", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        returnSearch = keyword;
        fillReturnTable(keyword);

        if (returnList.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No borrowed books found for \"" + keyword + "\".",
                    "Nothing to return", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    // Lists the borrower's unreturned books, all starting as "Borrowed"
    private void fillReturnTable(String keyword) {
        returnList = library.findBorrowedBy(keyword);
        returnConditions = new ArrayList<>();

        DefaultTableModel model = (DefaultTableModel) borrowedBooksRecord.getModel();
        model.setRowCount(0);

        int number = 1;
        for (transaction t : returnList) {
            String author = "-";
            book b = library.findBookById(t.getBookId());

            if (b != null) {
                author = b.getAuthor();
            }

            model.addRow(new Object[]{number, t.getBookId(), t.getBookTitle(), author, "Borrowed"});
            returnConditions.add("-");
            number++;
        }
    }

    // Flips one row between Borrowed and Returned
    private void toggleReturnStatus(int row) {
        DefaultTableModel model = (DefaultTableModel) borrowedBooksRecord.getModel();
        String current = String.valueOf(model.getValueAt(row, 4));

        if (current.equals("Borrowed")) {
            Object choice = JOptionPane.showInputDialog(this,
                    "Condition of \"" + returnList.get(row).getBookTitle() + "\":",
                    "Book condition", JOptionPane.QUESTION_MESSAGE,
                    null, CONDITIONS, CONDITIONS[1]);

            if (choice == null) {
                return;   // cancelled, so the row stays Borrowed
            }

            model.setValueAt("Returned", row, 4);
            returnConditions.set(row, choice.toString());
        } else {
            model.setValueAt("Borrowed", row, 4);
            returnConditions.set(row, "-");
        }
    }

    private void applyReturns() {
        if (returnList.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Check a borrower first.",
                    "Update", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        DefaultTableModel model = (DefaultTableModel) borrowedBooksRecord.getModel();
        String report = "";
        int count = 0;

        for (int row = 0; row < returnList.size(); row++) {
            if (model.getValueAt(row, 4).equals("Returned")) {
                transaction returned = library.returnBook(returnList.get(row), returnConditions.get(row));

                if (returned != null) {
                    report += "- " + returned.getSummary() + "\n";
                    count++;
                }
            }
        }

        if (count == 0) {
            JOptionPane.showMessageDialog(this,
                    "Click a STATUS cell to mark a book as returned first.",
                    "Nothing marked", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        fillReturnTable(returnSearch);   
        refreshLibraryPane();
        refreshBorrowPane();
        refreshHistoryTable();

        JOptionPane.showMessageDialog(this,
                count + " book(s) returned:\n" + report,
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void setupHistoryPane() {
     
        ArrayList<String> days = new ArrayList<>();
        days.add("Day");
        for (int d = 1; d <= 31; d++) {
            days.add(String.valueOf(d));
        }
        jSpinner1.setModel(new SpinnerListModel(days));

        ArrayList<Integer> yearNumbers = new ArrayList<>();
        yearNumbers.add(LocalDate.now().getYear());

        for (transaction t : library.getTransactions()) {
            int year = t.getDate().getYear();
            if (!yearNumbers.contains(year)) {
                yearNumbers.add(year);
            }
        }
        Collections.sort(yearNumbers, Collections.reverseOrder());

        ArrayList<String> years = new ArrayList<>();
        years.add("Year");
        for (int year : yearNumbers) {
            years.add(String.valueOf(year));
        }
        jSpinner2.setModel(new SpinnerListModel(years));

        jButton4.addActionListener(e -> searchHistory());
        jButton5.addActionListener(e -> applyHistoryFilters());
        jButton5.setToolTipText("Apply filters");

        transactionRecords.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {

                super.getTableCellRendererComponent(
                    table, value, isSelected, hasFocus, row, column);

                String text = String.valueOf(value);

                if (column > 0) {
                    setText(highlight(text, historyKeyword));
                }

                if (!isSelected) {
                    setForeground(table.getForeground());

                    if (column == 6) {
                        setForeground(statusColor(text));
                    }
                }

                return this;
            }
        });
    }

    private Color statusColor(String text) {
        String status = text.toLowerCase();

        if (status.startsWith("borrowed")) {
            return Color.BLUE;
        }
        if (status.contains("heavily")) {
            return Color.RED;
        }
        if (status.contains("slightly")) {
            return new Color(230, 130, 0);
        }
        return new Color(0, 150, 0);
    }

    private String highlight(String text, String keyword) {
        if (keyword.isEmpty()) {
            return text;
        }

        String lowerText = text.toLowerCase();
        String lowerKey = keyword.toLowerCase();

        if (!lowerText.contains(lowerKey)) {
            return text;
        }

        StringBuilder result = new StringBuilder("<html>");
        int start = 0;
        int found = lowerText.indexOf(lowerKey);

        while (found != -1) {
            result.append(escapeHtml(text.substring(start, found)));
            result.append("<span style='background-color:#FFFF00'><b>");
            result.append(escapeHtml(text.substring(found, found + lowerKey.length())));
            result.append("</b></span>");

            start = found + lowerKey.length();
            found = lowerText.indexOf(lowerKey, start);
        }

        result.append(escapeHtml(text.substring(start)));
        result.append("</html>");

        return result.toString();
    }

    private String escapeHtml(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void searchHistory() {
        historyKeyword = jTextField3.getText().trim();
        refreshHistoryTable();
    }

    private void applyHistoryFilters() {
        activeAffiliation = "";
        if (filterAffiliation.getSelectedIndex() > 0) {
            activeAffiliation = filterAffiliation.getSelectedItem().toString();
        }

        activeInstituteIndex = filterInstitureDepartment.getSelectedIndex();
        activeMonth = filterMonth.getSelectedIndex();   // January = 1, "Month" = 0 = no filter
        activeDay = spinnerNumber(jSpinner1);
        activeYear = spinnerNumber(jSpinner2);

        refreshHistoryTable();
    }

    private int spinnerNumber(JSpinner spinner) {
        try {
            return Integer.parseInt(spinner.getValue().toString());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private String statusText(transaction t) {
        if (t.getStatus().equals("Returned")) {
            return "Returned (" + t.getCondition() + ")";
        }
        return t.getStatus();
    }

    private boolean matchesKeyword(transaction t) {
        if (historyKeyword.isEmpty()) {
            return false;
        }

        String key = historyKeyword.toLowerCase();

        return t.getId().toLowerCase().contains(key)
            || t.getName().toLowerCase().contains(key)
            || t.getInstitute().toLowerCase().contains(key)
            || t.getBookId().toLowerCase().contains(key)
            || t.getBookTitle().toLowerCase().contains(key)
            || statusText(t).toLowerCase().contains(key);
    }

    private boolean passesFilters(transaction t) {
        if (!activeAffiliation.isEmpty()
                && !t.getAffiliation().equalsIgnoreCase(activeAffiliation)) {
            return false;
        }

        if (activeInstituteIndex > 0 && !instituteMatches(t.getInstitute())) {
            return false;
        }

        LocalDate date = t.getDate();

        if (activeMonth > 0 && date.getMonthValue() != activeMonth) {
            return false;
        }
        if (activeDay > 0 && date.getDayOfMonth() != activeDay) {
            return false;
        }
        if (activeYear > 0 && date.getYear() != activeYear) {
            return false;
        }

        return true;
    }

    private boolean instituteMatches(String institute) {
        int last = filterInstitureDepartment.getItemCount() - 1;

        if (activeInstituteIndex == last) {
            for (int i = 1; i < last; i++) {
                if (institute.equalsIgnoreCase(filterInstitureDepartment.getItemAt(i))) {
                    return false;
                }
            }
            return true;
        }

        return institute.equalsIgnoreCase(
            filterInstitureDepartment.getItemAt(activeInstituteIndex));
    }

    private void refreshHistoryTable() {
        DefaultTableModel model = (DefaultTableModel) transactionRecords.getModel();
        model.setRowCount(0);

        ArrayList<transaction> records = library.getTransactionsNewestFirst();
        int number = 1;

        for (transaction t : records) {
            if (passesFilters(t) && matchesKeyword(t)) {
                addHistoryRow(model, number, t);
                number++;
            }
        }

        for (transaction t : records) {
            if (passesFilters(t) && !matchesKeyword(t)) {
                addHistoryRow(model, number, t);
                number++;
            }
        }
    }

    private void addHistoryRow(DefaultTableModel model, int number, transaction t) {
        model.addRow(new Object[]{
            number,
            t.getId(),
            t.getName(),
            t.getInstitute(),
            t.getBookId(),
            t.getBookTitle(),
            statusText(t)
        });
    }

    private void warnIfNoBooks() {
        if (library.countTotal() == 0) {
            JOptionPane.showMessageDialog(this,
                    "No books were loaded.\nThe program looked for:\n"
                    + bookStorage.getPath()
                    + "\n\nCheck that data/books.txt sits in the project's root folder.",
                    "Books file", JOptionPane.WARNING_MESSAGE);
        }
    }



    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        navBar = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        historyCardBtn = new javax.swing.JButton();
        libraryCardBtn = new javax.swing.JButton();
        toBorrowCardBtn = new javax.swing.JButton();
        returnCardBtn = new javax.swing.JButton();
        dayDisplay = new javax.swing.JLabel();
        timeDisplay = new javax.swing.JLabel();
        dateDisplay = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        exitBtn = new java.awt.Button();
        mainPanel = new javax.swing.JPanel();
        libraryPane = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jPanel3 = new javax.swing.JPanel();
        jLabel11 = new javax.swing.JLabel();
        totalBooks = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        availableBooks = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        borrowedBooks = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        unreturnedBooks = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        bookLibrary = new javax.swing.JTable();
        jLabel10 = new javax.swing.JLabel();
        borrowPane = new javax.swing.JPanel();
        jLabel5 = new javax.swing.JLabel();
        jScrollPane2 = new javax.swing.JScrollPane();
        availableBook = new javax.swing.JTable();
        jLabel6 = new javax.swing.JLabel();
        borrowerID = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        borrowerLastName = new javax.swing.JTextField();
        borrowerInstitute = new javax.swing.JComboBox<>();
        borrowerAffiliation1 = new javax.swing.JComboBox<>();
        officeDep = new javax.swing.JTextField();
        jLabel12 = new javax.swing.JLabel();
        jScrollPane3 = new javax.swing.JScrollPane();
        queuedBook = new javax.swing.JTable();
        jTextField1 = new javax.swing.JTextField();
        jButton1 = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        clearTransaction = new javax.swing.JButton();
        confirmBorrow1 = new javax.swing.JButton();
        jPanel2 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jScrollPane4 = new javax.swing.JScrollPane();
        jTextPane1 = new javax.swing.JTextPane();
        jLabel18 = new javax.swing.JLabel();
        jLabel22 = new javax.swing.JLabel();
        borrowerFirstName = new javax.swing.JTextField();
        returnPane = new javax.swing.JPanel();
        jLabel19 = new javax.swing.JLabel();
        jTextField2 = new javax.swing.JTextField();
        jButton2 = new javax.swing.JButton();
        jLabel20 = new javax.swing.JLabel();
        jScrollPane5 = new javax.swing.JScrollPane();
        borrowedBooksRecord = new javax.swing.JTable();
        jButton3 = new javax.swing.JButton();
        historyCard = new javax.swing.JPanel();
        jLabel21 = new javax.swing.JLabel();
        jScrollPane6 = new javax.swing.JScrollPane();
        transactionRecords = new javax.swing.JTable();
        jButton4 = new javax.swing.JButton();
        jTextField3 = new javax.swing.JTextField();
        filterMonth = new javax.swing.JComboBox<>();
        filterInstitureDepartment = new javax.swing.JComboBox<>();
        filterAffiliation = new javax.swing.JComboBox<>();
        jSpinner1 = new javax.swing.JSpinner();
        jButton5 = new javax.swing.JButton();
        jSpinner2 = new javax.swing.JSpinner();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setBackground(new java.awt.Color(255, 255, 255));

        navBar.setBackground(new java.awt.Color(0, 0, 102));
        navBar.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel1.setFont(new java.awt.Font("Times New Roman", 1, 40)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(255, 255, 255));
        jLabel1.setText("NBSC");
        navBar.add(jLabel1, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 20, -1, -1));

        jLabel2.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel2.setForeground(new java.awt.Color(255, 255, 255));
        jLabel2.setText("TRACKER");
        navBar.add(jLabel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 40, -1, 20));

        jLabel4.setFont(new java.awt.Font("Times New Roman", 1, 14)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(255, 255, 255));
        jLabel4.setText("LRC BOOK");
        navBar.add(jLabel4, new org.netbeans.lib.awtextra.AbsoluteConstraints(130, 20, -1, 26));

        historyCardBtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        historyCardBtn.setText("HISTORY");
        navBar.add(historyCardBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 250, 190, -1));

        libraryCardBtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        libraryCardBtn.setText("LIBRARY");
        navBar.add(libraryCardBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 130, 190, -1));

        toBorrowCardBtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        toBorrowCardBtn.setText("BORROW");
        navBar.add(toBorrowCardBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 170, 190, -1));

        returnCardBtn.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        returnCardBtn.setText("RETURN");
        navBar.add(returnCardBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 210, 190, -1));

        dayDisplay.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        dayDisplay.setForeground(new java.awt.Color(255, 255, 255));
        dayDisplay.setText("SUNDAY");
        navBar.add(dayDisplay, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 460, 190, -1));

        timeDisplay.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        timeDisplay.setForeground(new java.awt.Color(255, 255, 255));
        timeDisplay.setText("HH:MM:SS AM");
        navBar.add(timeDisplay, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 410, 190, -1));

        dateDisplay.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        dateDisplay.setForeground(new java.awt.Color(255, 255, 255));
        dateDisplay.setText("MM - DD -YYYY");
        navBar.add(dateDisplay, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 440, 190, -1));

        jLabel8.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(255, 255, 255));
        jLabel8.setText("Vitae, Ductae a Deo");
        navBar.add(jLabel8, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 670, -1, 40));

        jLabel9.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(255, 255, 255));
        jLabel9.setText("Creando Futura, Transformationis");
        navBar.add(jLabel9, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 670, 190, -1));

        exitBtn.setFont(new java.awt.Font("Arial", 1, 12)); // NOI18N
        exitBtn.setLabel("LOG OFF");
        exitBtn.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                exitBtnActionPerformed(evt);
            }
        });
        navBar.add(exitBtn, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 740, 190, -1));

        mainPanel.setLayout(new java.awt.CardLayout());

        libraryPane.setBackground(new java.awt.Color(164, 189, 247));
        libraryPane.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pngwing.com 5.png"))); // NOI18N
        libraryPane.add(jLabel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 590, -1, -1));

        jLabel11.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(0, 0, 51));
        jLabel11.setText("TOTAL BOOKS");

        totalBooks.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        totalBooks.setForeground(new java.awt.Color(0, 0, 255));
        totalBooks.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        totalBooks.setText("0000");

        jLabel13.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 51));
        jLabel13.setText("AVAILABLE BOOKS");

        availableBooks.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        availableBooks.setForeground(new java.awt.Color(0, 0, 255));
        availableBooks.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        availableBooks.setText("0000");

        jLabel15.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 0, 51));
        jLabel15.setText("BORROWED BOOKS");

        borrowedBooks.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        borrowedBooks.setForeground(new java.awt.Color(0, 0, 255));
        borrowedBooks.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        borrowedBooks.setText("0000");

        jLabel17.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(204, 0, 0));
        jLabel17.setText("DUED/UNRETURNED");

        unreturnedBooks.setFont(new java.awt.Font("Segoe UI", 1, 36)); // NOI18N
        unreturnedBooks.setForeground(new java.awt.Color(255, 0, 0));
        unreturnedBooks.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        unreturnedBooks.setText("0000");

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(33, 33, 33)
                        .addComponent(jLabel11))
                    .addGroup(jPanel3Layout.createSequentialGroup()
                        .addGap(19, 19, 19)
                        .addComponent(totalBooks, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(51, 51, 51)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(availableBooks, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(64, 64, 64)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel15, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(borrowedBooks, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(62, 62, 62)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jLabel17, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(unreturnedBooks, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(197, Short.MAX_VALUE))
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel3Layout.createSequentialGroup()
                .addGap(27, 27, 27)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel11)
                    .addComponent(jLabel13)
                    .addComponent(jLabel15)
                    .addComponent(jLabel17))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(totalBooks, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(availableBooks, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(borrowedBooks, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(unreturnedBooks, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(29, Short.MAX_VALUE))
        );

        libraryPane.add(jPanel3, new org.netbeans.lib.awtextra.AbsoluteConstraints(50, 630, 840, 120));

        jScrollPane1.setBackground(new java.awt.Color(204, 204, 204));

        bookLibrary.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "ID", "TITLE", "AUTHOR", "STATUS"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane1.setViewportView(bookLibrary);

        libraryPane.add(jScrollPane1, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 110, 910, 470));

        jLabel10.setFont(new java.awt.Font("Times New Roman", 0, 48)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 102));
        jLabel10.setText("NBSC Learning Resource Center");
        libraryPane.add(jLabel10, new org.netbeans.lib.awtextra.AbsoluteConstraints(180, 30, -1, -1));

        mainPanel.add(libraryPane, "card2");

        borrowPane.setBackground(new java.awt.Color(164, 189, 247));
        borrowPane.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(204, 255, 255));
        jLabel5.setText("BOOK BORROWING");
        borrowPane.add(jLabel5, new org.netbeans.lib.awtextra.AbsoluteConstraints(260, 30, -1, -1));

        availableBook.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null},
                {null, null, null},
                {null, null, null},
                {null, null, null}
            },
            new String [] {
                "ID", "TITLE", "AUTHOR"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        availableBook.getTableHeader().setReorderingAllowed(false);
        jScrollPane2.setViewportView(availableBook);

        borrowPane.add(jScrollPane2, new org.netbeans.lib.awtextra.AbsoluteConstraints(20, 150, 470, 610));

        jLabel6.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 51));
        jLabel6.setText("Borrower's ID");
        borrowPane.add(jLabel6, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 240, -1, -1));
        borrowPane.add(borrowerID, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 240, 170, -1));

        jLabel7.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 51));
        jLabel7.setText("Borrower's Lastname");
        borrowPane.add(jLabel7, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 190, -1, -1));
        borrowPane.add(borrowerLastName, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 190, 260, -1));

        borrowerInstitute.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Institute / Department", "Institute for Computer Studies", "Institute for Teacher Education", "Institute for Business Management", "Department of General Education Curricula", "others" }));
        borrowerInstitute.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                borrowerInstituteActionPerformed(evt);
            }
        });
        borrowPane.add(borrowerInstitute, new org.netbeans.lib.awtextra.AbsoluteConstraints(640, 290, 230, -1));

        borrowerAffiliation1.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "affiliation", "Faculty", "Teaching Personnel", "Student" }));
        borrowerAffiliation1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                borrowerAffiliation1ActionPerformed(evt);
            }
        });
        borrowPane.add(borrowerAffiliation1, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 290, 120, -1));

        officeDep.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                officeDepActionPerformed(evt);
            }
        });
        borrowPane.add(officeDep, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 360, 370, -1));

        jLabel12.setText("Office / Department");
        borrowPane.add(jLabel12, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 340, -1, -1));

        queuedBook.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "#", "ID", "TITLE", "AUTHOR"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        queuedBook.getTableHeader().setReorderingAllowed(false);
        jScrollPane3.setViewportView(queuedBook);

        borrowPane.add(jScrollPane3, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 460, 430, 130));

        jTextField1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField1ActionPerformed(evt);
            }
        });
        borrowPane.add(jTextField1, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 410, 340, -1));

        jButton1.setBackground(new java.awt.Color(0, 0, 255));
        jButton1.setForeground(new java.awt.Color(255, 255, 255));
        jButton1.setText("QUEUE");
        jButton1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton1ActionPerformed(evt);
            }
        });
        borrowPane.add(jButton1, new org.netbeans.lib.awtextra.AbsoluteConstraints(870, 410, -1, -1));

        jLabel14.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pngwing.com 5.png"))); // NOI18N
        borrowPane.add(jLabel14, new org.netbeans.lib.awtextra.AbsoluteConstraints(780, 590, -1, -1));

        clearTransaction.setBackground(new java.awt.Color(153, 153, 153));
        clearTransaction.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        clearTransaction.setForeground(new java.awt.Color(255, 255, 255));
        clearTransaction.setText("Clear");
        clearTransaction.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                clearTransactionActionPerformed(evt);
            }
        });
        borrowPane.add(clearTransaction, new org.netbeans.lib.awtextra.AbsoluteConstraints(660, 620, 70, 30));

        confirmBorrow1.setBackground(new java.awt.Color(0, 0, 102));
        confirmBorrow1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        confirmBorrow1.setForeground(new java.awt.Color(255, 255, 255));
        confirmBorrow1.setText("Confirm Transaction");
        confirmBorrow1.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                confirmBorrow1ActionPerformed(evt);
            }
        });
        borrowPane.add(confirmBorrow1, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 620, -1, 30));

        jPanel2.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel16.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jLabel16.setText("REMINDER!");
        jPanel2.add(jLabel16, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 10, -1, -1));

        jTextPane1.setText("Borrowed books must be returned on or before due date, otherwise the system will flag the transaction and penalty will be served.");
        jScrollPane4.setViewportView(jTextPane1);

        jPanel2.add(jScrollPane4, new org.netbeans.lib.awtextra.AbsoluteConstraints(10, 30, 300, -1));

        borrowPane.add(jPanel2, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 660, 370, 90));

        jLabel18.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(0, 0, 51));
        jLabel18.setText("AVAILABLE BOOKS");
        borrowPane.add(jLabel18, new org.netbeans.lib.awtextra.AbsoluteConstraints(160, 120, -1, -1));

        jLabel22.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(0, 0, 51));
        jLabel22.setText("Borrower's first name");
        borrowPane.add(jLabel22, new org.netbeans.lib.awtextra.AbsoluteConstraints(510, 150, -1, -1));
        borrowPane.add(borrowerFirstName, new org.netbeans.lib.awtextra.AbsoluteConstraints(670, 150, 260, -1));

        mainPanel.add(borrowPane, "card3");

        returnPane.setBackground(new java.awt.Color(164, 189, 247));
        returnPane.setLayout(new org.netbeans.lib.awtextra.AbsoluteLayout());

        jLabel19.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(0, 0, 102));
        jLabel19.setText("RETURN BOOKS");
        returnPane.add(jLabel19, new org.netbeans.lib.awtextra.AbsoluteConstraints(290, 50, -1, -1));

        jTextField2.setFont(new java.awt.Font("Segoe UI", 0, 14)); // NOI18N
        returnPane.add(jTextField2, new org.netbeans.lib.awtextra.AbsoluteConstraints(220, 170, 390, 33));

        jButton2.setBackground(new java.awt.Color(0, 0, 255));
        jButton2.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton2.setForeground(new java.awt.Color(255, 255, 255));
        jButton2.setText("CHECK");
        jButton2.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jButton2ActionPerformed(evt);
            }
        });
        returnPane.add(jButton2, new org.netbeans.lib.awtextra.AbsoluteConstraints(620, 170, 90, 33));

        jLabel20.setFont(new java.awt.Font("Segoe UI", 2, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(204, 255, 255));
        jLabel20.setText("input borrower's ID or name and press \"Check\" button");
        returnPane.add(jLabel20, new org.netbeans.lib.awtextra.AbsoluteConstraints(330, 220, -1, -1));

        borrowedBooksRecord.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null},
                {null, null, null, null, null}
            },
            new String [] {
                "#", "ID", "TITLE", "AUTHOR", "STATUS"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        borrowedBooksRecord.getTableHeader().setReorderingAllowed(false);
        jScrollPane5.setViewportView(borrowedBooksRecord);

        returnPane.add(jScrollPane5, new org.netbeans.lib.awtextra.AbsoluteConstraints(30, 280, 900, 380));

        jButton3.setBackground(new java.awt.Color(0, 0, 102));
        jButton3.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        jButton3.setForeground(new java.awt.Color(255, 255, 255));
        jButton3.setText("UPDATE");
        returnPane.add(jButton3, new org.netbeans.lib.awtextra.AbsoluteConstraints(400, 700, 130, -1));

        mainPanel.add(returnPane, "card4");

        historyCard.setBackground(new java.awt.Color(164, 189, 247));

        jLabel21.setFont(new java.awt.Font("Segoe UI", 1, 48)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 0, 51));
        jLabel21.setText("RECORDS");

        transactionRecords.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null}
            },
            new String [] {
                "#", "Student ID", "Name", "Institute/Dep", "Book ID", "Book Title", "Status"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        transactionRecords.getTableHeader().setReorderingAllowed(false);
        jScrollPane6.setViewportView(transactionRecords);

        jButton4.setBackground(new java.awt.Color(51, 153, 255));
        jButton4.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jButton4.setForeground(new java.awt.Color(255, 255, 255));
        jButton4.setText("SEARCH");

        jTextField3.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                jTextField3ActionPerformed(evt);
            }
        });

        filterMonth.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Month", "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December" }));

        filterInstitureDepartment.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Institute / Department", "Institute for Computer Studies", "Institute for Teacher Education", "Institute for Business Management", "Department of General Education Curricula", "Others" }));
        filterInstitureDepartment.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                filterInstitureDepartmentActionPerformed(evt);
            }
        });

        filterAffiliation.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Affiliation", "Student", "Faculty", "Teaching Personnel" }));

        jButton5.setBackground(new java.awt.Color(0, 153, 255));
        jButton5.setIcon(new javax.swing.ImageIcon(getClass().getResource("/pngwing.com 24.png"))); // NOI18N

        javax.swing.GroupLayout historyCardLayout = new javax.swing.GroupLayout(historyCard);
        historyCard.setLayout(historyCardLayout);
        historyCardLayout.setHorizontalGroup(
            historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyCardLayout.createSequentialGroup()
                .addGroup(historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                        .addGroup(historyCardLayout.createSequentialGroup()
                            .addGap(16, 16, 16)
                            .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 924, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, historyCardLayout.createSequentialGroup()
                            .addGroup(historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                .addGroup(historyCardLayout.createSequentialGroup()
                                    .addContainerGap()
                                    .addComponent(filterAffiliation, javax.swing.GroupLayout.PREFERRED_SIZE, 106, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(filterInstitureDepartment, javax.swing.GroupLayout.PREFERRED_SIZE, 227, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(historyCardLayout.createSequentialGroup()
                                    .addGap(15, 15, 15)
                                    .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, 296, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jButton4)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(filterMonth, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                    .addComponent(jSpinner2, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGap(18, 18, 18)
                            .addComponent(jButton5)))
                    .addGroup(historyCardLayout.createSequentialGroup()
                        .addGap(341, 341, 341)
                        .addComponent(jLabel21)))
                .addContainerGap(30, Short.MAX_VALUE))
        );
        historyCardLayout.setVerticalGroup(
            historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(historyCardLayout.createSequentialGroup()
                .addGap(30, 30, 30)
                .addComponent(jLabel21)
                .addGap(37, 37, 37)
                .addGroup(historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(historyCardLayout.createSequentialGroup()
                        .addGroup(historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(filterInstitureDepartment, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(filterAffiliation, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(historyCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jTextField3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jButton4)
                            .addComponent(jSpinner1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jSpinner2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(filterMonth, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(jButton5, javax.swing.GroupLayout.DEFAULT_SIZE, 52, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(jScrollPane6, javax.swing.GroupLayout.PREFERRED_SIZE, 565, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(16, Short.MAX_VALUE))
        );

        mainPanel.add(historyCard, "card5");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(navBar, javax.swing.GroupLayout.PREFERRED_SIZE, 230, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(navBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(mainPanel, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void exitBtnActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_exitBtnActionPerformed
        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to log off?", "Log off",
                JOptionPane.YES_NO_OPTION);

        if (answer == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }//GEN-LAST:event_exitBtnActionPerformed

    private void borrowerInstituteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_borrowerInstituteActionPerformed
        updateOfficeField();
    }//GEN-LAST:event_borrowerInstituteActionPerformed

    private void officeDepActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_officeDepActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_officeDepActionPerformed

    private void jTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField1ActionPerformed
        queueBookFromInput();
    }//GEN-LAST:event_jTextField1ActionPerformed

    private void jButton2ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton2ActionPerformed
        loadReturnTable();
    }//GEN-LAST:event_jButton2ActionPerformed

    private void filterInstitureDepartmentActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_filterInstitureDepartmentActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_filterInstitureDepartmentActionPerformed

    private void jTextField3ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jTextField3ActionPerformed
        searchHistory();
    }//GEN-LAST:event_jTextField3ActionPerformed

    private void jButton1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jButton1ActionPerformed
        queueBookFromInput();
    }//GEN-LAST:event_jButton1ActionPerformed

    private void clearTransactionActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_clearTransactionActionPerformed
        clearBorrowForm();
    }//GEN-LAST:event_clearTransactionActionPerformed

    private void confirmBorrow1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_confirmBorrow1ActionPerformed
        String problem = getBorrowFormProblem();

        if (problem != null) {
            JOptionPane.showMessageDialog(this, problem,
                    "Check the form", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String fullName = borrowerLastName.getText().trim() + ", "
                + borrowerFirstName.getText().trim();
        String affiliation = borrowerAffiliation1.getSelectedItem().toString();
        String institute = borrowerInstitute.getSelectedItem().toString();

        if (officeDep.isVisible()) {
            institute = officeDep.getText().trim();
        }

        int count = library.borrowQueuedBooks(
            fullName, borrowerID.getText().trim(), affiliation, institute
        );

        clearBorrowForm();
        refreshLibraryPane();
        refreshBorrowPane();
        refreshHistoryTable();

        JOptionPane.showMessageDialog(this,
                count + " book(s) borrowed successfully.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
    }//GEN-LAST:event_confirmBorrow1ActionPerformed

    private void borrowerAffiliation1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_borrowerAffiliation1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_borrowerAffiliation1ActionPerformed

    public static void main(String args[]) {
       
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(mainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(mainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(mainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(mainFrame.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

       
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new mainFrame().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JTable availableBook;
    private javax.swing.JLabel availableBooks;
    private javax.swing.JTable bookLibrary;
    private javax.swing.JPanel borrowPane;
    private javax.swing.JLabel borrowedBooks;
    private javax.swing.JTable borrowedBooksRecord;
    private javax.swing.JComboBox<String> borrowerAffiliation1;
    private javax.swing.JTextField borrowerFirstName;
    private javax.swing.JTextField borrowerID;
    private javax.swing.JComboBox<String> borrowerInstitute;
    private javax.swing.JTextField borrowerLastName;
    private javax.swing.JButton clearTransaction;
    private javax.swing.JButton confirmBorrow1;
    private javax.swing.JLabel dateDisplay;
    private javax.swing.JLabel dayDisplay;
    private java.awt.Button exitBtn;
    private javax.swing.JComboBox<String> filterAffiliation;
    private javax.swing.JComboBox<String> filterInstitureDepartment;
    private javax.swing.JComboBox<String> filterMonth;
    private javax.swing.JPanel historyCard;
    private javax.swing.JButton historyCardBtn;
    private javax.swing.JButton jButton1;
    private javax.swing.JButton jButton2;
    private javax.swing.JButton jButton3;
    private javax.swing.JButton jButton4;
    private javax.swing.JButton jButton5;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JScrollPane jScrollPane3;
    private javax.swing.JScrollPane jScrollPane4;
    private javax.swing.JScrollPane jScrollPane5;
    private javax.swing.JScrollPane jScrollPane6;
    private javax.swing.JSpinner jSpinner1;
    private javax.swing.JSpinner jSpinner2;
    private javax.swing.JTextField jTextField1;
    private javax.swing.JTextField jTextField2;
    private javax.swing.JTextField jTextField3;
    private javax.swing.JTextPane jTextPane1;
    private javax.swing.JButton libraryCardBtn;
    private javax.swing.JPanel libraryPane;
    private javax.swing.JPanel mainPanel;
    private javax.swing.JPanel navBar;
    private javax.swing.JTextField officeDep;
    private javax.swing.JTable queuedBook;
    private javax.swing.JButton returnCardBtn;
    private javax.swing.JPanel returnPane;
    private javax.swing.JLabel timeDisplay;
    private javax.swing.JButton toBorrowCardBtn;
    private javax.swing.JLabel totalBooks;
    private javax.swing.JTable transactionRecords;
    private javax.swing.JLabel unreturnedBooks;
    // End of variables declaration//GEN-END:variables
}

