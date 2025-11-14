package com.sms.dao;

import com.sms.model.Student;
import com.sms.util.DBConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public List<Student> getAllStudents() {
        return getStudentsByCourseAndYear(null, -1);
    }

    public List<Student> getStudentsByCourseAndYear(String course, int year) {
        List<Student> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT id, first_name, last_name, email, phone, dob, course, `year` FROM students");
        List<Object> params = new ArrayList<>();
        boolean where = false;
        if (course != null && !course.isBlank()) {
            sql.append(" WHERE course = ?");
            params.add(course);
            where = true;
        }
        if (year > 0) {
            sql.append(where ? " AND " : " WHERE ");
            sql.append("`year` = ?");
            params.add(year);
        }
        sql.append(" ORDER BY course, `year`, id DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("id"));
                    s.setFirstName(rs.getString("first_name"));
                    s.setLastName(rs.getString("last_name"));
                    s.setEmail(rs.getString("email"));
                    s.setPhone(rs.getString("phone"));
                    Date d = rs.getDate("dob");
                    if (d != null) s.setDob(d.toLocalDate());
                    s.setCourse(rs.getString("course"));
                    s.setYear(rs.getInt("year"));
                    list.add(s);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return list;
    }

    // new helpers
    public List<String> getDistinctCourses() {
        List<String> out = new ArrayList<>();
        String sql = "SELECT DISTINCT course FROM students WHERE course IS NOT NULL AND course <> '' ORDER BY course";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(rs.getString("course"));
        } catch (SQLException ex) { ex.printStackTrace(); }
        return out;
    }

    public List<Integer> getDistinctYears() {
        List<Integer> out = new ArrayList<>();
        String sql = "SELECT DISTINCT `year` FROM students WHERE `year` IS NOT NULL ORDER BY `year`";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) out.add(rs.getInt("year"));
        } catch (SQLException ex) { ex.printStackTrace(); }
        return out;
    }

    // existing CRUD (add/update/delete/search) with year included
    public boolean addStudent(Student s) {
        String sql = "INSERT INTO students(first_name, last_name, email, phone, dob, course, `year`) VALUES (?,?,?,?,?,?,?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            if (s.getDob() != null) ps.setDate(5, Date.valueOf(s.getDob())); else ps.setNull(5, Types.DATE);
            ps.setString(6, s.getCourse());
            ps.setInt(7, s.getYear());
            int affected = ps.executeUpdate();
            if (affected == 0) return false;
            try (ResultSet rs = ps.getGeneratedKeys()) { if (rs.next()) s.setId(rs.getInt(1)); }
            return true;
        } catch (SQLException ex) { ex.printStackTrace(); return false; }
    }

    public boolean updateStudent(Student s) {
        String sql = "UPDATE students SET first_name=?, last_name=?, email=?, phone=?, dob=?, course=?, `year`=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getFirstName());
            ps.setString(2, s.getLastName());
            ps.setString(3, s.getEmail());
            ps.setString(4, s.getPhone());
            if (s.getDob() != null) ps.setDate(5, Date.valueOf(s.getDob())); else ps.setNull(5, Types.DATE);
            ps.setString(6, s.getCourse());
            ps.setInt(7, s.getYear());
            ps.setInt(8, s.getId());
            return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); return false; }
    }

    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id); return ps.executeUpdate() > 0;
        } catch (SQLException ex) { ex.printStackTrace(); return false; }
    }

    public List<Student> search(String term) {
        List<Student> list = new ArrayList<>();
        String sql = "SELECT id, first_name, last_name, email, phone, dob, course, `year` FROM students WHERE first_name LIKE ? OR last_name LIKE ? OR email LIKE ? ORDER BY course, `year`, id DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String q = "%" + term + "%";
            ps.setString(1, q); ps.setString(2, q); ps.setString(3, q);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Student s = new Student();
                    s.setId(rs.getInt("id"));
                    s.setFirstName(rs.getString("first_name"));
                    s.setLastName(rs.getString("last_name"));
                    s.setEmail(rs.getString("email"));
                    s.setPhone(rs.getString("phone"));
                    Date d = rs.getDate("dob");
                    if (d != null) s.setDob(d.toLocalDate());
                    s.setCourse(rs.getString("course"));
                    s.setYear(rs.getInt("year"));
                    list.add(s);
                }
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return list;
    }
}
