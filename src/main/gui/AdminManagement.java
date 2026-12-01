
package main.gui;

import main.db.DBConnection;
import main.util.Utilities;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AdminManagement extends JFrame {

    private final Color NAVY = new Color(12, 43, 105);
    private final Color BLUE = new Color(45, 125, 245);
    private final Color LIGHT_BG = new Color(245, 247, 252);

    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton submitBtn;

    public AdminManagement() {

        setTitle("Admin Management - Digital Library");
        setSize(650, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // ================= HEADER =================

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(NAVY);
        headerPanel.setBorder(
                BorderFactory.createEmptyBorder(22, 30, 22, 30)
        );

        JLabel titleLabel = new JLabel("Add New Administrator");

        titleLabel.setFont(
                new Font("Arial", Font.BOLD, 25)
        );

        titleLabel.setForeground(Color.WHITE);

        JLabel subtitleLabel = new JLabel(
                "Create an administrator account"
        );

        subtitleLabel.setFont(
                new Font("Arial", Font.PLAIN, 14)
        );

        subtitleLabel.setForeground(
                new Color(210, 225, 255)
        );

        JPanel headingPanel = new JPanel(
                new GridLayout(2, 1, 0, 5)
        );

        headingPanel.setOpaque(false);
        headingPanel.add(titleLabel);
        headingPanel.add(subtitleLabel);

        headerPanel.add(headingPanel, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // ================= FORM =================

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(LIGHT_BG);
        formPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 60, 20, 60)
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.weightx = 1.0;

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        addFormRow(
                formPanel,
                gbc,
                0,
                "Username:",
                usernameField
        );

        addFormRow(
                formPanel,
                gbc,
                1,
                "Password:",
                passwordField
        );

        add(formPanel, BorderLayout.CENTER);

        // ================= BUTTON =================

        submitBtn = createButton(
                "Add Administrator",
                BLUE
        );

        submitBtn.addActionListener(
                e -> addAdmin()
        );

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(LIGHT_BG);
        buttonPanel.setBorder(
                BorderFactory.createEmptyBorder(5, 10, 25, 10)
        );

        buttonPanel.add(submitBtn);

        add(buttonPanel, BorderLayout.SOUTH);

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
                new Dimension(280, 38)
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
                new Dimension(190, 42)
        );

        return button;
    }

    // ================= ADD ADMIN =================

    private void addAdmin() {

        String username =
                usernameField.getText().trim();

        String password =
                String.valueOf(
                        passwordField.getPassword()
                );

        if (Utilities.isEmpty(username)
                || Utilities.isEmpty(password)) {

            Utilities.showError(
                    this,
                    "Username and password are required."
            );

            return;
        }

        try {

            Connection conn =
                    DBConnection.getConnection();

            String query =
                    "INSERT INTO users " +
                    "(username, password, role) " +
                    "VALUES (?, ?, 'admin')";

            PreparedStatement pst =
                    conn.prepareStatement(query);

            pst.setString(1, username);
            pst.setString(2, password);

            pst.executeUpdate();

            Utilities.showInfo(
                    this,
                    "Administrator added successfully!"
            );

            usernameField.setText("");
            passwordField.setText("");

        } catch (SQLException ex) {

            ex.printStackTrace();

            Utilities.showError(
                    this,
                    "Database error: " + ex.getMessage()
            );
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                AdminManagement::new
        );
    }
}