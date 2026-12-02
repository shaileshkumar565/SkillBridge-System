package com.skillbridge.admin;

import com.skillbridge.dao.StudentDAO;
import com.skillbridge.model.Student;
import com.skillbridge.util.ValidationUtil;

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
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.List;

/**
 * Swing panel for viewing, searching, updating, and deleting registered student records.
 */
public class StudentManagement extends JPanel {

    private final StudentDAO studentDAO = new StudentDAO();
    private final Runnable onDataChanged;
    private final JTextField searchField = new JTextField(24);
    private final DefaultTableModel tableModel;
    private final JTable table;

    public StudentManagement(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(12, 12));
        setBackground(AdminTheme.BG);
        setBorder(new EmptyBorder(12, 12, 12, 12));

        String[] cols = {"ID", "Full Name", "Email", "Course", "Semester", "Registered At"};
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

        loadStudents();
    }

    private JPanel buildToolbar() {
        JPanel panel = new JPanel(new BorderLayout(10, 0));
        panel.setBackground(AdminTheme.CARD_BG);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AdminTheme.BORDER),
                new EmptyBorder(10, 12, 10, 12)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        left.add(new JLabel("Search Students:"));
        searchField.setFont(AdminTheme.BODY_FONT);
        searchField.addActionListener(e -> loadStudents());
        left.add(searchField);

        JButton searchBtn = AdminTheme.primaryButton("Search");
        searchBtn.addActionListener(e -> loadStudents());
        JButton clearBtn = AdminTheme.secondaryButton("Reset");
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadStudents();
        });

        left.add(searchBtn);
        left.add(clearBtn);

        JButton refreshBtn = AdminTheme.secondaryButton("Refresh");
        refreshBtn.addActionListener(e -> loadStudents());

        panel.add(left, BorderLayout.WEST);
        panel.add(refreshBtn, BorderLayout.EAST);
        return panel;
    }

    private JPanel buildActionFooter() {
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        JButton editBtn = AdminTheme.secondaryButton("Edit Selected Student");
        editBtn.addActionListener(e -> editSelectedStudent());

        JButton deleteBtn = AdminTheme.dangerButton("Delete Selected Student");
        deleteBtn.addActionListener(e -> deleteSelectedStudent());

        footer.add(editBtn);
        footer.add(deleteBtn);
        return footer;
    }

    public final void loadStudents() {
        try {
            List<Student> students = studentDAO.searchStudents(searchField.getText());
            tableModel.setRowCount(0);
            for (Student s : students) {
                tableModel.addRow(new Object[]{
                    s.getStudentId(),
                    s.getFullName(),
                    s.getEmail(),
                    s.getCourse(),
                    s.getSemester(),
                    s.getCreatedAt()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student row to edit.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int studentId = (int) tableModel.getValueAt(row, 0);
        try {
            Student student = studentDAO.findById(studentId);
            if (student == null) {
                loadStudents();
                return;
            }

            JTextField nameField = new JTextField(student.getFullName());
            JTextField emailField = new JTextField(student.getEmail());
            JTextField courseField = new JTextField(student.getCourse());
            JComboBox<Integer> semBox = new JComboBox<>(new Integer[]{1, 2, 3, 4, 5, 6, 7, 8, 9, 10});
            semBox.setSelectedItem(student.getSemester());

            JPanel form = new JPanel(new GridLayout(4, 2, 8, 8));
            form.add(new JLabel("Full Name:"));
            form.add(nameField);
            form.add(new JLabel("Email:"));
            form.add(emailField);
            form.add(new JLabel("Course:"));
            form.add(courseField);
            form.add(new JLabel("Semester:"));
            form.add(semBox);

            int choice = JOptionPane.showConfirmDialog(this, form,
                    "Update Student #" + studentId, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (choice == JOptionPane.OK_OPTION) {
                String newName = nameField.getText().trim();
                String newEmail = emailField.getText().trim().toLowerCase();
                String newCourse = courseField.getText().trim();
                Integer newSem = (Integer) semBox.getSelectedItem();

                if (newName.isEmpty() || newEmail.isEmpty() || newCourse.isEmpty() || newSem == null) {
                    JOptionPane.showMessageDialog(this, "All fields are required.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (!ValidationUtil.isValidEmail(newEmail)) {
                    JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (studentDAO.emailExistsForOtherStudent(newEmail, studentId)) {
                    JOptionPane.showMessageDialog(this, "Another student already uses that email.", "Duplicate Email", JOptionPane.WARNING_MESSAGE);
                    return;
                }

                student.setFullName(newName);
                student.setEmail(newEmail);
                student.setCourse(newCourse);
                student.setSemester(newSem);
                studentDAO.updateProfile(student);

                loadStudents();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Student record updated successfully.");
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating student: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteSelectedStudent() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Please select a student row to delete.",
                    "No Selection", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int studentId = (int) tableModel.getValueAt(row, 0);
        String name = String.valueOf(tableModel.getValueAt(row, 1));

        int confirm = JOptionPane.showConfirmDialog(this,
                "Delete student '" + name + "' (ID #" + studentId + ")?\n"
                + "All associated skills and exchange requests will also be removed.",
                "Confirm Student Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                studentDAO.deleteById(studentId);
                loadStudents();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Student deleted.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting student: " + ex.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
