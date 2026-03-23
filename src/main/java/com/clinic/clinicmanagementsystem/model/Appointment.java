package com.clinic.clinicmanagementsystem.model;

import java.time.LocalDate;
import java.time.LocalTime;

public class Appointment {
    private int id;
    private Patient patient;
    private Doctor doctor;
    private LocalDate date;
    private LocalTime time;
    private String notes;

    public Appointment() {
    }

    public Appointment(int id, Patient patient, Doctor doctor, LocalDate date, LocalTime time, String notes) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.notes = notes;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Patient getPatient() {
        return patient;
    }

    public void setPatient(Patient patient) {
        this.patient = patient;
    }

    public Doctor getDoctor() {
        return doctor;
    }

    public void setDoctor(Doctor doctor) {
        this.doctor = doctor;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    @Override
    public String toString() {
        return "Appointment{id=" + id + ", patient=" + patient + ", doctor=" + doctor
                + ", date=" + date + ", time=" + time + ", notes='" + notes + "'}";
    }
}
