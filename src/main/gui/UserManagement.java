
package main.gui;

import main.db.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class UserManagement extends JFrame {

    JTable usersTable;
    DefaultTableModel usersModel;

    JTextField usernameField;
    JPasswordField passwordField;
    JComboBox<String> roleCombo;
    JButton addUserBtn;

    private final Color NAVY = new Color(12, 43, 105);
    private final Color BLUE = new Color(45, 125, 245);
    private final Color LIGHT_BG = new Color(245, 247, 252);

    public UserManagement() {

        setTitle("User Management - Digital Library");
        setSize(900, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        JTabbedPane tabbedPane = new JTabbedPane();

        // ================= ADD USER TAB =================

        JPanel addUserPanel = new JPanel(new BorderLayout());
        addUserPanel.setBackground(LIGHT_BG);
        addUserPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 70, 30, 70)
        );

        JLabel heading = new JLabel(
                "Create New User",
                SwingConstants.CENTER
        );

        heading.setFont(
                new Font("Arial", Font.BOLD, 25)
        );
        heading.setForeground(NAVY);

        addUserPanel.add(heading, BorderLayout.NORTH);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(LIGHT_BG);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(8, 8, 8, 8);

        usernameField = new JTextField();
        passwordField = new JPasswordField();
        

        roleCombo = new JComboBox<>(
                new String[]{"student", "admin"}
        );

        addFormRow(formPanel, gbc, 0, "Username:", usernameField);
        addFormRow(formPanel, gbc, 1, "Password:", passwordField);
        addFormRow(formPanel, gbc, 2, "Role:", roleCombo);

        addUserPanel.add(formPanel, BorderLayout.CENTER);

        addUserBtn = createButton("Add User", BLUE);
        addUserBtn.addActionListener(e -> addUser());

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.add(addUserBtn);

        addUserPanel.add(buttonPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("Add User", addUserPanel);

        // ================= VIEW USERS TAB =================

        JPanel viewUsersPanel = new JPanel(new BorderLayout(10, 10));
        viewUsersPanel.setBackground(LIGHT_BG);
        viewUsersPanel.setBorder(
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        );

        String[] columns = {
                "ID", "Username", "Role"
        };

        usersModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        usersTable = new JTable(usersModel);
        usersTable.setRowHeight(28);
        usersTable.setFont(
                new Font("Arial", Font.PLAIN, 13)
        );

        usersTable.getTableHeader().setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        usersTable.getTableHeader().setBackground(NAVY);
        usersTable.getTableHeader().setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(usersTable);
        viewUsersPanel.add(scrollPane, BorderLayout.CENTER);

        // Filter panel
        JPanel filterPanel = new JPanel(
                new FlowLayout(FlowLayout.LEFT, 10, 5)
        );
        filterPanel.setBackground(LIGHT_BG);

        JLabel filterLabel = new JLabel("Filter by Role:");

        JComboBox<String> filterCombo = new JComboBox<>(
                new String[]{"All", "student", "admin"}
        );

        JButton filterBtn = createButton(
                "Filter",
                BLUE
        );

        JButton refreshBtn = createButton(
                "Refresh",
                new Color(0, 150, 136)
        );

        filterBtn.addActionListener(
                e -> loadUsers(
                        filterCombo.getSelectedItem().toString()
                )
        );

        refreshBtn.addActionListener(
                e -> {
                    filterCombo.setSelectedItem("All");
                    loadUsers("All");
                }
        );

        filterPanel.add(filterLabel);
        filterPanel.add(filterCombo);
        filterPanel.add(filterBtn);
        filterPanel.add(refreshBtn);

        viewUsersPanel.add(filterPanel, BorderLayout.SOUTH);

        tabbedPane.addTab("View Users", viewUsersPanel);

        add(tabbedPane, BorderLayout.CENTER);

        // Initial load
        loadUsers("All");

        setVisible(true);
    }

    // ================= FORM ROW =================

    private void addFormRow(
            JPanel panel,
            GridBagConstraints gbc,
            int row,
            String labelText,
            JComponent component
    ) {

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;

        JLabel label = new JLabel(labelText);
        label.setFont(
                new Font("Arial", Font.BOLD, 14)
        );

        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;

        component.setPreferredSize(
                new Dimension(250, 35)
        );

        panel.add(component, gbc);
    }

    // ================= BUTTON DESIGN =================

    private JButton createButton(
            String text,
            Color backgroundColor
    ) {

        JButton button = new JButton(text);

        button.setFont(
                new Font("Arial", Font.BOLD, 13)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(backgroundColor);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );

        button.setPreferredSize(
                new Dimension(130, 38)
        );

        return button;
    }

    // ================= ADD USER =================

    private void addUser() {

        String username = usernameField.getText().trim();

        String password = String.valueOf(
                passwordField.getPassword()
        );

        

        String role = roleCombo.getSelectedItem().toString();

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Username and Password are required."
            );

            return;
        }

        try {

            Connection conn = DBConnection.getConnection();

            String query =
                    "INSERT INTO users " +
                    "(username, password, role) " +
                    "VALUES (?, ?, ?, ?)";

            PreparedStatement pst =
                    conn.prepareStatement(query);

            pst.setString(1, username);
            pst.setString(2, password);
            pst.setString(3, role);
    

            pst.executeUpdate();

            JOptionPane.showMessageDialog(
                    this,
                    "User added successfully!"
            );

            usernameField.setText("");
            passwordField.setText("");
            roleCombo.setSelectedIndex(0);

            loadUsers("All");

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Error adding user: " + e.getMessage()
            );
        }
    }

    // ================= LOAD USERS =================

    private void loadUsers(String filterRole) {

        usersModel.setRowCount(0);

        String query =
                "SELECT id, username, role " +
                "FROM users";

        if (!filterRole.equals("All")) {
            query += " WHERE role = ?";
        }

        query += " ORDER BY id DESC";

        try (
                Connection conn = DBConnection.getConnection();
                PreparedStatement pst = conn.prepareStatement(query)
        ) {

            if (!filterRole.equals("All")) {
                pst.setString(1, filterRole);
            }

            try (ResultSet rs = pst.executeQuery()) {

                while (rs.next()) {

                    Object[] row = {

                            rs.getInt("id"),
                            rs.getString("username"),
                
                            rs.getString("role"),
                            
                    };

                    usersModel.addRow(row);
                }
            }

        } catch (SQLException e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading users:\n" + e.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                UserManagement::new
        );
    }
}