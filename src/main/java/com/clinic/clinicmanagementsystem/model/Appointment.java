package com.clinic.clinicmanagementsystem.model;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Represents an appointment between a patient and a doctor.
 */
public class Appointment {
    private String id;
    private Patient patient;
    private Doctor doctor;
    private LocalDate date;
    private LocalTime time;
    private String notes;
    private int duration = 30;
    private String status = "Scheduled";

    public Appointment() {
    }

    public Appointment(String id, Patient patient, Doctor doctor, LocalDate date, LocalTime time, String notes) {
        this(id, patient, doctor, date, time, notes, 30, "Scheduled");
    }

    public Appointment(
            String id,
            Patient patient,
            Doctor doctor,
            LocalDate date,
            LocalTime time,
            String notes,
            int duration,
            String status
    ) {
        this.id = id;
        this.patient = patient;
        this.doctor = doctor;
        this.date = date;
        this.time = time;
        this.notes = notes;
        this.duration = duration;
        this.status = status;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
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

    public int getDuration() {
        return duration;
    }

    /**
     * Returns the calculated end time using the start time and duration.
     */
    public LocalTime getEndTime() {
        if (time == null) {
            return null;
        }

        int effectiveDuration = duration > 0 ? duration : 30;
        return time.plusMinutes(effectiveDuration);
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Appointment{id='" + id + "', patient=" + patient + ", doctor=" + doctor + "}";
    }
}