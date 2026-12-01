package main.gui;

import main.db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class StudentDashboard extends JFrame {

    private String username;
    private int userId;

    public StudentDashboard(String username) {

        this.username = username;

        if (!loadUserId()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Student account not found."
            );
            return;
        }

        setTitle("Digital Library | Student Portal");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        Color navy = new Color(20, 42, 74);
        Color blue = new Color(37, 99, 235);
        Color lightBackground = new Color(245, 248, 252);
        Color textColor = new Color(35, 45, 60);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(lightBackground);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(navy);
        header.setBorder(BorderFactory.createEmptyBorder(22, 30, 22, 30));

        JPanel headingPanel = new JPanel();
        headingPanel.setLayout(new BoxLayout(headingPanel, BoxLayout.Y_AXIS));
        headingPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Digital Library");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 28));

        JLabel subtitleLabel = new JLabel("Student Portal  |  Welcome, " + username);
        subtitleLabel.setForeground(new Color(215, 225, 240));
        subtitleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));

        headingPanel.add(titleLabel);
        headingPanel.add(Box.createVerticalStrut(6));
        headingPanel.add(subtitleLabel);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 13));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setBackground(new Color(220, 70, 70));
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        logoutButton.addActionListener(e -> {
            dispose();
            new AdminLogin();
        });

        header.add(headingPanel, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setBackground(lightBackground);
        content.setBorder(BorderFactory.createEmptyBorder(28, 35, 30, 35));

        JLabel welcomeLabel = new JLabel("What would you like to do today?");
        welcomeLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        welcomeLabel.setForeground(textColor);
        content.add(welcomeLabel, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 22, 22));
        cardsPanel.setOpaque(false);

        JButton viewBooksBtn = createDashboardButton(
                "View Books", "Search and explore library books", blue
        );
        JButton borrowBookBtn = createDashboardButton(
                "Borrow Book", "Borrow an available book", new Color(16, 145, 112)
        );
        JButton myBooksBtn = createDashboardButton(
                "My Borrowed Books", "View your borrowing history", new Color(124, 83, 190)
        );
        JButton returnBookBtn = createDashboardButton(
                "Return Book", "Return a borrowed book", new Color(225, 137, 35)
        );

        cardsPanel.add(viewBooksBtn);
        cardsPanel.add(borrowBookBtn);
        cardsPanel.add(myBooksBtn);
        cardsPanel.add(returnBookBtn);

        content.add(cardsPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "Library services  •  Borrow period: 7 days  •  Late fine: ₹5 per day",
                SwingConstants.CENTER
        );
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(new Color(105, 115, 130));
        content.add(footer, BorderLayout.SOUTH);

        viewBooksBtn.addActionListener(e -> viewBooks());
        borrowBookBtn.addActionListener(e -> borrowBook());
        myBooksBtn.addActionListener(e -> viewMyBooks());
        returnBookBtn.addActionListener(e -> returnBook());

        root.add(header, BorderLayout.NORTH);
        root.add(content, BorderLayout.CENTER);

        add(root);
        setVisible(true);
    }

    private JButton createDashboardButton(
            String title,
            String description,
            Color buttonColor
    ) {
        JButton button = new JButton(
                "<html><center><b><font size='5'>" + title +
                "</font></b><br><font size='3'>" +
                description + "</font></center></html>"
        );

        button.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        button.setForeground(Color.WHITE);
        button.setBackground(buttonColor);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(buttonColor.darker(), 1),
                BorderFactory.createEmptyBorder(25, 15, 25, 15)
        ));

        return button;
    }

    // Find the logged-in student's ID
    private boolean loadUserId() {

        try {

            Connection conn = DBConnection.getConnection();

            PreparedStatement pst = conn.prepareStatement(
                    "SELECT id FROM users WHERE username=? AND role='student'"
            );

            pst.setString(1, username);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                userId = rs.getInt("id");
                return true;
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + ex.getMessage()
            );
        }

        return false;
    }

