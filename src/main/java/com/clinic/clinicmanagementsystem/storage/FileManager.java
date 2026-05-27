package com.clinic.clinicmanagementsystem.storage;

import com.clinic.clinicmanagementsystem.model.Appointment;
import com.clinic.clinicmanagementsystem.model.Doctor;
import com.clinic.clinicmanagementsystem.model.Patient;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles simple CSV file saving and loading for the clinic system.
 */
public class FileManager {
    private static final String PATIENTS_FILE = "patients.csv";
    private static final String DOCTORS_FILE = "doctors.csv";
    private static final String APPOINTMENTS_FILE = "appointments.csv";

    /**
     * Saves all patients to the patient CSV file.
     */
    public void savePatients(List<Patient> patients) {
        if (patients == null) {
            return;
        }

        // Each patient is written as one CSV line.
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(PATIENTS_FILE), StandardCharsets.UTF_8))) {
            for (Patient patient : patients) {
                if (patient == null) {
                    continue;
                }

                writer.write(toCsvValue(patient.getId()) + ","
                        + toCsvValue(patient.getFullName()) + ","
                        + patient.getAge() + ","
                        + toCsvValue(patient.getPhone()) + ","
                        + toCsvValue(patient.getAddress()) + ","
                        + toCsvValue(patient.getBloodType()) + ","
                        + toCsvValue(patient.getAllergies()) + ","
                        + toCsvValue(patient.getMedicalNotes()) + ","
                        + toCsvValue(patient.getEmergencyContact()) + ","
                        + toCsvValue(patient.getEmail()) + ","
                        + toCsvValue(patient.getGender()));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads patients from the patient CSV file.
     */
    public List<Patient> loadPatients() {
        List<Patient> patients = new ArrayList<>();
        File file = new File(PATIENTS_FILE);

        if (!file.exists()) {
            return patients;
        }

        // Older CSV files may have fewer columns, so defaults are used safely.
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;

            while ((line = reader.readLine()) != null) {
                List<String> parts = splitCsvLine(line);

                if (parts.size() >= 4) {
                    patients.add(new Patient(
                            normalizeLegacyId(getPart(parts, 0), "PAT"),
                            getPart(parts, 1),
                            parseInteger(getPart(parts, 2), 0),
                            getPart(parts, 3),
                            getPart(parts, 4),
                            getPart(parts, 5),
                            getPart(parts, 6),
                            getPart(parts, 7),
                            getPart(parts, 8),
                            getPart(parts, 9),
                            getPart(parts, 10)
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return patients;
    }

    /**
     * Saves all doctors to the doctor CSV file.
     */
    public void saveDoctors(List<Doctor> doctors) {
        if (doctors == null) {
            return;
        }

        // Each doctor is written as one CSV line.
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(DOCTORS_FILE), StandardCharsets.UTF_8))) {
            for (Doctor doctor : doctors) {
                if (doctor == null) {
                    continue;
                }

                writer.write(toCsvValue(doctor.getId()) + ","
                        + toCsvValue(doctor.getFullName()) + ","
                        + toCsvValue(doctor.getSpecialization()) + ","
                        + toCsvValue(doctor.getPhone()) + ","
                        + doctor.getYearsOfExperience() + ","
                        + toCsvValue(doctor.getRoomNumber()) + ","
                        + toCsvValue(doctor.getEmail()) + ","
                        + toCsvValue(doctor.getUniversity()));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads doctors from the doctor CSV file.
     */
    public List<Doctor> loadDoctors() {
        List<Doctor> doctors = new ArrayList<>();
        File file = new File(DOCTORS_FILE);

        if (!file.exists()) {
            return doctors;
        }

        // Older CSV files may have fewer columns, so defaults are used safely.
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;

            while ((line = reader.readLine()) != null) {
                List<String> parts = splitCsvLine(line);

                if (parts.size() >= 3) {
                    doctors.add(new Doctor(
                            normalizeLegacyId(getPart(parts, 0), "DOC"),
                            getPart(parts, 1),
                            getPart(parts, 2),
                            getPart(parts, 3),
                            parseInteger(getPart(parts, 4), 0),
                            getPart(parts, 5),
                            getPart(parts, 6),
                            getPart(parts, 7)
                    ));
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return doctors;
    }

    /**
     * Saves all appointments to the appointment CSV file.
     */
    public void saveAppointments(List<Appointment> appointments) {
        if (appointments == null) {
            return;
        }

        // Appointment files store linked patient and doctor IDs plus scheduling details.
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(new FileOutputStream(APPOINTMENTS_FILE), StandardCharsets.UTF_8))) {
            for (Appointment appointment : appointments) {
                if (appointment == null) {
                    continue;
                }

                String patientId = appointment.getPatient() != null ? appointment.getPatient().getId() : "";
                String doctorId = appointment.getDoctor() != null ? appointment.getDoctor().getId() : "";
                String date = appointment.getDate() != null ? appointment.getDate().toString() : "";
                String time = appointment.getTime() != null ? appointment.getTime().toString() : "";

                writer.write(toCsvValue(appointment.getId()) + ","
                        + toCsvValue(patientId) + ","
                        + toCsvValue(doctorId) + ","
                        + toCsvValue(date) + ","
                        + toCsvValue(time) + ","
                        + toCsvValue(appointment.getNotes()) + ","
                        + appointment.getDuration() + ","
                        + toCsvValue(appointment.getStatus()));
                writer.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    /**
     * Loads appointments and reconnects them to the loaded patients and doctors.
     */
    public List<Appointment> loadAppointments(List<Patient> patients, List<Doctor> doctors) {
        List<Appointment> appointments = new ArrayList<>();
        File file = new File(APPOINTMENTS_FILE);

        if (!file.exists()) {
            return appointments;
        }

        // Older CSV files may miss duration and status, so defaults are used safely.
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;

            while ((line = reader.readLine()) != null) {
                List<String> parts = splitCsvLine(line);

                if (parts.size() >= 6) {
                    String id = normalizeLegacyId(getPart(parts, 0), "APT");
                    String patientId = normalizeLegacyId(getPart(parts, 1), "PAT");
                    String doctorId = normalizeLegacyId(getPart(parts, 2), "DOC");
                    LocalDate date = parseDate(getPart(parts, 3));
                    LocalTime time = parseTime(getPart(parts, 4));
                    String notes = getPart(parts, 5);
                    int duration = parseInteger(getPart(parts, 6), 30);
                    String status = getPart(parts, 7).isEmpty() ? "Scheduled" : getPart(parts, 7);

                    Patient patient = findPatientById(patients, patientId);
                    Doctor doctor = findDoctorById(doctors, doctorId);

                    if (patient != null && doctor != null && date != null && time != null) {
                        appointments.add(new Appointment(id, patient, doctor, date, time, notes, duration, status));
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        return appointments;
    }

    /**
     * Finds a patient by ID in the provided list.
     */
    public Patient findPatientById(List<Patient> patients, String id) {
        if (patients == null) {
            return null;
        }

        String normalizedId = normalizeLegacyId(id, "PAT");
        for (Patient patient : patients) {
            if (patient != null && sameId(patient.getId(), normalizedId)) {
                return patient;
            }
        }

        return null;
    }

    /**
     * Finds a doctor by ID in the provided list.
     */
    public Doctor findDoctorById(List<Doctor> doctors, String id) {
        if (doctors == null) {
            return null;
        }

        String normalizedId = normalizeLegacyId(id, "DOC");
        for (Doctor doctor : doctors) {
            if (doctor != null && sameId(doctor.getId(), normalizedId)) {
                return doctor;
            }
        }

        return null;
    }

    private String getPart(List<String> parts, int index) {
        return index < parts.size() ? parts.get(index) : "";
    }

    private int parseInteger(String text, int defaultValue) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }

    private LocalDate parseDate(String text) {
        try {
            return text == null || text.isEmpty() ? null : LocalDate.parse(text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private LocalTime parseTime(String text) {
        try {
            return text == null || text.isEmpty() ? null : LocalTime.parse(text);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    private String normalizeLegacyId(String id, String prefix) {
        String value = id == null ? "" : id.trim().toUpperCase();
        if (value.isEmpty()) {
            return value;
        }

        if (value.matches("\\d+")) {
            return prefix + String.format("%04d", Integer.parseInt(value));
        }

        return value;
    }

    private boolean sameId(String firstId, String secondId) {
        return normalizeLegacyId(firstId, "").equals(normalizeLegacyId(secondId, ""));
    }

    private String toCsvValue(String text) {
        String value = text == null ? "" : text;
        boolean needsQuotes = value.contains(",") || value.contains("\"") || value.contains("\n") || value.contains("\r");
        String escapedValue = value.replace("\"", "\"\"");
        return needsQuotes ? "\"" + escapedValue + "\"" : escapedValue;
    }

    private List<String> splitCsvLine(String line) {
        List<String> values = new ArrayList<>();
        StringBuilder currentValue = new StringBuilder();
        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {
            char currentCharacter = line.charAt(i);

            if (currentCharacter == '\"') {
                if (insideQuotes && i + 1 < line.length() && line.charAt(i + 1) == '\"') {
                    currentValue.append('\"');
                    i++;
                } else {
                    insideQuotes = !insideQuotes;
                }
            } else if (currentCharacter == ',' && !insideQuotes) {
                values.add(currentValue.toString());
                currentValue.setLength(0);
            } else {
                currentValue.append(currentCharacter);
            }
        }

        values.add(currentValue.toString());
        return values;
    }
}