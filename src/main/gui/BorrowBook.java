package main.gui;

import main.db.DBConnection;
import main.util.Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class BorrowBook extends JFrame {
    public BorrowBook() {
        setTitle("Borrow Book");
        setSize(400,300);
        setLocationRelativeTo(null);
        setLayout(new GridLayout(5,2,10,10));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JComboBox<String> userBox = new JComboBox<>();
        JComboBox<String> bookBox = new JComboBox<>();
        JTextField borrowDateField = new JTextField("YYYY-MM-DD");
        JTextField dueDateField = new JTextField("YYYY-MM-DD");
        JButton submitBtn = new JButton("Borrow");

        // Load users and books
        try {
            Connection conn = DBConnection.getConnection();
            ResultSet rs = conn.createStatement().executeQuery(
                    "SELECT id,username FROM users WHERE role='student'"
            );
            while(rs.next()){
                userBox.addItem(rs.getInt("id")+"-"+rs.getString("username"));
            }

            rs = conn.createStatement().executeQuery(
                    "SELECT id,title,available_copies FROM books WHERE available_copies>0"
            );
            while(rs.next()){
                bookBox.addItem(rs.getInt("id")+"-"+rs.getString("title"));
            }
        } catch(SQLException e){
            e.printStackTrace();
            Utilities.showError(this, "Error loading users/books: " + e.getMessage());
        }

        add(new JLabel("User:")); add(userBox);
        add(new JLabel("Book:")); add(bookBox);
        add(new JLabel("Borrow Date:")); add(borrowDateField);
        add(new JLabel("Due Date:")); add(dueDateField);
        add(new JLabel("")); add(submitBtn);

        submitBtn.addActionListener(e -> {
            try {
                String borrowDateStr = borrowDateField.getText().trim();
                String dueDateStr = dueDateField.getText().trim();

                if(Utilities.isEmpty(borrowDateStr) || !Utilities.isValidDate(borrowDateStr)){
                    Utilities.showError(this, "Enter a valid borrow date (YYYY-MM-DD)");
                    return;
                }

                if(Utilities.isEmpty(dueDateStr) || !Utilities.isValidDate(dueDateStr)){
                    Utilities.showError(this, "Enter a valid due date (YYYY-MM-DD)");
                    return;
                }

                String userId = ((String)userBox.getSelectedItem()).split("-")[0];
                String bookId = ((String)bookBox.getSelectedItem()).split("-")[0];

                Connection conn = DBConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(
                        "INSERT INTO borrow_records (user_id,book_id,borrow_date,due_date) VALUES (?,?,?,?)"
                );
                pst.setInt(1, Integer.parseInt(userId));
                pst.setInt(2, Integer.parseInt(bookId));
                pst.setDate(3, Utilities.toSqlDate(borrowDateStr));
                pst.setDate(4, Utilities.toSqlDate(dueDateStr));
                pst.executeUpdate();

                pst = conn.prepareStatement("UPDATE books SET available_copies=available_copies-1 WHERE id=?");
                pst.setInt(1, Integer.parseInt(bookId));
                pst.executeUpdate();

                Utilities.showInfo(this, "Book borrowed successfully!");
                this.dispose();
            } catch(SQLException ex){
                ex.printStackTrace();
                Utilities.showError(this, "Database error: " + ex.getMessage());
            } catch(Exception ex){
                ex.printStackTrace();
                Utilities.showError(this, "Error: " + ex.getMessage());
            }
        });

        setVisible(true);
    }
}