private void returnBook() {

    JFrame returnFrame = new JFrame(
            "Digital Library - Return Book"
    );

    returnFrame.setSize(1000, 580);
    returnFrame.setLocationRelativeTo(this);
    returnFrame.setDefaultCloseOperation(
            JFrame.DISPOSE_ON_CLOSE
    );
    returnFrame.setLayout(new BorderLayout());

    Color navy = new Color(20, 42, 74);
    Color lightBackground = new Color(245, 248, 252);
    Color green = new Color(16, 145, 112);

    // ================= HEADER =================

    JPanel headerPanel = new JPanel(
            new BorderLayout()
    );

    headerPanel.setBackground(navy);

    headerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    20, 25, 20, 25
            )
    );

    JLabel titleLabel = new JLabel(
            "Return a Book"
    );

    titleLabel.setForeground(Color.WHITE);

    titleLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    24
            )
    );

    JLabel subtitleLabel = new JLabel(
            "Select one of your borrowed books to return"
    );

    subtitleLabel.setForeground(
            new Color(215, 225, 240)
    );

    subtitleLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    13
            )
    );

    JPanel headingPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
    );

    headingPanel.setOpaque(false);

    headingPanel.add(titleLabel);
    headingPanel.add(subtitleLabel);

    headerPanel.add(
            headingPanel,
            BorderLayout.WEST
    );

    returnFrame.add(
            headerPanel,
            BorderLayout.NORTH
    );

    // ================= TABLE =================

    String[] columns = {
            "Record ID",
            "Book Title",
            "Borrow Date",
            "Due Date",
            "Status"
    };

    DefaultTableModel model =
            new DefaultTableModel(
                    columns,
                    0
            ) {

                @Override
                public boolean isCellEditable(
                        int row,
                        int column
                ) {
                    return false;
                }
            };

    JTable table = new JTable(model);

    table.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    13
            )
    );

    table.setRowHeight(34);

    table.setSelectionBackground(
            new Color(210, 225, 250)
    );

    table.setSelectionForeground(navy);

    table.getTableHeader().setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    13
            )
    );

    table.getTableHeader().setBackground(
            new Color(225, 233, 245)
    );

    table.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
    );

    int[] widths = {
            100, 300, 150, 150, 120
    };

    for (int i = 0;
         i < widths.length;
         i++) {

        table.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(
                        widths[i]
                );
    }

    JScrollPane scrollPane =
            new JScrollPane(table);

    JPanel centerPanel =
            new JPanel(
                    new BorderLayout()
            );

    centerPanel.setBackground(
            lightBackground
    );

    centerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    20, 25, 10, 25
            )
    );

    centerPanel.add(
            scrollPane,
            BorderLayout.CENTER
    );

    returnFrame.add(
            centerPanel,
            BorderLayout.CENTER
    );

    // ================= BOTTOM =================

    JPanel bottomPanel =
            new JPanel(
                    new BorderLayout()
            );

    bottomPanel.setBackground(
            lightBackground
    );

    bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    5, 25, 20, 25
            )
    );

    JLabel infoLabel = new JLabel(
            "Select a borrowed book and return it."
    );

    infoLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    12
            )
    );

    infoLabel.setForeground(
            new Color(100, 110, 125)
    );

    JButton returnButton =
            new JButton(
                    "Return Selected Book"
            );

    returnButton.setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    14
            )
    );

    returnButton.setBackground(green);

    returnButton.setForeground(Color.WHITE);

    returnButton.setFocusPainted(false);

    returnButton.setBorder(
            BorderFactory.createEmptyBorder(
                    12, 22, 12, 22
            )
    );

    bottomPanel.add(
            infoLabel,
            BorderLayout.WEST
    );

    bottomPanel.add(
            returnButton,
            BorderLayout.EAST
    );

    returnFrame.add(
            bottomPanel,
            BorderLayout.SOUTH
    );

    // ================= LOAD BORROWED BOOKS =================

    try {

        Connection conn =
                DBConnection.getConnection();

        String query =
                "SELECT br.id, b.title, " +
                "br.borrow_date, br.due_date, br.status " +
                "FROM borrow_records br " +
                "JOIN books b ON br.book_id = b.id " +
                "WHERE br.user_id=? " +
                "AND br.status='borrowed' " +
                "ORDER BY br.id ASC";

        PreparedStatement pst =
                conn.prepareStatement(query);

        pst.setInt(
                1,
                userId
        );

        ResultSet rs =
                pst.executeQuery();

        while (rs.next()) {

            Object[] row = {

                    rs.getInt("id"),

                    rs.getString("title"),

                    rs.getDate("borrow_date"),

                    rs.getDate("due_date"),

                    rs.getString("status")
            };

            model.addRow(row);
        }

        if (model.getRowCount() == 0) {

            infoLabel.setText(
                    "You currently have no books to return."
            );

            returnButton.setEnabled(false);

        } else {

            infoLabel.setText(
                    model.getRowCount()
                    + " borrowed book(s) available for return"
            );
        }

    } catch (SQLException ex) {

        ex.printStackTrace();

        JOptionPane.showMessageDialog(
                returnFrame,
                "Database error: "
                + ex.getMessage()
        );

        return;
    }

    // ================= RETURN ACTION =================

    returnButton.addActionListener(e -> {

        int selectedRow =
                table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    returnFrame,
                    "Please select a book first."
            );

            return;
        }

        int recordId =
                (int) model.getValueAt(
                        selectedRow,
                        0
                );

        String bookTitle =
                model.getValueAt(
                        selectedRow,
                        1
                ).toString();

        java.sql.Date dueDate =
                (java.sql.Date) model.getValueAt(
                        selectedRow,
                        3
                );

        java.sql.Date today =
                new java.sql.Date(
                        System.currentTimeMillis()
                );

        long difference =
                today.getTime()
                - dueDate.getTime();

        long daysLate =
                difference
                / (1000 * 60 * 60 * 24);

        double estimatedFine = 0;

        if (daysLate > 0) {
            estimatedFine =
                    daysLate * 5.0;
        }

        String fineMessage;

        if (estimatedFine > 0) {

            fineMessage =
                    "Late by "
                    + daysLate
                    + " day(s)\n"
                    + "Estimated Fine: ₹"
                    + estimatedFine;

        } else {

            fineMessage =
                    "No late fine will be charged.";
        }

        int confirm =
                JOptionPane.showConfirmDialog(
                        returnFrame,
                        "Return \"" +
                        bookTitle +
                        "\"?\n\n"
                        + fineMessage,
                        "Confirm Return",
                        JOptionPane.YES_NO_OPTION
                );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            Connection conn =
                    DBConnection.getConnection();

            conn.setAutoCommit(false);

            try {

                // Get current borrow record

                PreparedStatement getRecord =
                        conn.prepareStatement(
                                "SELECT book_id, due_date " +
                                "FROM borrow_records " +
                                "WHERE id=? " +
                                "AND user_id=? " +
                                "AND status='borrowed'"
                        );

                getRecord.setInt(
                        1,
                        recordId
                );

                getRecord.setInt(
                        2,
                        userId
                );

                ResultSet recordRs =
                        getRecord.executeQuery();

                if (!recordRs.next()) {

                    conn.rollback();

                    JOptionPane.showMessageDialog(
                            returnFrame,
                            "Borrowed record not found."
                    );

                    return;
                }

                int bookId =
                        recordRs.getInt(
                                "book_id"
                        );

                java.sql.Date actualDueDate =
                        recordRs.getDate(
                                "due_date"
                        );

                java.sql.Date returnDate =
                        new java.sql.Date(
                                System.currentTimeMillis()
                        );

                long lateDifference =
                        returnDate.getTime()
                        - actualDueDate.getTime();

                long actualDaysLate =
                        lateDifference
                        / (1000 * 60 * 60 * 24);

                double fine = 0;

                if (actualDaysLate > 0) {

                    fine =
                            actualDaysLate * 5.0;
                }

                // Update borrowing record

                PreparedStatement updateRecord =
                        conn.prepareStatement(
                                "UPDATE borrow_records SET " +
                                "return_date=?, " +
                                "status='returned', " +
                                "fine=? " +
                                "WHERE id=? " +
                                "AND status='borrowed'"
                        );

                updateRecord.setDate(
                        1,
                        returnDate
                );

                updateRecord.setDouble(
                        2,
                        fine
                );

                updateRecord.setInt(
                        3,
                        recordId
                );

                updateRecord.executeUpdate();

                // Increase available copies

                PreparedStatement updateBook =
                        conn.prepareStatement(
                                "UPDATE books SET " +
                                "available_copies = " +
                                "available_copies + 1 " +
                                "WHERE id=?"
                        );

                updateBook.setInt(
                        1,
                        bookId
                );

                updateBook.executeUpdate();

                conn.commit();

                JOptionPane.showMessageDialog(
                        returnFrame,
                        "Book returned successfully!\n\n"
                        + "Book: "
                        + bookTitle
                        + "\n"
                        + "Return Date: "
                        + returnDate
                        + "\n"
                        + "Fine: ₹"
                        + fine,
                        "Return Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                // Remove returned book from table

                model.removeRow(
                        selectedRow
                );

                if (model.getRowCount() == 0) {

                    infoLabel.setText(
                            "You currently have no books to return."
                    );

                    returnButton.setEnabled(false);

                } else {

                    infoLabel.setText(
                            model.getRowCount()
                            + " borrowed book(s) available for return"
                    );
                }

            } catch (SQLException ex) {

                conn.rollback();

                throw ex;

            } finally {

                conn.setAutoCommit(true);
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    returnFrame,
                    "Database error: "
                    + ex.getMessage()
            );
        }
    });

    returnFrame.setVisible(true);
}
    // Display all books
   private void viewBooks() {

    String[] columns = {
            "ID", "Title", "Author", "Publisher",
            "Year", "ISBN", "Total", "Available", "Category"
    };

    DefaultTableModel model = new DefaultTableModel(
            columns, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    JFrame booksFrame = new JFrame(
            "Digital Library - Browse Books"
    );

    booksFrame.setSize(1150, 620);
    booksFrame.setLocationRelativeTo(this);
    booksFrame.setDefaultCloseOperation(
            JFrame.DISPOSE_ON_CLOSE
    );
    booksFrame.setLayout(new BorderLayout());

    // ================= HEADER =================

    JPanel headerPanel = new JPanel(
            new BorderLayout(15, 10)
    );

    headerPanel.setBackground(
            new Color(20, 42, 74)
    );

    headerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    20, 25, 20, 25
            )
    );

    JLabel titleLabel = new JLabel(
            "Browse Library Books"
    );

    titleLabel.setForeground(Color.WHITE);

    titleLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    24
            )
    );

    headerPanel.add(
            titleLabel,
            BorderLayout.WEST
    );

    // ================= SEARCH =================

    JPanel searchPanel = new JPanel(
            new FlowLayout(
                    FlowLayout.RIGHT,
                    8,
                    0
            )
    );

    searchPanel.setOpaque(false);

    JTextField searchField = new JTextField();

    searchField.setPreferredSize(
            new Dimension(260, 38)
    );

    searchField.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    14
            )
    );

    JButton searchButton =
            new JButton("Search");

    JButton showAllButton =
            new JButton("Show All");

    searchButton.setBackground(
            new Color(37, 99, 235)
    );

    searchButton.setForeground(Color.WHITE);

    searchButton.setFocusPainted(false);

    showAllButton.setFocusPainted(false);

    searchPanel.add(searchField);
    searchPanel.add(searchButton);
    searchPanel.add(showAllButton);

    headerPanel.add(
            searchPanel,
            BorderLayout.EAST
    );

    booksFrame.add(
            headerPanel,
            BorderLayout.NORTH
    );

    // ================= TABLE =================

    JTable table = new JTable(model);

    table.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    13
            )
    );

    table.setRowHeight(30);

    table.setSelectionBackground(
            new Color(210, 225, 250)
    );

    table.setSelectionForeground(
            new Color(20, 42, 74)
    );

    table.getTableHeader().setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    13
            )
    );

    table.getTableHeader().setBackground(
            new Color(225, 233, 245)
    );

    table.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
    );

    int[] columnWidths = {
            45, 180, 140, 140, 60,
            110, 65, 80, 120
    };

    for (int i = 0;
         i < columnWidths.length;
         i++) {

        table.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(
                        columnWidths[i]
                );
    }

    JScrollPane scrollPane =
            new JScrollPane(table);

    scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
    );

    JPanel centerPanel = new JPanel(
            new BorderLayout()
    );

    centerPanel.setBackground(
            new Color(245, 248, 252)
    );

    centerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    20, 25, 10, 25
            )
    );

    centerPanel.add(
            scrollPane,
            BorderLayout.CENTER
    );

    booksFrame.add(
            centerPanel,
            BorderLayout.CENTER
    );

    // ================= FOOTER =================

    JLabel resultLabel = new JLabel(
            "Books available in the library"
    );

    resultLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    12
            )
    );

    resultLabel.setForeground(
            new Color(100, 110, 125)
    );

    resultLabel.setBorder(
            BorderFactory.createEmptyBorder(
                    5, 25, 15, 25
            )
    );

    booksFrame.add(
            resultLabel,
            BorderLayout.SOUTH
    );

    // ================= LOAD BOOKS =================

    Runnable loadBooks = () -> {

        model.setRowCount(0);

        String searchText =
                searchField.getText().trim();

        String query =
                "SELECT id, title, author, publisher, " +
                "year, isbn, total_copies, " +
                "available_copies, category " +
                "FROM books " +
                "WHERE title LIKE ? " +
                "OR author LIKE ? " +
                "OR category LIKE ? " +
                "ORDER BY title";

        try {

            Connection conn =
                    DBConnection.getConnection();

            PreparedStatement pst =
                    conn.prepareStatement(query);

            String searchPattern =
                    "%" + searchText + "%";

            pst.setString(
                    1,
                    searchPattern
            );

            pst.setString(
                    2,
                    searchPattern
            );

            pst.setString(
                    3,
                    searchPattern
            );

            ResultSet rs =
                    pst.executeQuery();

            while (rs.next()) {

                Object[] row = {

                        rs.getInt("id"),

                        rs.getString("title"),

                        rs.getString("author"),

                        rs.getString("publisher"),

                        rs.getInt("year"),

                        rs.getString("isbn"),

                        rs.getInt("total_copies"),

                        rs.getInt("available_copies"),

                        rs.getString("category")
                };

                model.addRow(row);
            }

            resultLabel.setText(
                    model.getRowCount()
                    + " book(s) found"
            );

            if (model.getRowCount() == 0) {

                resultLabel.setText(
                        "No books found"
                );
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    booksFrame,
                    "Database error: "
                    + ex.getMessage()
            );
        }
    };

    // ================= BUTTON ACTIONS =================

    searchButton.addActionListener(
            e -> loadBooks.run()
    );

    searchField.addActionListener(
            e -> loadBooks.run()
    );

    showAllButton.addActionListener(
            e -> {

                searchField.setText("");

                loadBooks.run();
            }
    );

    // Initial load

    loadBooks.run();

    booksFrame.setVisible(true);
}
    
    // Borrow a book for the logged-in student
