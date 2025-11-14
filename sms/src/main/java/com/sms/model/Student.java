package com.sms.model;

import java.time.LocalDate;

public class Student {
    private int id;
    private String firstName;
    private String lastName;
    private String email;
    private String phone;
    private LocalDate dob;
    private String course;
    private int year; // new

    public Student() {}

    public Student(int id, String firstName, String lastName, String email, String phone, LocalDate dob, String course, int year) {
        this.id = id; this.firstName = firstName; this.lastName = lastName;
        this.email = email; this.phone = phone; this.dob = dob; this.course = course; this.year = year;
    }

    public Student(String firstName, String lastName, String email, String phone, LocalDate dob, String course, int year) {
        this(0, firstName, lastName, email, phone, dob, course, year);
    }

    // getters / setters (added getYear/setYear)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }

    public String getCourse() { return course; }
    public void setCourse(String course) { this.course = course; }

    public int getYear() { return year; }
    public void setYear(int year) { this.year = year; }
}
