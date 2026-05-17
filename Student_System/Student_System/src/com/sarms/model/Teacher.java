package com.sarms.model;

public class Teacher extends Person {
    private String department;
    private String courseId;

    public Teacher(String id, String name, String password, String department) {
        super(id, name, password);
        this.department = department;
    }

    @Override
    public void showInfo() {
        System.out.println("教师ID:" + id + " 姓名:" + name + " 院系:" + department);
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}