package main.gui;

import main.db.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.sql.*;

public class AdminLogin extends JFrame {
    JTextField usernameField;
    JPasswordField passwordField;
    JButton loginBtn;

    private final Color NAVY = new Color(12, 43, 105);
    private final Color BLUE = new Color(45, 125, 245);
    private final Color LIGHT_BLUE = new Color(220, 232, 255);

    public AdminLogin() {

        setTitle("Digital Library Management System");
        setSize(1100, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new GridLayout(1, 2));

        // ================= LEFT PANEL =================

        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setBackground(new Color(250, 246, 238));

        JLabel illustrationLabel = new JLabel();
        illustrationLabel.setHorizontalAlignment(SwingConstants.CENTER);
        illustrationLabel.setVerticalAlignment(SwingConstants.CENTER);

        java.net.URL imageURL = getClass().getResource(
                "/resources/library_illustration.png"
        );

        if (imageURL != null) {

            ImageIcon originalIcon = new ImageIcon(imageURL);

            Image scaledImage = originalIcon.getImage().getScaledInstance(
                    550,
                    650,
                    Image.SCALE_SMOOTH
            );

            illustrationLabel.setIcon(new ImageIcon(scaledImage));

        } else {

            illustrationLabel.setText(
                    "Welcome to Digital Library"
            );

            illustrationLabel.setFont(
                    new Font("Arial", Font.BOLD, 24)
            );

            illustrationLabel.setForeground(NAVY);
        }

        leftPanel.add(illustrationLabel, BorderLayout.CENTER);

        // ================= RIGHT PANEL =================

        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new GridBagLayout());
        rightPanel.setBackground(NAVY);
        rightPanel.setBorder(
                new EmptyBorder(35, 55, 35, 55)
        );

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.weightx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // Login heading
        JLabel loginHeading = new JLabel(
                "Login",
                SwingConstants.CENTER
        );

        loginHeading.setFont(
                new Font("Arial", Font.BOLD, 38)
        );

        loginHeading.setForeground(Color.WHITE);

        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 5, 0);
        rightPanel.add(loginHeading, gbc);

        // Subtitle
        JLabel subtitle = new JLabel(
                "Welcome back!",
                SwingConstants.CENTER
        );

        subtitle.setFont(
                new Font("Arial", Font.PLAIN, 18)
        );

        subtitle.setForeground(LIGHT_BLUE);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 30, 0);
        rightPanel.add(subtitle, gbc);

        // Username label
        JLabel usernameLabel = new JLabel("Username");
        usernameLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );
        usernameLabel.setForeground(Color.WHITE);

        gbc.gridy = 2;
        gbc.insets = new Insets(8, 0, 5, 0);
        rightPanel.add(usernameLabel, gbc);

        // Username field
        usernameField = createTextField("Enter your username");

        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 15, 0);
        rightPanel.add(usernameField, gbc);

        // Password label
        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setFont(
                new Font("Arial", Font.BOLD, 14)
        );
        passwordLabel.setForeground(Color.WHITE);

        gbc.gridy = 4;
        gbc.insets = new Insets(8, 0, 5, 0);
        rightPanel.add(passwordLabel, gbc);

        // Password field
        passwordField = new JPasswordField();
        passwordField.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );
        passwordField.setPreferredSize(
                new Dimension(300, 42)
        );
        passwordField.setBackground(new Color(28, 64, 130));
        passwordField.setForeground(Color.WHITE);
        passwordField.setCaretColor(Color.WHITE);
        passwordField.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(new Color(85, 145, 235), 15),
                        new EmptyBorder(5, 12, 5, 12)
                )
        );

        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 25, 0);
        rightPanel.add(passwordField, gbc);

        // Login button
        loginBtn = new JButton("LOGIN");

        loginBtn.setFont(
                new Font("Arial", Font.BOLD, 16)
        );

        loginBtn.setForeground(Color.WHITE);
        loginBtn.setBackground(BLUE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setCursor(
                new Cursor(Cursor.HAND_CURSOR)
        );
        loginBtn.setPreferredSize(
                new Dimension(300, 48)
        );

        loginBtn.addActionListener(e -> login());

        gbc.gridy = 6;
        gbc.insets = new Insets(5, 0, 25, 0);
        rightPanel.add(loginBtn, gbc);

        // Footer
        JLabel footer = new JLabel(
                "Secure Login  |  Digital Library",
                SwingConstants.CENTER
        );

        footer.setFont(
                new Font("Arial", Font.PLAIN, 12)
        );

        footer.setForeground(LIGHT_BLUE);

        gbc.gridy = 7;
        gbc.insets = new Insets(10, 0, 0, 0);
        rightPanel.add(footer, gbc);

        add(leftPanel);
        add(rightPanel);

        setVisible(true);
    }

    // Create modern text field
    private JTextField createTextField(String placeholder) {

        JTextField field = new JTextField();

        field.setFont(
                new Font("Arial", Font.PLAIN, 15)
        );

        field.setPreferredSize(
                new Dimension(300, 42)
        );

        field.setBackground(new Color(28, 64, 130));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);

        field.setBorder(
                BorderFactory.createCompoundBorder(
                        new RoundedBorder(
                                new Color(85, 145, 235),
                                15
                        ),
                        new EmptyBorder(5, 12, 5, 12)
                )
        );

        return field;
    }

    // ================= LOGIN FUNCTION =================

    void login() {

        String username = usernameField.getText().trim();

        String password = String.valueOf(
                passwordField.getPassword()
        );

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password."
            );

            return;
        }

        try {

            Connection conn = DBConnection.getConnection();

            String query =
                    "SELECT * FROM users WHERE username=? AND password=?";

            PreparedStatement pst = conn.prepareStatement(query);

            pst.setString(1, username);
            pst.setString(2, password);

            ResultSet rs = pst.executeQuery();

            if (rs.next()) {

                String role = rs.getString("role");

                JOptionPane.showMessageDialog(
                        this,
                        "Login Successful"
                );

                if (role.equals("admin")) {

                    new AdminDashboard();

                } else if (role.equals("student")) {

                    new StudentDashboard(username);

                }

                this.dispose();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Invalid credentials"
                );
            }

        } catch (Exception e) {

            e.printStackTrace();

            JOptionPane.showMessageDialog(
                    this,
                    "Database error: " + e.getMessage()
            );
        }
    }

    // Rounded border for input fields
    static class RoundedBorder
            extends javax.swing.border.AbstractBorder {

        private final Color color;
        private final int radius;

        RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(
                Component component,
                Graphics graphics,
                int x,
                int y,
                int width,
                int height
        ) {

            Graphics2D g2 = (Graphics2D) graphics.create();

            g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(color);
            g2.drawRoundRect(
                    x,
                    y,
                    width - 1,
                    height - 1,
                    radius,
                    radius
            );

            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component component) {

            return new Insets(8, 12, 8, 12);
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(
                AdminLogin::new
        );
    }
}