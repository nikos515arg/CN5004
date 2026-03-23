package com.clinic.clinicmanagementsystem.service;

import com.clinic.clinicmanagementsystem.model.Appointment;
import com.clinic.clinicmanagementsystem.model.Doctor;
import com.clinic.clinicmanagementsystem.model.Patient;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class ClinicService {
    private List<Patient> patients;
    private List<Doctor> doctors;
    private List<Appointment> appointments;

    public ClinicService() {
        patients = new ArrayList<>();
        doctors = new ArrayList<>();
        appointments = new ArrayList<>();
    }

    public void addPatient(Patient patient) {
        patients.add(patient);
    }

    public void addDoctor(Doctor doctor) {
        doctors.add(doctor);
    }

    public boolean isDoctorAvailable(Doctor doctor, LocalDate date, LocalTime time) {
        for (Appointment appointment : appointments) {
            if (appointment.getDoctor() != null
                    && appointment.getDoctor().getId() == doctor.getId()
                    && appointment.getDate() != null
                    && appointment.getDate().equals(date)
                    && appointment.getTime() != null
                    && appointment.getTime().equals(time)) {
                return false;
            }
        }

        return true;
    }

    public boolean scheduleAppointment(Appointment appointment) {
        if (isDoctorAvailable(appointment.getDoctor(), appointment.getDate(), appointment.getTime())) {
            appointments.add(appointment);
            return true;
        }

        return false;
    }

    public List<Patient> getPatients() {
        return patients;
    }

    public List<Doctor> getDoctors() {
        return doctors;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        List<Appointment> matchingAppointments = new ArrayList<>();

        for (Appointment appointment : appointments) {
            if (appointment.getDate() != null && appointment.getDate().equals(date)) {
                matchingAppointments.add(appointment);
            }
        }

        return matchingAppointments;
    }

    public List<Doctor> searchDoctorsBySpecialization(String specialization) {
        List<Doctor> matchingDoctors = new ArrayList<>();
        String searchText = specialization.toLowerCase();

        for (Doctor doctor : doctors) {
            if (doctor.getSpecialization() != null
                    && doctor.getSpecialization().toLowerCase().contains(searchText)) {
                matchingDoctors.add(doctor);
            }
        }

        return matchingDoctors;
    }

    public List<Patient> searchPatientsByName(String name) {
        List<Patient> matchingPatients = new ArrayList<>();
        String searchText = name.toLowerCase();

        for (Patient patient : patients) {
            if (patient.getFullName() != null
                    && patient.getFullName().toLowerCase().contains(searchText)) {
                matchingPatients.add(patient);
            }
        }

        return matchingPatients;
    }
}
