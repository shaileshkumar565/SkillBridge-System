package com.skillbridge.admin;

import com.skillbridge.dao.SkillDAO;
import com.skillbridge.model.Skill;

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
 * Swing panel for inspecting, filtering, and moderating all skills in `skillbridge_db`.
 */
public class SkillManagement extends JPanel {

    private final SkillDAO skillDAO = new SkillDAO();
    private final Runnable onDataChanged;
    private final JTextField searchField = new JTextField(20);
    private final JComboBox<String> typeFilter = new JComboBox<>(new String[]{"ALL", "TEACH", "LEARN"});
    private final DefaultTableModel tableModel;
    private final JTable table;

    public SkillManagement(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(AdminTheme.BG);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] cols = {"Skill ID", "Skill Name", "Type", "Student", "Course", "Description", "Created At"};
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
        add(buildActionFooter(), BorderLayout.SOUTH);

        loadSkills();
    }

    private JPanel buildToolbar() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(AdminTheme.CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AdminTheme.BORDER),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(new JLabel("Search Skills:"));
        searchField.setFont(AdminTheme.BODY_FONT);
        searchField.addActionListener(e -> loadSkills());
        left.add(searchField);
        left.add(new JLabel("Type:"));
        left.add(typeFilter);

        JButton filterBtn = AdminTheme.primaryButton("Filter");
        filterBtn.addActionListener(e -> loadSkills());
        JButton resetBtn = AdminTheme.secondaryButton("Reset");
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            typeFilter.setSelectedIndex(0);
            loadSkills();
        });

        left.add(filterBtn);
        left.add(resetBtn);

        JButton refreshBtn = AdminTheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadSkills());

        panel.add(left, BorderLayout.WEST);
        panel.add(refreshBtn, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildActionFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        JButton deleteBtn = AdminTheme.dangerButton("Delete Selected Skill");
        deleteBtn.addActionListener(e -> deleteSelectedSkill());
        footer.add(deleteBtn);
        return footer;
    }

    public final void loadSkills() {
        try {
            String type = String.valueOf(typeFilter.getSelectedItem());
            List<Skill> skills = skillDAO.searchSkills(searchField.getText(), "ALL".equals(type) ? null : type);
            tableModel.setRowCount(0);
            for (Skill sk : skills) {
                tableModel.addRow(new Object[]{
                    sk.getSkillId(),
                    sk.getSkillName(),
                    sk.getSkillType(),
                    sk.getStudentName(),
                    sk.getStudentCourse(),
                    sk.getDescription(),
                    sk.getCreatedAt()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading skills: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedSkill() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a skill row to delete.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int skillId = (int) tableModel.getValueAt(row, 0);
        String skillName = String.valueOf(tableModel.getValueAt(row, 1));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete skill '" + skillName + "' (ID #" + skillId + ")?",
                "Confirm Skill Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                skillDAO.deleteByIdAdmin(skillId);
                loadSkills();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Skill deleted.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting skill: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
