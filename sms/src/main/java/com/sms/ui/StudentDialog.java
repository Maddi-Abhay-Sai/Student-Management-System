package com.sms.ui;

import com.sms.dao.StudentDAO;
import com.sms.model.Student;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class StudentDialog extends JDialog {
    private final JTextField tfFirst = new JTextField(18);
    private final JTextField tfLast = new JTextField(18);
    private final JTextField tfEmail = new JTextField(20);
    private final JTextField tfPhone = new JTextField(14);
    private final JTextField tfDob = new JTextField(10); // YYYY-MM-DD
    private final JComboBox<String> cbCourse = new JComboBox<>();
    private final JComboBox<Integer> cbYear = new JComboBox<>(new Integer[]{1,2,3,4});

    private final JButton btnSave = new JButton("Save");
    private final JButton btnCancel = new JButton("Cancel");

    private boolean saved = false;
    private final Student student;
    private final StudentDAO dao = new StudentDAO();

    /**
     * Constructor for Add (student == null) or Edit (student != null)
     */
    public StudentDialog(Frame owner, String title, Student student) {
        super(owner, title, true);
        this.student = student == null ? new Student() : student;
        init();
        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void init() {
        // Populate course combo from DB (allows editing/new value)
        cbCourse.setEditable(true);
        List<String> courses = dao.getDistinctCourses();
        cbCourse.removeAllItems();
        cbCourse.addItem(""); // blank option
        for (String c : courses) cbCourse.addItem(c);

        // Prefill fields if editing
        if (student.getId() != 0) {
            tfFirst.setText(student.getFirstName());
            tfLast.setText(student.getLastName());
            tfEmail.setText(student.getEmail());
            tfPhone.setText(student.getPhone());
            tfDob.setText(student.getDob() != null ? student.getDob().toString() : "");
            if (student.getCourse() != null && !student.getCourse().isBlank()) {
                cbCourse.setSelectedItem(student.getCourse());
            }
            if (student.getYear() >= 1) cbYear.setSelectedItem(student.getYear());
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6,6,6,6);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        c.gridx = 0; c.gridy = row; form.add(new JLabel("First name*:"), c);
        c.gridx = 1; c.gridy = row++; form.add(tfFirst, c);

        c.gridx = 0; c.gridy = row; form.add(new JLabel("Last name:"), c);
        c.gridx = 1; c.gridy = row++; form.add(tfLast, c);

        c.gridx = 0; c.gridy = row; form.add(new JLabel("Email:"), c);
        c.gridx = 1; c.gridy = row++; form.add(tfEmail, c);

        c.gridx = 0; c.gridy = row; form.add(new JLabel("Phone:"), c);
        c.gridx = 1; c.gridy = row++; form.add(tfPhone, c);

        c.gridx = 0; c.gridy = row; form.add(new JLabel("DOB (YYYY-MM-DD):"), c);
        c.gridx = 1; c.gridy = row++; form.add(tfDob, c);

        c.gridx = 0; c.gridy = row; form.add(new JLabel("Course*:"), c);
        c.gridx = 1; c.gridy = row++; form.add(cbCourse, c);

        c.gridx = 0; c.gridy = row; form.add(new JLabel("Year*:"), c);
        c.gridx = 1; c.gridy = row++; form.add(cbYear, c);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        btnSave.setPreferredSize(new Dimension(90,28));
        btnCancel.setPreferredSize(new Dimension(90,28));
        buttons.add(btnSave);
        buttons.add(btnCancel);

        btnSave.addActionListener(e -> onSave());
        btnCancel.addActionListener(e -> onCancel());

        getContentPane().setLayout(new BorderLayout(8,8));
        getContentPane().add(form, BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);

        getRootPane().setDefaultButton(btnSave);
    }

    private void onSave() {
        // Basic validation
        String first = tfFirst.getText().trim();
        String course = ((String) cbCourse.getEditor().getItem()).trim(); // handle editable combo
        Integer year = (Integer) cbYear.getSelectedItem();

        if (first.isEmpty()) {
            JOptionPane.showMessageDialog(this, "First name is required.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (course == null || course.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Course is required. Type or select a course.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (year == null || year < 1) {
            JOptionPane.showMessageDialog(this, "Please select a valid year.", "Validation", JOptionPane.WARNING_MESSAGE);
            return;
        }

        student.setFirstName(first);
        student.setLastName(tfLast.getText().trim());
        student.setEmail(tfEmail.getText().trim());
        student.setPhone(tfPhone.getText().trim());
        student.setCourse(course);
        student.setYear(year);

        String dobText = tfDob.getText().trim();
        if (!dobText.isEmpty()) {
            try {
                LocalDate d = LocalDate.parse(dobText);
                student.setDob(d);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(this, "DOB must be in YYYY-MM-DD format.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
        } else {
            student.setDob(null);
        }

        // mark as saved (actual DB save happens in caller)
        saved = true;
        setVisible(false);
    }

    private void onCancel() {
        saved = false;
        setVisible(false);
    }

    /**
     * Returns true if user clicked Save and data validated.
     * Caller should call dao.addStudent(student) or dao.updateStudent(student) after dialog closes.
     */
    public boolean isSaved() {
        return saved;
    }

    public Student getStudent() {
        return student;
    }
}
