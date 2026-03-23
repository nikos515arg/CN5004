package com.clinic.clinicmanagementsystem.model;

public class Doctor {
    private int id;
    private String fullName;
    private String specialization;

    public Doctor() {
    }

    public Doctor(int id, String fullName, String specialization) {
        this.id = id;
        this.fullName = fullName;
        this.specialization = specialization;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    @Override
    public String toString() {
        return "Doctor{id=" + id + ", fullName='" + fullName + "', specialization='" + specialization + "'}";
    }
}
