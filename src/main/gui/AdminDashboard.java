
package main.gui;

import main.db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private final Color NAVY = new Color(12, 43, 105);
    private final Color BLUE = new Color(45, 125, 245);
    private final Color LIGHT_BG = new Color(245, 247, 252);

    private JLabel booksCountLabel;
    private JLabel usersCountLabel;
    private JLabel borrowedCountLabel;

    public AdminDashboard() {

        setTitle("Digital Library - Admin Dashboard");
        setSize(1050, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= HEADER =================

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(NAVY);
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(22, 30, 22, 30)
        );

        JLabel titleLabel = new JLabel(
                "Digital Library Dashboard"
        );

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 28)
        );

        titleLabel.setForeground(Color.WHITE);

        JLabel adminLabel = new JLabel(
                "Administrator Panel"
        );

        adminLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        adminLabel.setForeground(
                new Color(210, 225, 255)
        );

        JPanel headingPanel = new JPanel(
                new GridLayout(2, 1, 0, 5)
        );

        headingPanel.setOpaque(false);
        headingPanel.add(titleLabel);
        headingPanel.add(adminLabel);

        headerPanel.add(headingPanel, BorderLayout.WEST);

        JButton logoutBtn = createButton(
                "Logout",
                new Color(210, 65, 75)
        );

        logoutBtn.setPreferredSize(
                new Dimension(110, 38)
        );

        logoutBtn.addActionListener(e -> logout());

        headerPanel.add(logoutBtn, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);

        // ================= MAIN CONTENT =================

        JPanel mainPanel = new JPanel(new BorderLayout(20, 20));
        mainPanel.setBackground(LIGHT_BG);
        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 30, 25, 30)
        );

        // Statistics cards
        JPanel statsPanel = new JPanel(
                new GridLayout(1, 3, 18, 0)
        );

        statsPanel.setBackground(LIGHT_BG);

        JPanel booksCard = createStatCard(
                "Total Books",
                new Color(45, 125, 245)
        );

        JPanel usersCard = createStatCard(
                "Total Users",
                new Color(111, 78, 180)
        );

        JPanel borrowedCard = createStatCard(
                "Borrowed Books",
                new Color(230, 140, 35)
        );

        booksCountLabel = getCountLabel(booksCard);
        usersCountLabel = getCountLabel(usersCard);
        borrowedCountLabel = getCountLabel(borrowedCard);

        statsPanel.add(booksCard);
        statsPanel.add(usersCard);
        statsPanel.add(borrowedCard);

        mainPanel.add(statsPanel, BorderLayout.NORTH);

        // ================= ACTION BUTTONS =================

        JPanel actionsPanel = new JPanel(
                new GridLayout(2, 2, 18, 18)
        );

        actionsPanel.setBackground(LIGHT_BG);

        JButton addUserBtn = createButton(
                "Manage Users",
                BLUE
        );

        addUserBtn.addActionListener(
                e -> new UserManagement()
        );

        JButton addAdminBtn = createButton(
                "Manage Admins",
                new Color(111, 78, 180)
        );

        addAdminBtn.addActionListener(
                e -> new AdminManagement()
        );

        JButton addBookBtn = createButton(
                "Manage Books",
                new Color(0, 150, 136)
        );

        addBookBtn.addActionListener(
                e -> new BookManagement()
        );

        JButton viewRecordsBtn = createButton(
                "Borrow Records",
                new Color(230, 140, 35)
        );

        viewRecordsBtn.addActionListener(
                e -> viewBorrowRecords()
        );

        actionsPanel.add(addUserBtn);
        actionsPanel.add(addAdminBtn);
        actionsPanel.add(addBookBtn);
        actionsPanel.add(viewRecordsBtn);

        mainPanel.add(actionsPanel, BorderLayout.CENTER);

        // ================= BOTTOM =================

        JPanel bottomPanel = new JPanel(
                new BorderLayout()
        );

        bottomPanel.setBackground(LIGHT_BG);

        JLabel welcomeLabel = new JLabel(
                "Manage your library efficiently"
        );

        welcomeLabel.setFont(
                new Font("Arial", Font.ITALIC, 14)
        );

        welcomeLabel.setForeground(
                new Color(90, 100, 115)
        );

        JButton refreshBtn = createButton(
                "Refresh Statistics",
                new Color(70, 90, 115)
        );

        refreshBtn.setPreferredSize(
                new Dimension(170, 38)
        );

        refreshBtn.addActionListener(
                e -> loadStatistics()
        );

        bottomPanel.add(welcomeLabel, BorderLayout.WEST);
        bottomPanel.add(refreshBtn, BorderLayout.EAST);

        mainPanel.add(bottomPanel, BorderLayout.SOUTH);

        add(mainPanel, BorderLayout.CENTER);

        loadStatistics();

        setVisible(true);
    }

    // ================= STATISTICS CARD =================

    private JPanel createStatCard(
            String title,
            Color color
    ) {

        JPanel card = new JPanel(
                new BorderLayout(5, 5)
        );

        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(220, 225, 235)
                        ),
                        BorderFactory.createEmptyBorder(
                                15, 20, 15, 20
                        )
                )
        );

        JLabel titleLabel = new JLabel(
                title,
                SwingConstants.CENTER
        );

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 15)
        );

        titleLabel.setForeground(color);

        JLabel countLabel = new JLabel(
                "0",
                SwingConstants.CENTER
        );

        countLabel.setFont(
                new Font("Arial", Font.BOLD, 32)
        );

        countLabel.setForeground(NAVY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(countLabel, BorderLayout.CENTER);

        return card;
    }

    private JLabel getCountLabel(JPanel card) {

        Component component = card.getComponent(
                card.getComponentCount() - 1
        );

        return (JLabel) component;
    }

    // ================= LOAD STATISTICS =================

    private void loadStatistics() {

        try {

            Connection conn =
                    DBConnection.getConnection();

            Statement stmt = conn.createStatement();

            ResultSet booksRs = stmt.executeQuery(
                    "SELECT COUNT(*) AS total FROM books"
            );

            if (booksRs.next()) {
                booksCountLabel.setText(
                        String.valueOf(
                                booksRs.getInt("total")
                        )
                );
            }

            ResultSet usersRs = stmt.executeQuery(
                    "SELECT COUNT(*) AS total FROM users"
            );

            if (usersRs.next()) {
                usersCountLabel.setText(
                        String.valueOf(
                                usersRs.getInt("total")
                        )
                );
            }

            ResultSet borrowedRs = stmt.executeQuery(
                    "SELECT COUNT(*) AS total " +
                    "FROM borrow_records " +
                    "WHERE status = 'borrowed'"
            );

            if (borrowedRs.next()) {
                borrowedCountLabel.setText(
                        String.valueOf(
                                borrowedRs.getInt("total")
                        )
                );
            }

            booksRs.close();
            usersRs.close();
            borrowedRs.close();
            stmt.close();

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading statistics: "
                            + e.getMessage()
            );
        }
    }

    // ================= BUTTON DESIGN =================

    private JButton createButton(
            String text,
            Color backgroundColor
    ) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(
                new Dimension(220, 60)
        );

        return button;
    }

    // ================= LOGOUT =================

    private void logout() {

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            dispose();
            new AdminLogin();
        }
    }

    // ================= BORROW RECORDS =================

    private void viewBorrowRecords() {

        String[] columns = {
                "Record ID",
                "Student",
                "Book",
                "ISBN",
                "Borrow Date",
                "Due Date",
                "Return Date",
                "Status",
                "Fine"
        };

        DefaultTableModel model =
                new DefaultTableModel(columns, 0) {

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {
                        return false;
                    }
                };

        try {

            Connection conn =
                    DBConnection.getConnection();

            String query =
                    "SELECT br.id, u.username, b.title, b.isbn, " +
                    "br.borrow_date, br.due_date, " +
                    "br.return_date, br.status, br.fine " +
                    "FROM borrow_records br " +
                    "JOIN users u ON br.user_id = u.id " +
                    "JOIN books b ON br.book_id = b.id " +
                    "ORDER BY br.id DESC";

            PreparedStatement pst =
                    conn.prepareStatement(query);

            ResultSet rs = pst.executeQuery();

            while (rs.next()) {

                Object[] row = {

                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("title"),
                        rs.getString("isbn"),
                        rs.getDate("borrow_date"),
                        rs.getDate("due_date"),
                        rs.getDate("return_date"),
                        rs.getString("status"),
                        rs.getDouble("fine")
                };

                model.addRow(row);
            }

            JTable table = new JTable(model);

            table.setRowHeight(28);

            table.setFont(
                    new Font("Arial", Font.PLAIN, 13)
            );

            table.getTableHeader().setFont(
                    new Font("Arial", Font.BOLD, 13)
            );

            table.getTableHeader().setBackground(NAVY);
            table.getTableHeader().setForeground(Color.WHITE);

            table.setAutoResizeMode(
                    JTable.AUTO_RESIZE_OFF
            );

            JScrollPane scrollPane =
                    new JScrollPane(table);

            JFrame recordsFrame =
                    new JFrame("All Borrow Records");

            recordsFrame.setSize(1100, 450);
            recordsFrame.setLocationRelativeTo(this);
            recordsFrame.add(scrollPane);
            recordsFrame.setVisible(true);

        } catch (SQLException ex) {

            ex.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + ex.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                AdminDashboard::new
        );
    }
}