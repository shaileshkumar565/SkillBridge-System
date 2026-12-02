package com.skillbridge.admin;

import com.skillbridge.dao.ExchangeRequestDAO;
import com.skillbridge.dao.SkillDAO;
import com.skillbridge.dao.StudentDAO;
import com.skillbridge.model.AdminUser;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.SQLException;

/**
 * Main Java Swing Administrator Console for the SkillBridge Student Skill Exchange Platform.
 */
public class AdminDashboard extends JFrame {

    private final AdminUser currentAdmin;
    private final StudentDAO studentDAO = new StudentDAO();
    private final SkillDAO skillDAO = new SkillDAO();
    private final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();

    private final JLabel totalStudentsValue = new JLabel("0");
    private final JLabel totalSkillsValue = new JLabel("0");
    private final JLabel totalRequestsValue = new JLabel("0");
    private final JLabel pendingRequestsValue = new JLabel("0");
    private final JLabel requestBreakdownLabel = new JLabel("Request Status Monitor  |  Pending: 0   Accepted: 0   Rejected: 0");

    private StudentManagement studentPanel;
    private SkillManagement skillPanel;
    private RequestManagement requestPanel;

    public AdminDashboard(AdminUser admin) {
        if (admin == null || !"ADMIN".equalsIgnoreCase(admin.getRole())) {
            throw new SecurityException("Unauthorized access to AdminDashboard.");
        }
        this.currentAdmin = admin;

        setTitle("SkillBridge Admin Console - " + admin.getFullName());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1120, 720);
        setMinimumSize(new java.awt.Dimension(920, 600));
        setLocationRelativeTo(null);

        initUI();
        refreshSummaryCards();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout(0, 12));
        root.setBackground(AdminTheme.BG);

        // Top Header Bar
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(AdminTheme.NAVY);
        header.setBorder(new EmptyBorder(14, 20, 14, 20));

        JPanel brandPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        brandPanel.setOpaque(false);
        JLabel title = new JLabel("SkillBridge Admin Dashboard");
        title.setFont(AdminTheme.TITLE_FONT);
        title.setForeground(Color.WHITE);
        JLabel adminBadge = new JLabel("Signed in: " + currentAdmin.getFullName() + " (" + currentAdmin.getRole() + ")");
        adminBadge.setFont(AdminTheme.BODY_FONT);
        adminBadge.setForeground(new Color(191, 219, 254));
        brandPanel.add(title);
        brandPanel.add(adminBadge);

        JPanel rightActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightActions.setOpaque(false);

        JButton refreshAllBtn = AdminTheme.primaryButton("Refresh All");
        refreshAllBtn.addActionListener(e -> refreshAll());

        JButton logoutBtn = AdminTheme.dangerButton("Logout");
        logoutBtn.addActionListener(e -> logout());

        rightActions.add(refreshAllBtn);
        rightActions.add(logoutBtn);

        header.add(brandPanel, BorderLayout.WEST);
        header.add(rightActions, BorderLayout.EAST);

        // Summary Cards Row + Request Status Breakdown Bar
        JPanel cardsRow = new JPanel(new GridLayout(1, 4, 14, 0));
        cardsRow.setOpaque(false);
        cardsRow.add(AdminTheme.statCard("TOTAL STUDENTS", totalStudentsValue, AdminTheme.PRIMARY));
        cardsRow.add(AdminTheme.statCard("AVAILABLE SKILLS", totalSkillsValue, AdminTheme.PURPLE));
        cardsRow.add(AdminTheme.statCard("TOTAL REQUESTS", totalRequestsValue, AdminTheme.SUCCESS));
        cardsRow.add(AdminTheme.statCard("PENDING REQUESTS", pendingRequestsValue, AdminTheme.WARNING));

        JPanel breakdownBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        breakdownBar.setBackground(AdminTheme.CARD_BG);
        breakdownBar.setBorder(javax.swing.BorderFactory.createLineBorder(AdminTheme.BORDER));
        requestBreakdownLabel.setFont(AdminTheme.BOLD_BODY_FONT);
        requestBreakdownLabel.setForeground(AdminTheme.NAVY);
        breakdownBar.add(requestBreakdownLabel);

        JPanel summarySection = new JPanel(new BorderLayout(0, 8));
        summarySection.setOpaque(false);
        summarySection.setBorder(new EmptyBorder(8, 16, 0, 16));
        summarySection.add(cardsRow, BorderLayout.CENTER);
        summarySection.add(breakdownBar, BorderLayout.SOUTH);

        // Tabbed Management Workspace
        studentPanel = new StudentManagement(this::refreshAllExceptStudents);
        skillPanel = new SkillManagement(this::refreshAllExceptSkills);
        requestPanel = new RequestManagement(this::refreshSummaryCards);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabs.setBorder(new EmptyBorder(0, 16, 16, 16));
        tabs.addTab("Students Management", studentPanel);
        tabs.addTab("Skills Management", skillPanel);
        tabs.addTab("Exchange Requests Monitor", requestPanel);

        JPanel centerWrapper = new JPanel(new BorderLayout(0, 12));
        centerWrapper.setOpaque(false);
        centerWrapper.add(summarySection, BorderLayout.NORTH);
        centerWrapper.add(tabs, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);
        root.add(centerWrapper, BorderLayout.CENTER);
        setContentPane(root);
    }

    public final void refreshSummaryCards() {
        try {
            int totalReq = requestDAO.countAll();
            int pendingReq = requestDAO.countByStatus("PENDING");
            int acceptedReq = requestDAO.countByStatus("ACCEPTED");
            int rejectedReq = requestDAO.countByStatus("REJECTED");

            totalStudentsValue.setText(String.valueOf(studentDAO.countAll()));
            totalSkillsValue.setText(String.valueOf(skillDAO.countAll()));
            totalRequestsValue.setText(String.valueOf(totalReq));
            pendingRequestsValue.setText(String.valueOf(pendingReq));
            requestBreakdownLabel.setText(String.format(
                    "Live Request Monitor  |  Pending: %d   Accepted: %d   Rejected: %d",
                    pendingReq, acceptedReq, rejectedReq));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error refreshing dashboard counts: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void refreshAll() {
        refreshSummaryCards();
        studentPanel.loadStudents();
        skillPanel.loadSkills();
        requestPanel.loadRequests();
    }

    private void refreshAllExceptStudents() {
        refreshSummaryCards();
        skillPanel.loadSkills();
        requestPanel.loadRequests();
    }

    private void refreshAllExceptSkills() {
        refreshSummaryCards();
        requestPanel.loadRequests();
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Log out of SkillBridge Admin Console?",
                "Confirm Logout", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
            SwingUtilities.invokeLater(() -> new AdminLogin().setVisible(true));
        }
    }
}
