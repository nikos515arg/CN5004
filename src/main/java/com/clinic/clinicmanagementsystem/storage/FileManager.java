package com.clinic.clinicmanagementsystem.storage;

import com.clinic.clinicmanagementsystem.model.Appointment;
import com.clinic.clinicmanagementsystem.model.Doctor;
import com.clinic.clinicmanagementsystem.model.Patient;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class FileManager {
    private static final String PATIENTS_FILE = "patients.csv";
    private static final String DOCTORS_FILE = "doctors.csv";
    private static final String APPOINTMENTS_FILE = "appointments.csv";

    public void savePatients(List<Patient> patients) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(PATIENTS_FILE))) {
            for (Patient patient : patients) {
                writer.write(patient.getId() + "," + patient.getFullName() + "," + patient.getAge() + ","
                        + patient.getPhone());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();
        File file = new File(PATIENTS_FILE);

        if (!file.exists()) {
            return patients;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);

                if (parts.length >= 4) {
                    int id = Integer.parseInt(parts[0]);
                    String fullName = parts[1];
                    int age = Integer.parseInt(parts[2]);
                    String phone = parts[3];

                    patients.add(new Patient(id, fullName, age, phone));
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }

        return patients;
    }

    public void saveDoctors(List<Doctor> doctors) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(DOCTORS_FILE))) {
            for (Doctor doctor : doctors) {
                writer.write(doctor.getId() + "," + doctor.getFullName() + "," + doctor.getSpecialization());
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        File file = new File(DOCTORS_FILE);

        if (!file.exists()) {
            return doctors;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", -1);

                if (parts.length >= 3) {
                    int id = Integer.parseInt(parts[0]);
                    String fullName = parts[1];
                    String specialization = parts[2];

                    doctors.add(new Doctor(id, fullName, specialization));
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }

        return doctors;
    }

    public void saveAppointments(List<Appointment> appointments) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(APPOINTMENTS_FILE))) {
            for (Appointment appointment : appointments) {
                int patientId = appointment.getPatient() != null ? appointment.getPatient().getId() : 0;
                int doctorId = appointment.getDoctor() != null ? appointment.getDoctor().getId() : 0;
                String date = appointment.getDate() != null ? appointment.getDate().toString() : "";
                String time = appointment.getTime() != null ? appointment.getTime().toString() : "";
                String notes = appointment.getNotes() != null ? appointment.getNotes() : "";

                writer.write(appointment.getId() + "," + patientId + "," + doctorId + "," + date + "," + time + ","
                        + notes);
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public List<Appointment> loadAppointments(List<Patient> patients, List<Doctor> doctors) {
        List<Appointment> appointments = new ArrayList<>();
        File file = new File(APPOINTMENTS_FILE);

        if (!file.exists()) {
            return appointments;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",", 6);

                if (parts.length >= 6) {
                    int id = Integer.parseInt(parts[0]);
                    int patientId = Integer.parseInt(parts[1]);
                    int doctorId = Integer.parseInt(parts[2]);
                    LocalDate date = LocalDate.parse(parts[3]);
                    LocalTime time = LocalTime.parse(parts[4]);
                    String notes = parts[5];

                    Patient patient = findPatientById(patients, patientId);
                    Doctor doctor = findDoctorById(doctors, doctorId);

                    appointments.add(new Appointment(id, patient, doctor, date, time, notes));
                }
            }
        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }

        return appointments;
    }

    public Patient findPatientById(List<Patient> patients, int id) {
        for (Patient patient : patients) {
            if (patient.getId() == id) {
                return patient;
            }
        }

        return null;
    }

    public Doctor findDoctorById(List<Doctor> doctors, int id) {
        for (Doctor doctor : doctors) {
            if (doctor.getId() == id) {
                return doctor;
            }
        }

        return null;
    }
}