private void borrowBook() {

    JFrame borrowFrame = new JFrame(
            "Digital Library - Borrow Book"
    );

    borrowFrame.setSize(1050, 620);
    borrowFrame.setLocationRelativeTo(this);
    borrowFrame.setDefaultCloseOperation(
            JFrame.DISPOSE_ON_CLOSE
    );
    borrowFrame.setLayout(new BorderLayout());

    Color navy = new Color(20, 42, 74);
    Color lightBackground = new Color(245, 248, 252);
    Color blue = new Color(37, 99, 235);

    // ================= HEADER =================

    JPanel headerPanel = new JPanel(
            new BorderLayout()
    );

    headerPanel.setBackground(navy);

    headerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    20, 25, 20, 25
            )
    );

    JLabel titleLabel = new JLabel(
            "Borrow a Book"
    );

    titleLabel.setForeground(Color.WHITE);

    titleLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    24
            )
    );

    JLabel subtitleLabel = new JLabel(
            "Select an available book from the library"
    );

    subtitleLabel.setForeground(
            new Color(215, 225, 240)
    );

    subtitleLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    13
            )
    );

    JPanel headingPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
    );

    headingPanel.setOpaque(false);

    headingPanel.add(titleLabel);
    headingPanel.add(subtitleLabel);

    headerPanel.add(
            headingPanel,
            BorderLayout.WEST
    );

    // ================= SEARCH =================

    JPanel searchPanel = new JPanel(
            new FlowLayout(
                    FlowLayout.RIGHT,
                    8,
                    0
            )
    );

    searchPanel.setOpaque(false);

    JTextField searchField = new JTextField();

    searchField.setPreferredSize(
            new Dimension(230, 36)
    );

    searchField.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    14
            )
    );

    JButton searchButton =
            new JButton("Search");

    JButton showAllButton =
            new JButton("Show All");

    searchButton.setBackground(blue);
    searchButton.setForeground(Color.WHITE);
    searchButton.setFocusPainted(false);

    showAllButton.setFocusPainted(false);

    searchPanel.add(searchField);
    searchPanel.add(searchButton);
    searchPanel.add(showAllButton);

    headerPanel.add(
            searchPanel,
            BorderLayout.EAST
    );

    borrowFrame.add(
            headerPanel,
            BorderLayout.NORTH
    );

    // ================= TABLE =================

    String[] columns = {
            "ID",
            "Title",
            "Author",
            "Publisher",
            "Year",
            "ISBN",
            "Available",
            "Category"
    };

    DefaultTableModel model =
            new DefaultTableModel(
                    columns,
                    0
            ) {

                @Override
                public boolean isCellEditable(
                        int row,
                        int column
                ) {
                    return false;
                }
            };

    JTable table = new JTable(model);

    table.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    13
            )
    );

    table.setRowHeight(32);

    table.setSelectionBackground(
            new Color(210, 225, 250)
    );

    table.setSelectionForeground(navy);

    table.getTableHeader().setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    13
            )
    );

    table.getTableHeader().setBackground(
            new Color(225, 233, 245)
    );

    table.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
    );

    int[] widths = {
            50, 190, 140, 140,
            60, 110, 80, 120
    };

    for (int i = 0;
         i < widths.length;
         i++) {

        table.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(
                        widths[i]
                );
    }

    JScrollPane scrollPane =
            new JScrollPane(table);

    JPanel centerPanel = new JPanel(
            new BorderLayout()
    );

    centerPanel.setBackground(
            lightBackground
    );

    centerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    20, 25, 10, 25
            )
    );

    centerPanel.add(
            scrollPane,
            BorderLayout.CENTER
    );

    borrowFrame.add(
            centerPanel,
            BorderLayout.CENTER
    );

    // ================= BOTTOM PANEL =================

    JPanel bottomPanel = new JPanel(
            new BorderLayout()
    );

    bottomPanel.setBackground(
            lightBackground
    );

    bottomPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    5, 25, 20, 25
            )
    );

    JLabel infoLabel = new JLabel(
            "Select a book and click Borrow Selected Book"
    );

    infoLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    12
            )
    );

    infoLabel.setForeground(
            new Color(100, 110, 125)
    );

    JButton borrowButton =
            new JButton(
                    "Borrow Selected Book"
            );

    borrowButton.setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    14
            )
    );

    borrowButton.setBackground(
            new Color(16, 145, 112)
    );

    borrowButton.setForeground(Color.WHITE);

    borrowButton.setFocusPainted(false);

    borrowButton.setBorder(
            BorderFactory.createEmptyBorder(
                    12, 22, 12, 22
            )
    );

    bottomPanel.add(
            infoLabel,
            BorderLayout.WEST
    );

    bottomPanel.add(
            borrowButton,
            BorderLayout.EAST
    );

    borrowFrame.add(
            bottomPanel,
            BorderLayout.SOUTH
    );

    // ================= LOAD BOOKS =================

    Runnable loadBooks = () -> {

        model.setRowCount(0);

        String searchText =
                searchField.getText().trim();

        String query =
                "SELECT id, title, author, publisher, " +
                "year, isbn, available_copies, category " +
                "FROM books " +
                "WHERE available_copies > 0 " +
                "AND (title LIKE ? " +
                "OR author LIKE ? " +
                "OR category LIKE ?) " +
                "ORDER BY id ASC";

        try {

            Connection conn =
                    DBConnection.getConnection();

            PreparedStatement pst =
                    conn.prepareStatement(query);

            String pattern =
                    "%" + searchText + "%";

            pst.setString(1, pattern);
            pst.setString(2, pattern);
            pst.setString(3, pattern);

            ResultSet rs =
                    pst.executeQuery();

            while (rs.next()) {

                Object[] row = {

                        rs.getInt("id"),

                        rs.getString("title"),

                        rs.getString("author"),

                        rs.getString("publisher"),

                        rs.getInt("year"),

                        rs.getString("isbn"),

                        rs.getInt("available_copies"),

                        rs.getString("category")
                };

                model.addRow(row);
            }

            infoLabel.setText(
                    model.getRowCount()
                    + " available book(s) found"
            );

        } catch (SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    borrowFrame,
                    "Database error: "
                    + ex.getMessage()
            );
        }
    };

    // ================= SEARCH ACTION =================

    searchButton.addActionListener(
            e -> loadBooks.run()
    );

    searchField.addActionListener(
            e -> loadBooks.run()
    );

    showAllButton.addActionListener(
            e -> {

                searchField.setText("");

                loadBooks.run();
            }
    );

    // ================= BORROW ACTION =================

    borrowButton.addActionListener(e -> {

        int selectedRow =
                table.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                    borrowFrame,
                    "Please select a book first."
            );

            return;
        }

        int bookId =
                (int) model.getValueAt(
                        selectedRow,
                        0
                );

        String bookTitle =
                model.getValueAt(
                        selectedRow,
                        1
                ).toString();

        int confirm =
                JOptionPane.showConfirmDialog(
                        borrowFrame,
                        "Borrow \"" +
                        bookTitle +
                        "\"?\n\n" +
                        "Borrow period: 7 days",
                        "Confirm Borrow",
                        JOptionPane.YES_NO_OPTION
                );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {

            Connection conn =
                    DBConnection.getConnection();

            // Check whether student already has this book

            PreparedStatement checkBorrow =
                    conn.prepareStatement(
                            "SELECT id FROM borrow_records " +
                            "WHERE user_id=? " +
                            "AND book_id=? " +
                            "AND status='borrowed'"
                    );

            checkBorrow.setInt(
                    1,
                    userId
            );

            checkBorrow.setInt(
                    2,
                    bookId
            );

            ResultSet borrowRs =
                    checkBorrow.executeQuery();

            if (borrowRs.next()) {

                JOptionPane.showMessageDialog(
                        borrowFrame,
                        "You have already borrowed this book."
                );

                return;
            }

            // Automatically calculate dates

            java.time.LocalDate borrowDate =
                    java.time.LocalDate.now();

            java.time.LocalDate dueDate =
                    borrowDate.plusDays(7);

            conn.setAutoCommit(false);

            try {

                // Insert borrowing record

                PreparedStatement insertBorrow =
                        conn.prepareStatement(
                                "INSERT INTO borrow_records " +
                                "(user_id, book_id, borrow_date, " +
                                "due_date, status, fine) " +
                                "VALUES (?, ?, ?, ?, 'borrowed', 0)"
                        );

                insertBorrow.setInt(
                        1,
                        userId
                );

                insertBorrow.setInt(
                        2,
                        bookId
                );

                insertBorrow.setDate(
                        3,
                        java.sql.Date.valueOf(
                                borrowDate
                        )
                );

                insertBorrow.setDate(
                        4,
                        java.sql.Date.valueOf(
                                dueDate
                        )
                );

                insertBorrow.executeUpdate();

                // Reduce available copies

                PreparedStatement updateBook =
                        conn.prepareStatement(
                                "UPDATE books SET " +
                                "available_copies = " +
                                "available_copies - 1 " +
                                "WHERE id=? " +
                                "AND available_copies > 0"
                        );

                updateBook.setInt(
                        1,
                        bookId
                );

                int updatedRows =
                        updateBook.executeUpdate();

                if (updatedRows == 0) {

                    conn.rollback();

                    JOptionPane.showMessageDialog(
                            borrowFrame,
                            "Book is no longer available."
                    );

                    return;
                }

                conn.commit();

                JOptionPane.showMessageDialog(
                        borrowFrame,
                        "Book borrowed successfully!\n\n" +
                        "Book: " + bookTitle + "\n" +
                        "Borrow Date: " +
                        borrowDate + "\n" +
                        "Due Date: " +
                        dueDate,
                        "Borrow Successful",
                        JOptionPane.INFORMATION_MESSAGE
                );

                loadBooks.run();

            } catch (SQLException ex) {

                conn.rollback();

                throw ex;

            } finally {

                conn.setAutoCommit(true);
            }

        } catch (SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    borrowFrame,
                    "Database error: "
                    + ex.getMessage()
            );
        }
    });

    // Initial load

    loadBooks.run();

    borrowFrame.setVisible(true);
}

    // Display books borrowed by the logged-in student
    private void viewMyBooks() {

    String[] columns = {
            "Record ID", "Book Title",
            "Borrow Date", "Due Date",
            "Return Date", "Status", "Fine"
    };

    DefaultTableModel model = new DefaultTableModel(
            columns, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    JFrame myBooksFrame = new JFrame(
            "Digital Library - My Borrowed Books"
    );

    myBooksFrame.setSize(1000, 600);
    myBooksFrame.setLocationRelativeTo(this);
    myBooksFrame.setDefaultCloseOperation(
            JFrame.DISPOSE_ON_CLOSE
    );
    myBooksFrame.setLayout(new BorderLayout());

    Color navy = new Color(20, 42, 74);
    Color lightBackground = new Color(245, 248, 252);
    

    // ================= HEADER =================

    JPanel headerPanel = new JPanel(
            new BorderLayout()
    );

    headerPanel.setBackground(navy);

    headerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    20, 25, 20, 25
            )
    );

    JLabel titleLabel = new JLabel(
            "My Borrowed Books"
    );

    titleLabel.setForeground(Color.WHITE);

    titleLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    24
            )
    );

    JLabel subtitleLabel = new JLabel(
            "View your borrowing history and current books"
    );

    subtitleLabel.setForeground(
            new Color(215, 225, 240)
    );

    subtitleLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    13
            )
    );

    JPanel headingPanel = new JPanel(
            new GridLayout(2, 1, 0, 5)
    );

    headingPanel.setOpaque(false);

    headingPanel.add(titleLabel);
    headingPanel.add(subtitleLabel);

    headerPanel.add(
            headingPanel,
            BorderLayout.WEST
    );

    myBooksFrame.add(
            headerPanel,
            BorderLayout.NORTH
    );

    // ================= TABLE =================

    JTable table = new JTable(model);

    table.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    13
            )
    );

    table.setRowHeight(32);

    table.setSelectionBackground(
            new Color(210, 225, 250)
    );

    table.setSelectionForeground(navy);

    table.getTableHeader().setFont(
            new Font(
                    "Segoe UI",
                    Font.BOLD,
                    13
            )
    );

    table.getTableHeader().setBackground(
            new Color(225, 233, 245)
    );

    table.setAutoResizeMode(
            JTable.AUTO_RESIZE_OFF
    );

    int[] widths = {
            80, 240, 120,
            120, 120, 100, 90
    };

    for (int i = 0; i < widths.length; i++) {

        table.getColumnModel()
                .getColumn(i)
                .setPreferredWidth(widths[i]);
    }

    JScrollPane scrollPane =
            new JScrollPane(table);

    scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
    );

    JPanel centerPanel = new JPanel(
            new BorderLayout()
    );

    centerPanel.setBackground(lightBackground);

    centerPanel.setBorder(
            BorderFactory.createEmptyBorder(
                    20, 25, 10, 25
            )
    );

    centerPanel.add(
            scrollPane,
            BorderLayout.CENTER
    );

    myBooksFrame.add(
            centerPanel,
            BorderLayout.CENTER
    );

    // ================= FOOTER =================

    JLabel footerLabel = new JLabel(
            "Loading your borrowing records..."
    );

    footerLabel.setFont(
            new Font(
                    "Segoe UI",
                    Font.PLAIN,
                    12
            )
    );

    footerLabel.setForeground(
            new Color(100, 110, 125)
    );

    footerLabel.setBorder(
            BorderFactory.createEmptyBorder(
                    5, 25, 15, 25
            )
    );

    myBooksFrame.add(
            footerLabel,
            BorderLayout.SOUTH
    );

    // ================= DATABASE =================

    try {

        Connection conn =
                DBConnection.getConnection();

        String query =
                "SELECT br.id, b.title, " +
                "br.borrow_date, br.due_date, " +
                "br.return_date, br.status, br.fine " +
                "FROM borrow_records br " +
                "JOIN books b ON br.book_id = b.id " +
                "WHERE br.user_id=? " +
                "ORDER BY br.id DESC";

        PreparedStatement pst =
                conn.prepareStatement(query);

        pst.setInt(1, userId);

        ResultSet rs =
                pst.executeQuery();

        while (rs.next()) {

            Object[] row = {

                    rs.getInt("id"),

                    rs.getString("title"),

                    rs.getDate("borrow_date"),

                    rs.getDate("due_date"),

                    rs.getDate("return_date"),

                    rs.getString("status"),

                    rs.getDouble("fine")
            };

            model.addRow(row);
        }

        if (model.getRowCount() == 0) {

            footerLabel.setText(
                    "You have no borrowing records yet."
            );

        } else {

            footerLabel.setText(
                    model.getRowCount()
                    + " borrowing record(s) found"
            );
        }

    } catch (SQLException ex) {

        ex.printStackTrace();

        footerLabel.setText(
                "Unable to load borrowing records."
        );

        JOptionPane.showMessageDialog(
                myBooksFrame,
                "Database error: "
                + ex.getMessage()
        );
    }

    myBooksFrame.setVisible(true);
}
// Temporary main method for testing
public static void main(String[] args) {
    new StudentDashboard("student1");
}
}