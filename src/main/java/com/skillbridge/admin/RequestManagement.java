package com.skillbridge.admin;

import com.skillbridge.dao.ExchangeRequestDAO;
import com.skillbridge.model.ExchangeRequest;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.sql.SQLException;
import java.util.List;

/**
 * Swing panel for monitoring PENDING, ACCEPTED, and REJECTED exchange requests.
 */
public class RequestManagement extends JPanel {

    private final ExchangeRequestDAO requestDAO = new ExchangeRequestDAO();
    private final Runnable onDataChanged;
    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusFilter = new JComboBox<>(new String[]{"ALL", "PENDING", "ACCEPTED", "REJECTED"});
    private final JLabel statusBreakdownLabel = new JLabel();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public RequestManagement(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(AdminTheme.BG);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] cols = {"Request ID", "Requester", "Receiver", "Skill", "Status", "Message", "Created At"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        AdminTheme.styleTable(table);

        add(buildToolbar(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);

        loadRequests();
    }

    private JPanel buildToolbar() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(AdminTheme.CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AdminTheme.BORDER),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(new JLabel("Search:"));
        searchField.setFont(AdminTheme.BODY_FONT);
        searchField.addActionListener(e -> loadRequests());
        left.add(searchField);
        left.add(new JLabel("Status:"));
        left.add(statusFilter);

        JButton filterBtn = AdminTheme.primaryButton("Filter");
        filterBtn.addActionListener(e -> loadRequests());
        JButton resetBtn = AdminTheme.secondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilter.setSelectedIndex(0);
            loadRequests();
        });

        left.add(filterBtn);
        left.add(resetBtn);

        JButton refreshBtn = AdminTheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadRequests());

        panel.add(left, BorderLayout.WEST);
        panel.add(refreshBtn, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);

        statusBreakdownLabel.setFont(AdminTheme.BOLD_BODY_FONT);
        statusBreakdownLabel.setForeground(AdminTheme.NAVY);

        JButton deleteBtn = AdminTheme.dangerButton("Delete Selected Request");
        deleteBtn.addActionListener(e -> deleteSelectedRequest());

        footer.add(statusBreakdownLabel, BorderLayout.WEST);
        footer.add(deleteBtn, BorderLayout.EAST);
        return footer;
    }

    public final void loadRequests() {
        try {
            String status = String.valueOf(statusFilter.getSelectedItem());
            List<ExchangeRequest> requests = requestDAO.findAllForAdmin(status, searchField.getText());
            tableModel.setRowCount(0);
            for (ExchangeRequest er : requests) {
                tableModel.addRow(new Object[]{
                    er.getRequestId(),
                    er.getRequesterName(),
                    er.getReceiverName(),
                    er.getSkillName() + " (" + er.getSkillType() + ")",
                    er.getStatus(),
                    er.getMessage(),
                    er.getCreatedAt()
                });
            }

            int pending = requestDAO.countByStatus("PENDING");
            int accepted = requestDAO.countByStatus("ACCEPTED");
            int rejected = requestDAO.countByStatus("REJECTED");
            statusBreakdownLabel.setText(String.format(
                    "Status Summary  |  Pending: %d   Accepted: %d   Rejected: %d",
                    pending, accepted, rejected));
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading requests: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedRequest() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select an exchange request to delete.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int requestId = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete exchange request #" + requestId + "?",
                "Confirm Request Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                requestDAO.deleteByIdAdmin(requestId);
                loadRequests();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Exchange request deleted.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting request: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
