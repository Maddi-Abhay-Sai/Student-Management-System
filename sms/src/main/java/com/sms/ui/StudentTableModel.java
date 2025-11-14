package com.sms.ui;

import com.sms.model.Student;

import javax.swing.table.AbstractTableModel;
import java.util.List;

public class StudentTableModel extends AbstractTableModel {
    private final String[] columns = {"ID", "First Name", "Last Name", "Email", "Phone", "DOB", "Course"};
    private List<Student> list;

    public StudentTableModel(List<Student> list) {
        this.list = list;
    }

    public void setList(List<Student> list) {
        this.list = list;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() { return list == null ? 0 : list.size(); }

    @Override
    public int getColumnCount() { return columns.length; }

    @Override
    public String getColumnName(int column) { return columns[column]; }

    @Override
    public Object getValueAt(int rowIndex, int columnIndex) {
        Student s = list.get(rowIndex);
        return switch (columnIndex) {
            case 0 -> s.getId();
            case 1 -> s.getFirstName();
            case 2 -> s.getLastName();
            case 3 -> s.getEmail();
            case 4 -> s.getPhone();
            case 5 -> s.getDob() != null ? s.getDob().toString() : "";
            case 6 -> s.getCourse();
            default -> "";
        };
    }

    public Student getStudentAt(int row) { return list.get(row); }
}
