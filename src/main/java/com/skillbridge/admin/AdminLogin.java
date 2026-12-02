package com.skillbridge.admin;

import com.skillbridge.dao.AdminDAO;
import com.skillbridge.model.AdminUser;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;

/**
 * Secure Administrator Login Window for the SkillBridge Java Swing Admin Application.
 * Authenticates strictly against `admins` table (students cannot gain admin privileges).
 */
public class AdminLogin extends JFrame {

    private final AdminDAO adminDAO = new AdminDAO();
    private final JTextField usernameField = new JTextField();
    private final JPasswordField passwordField = new JPasswordField();
    private final JLabel statusLabel = new JLabel(" ");

    public AdminLogin() {
        setTitle("SkillBridge Admin Console - Secure Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(440, 400);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(AdminTheme.BG);
        root.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(AdminTheme.CARD_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AdminTheme.BORDER),
                new EmptyBorder(24, 24, 24, 24)));

        JLabel titleLabel = new JLabel("SkillBridge Admin Login");
        titleLabel.setFont(AdminTheme.TITLE_FONT);
        titleLabel.setForeground(AdminTheme.PRIMARY);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subLabel = new JLabel("Role-restricted console connected to skillbridge_db");
        subLabel.setFont(AdminTheme.BODY_FONT);
        subLabel.setForeground(AdminTheme.TEXT_MUTED);
        subLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel userLbl = new JLabel("Admin Username or Email");
        userLbl.setFont(AdminTheme.BOLD_BODY_FONT);
        userLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        usernameField.setFont(AdminTheme.BODY_FONT);
        usernameField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        usernameField.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel passLbl = new JLabel("Password");
        passLbl.setFont(AdminTheme.BOLD_BODY_FONT);
        passLbl.setAlignmentX(Component.LEFT_ALIGNMENT);

        passwordField.setFont(AdminTheme.BODY_FONT);
        passwordField.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        passwordField.setAlignmentX(Component.LEFT_ALIGNMENT);

        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        statusLabel.setForeground(AdminTheme.DANGER);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        JButton loginBtn = AdminTheme.primaryButton("Sign In to Admin Console");
        loginBtn.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginBtn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        loginBtn.addActionListener(e -> attemptLogin());
        getRootPane().setDefaultButton(loginBtn);

        JLabel hintLabel = new JLabel("Default Admin: admin / Admin@123");
        hintLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        hintLabel.setForeground(AdminTheme.TEXT_MUTED);
        hintLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(4));
        card.add(subLabel);
        card.add(Box.createVerticalStrut(20));
        card.add(userLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(14));
        card.add(passLbl);
        card.add(Box.createVerticalStrut(6));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(10));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(loginBtn);
        card.add(Box.createVerticalStrut(14));
        card.add(hintLabel);

        root.add(card, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void attemptLogin() {
        String identifier = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (identifier.isEmpty() || password.isEmpty()) {
            statusLabel.setText("Please enter both username/email and password.");
            return;
        }

        try {
            AdminUser admin = adminDAO.authenticate(identifier, password);
            if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
                statusLabel.setText("Invalid admin credentials or insufficient privileges.");
                passwordField.setText("");
                return;
            }

            dispose();
            SwingUtilities.invokeLater(() -> {
                AdminDashboard dashboard = new AdminDashboard(admin);
                dashboard.setVisible(true);
            });
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Database connection failed:\n" + ex.getMessage(),
                    "JDBC Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
        AdminTheme.applyLookAndFeel();
        SwingUtilities.invokeLater(() -> new AdminLogin().setVisible(true));
    }
}
