package main.gui;

import main.db.DBConnection;
import main.util.Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReturnBook extends JFrame {

    public ReturnBook() {
        setTitle("Return Book");
        setSize(400, 250);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(3, 2, 10, 10));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JComboBox<String> borrowBox = new JComboBox<>();
        JButton returnBtn = new JButton("Return");

        // Load borrowed books
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT br.id, u.username, b.title " +
                            "FROM borrow_records br " +
                            "JOIN users u ON br.user_id = u.id " +
                            "JOIN books b ON br.book_id = b.id " +
                            "WHERE br.status='borrowed'"
            );
            while (rs.next()) {
                borrowBox.addItem(rs.getInt("id") + "-" + rs.getString("username") + "-" + rs.getString("title"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            Utilities.showError(this, "Error loading borrowed books: " + e.getMessage());
        }

        add(new JLabel("Select Borrowed Book:")); add(borrowBox);
        add(new JLabel("")); add(returnBtn);

        returnBtn.addActionListener(e -> {
            if (borrowBox.getItemCount() == 0) {
                Utilities.showError(this, "No borrowed books available.");
                return;
            }

            try {
                String selected = (String) borrowBox.getSelectedItem();
                int recordId = Integer.parseInt(selected.split("-")[0]);

                Connection conn = DBConnection.getConnection();

                // Fetch due_date to calculate fine
                PreparedStatement pst = conn.prepareStatement(
                        "SELECT due_date FROM borrow_records WHERE id=?"
                );
                pst.setInt(1, recordId);
                ResultSet rs = pst.executeQuery();

                double fine = 0;
                if (rs.next()) {
                    java.sql.Date dueDate = rs.getDate("due_date");
                    java.sql.Date returnDate = new java.sql.Date(System.currentTimeMillis());

                    long diff = returnDate.getTime() - dueDate.getTime();
                    long daysLate = diff / (1000 * 60 * 60 * 24);
                    if (daysLate > 0) {
                        fine = daysLate * 5.0; // Example: 5 units per day late
                    }
                }

                // Update borrow_records: status, return_date, fine
                pst = conn.prepareStatement(
                        "UPDATE borrow_records SET status='returned', return_date=CURDATE(), fine=? WHERE id=?"
                );
                pst.setDouble(1, fine);
                pst.setInt(2, recordId);
                pst.executeUpdate();

                // Update books available_copies
                pst = conn.prepareStatement(
                        "UPDATE books b JOIN borrow_records br ON b.id = br.book_id " +
                                "SET b.available_copies = b.available_copies + 1 " +
                                "WHERE br.id=?"
                );
                pst.setInt(1, recordId);
                pst.executeUpdate();

                Utilities.showInfo(this, "Book returned successfully! Fine: " + fine);
                this.dispose();

            } catch (SQLException ex) {
                ex.printStackTrace();
                Utilities.showError(this, "Database error: " + ex.getMessage());
            } catch (Exception ex) {
                ex.printStackTrace();
                Utilities.showError(this, "Error: " + ex.getMessage());
            }
        });

        setVisible(true);
    }

    public static void main(String[] args) {
        new ReturnBook();
    }
}
