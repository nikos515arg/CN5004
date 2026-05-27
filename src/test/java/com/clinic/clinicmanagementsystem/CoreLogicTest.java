package com.clinic.clinicmanagementsystem;

import com.clinic.clinicmanagementsystem.model.Appointment;
import com.clinic.clinicmanagementsystem.model.Doctor;
import com.clinic.clinicmanagementsystem.model.Patient;
import com.clinic.clinicmanagementsystem.service.ClinicService;
import com.clinic.clinicmanagementsystem.storage.FileManager;
import com.clinic.clinicmanagementsystem.util.ValidationUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreLogicTest {
    private static final List<Path> DATA_FILES = List.of(
            Paths.get("patients.csv"),
            Paths.get("doctors.csv"),
            Paths.get("appointments.csv")
    );

    @TempDir
    Path tempDirectory;

    private Path backupDirectory;

    @BeforeEach
    void protectProjectCsvFiles() throws IOException {
        backupDirectory = Files.createDirectory(tempDirectory.resolve("backup"));

        for (Path dataFile : DATA_FILES) {
            Path backupFile = backupDirectory.resolve(dataFile.getFileName());
            if (Files.exists(dataFile)) {
                Files.copy(dataFile, backupFile);
            }
            Files.deleteIfExists(dataFile);
        }
    }

    @AfterEach
    void restoreProjectCsvFiles() throws IOException {
        for (Path dataFile : DATA_FILES) {
            Files.deleteIfExists(dataFile);

            Path backupFile = backupDirectory.resolve(dataFile.getFileName());
            if (Files.exists(backupFile)) {
                Files.copy(backupFile, dataFile);
            }
        }
    }

    @Test
    void validatesIdFormats() {
        ClinicService service = new ClinicService();

        assertTrue(service.isPatientIdFormatValid("PAT1234"));
        assertFalse(service.isPatientIdFormatValid("1234"));
        assertFalse(service.isPatientIdFormatValid("PAT12"));
        assertFalse(service.isPatientIdFormatValid("PATABCDE"));

        assertTrue(service.isDoctorIdFormatValid("DOC1234"));
        assertFalse(service.isDoctorIdFormatValid("1234"));
        assertFalse(service.isDoctorIdFormatValid("DOC12"));
        assertFalse(service.isDoctorIdFormatValid("DOCABCDE"));

        assertTrue(service.isAppointmentIdFormatValid("APT1234"));
        assertFalse(service.isAppointmentIdFormatValid("1234"));
        assertFalse(service.isAppointmentIdFormatValid("APT12"));
        assertFalse(service.isAppointmentIdFormatValid("APTABCDE"));
    }

    @Test
    void modelObjectsStoreAndReturnTheirValues() {
        Patient patient = new Patient("PAT0001", "Maria", 30, "6900000000");
        patient.setEmail("maria@example.com");
        patient.setGender("Female");

        Doctor doctor = new Doctor("DOC0001", "Dr Nikos", "Dentist", "6911111111", 10, "Room 101", "nikos@example.com", "EKPA");
        Appointment appointment = new Appointment("APT0001", patient, doctor, LocalDate.now().plusDays(1), LocalTime.of(14, 0), "");

        assertEquals("PAT0001", patient.getId());
        assertEquals("maria@example.com", patient.getEmail());
        assertEquals("Female", patient.getGender());

        assertEquals("DOC0001", doctor.getId());
        assertEquals("Room 101", doctor.getRoomNumber());
        assertEquals("EKPA", doctor.getUniversity());

        assertEquals("APT0001", appointment.getId());
        assertEquals(LocalTime.of(14, 30), appointment.getEndTime());
        assertEquals("Scheduled", appointment.getStatus());
    }

    @Test
    void addsUpdatesAndDeletesPatientsWithRelatedAppointments() {
        ClinicService service = new ClinicService();
        Patient patient = patient("PAT0001", "Maria Papadopoulou");
        Doctor doctor = doctor("DOC0001", "Nikos Georgiou", "Room 101");

        assertTrue(service.addPatient(patient));
        assertFalse(service.addPatient(patient("PAT0001", "Duplicate Patient")));
        assertTrue(service.addDoctor(doctor));
        assertTrue(service.scheduleAppointment(appointment("APT0001", patient, doctor, LocalDate.now().plusDays(1), LocalTime.of(14, 0), 30)));

        Patient updatedPatient = patient("PAT0001", "Maria Updated");
        assertTrue(service.updatePatient("PAT0001", updatedPatient));
        assertEquals("Maria Updated", service.getPatients().get(0).getFullName());

        assertTrue(service.deletePatientById("PAT0001"));
        assertTrue(service.getPatients().isEmpty());
        assertTrue(service.getAppointments().isEmpty());
    }

    @Test
    void addsUpdatesAndDeletesDoctorsWithRoomRulesAndRelatedAppointments() {
        ClinicService service = new ClinicService();
        Patient patient = patient("PAT0001", "Maria Papadopoulou");
        Doctor doctor = doctor("DOC0001", "Nikos Georgiou", "Room 101");
        Doctor secondDoctor = doctor("DOC0002", "Eleni Dimitriou", "Room 102");

        assertTrue(service.addPatient(patient));
        assertTrue(service.addDoctor(doctor));
        assertFalse(service.addDoctor(doctor("DOC0001", "Duplicate Doctor", "Room 103")));
        assertFalse(service.addDoctor(doctor("DOC0003", "Duplicate Room", "Room 101")));
        assertFalse(service.addDoctor(new Doctor("DOC0004", "No Room", "Dentist")));
        assertTrue(service.addDoctor(secondDoctor));

        Doctor updatedDoctor = doctor("DOC0002", "Eleni Updated", "Room 103");
        assertTrue(service.updateDoctor("DOC0002", updatedDoctor));
        assertEquals("Room 103", service.getDoctors().get(1).getRoomNumber());

        assertTrue(service.scheduleAppointment(appointment("APT0001", patient, doctor, LocalDate.now().plusDays(1), LocalTime.of(14, 0), 30)));
        assertTrue(service.deleteDoctorById("DOC0001"));
        assertEquals(1, service.getDoctors().size());
        assertTrue(service.getAppointments().isEmpty());
    }

    @Test
    void schedulesAppointmentsWithOverlapAndDateRules() {
        ClinicService service = new ClinicService();
        Patient patient = patient("PAT0001", "Maria Papadopoulou");
        Patient secondPatient = patient("PAT0002", "Giorgos Nikolaou");
        Doctor doctor = doctor("DOC0001", "Nikos Georgiou", "Room 101");
        Doctor secondDoctor = doctor("DOC0002", "Eleni Dimitriou", "Room 102");
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        assertTrue(service.addPatient(patient));
        assertTrue(service.addPatient(secondPatient));
        assertTrue(service.addDoctor(doctor));
        assertTrue(service.addDoctor(secondDoctor));

        assertEquals("APT0001", service.generateNextAppointmentId());
        assertTrue(service.scheduleAppointment(appointment("APT0001", patient, doctor, tomorrow, LocalTime.of(14, 0), 60)));
        assertEquals("APT0002", service.generateNextAppointmentId());

        assertFalse(service.scheduleAppointment(appointment("APT0002", secondPatient, doctor, tomorrow, LocalTime.of(14, 30), 30)));
        assertTrue(service.scheduleAppointment(appointment("APT0002", secondPatient, doctor, tomorrow, LocalTime.of(15, 0), 30)));

        assertFalse(service.scheduleAppointment(appointment("APT0003", patient, secondDoctor, tomorrow, LocalTime.of(14, 30), 30)));
        assertTrue(service.scheduleAppointment(appointment("APT0003", patient, secondDoctor, tomorrow, LocalTime.of(15, 0), 30)));

        assertFalse(service.scheduleAppointment(appointment("APT0004", secondPatient, secondDoctor, LocalDate.now().minusDays(1), LocalTime.of(10, 0), 30)));
        assertFalse(service.scheduleAppointment(appointment("APT0005", secondPatient, secondDoctor, tomorrow, LocalTime.of(16, 0), 0)));
    }

    @Test
    void searchesPatientsDoctorsAndAppointments() {
        ClinicService service = new ClinicService();
        Patient patient = patient("PAT7001", "Μαρία Παπαδοπούλου");
        Doctor doctor = doctor("DOC1001", "Νίκος Γεωργίου", "Room 101");
        LocalDate tomorrow = LocalDate.now().plusDays(1);

        assertTrue(service.addPatient(patient));
        assertTrue(service.addDoctor(doctor));
        assertTrue(service.scheduleAppointment(new Appointment("APT0001", patient, doctor, tomorrow, LocalTime.of(14, 0), "Έλεγχος", 30, "Completed")));

        assertEquals(1, service.searchPatientsByNameSmart("maria").size());
        assertEquals(1, service.searchPatientsByNameSmart("7001").size());
        assertEquals(1, service.searchDoctorsByNameSmart("nikos").size());
        assertEquals(1, service.searchDoctorsByNameSmart("1001").size());
        assertEquals(1, service.searchDoctorsBySpecialization("dent").size());

        assertEquals(1, service.searchAppointments("maria", null, "All").size());
        assertEquals(1, service.searchAppointments("DOC1001", tomorrow, "Completed").size());
        assertTrue(service.searchAppointments("maria", tomorrow.plusDays(1), "Completed").isEmpty());
        assertTrue(service.searchAppointments("maria", tomorrow, "Scheduled").isEmpty());
    }

    @Test
    void normalizesGreekAndIdSearchText() {
        assertEquals("maria papadopoulou", ValidationUtils.normalizeForSmartSearch("Μαρία Παπαδοπούλου"));
        assertEquals("PAT7001", ValidationUtils.normalizeForIdSearch("pat-7001"));
    }

    @Test
    void savesAndLoadsCsvDataWithGreekText() {
        FileManager fileManager = new FileManager();
        Patient patient = new Patient(
                "PAT0001",
                "Μαρία Παπαδοπούλου",
                32,
                "6900000000",
                "Οδός 1, Αθήνα",
                "A+",
                "Πενικιλίνη",
                "Σημειώσεις",
                "Νίκος - 6911111111",
                "maria@example.com",
                "Female"
        );
        Doctor doctor = new Doctor("DOC0001", "Νίκος Γεωργίου", "Dentist", "6911111111", 12, "Room 101", "nikos@example.com", "EKPA");
        Appointment appointment = new Appointment("APT0001", patient, doctor, LocalDate.now().plusDays(1), LocalTime.of(14, 0), "Έλεγχος", 45, "Scheduled");

        fileManager.savePatients(List.of(patient));
        fileManager.saveDoctors(List.of(doctor));
        fileManager.saveAppointments(List.of(appointment));

        List<Patient> loadedPatients = fileManager.loadPatients();
        List<Doctor> loadedDoctors = fileManager.loadDoctors();
        List<Appointment> loadedAppointments = fileManager.loadAppointments(loadedPatients, loadedDoctors);

        assertEquals("Μαρία Παπαδοπούλου", loadedPatients.get(0).getFullName());
        assertEquals("Νίκος Γεωργίου", loadedDoctors.get(0).getFullName());
        assertEquals("Έλεγχος", loadedAppointments.get(0).getNotes());
        assertEquals(45, loadedAppointments.get(0).getDuration());
        assertNotNull(loadedAppointments.get(0).getPatient());
        assertNotNull(loadedAppointments.get(0).getDoctor());
    }

    @Test
    void missingCsvFilesReturnEmptyListsSafely() {
        FileManager fileManager = new FileManager();

        assertTrue(fileManager.loadPatients().isEmpty());
        assertTrue(fileManager.loadDoctors().isEmpty());
        assertTrue(fileManager.loadAppointments(List.of(), List.of()).isEmpty());
    }

    private Patient patient(String id, String fullName) {
        return new Patient(
                id,
                fullName,
                30,
                "6900000000",
                "Street 1, Athens, 10000, ATTICA",
                "A+",
                "",
                "",
                "Emergency Contact",
                fullName.toLowerCase().replace(" ", ".") + "@example.com",
                "Female"
        );
    }

    private Doctor doctor(String id, String fullName, String roomNumber) {
        return new Doctor(
                id,
                fullName,
                "Dentist",
                "6911111111",
                10,
                roomNumber,
                fullName.toLowerCase().replace(" ", ".") + "@example.com",
                "EKPA"
        );
    }

    private Appointment appointment(String id, Patient patient, Doctor doctor, LocalDate date, LocalTime time, int duration) {
        return new Appointment(id, patient, doctor, date, time, "", duration, "Scheduled");
    }
}
