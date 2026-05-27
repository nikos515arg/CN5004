package com.clinic.clinicmanagementsystem.model;

/**
 * Represents a doctor available in the clinic system.
 */
public class Doctor {
    private String id;
    private String fullName;
    private String specialization;
    private String phone;
    private int yearsOfExperience;
    private String roomNumber;
    private String email;
    private String university;

    public Doctor() {
    }

    public Doctor(String id, String fullName, String specialization) {
        this(id, fullName, specialization, "", 0, "", "", "");
    }

    public Doctor(
            String id,
            String fullName,
            String specialization,
            String phone,
            int yearsOfExperience,
            String roomNumber,
            String email,
            String university
    ) {
        this.id = id;
        this.fullName = fullName;
        this.specialization = specialization;
        this.phone = phone;
        this.yearsOfExperience = yearsOfExperience;
        this.roomNumber = roomNumber;
        this.email = email;
        this.university = university;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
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

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public int getYearsOfExperience() {
        return yearsOfExperience;
    }

    public void setYearsOfExperience(int yearsOfExperience) {
        this.yearsOfExperience = yearsOfExperience;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getUniversity() {
        return university;
    }

    public void setUniversity(String university) {
        this.university = university;
    }

    @Override
    public String toString() {
        return "Doctor{id='" + id + "', fullName='" + fullName + "'}";
    }
}