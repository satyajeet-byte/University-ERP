package edu.univ.erp.domain;

public class Student {
    private int userID;
    private String rollNo;
    private String program;
    private int year;

    public Student() {
    }

    public Student(int userID, String rollNo, String program, int year) {
        this.userID = userID;
        this.rollNo = rollNo;
        this.program = program;
        this.year = year;
    }

    public int getUserID() {
        return userID;
    }

    public void setUserID(int userID) {
        this.userID = userID;
    }

    public String getRollNo() {
        return rollNo;
    }

    public void setRollNo(String rollNo) {
        this.rollNo = rollNo;
    }

    public String getProgram() {
        return program;
    }

    public void setProgram(String program) {
        this.program = program;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }
}
