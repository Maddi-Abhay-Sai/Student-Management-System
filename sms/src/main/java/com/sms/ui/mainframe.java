package com.sms.ui;

import com.sms.dao.StudentDAO;
import com.sms.model.Student;
import com.sms.model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

/**
 * Safe MainFrame: no lambdas capturing mutable locals.
 */
public class mainframe extends JFrame {

    private final StudentDAO dao = new StudentDAO();
    private final User currentUser;

    // UI fields
    private StudentTableModel tableModel;
    private JTable table;
    private JComboBox<String> cbCourse;
    private JComboBox<String> cbYear;
    private JTextField tfSearch;
    private JLabel lblStatus;

    public mainframe(User user) {
        super("Student Management System");
        this.currentUser = user;
        initLookAndFeel();
        initComponents();
        setSize(1000, 600);
        setLocationRelativeTo(null);
        loadFilters();
        loadData();
    }

    private void initLookAndFeel() {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
            // update UI on EDT using anonymous Runnable (no lambda capture)
            SwingUtilities.invokeLater(new Runnable() {
                @Override
                public void run() {
                    SwingUtilities.updateComponentTreeUI(mainframe.this);
                }
            });
        } catch (Exception ignored) { }
    }

    private void initComponents() {
        // toolbar
        JToolBar bar = new JToolBar();
        bar.setFloatable(false);
        bar.setBorder(new EmptyBorder(6, 6, 6, 6));

        cbCourse = new JComboBox<>();
        cbCourse.setPreferredSize(new Dimension(220, 28));
        cbYear = new JComboBox<>();
        cbYear.setPreferredSize(new Dimension(100, 28));
        tfSearch = new JTextField(20);

        final JButton btnFilter = new JButton("Filter");
        final JButton btnClear = new JButton("Clear");
        final JButton btnAdd = new JButton("Add");
        final JButton btnEdit = new JButton("Edit");
        final JButton btnDelete = new JButton("Delete");
        final JButton btnRefresh = new JButton("Refresh");

        bar.add(new JLabel("Course: "));
        bar.add(cbCourse);
        bar.add(Box.createHorizontalStrut(8));
        bar.add(new JLabel("Year: "));
        bar.add(cbYear);
        bar.add(Box.createHorizontalStrut(8));
        bar.add(new JLabel("Search: "));
        bar.add(tfSearch);
        bar.add(Box.createHorizontalStrut(8));
        bar.add(btnFilter);
        bar.add(btnClear);
        bar.addSeparator(new Dimension(16, 0));
        bar.add(btnAdd);
        bar.add(btnEdit);
        bar.add(btnDelete);
        bar.add(btnRefresh);

        // table
        tableModel = new StudentTableModel(List.of());
        table = new JTable(tableModel);
        table.setRowHeight(26);
        table.setFillsViewportHeight(true);
        table.setAutoCreateRowSorter(true);

        // center alignment for ID column safely (check columns)
        if (table.getColumnModel().getColumnCount() > 0) {
            DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
            centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
            table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        }

        JScrollPane sp = new JScrollPane(table);

        // status bar
        lblStatus = new JLabel("Ready");
        lblStatus.setBorder(new EmptyBorder(6, 6, 6, 6));

        // layout
        getContentPane().setLayout(new BorderLayout(8, 8));
        getContentPane().add(bar, BorderLayout.NORTH);
        getContentPane().add(sp, BorderLayout.CENTER);
        getContentPane().add(lblStatus, BorderLayout.SOUTH);

        // actions — anonymous inner classes
        btnFilter.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyFilters();
            }
        });

        btnClear.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                cbCourse.setSelectedIndex(0);
                cbYear.setSelectedIndex(0);
                tfSearch.setText("");
                loadData();
            }
        });

        btnRefresh.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                loadFilters();
                loadData();
            }
        });

        btnAdd.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onAdd();
            }
        });

        btnEdit.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onEdit();
            }
        });

        btnDelete.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                onDelete();
            }
        });

        // role-based permissions
        boolean isAdmin = currentUser != null && "admin".equalsIgnoreCase(currentUser.getRole());
        btnAdd.setEnabled(isAdmin);
        btnEdit.setEnabled(isAdmin);
        btnDelete.setEnabled(isAdmin);
    }

    private void loadFilters() {
        cbCourse.removeAllItems();
        cbCourse.addItem("All");
        for (String c : dao.getDistinctCourses()) {
            cbCourse.addItem(c);
        }

        cbYear.removeAllItems();
        cbYear.addItem("All");
        for (Integer y : dao.getDistinctYears()) {
            cbYear.addItem(String.valueOf(y));
        }
    }

    private void applyFilters() {
        String course = null;
        if (cbCourse.getSelectedIndex() > 0) {
            course = (String) cbCourse.getSelectedItem();
        }

        int year = -1;
        if (cbYear.getSelectedIndex() > 0) {
            try {
                year = Integer.parseInt((String) cbYear.getSelectedItem());
            } catch (NumberFormatException ignored) { year = -1; }
        }

        String term = tfSearch.getText().trim();
        List<Student> list;
        if (!term.isEmpty()) {
            list = dao.search(term);
            // filter by course/year if set
            if (course != null || year > 0) {
                    for (java.util.Iterator<Student> it = list.iterator(); it.hasNext();) {
    Student s = it.next();
    boolean remove = false;
    if (course != null && !course.equals(s.getCourse())) remove = true;
    if (!remove && year > 0 && s.getYear() != year) remove = true;
    if (remove) it.remove();
}

            }
        } else {
            list = dao.getStudentsByCourseAndYear(course, year);
        }
        tableModel.setList(list);
        lblStatus.setText("Showing " + list.size() + " students");
    }

    private void loadData() {
        List<Student> list = dao.getAllStudents();
        tableModel.setList(list);
        lblStatus.setText("Total: " + list.size() + " students");
    }

    private void onAdd() {
        StudentDialog d = new StudentDialog(this, "Add Student", null);
        d.setVisible(true);
        if (d.isSaved()) {
            if (dao.addStudent(d.getStudent())) {
                loadFilters();
                loadData();
                lblStatus.setText("Student added.");
            } else {
                lblStatus.setText("Add failed.");
            }
        }
    }

    private void onEdit() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a student");
            return;
        }
        int modelRow = table.convertRowIndexToModel(r);
        Student s = tableModel.getStudentAt(modelRow);
        StudentDialog d = new StudentDialog(this, "Edit Student", s);
        d.setVisible(true);
        if (d.isSaved()) {
            if (dao.updateStudent(d.getStudent())) {
                loadFilters();
                loadData();
                lblStatus.setText("Student updated.");
            } else {
                lblStatus.setText("Update failed.");
            }
        }
    }

    private void onDelete() {
        int r = table.getSelectedRow();
        if (r < 0) {
            JOptionPane.showMessageDialog(this, "Select a student");
            return;
        }
        int modelRow = table.convertRowIndexToModel(r);
        Student s = tableModel.getStudentAt(modelRow);
        int ans = JOptionPane.showConfirmDialog(this,
                "Delete " + s.getFirstName() + " " + s.getLastName() + "?", "Confirm", JOptionPane.YES_NO_OPTION);
        if (ans == JOptionPane.YES_OPTION) {
            if (dao.deleteStudent(s.getId())) {
                loadFilters();
                loadData();
                lblStatus.setText("Student deleted.");
            } else {
                lblStatus.setText("Delete failed.");
            }
        }
    }
}
