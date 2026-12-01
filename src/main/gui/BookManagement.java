package main.gui;

import main.db.DBConnection;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.sql.*;

public class BookManagement extends JFrame {
    private JTable bookTable;
    private DefaultTableModel model;
    private JButton refreshBtn, editBtn, deleteBtn, addBtn;
    private JTextField isbnField, titleField, authorField, publisherField, yearField, totalField, categoryField;
    private final Color NAVY = new Color(20, 45, 78);
    private final Color BLUE = new Color(37, 99, 235);
    private final Color LIGHT = new Color(245, 247, 251);

    public BookManagement() {
        setTitle("Digital Library | Book Management");
        setSize(1150, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(LIGHT);

        JLabel heading = new JLabel("Book Management");
        heading.setFont(new Font("Segoe UI", Font.BOLD, 26));
        heading.setForeground(Color.WHITE);
        heading.setBorder(BorderFactory.createEmptyBorder(18, 25, 18, 10));
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(NAVY);
        header.add(heading, BorderLayout.WEST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabs.addTab("Add Book", createAddPanel());
        tabs.addTab("View Books", createViewPanel());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        loadBooks();
        setVisible(true);
    }

    private JPanel createAddPanel() {
        JPanel outer = new JPanel(new GridBagLayout());
        outer.setBackground(LIGHT);
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 235)),
                BorderFactory.createEmptyBorder(25, 35, 25, 35)));

        isbnField = new JTextField(20); titleField = new JTextField(20);
        authorField = new JTextField(20); publisherField = new JTextField(20);
        yearField = new JTextField(20); totalField = new JTextField(20); categoryField = new JTextField(20);
        JTextField[] fields = {isbnField, titleField, authorField, publisherField, yearField, totalField, categoryField};
        String[] labels = {"ISBN", "Title *", "Author", "Publisher", "Year", "Total Copies", "Category"};
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8); g.fill = GridBagConstraints.HORIZONTAL;

        for (int i = 0; i < labels.length; i++) {
            g.gridx = 0; g.gridy = i; g.weightx = 0;
            JLabel label = new JLabel(labels[i]); label.setFont(new Font("Segoe UI", Font.BOLD, 14));
            form.add(label, g);
            g.gridx = 1; g.weightx = 1;
            fields[i].setFont(new Font("Segoe UI", Font.PLAIN, 14));
            form.add(fields[i], g);
        }

        addBtn = styledButton("Add Book", BLUE);
        addBtn.addActionListener(e -> addBook());
        g.gridx = 0; g.gridy = labels.length; g.gridwidth = 2; g.weightx = 0;
        form.add(addBtn, g);
        outer.add(form);
        return outer;
    }

    private JPanel createViewPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBackground(LIGHT);
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[] columns = {"ID", "ISBN", "Title", "Author", "Publisher", "Year", "Total", "Available", "Category", "Added At"};
        model = new DefaultTableModel(columns, 0) { public boolean isCellEditable(int r, int c) { return false; } };
        bookTable = new JTable(model);
        bookTable.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        bookTable.setRowHeight(28);
        bookTable.setSelectionBackground(new Color(219, 234, 254));
        bookTable.setSelectionForeground(Color.BLACK);
        bookTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        JTableHeader tableHeader = bookTable.getTableHeader();
        tableHeader.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tableHeader.setBackground(NAVY); tableHeader.setForeground(Color.WHITE);
        tableHeader.setPreferredSize(new Dimension(0, 32));

        int[] widths = {45, 100, 180, 140, 140, 65, 70, 80, 110, 160};
        for (int i = 0; i < widths.length; i++) bookTable.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        panel.add(new JScrollPane(bookTable), BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        buttons.setBackground(LIGHT);
        editBtn = styledButton("Edit Book", new Color(14, 116, 144));
        deleteBtn = styledButton("Delete Book", new Color(220, 38, 38));
        refreshBtn = styledButton("Refresh", NAVY);
        editBtn.addActionListener(e -> editBook()); deleteBtn.addActionListener(e -> deleteBook()); refreshBtn.addActionListener(e -> loadBooks());
        buttons.add(editBtn); buttons.add(deleteBtn); buttons.add(refreshBtn);
        panel.add(buttons, BorderLayout.SOUTH);
        return panel;
    }

    private JButton styledButton(String text, Color color) {
        JButton b = new JButton(text); b.setBackground(color); b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 13)); b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18)); return b;
    }

    private void addBook() {
        String title = titleField.getText().trim();
        if (title.isEmpty()) { JOptionPane.showMessageDialog(this, "Title is required."); return; }
        try (Connection conn = DBConnection.getConnection(); PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO books (isbn,title,author,publisher,year,total_copies,available_copies,category) VALUES (?,?,?,?,?,?,?,?)")) {
            int year = yearField.getText().trim().isEmpty() ? 0 : Integer.parseInt(yearField.getText().trim());
            int total = totalField.getText().trim().isEmpty() ? 1 : Integer.parseInt(totalField.getText().trim());
            if (total <= 0) throw new NumberFormatException();
            pst.setString(1, isbnField.getText().trim()); pst.setString(2, title); pst.setString(3, authorField.getText().trim());
            pst.setString(4, publisherField.getText().trim()); pst.setInt(5, year); pst.setInt(6, total); pst.setInt(7, total); pst.setString(8, categoryField.getText().trim());
            pst.executeUpdate(); JOptionPane.showMessageDialog(this, "Book added successfully!"); clearFields(); loadBooks();
        } catch (NumberFormatException e) { JOptionPane.showMessageDialog(this, "Year and Total Copies must be valid positive numbers."); }
        catch (SQLException e) { JOptionPane.showMessageDialog(this, "Error adding book: " + e.getMessage()); }
    }

    private void editBook() {
        int row = bookTable.getSelectedRow(); if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a book."); return; }
        int id = (int) model.getValueAt(row, 0);
        JTextField isbn = new JTextField(String.valueOf(model.getValueAt(row, 1))), title = new JTextField(String.valueOf(model.getValueAt(row, 2)));
        JTextField author = new JTextField(String.valueOf(model.getValueAt(row, 3))), publisher = new JTextField(String.valueOf(model.getValueAt(row, 4)));
        JTextField year = new JTextField(String.valueOf(model.getValueAt(row, 5))), total = new JTextField(String.valueOf(model.getValueAt(row, 6)));
        JTextField category = new JTextField(String.valueOf(model.getValueAt(row, 8)));
        JPanel p = new JPanel(new GridLayout(0, 2, 8, 8));
        String[] names = {"ISBN", "Title", "Author", "Publisher", "Year", "Total Copies", "Category"}; JTextField[] fs = {isbn,title,author,publisher,year,total,category};
        for (int i=0;i<names.length;i++){p.add(new JLabel(names[i]+":"));p.add(fs[i]);}
        if (JOptionPane.showConfirmDialog(this,p,"Edit Book",JOptionPane.OK_CANCEL_OPTION)!=JOptionPane.OK_OPTION)return;
        try (Connection conn=DBConnection.getConnection(); PreparedStatement count=conn.prepareStatement("SELECT COUNT(*) FROM borrow_records WHERE book_id=? AND status='borrowed'")) {
            int newYear=Integer.parseInt(year.getText().trim()), newTotal=Integer.parseInt(total.getText().trim());
            count.setInt(1,id); ResultSet rs=count.executeQuery(); rs.next(); int borrowed=rs.getInt(1);
            if(title.getText().trim().isEmpty()||newTotal<=0||newTotal<borrowed){JOptionPane.showMessageDialog(this,"Invalid title/total. Total cannot be below borrowed copies.");return;}
            try(PreparedStatement pst=conn.prepareStatement("UPDATE books SET isbn=?,title=?,author=?,publisher=?,year=?,total_copies=?,available_copies=?,category=? WHERE id=?")){
                pst.setString(1,isbn.getText().trim());pst.setString(2,title.getText().trim());pst.setString(3,author.getText().trim());pst.setString(4,publisher.getText().trim());pst.setInt(5,newYear);pst.setInt(6,newTotal);pst.setInt(7,newTotal-borrowed);pst.setString(8,category.getText().trim());pst.setInt(9,id);pst.executeUpdate();
            } JOptionPane.showMessageDialog(this,"Book updated successfully!");loadBooks();
        } catch(Exception e){JOptionPane.showMessageDialog(this,"Error updating book: "+e.getMessage());}
    }

    private void deleteBook() {
        int row=bookTable.getSelectedRow();if(row==-1){JOptionPane.showMessageDialog(this,"Please select a book.");return;}
        int id=(int)model.getValueAt(row,0);String title=String.valueOf(model.getValueAt(row,2));
        if(JOptionPane.showConfirmDialog(this,"Delete '"+title+"'?","Confirm Delete",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;
        try(Connection conn=DBConnection.getConnection();PreparedStatement check=conn.prepareStatement("SELECT COUNT(*) FROM borrow_records WHERE book_id=?")){check.setInt(1,id);ResultSet rs=check.executeQuery();rs.next();if(rs.getInt(1)>0){JOptionPane.showMessageDialog(this,"This book cannot be deleted because it has borrowing history.");return;}try(PreparedStatement del=conn.prepareStatement("DELETE FROM books WHERE id=?")){del.setInt(1,id);del.executeUpdate();}JOptionPane.showMessageDialog(this,"Book deleted successfully!");loadBooks();}
        catch(SQLException e){JOptionPane.showMessageDialog(this,"Error deleting book: "+e.getMessage());}
    }

    private void clearFields(){isbnField.setText("");titleField.setText("");authorField.setText("");publisherField.setText("");yearField.setText("");totalField.setText("");categoryField.setText("");}
    private void loadBooks(){if(model==null)return;try(Connection conn=DBConnection.getConnection();Statement st=conn.createStatement();ResultSet rs=st.executeQuery("SELECT * FROM books")){model.setRowCount(0);while(rs.next())model.addRow(new Object[]{rs.getInt("id"),rs.getString("isbn"),rs.getString("title"),rs.getString("author"),rs.getString("publisher"),rs.getInt("year"),rs.getInt("total_copies"),rs.getInt("available_copies"),rs.getString("category"),rs.getTimestamp("added_at")});}catch(SQLException e){JOptionPane.showMessageDialog(this,"Error loading books: "+e.getMessage());}}
    public static void main(String[] args){SwingUtilities.invokeLater(BookManagement::new);}
}
