package com.clinic.clinicmanagementsystem.model;

/**
 * Represents a patient stored by the clinic system.
 */
public class Patient {
    private String id;
    private String fullName;
    private int age;
    private String phone;
    // The address is stored as one formatted line, even though the UI collects it in separate fields.
    private String address;
    private String bloodType;
    private String allergies;
    private String medicalNotes;
    private String emergencyContact;
    private String email;
    private String gender;

    public Patient() {
    }

    public Patient(String id, String fullName, int age, String phone) {
        this(id, fullName, age, phone, "", "", "", "", "", "", "");
    }

    public Patient(
            String id,
            String fullName,
            int age,
            String phone,
            String address,
            String bloodType,
            String allergies,
            String medicalNotes,
            String emergencyContact,
            String email,
            String gender
    ) {
        this.id = id;
        this.fullName = fullName;
        this.age = age;
        this.phone = phone;
        this.address = address;
        this.bloodType = bloodType;
        this.allergies = allergies;
        this.medicalNotes = medicalNotes;
        this.emergencyContact = emergencyContact;
        this.email = email;
        this.gender = gender;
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

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getBloodType() {
        return bloodType;
    }

    public void setBloodType(String bloodType) {
        this.bloodType = bloodType;
    }

    public String getAllergies() {
        return allergies;
    }

    public void setAllergies(String allergies) {
        this.allergies = allergies;
    }

    public String getMedicalNotes() {
        return medicalNotes;
    }

    public void setMedicalNotes(String medicalNotes) {
        this.medicalNotes = medicalNotes;
    }

    public String getEmergencyContact() {
        return emergencyContact;
    }

    public void setEmergencyContact(String emergencyContact) {
        this.emergencyContact = emergencyContact;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    @Override
    public String toString() {
        return "Patient{id='" + id + "', fullName='" + fullName + "'}";
    }
}