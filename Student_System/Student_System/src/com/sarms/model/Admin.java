package com.sarms.model;

public class Admin extends Person {
    private String adminLevel;

    public Admin(String id, String name, String password, String adminLevel) {
        super(id, name, password);
        this.adminLevel = adminLevel;
    }

    @Override
    public void showInfo() {
        System.out.println("管理员ID:" + id + " 姓名:" + name + " 级别:" + adminLevel);
    }

    public String getAdminLevel() { return adminLevel; }
    public void setAdminLevel(String adminLevel) { this.adminLevel = adminLevel; }
}