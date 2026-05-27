package com.clinic.clinicmanagementsystem.service;

import com.clinic.clinicmanagementsystem.model.Appointment;
import com.clinic.clinicmanagementsystem.model.Doctor;
import com.clinic.clinicmanagementsystem.model.Patient;
import com.clinic.clinicmanagementsystem.storage.FileManager;
import com.clinic.clinicmanagementsystem.util.ValidationUtils;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Handles the main clinic operations for patients, doctors, and appointments.
 */
public class ClinicService {
    private static final Pattern PATIENT_ID_PATTERN = Pattern.compile("PAT(\\d{4})", Pattern.CASE_INSENSITIVE);
    private static final Pattern DOCTOR_ID_PATTERN = Pattern.compile("DOC(\\d{4})", Pattern.CASE_INSENSITIVE);
    private static final Pattern APPOINTMENT_ID_PATTERN = Pattern.compile("APT(\\d{4})", Pattern.CASE_INSENSITIVE);

    private List<Patient> patients;
    private List<Doctor> doctors;
    private List<Appointment> appointments;
    private FileManager fileManager;

    public ClinicService() {
        fileManager = new FileManager();
        loadAllData();
    }

    /**
     * Adds a patient when the formatted ID is unique.
     */
    public boolean addPatient(Patient patient) {
        if (patient == null || !isPatientIdFormatValid(patient.getId()) || hasPatientId(patient.getId())) {
            return false;
        }

        patient.setId(normalizeId(patient.getId()));
        patients.add(patient);
        saveAllData();
        return true;
    }

    /**
     * Adds a doctor when the formatted ID is unique and the room is free.
     */
    public boolean addDoctor(Doctor doctor) {
        if (doctor == null
                || !isDoctorIdFormatValid(doctor.getId())
                || normalizeText(doctor.getRoomNumber()).isEmpty()
                || hasDoctorId(doctor.getId())) {
            return false;
        }

        if (isRoomNumberAssignedToAnotherDoctor(doctor.getRoomNumber(), null)) {
            return false;
        }

        doctor.setId(normalizeId(doctor.getId()));
        doctors.add(doctor);
        saveAllData();
        return true;
    }

    /**
     * Updates an existing patient and allows changing the ID when it stays unique.
     */
    public boolean updatePatient(String originalId, Patient updatedPatient) {
        if (updatedPatient == null || !isPatientIdFormatValid(originalId) || !isPatientIdFormatValid(updatedPatient.getId())) {
            return false;
        }

        Patient existingPatient = findPatientById(originalId);
        if (existingPatient == null) {
            return false;
        }

        if (!sameId(originalId, updatedPatient.getId()) && hasPatientId(updatedPatient.getId())) {
            return false;
        }

        updateAppointmentPatientReferences(originalId, existingPatient);
        existingPatient.setId(normalizeId(updatedPatient.getId()));
        existingPatient.setFullName(updatedPatient.getFullName());
        existingPatient.setAge(updatedPatient.getAge());
        existingPatient.setPhone(updatedPatient.getPhone());
        existingPatient.setAddress(updatedPatient.getAddress());
        existingPatient.setBloodType(updatedPatient.getBloodType());
        existingPatient.setAllergies(updatedPatient.getAllergies());
        existingPatient.setMedicalNotes(updatedPatient.getMedicalNotes());
        existingPatient.setEmergencyContact(updatedPatient.getEmergencyContact());
        existingPatient.setEmail(updatedPatient.getEmail());
        existingPatient.setGender(updatedPatient.getGender());

        saveAllData();
        return true;
    }

    /**
     * Updates an existing doctor and allows changing the ID when it stays unique.
     */
    public boolean updateDoctor(String originalId, Doctor updatedDoctor) {
        if (updatedDoctor == null
                || !isDoctorIdFormatValid(originalId)
                || !isDoctorIdFormatValid(updatedDoctor.getId())
                || normalizeText(updatedDoctor.getRoomNumber()).isEmpty()) {
            return false;
        }

        Doctor existingDoctor = findDoctorById(originalId);
        if (existingDoctor == null) {
            return false;
        }

        if (!sameId(originalId, updatedDoctor.getId()) && hasDoctorId(updatedDoctor.getId())) {
            return false;
        }

        if (isRoomNumberAssignedToAnotherDoctor(updatedDoctor.getRoomNumber(), originalId)) {
            return false;
        }

        updateAppointmentDoctorReferences(originalId, existingDoctor);
        existingDoctor.setId(normalizeId(updatedDoctor.getId()));
        existingDoctor.setFullName(updatedDoctor.getFullName());
        existingDoctor.setSpecialization(updatedDoctor.getSpecialization());
        existingDoctor.setPhone(updatedDoctor.getPhone());
        existingDoctor.setYearsOfExperience(updatedDoctor.getYearsOfExperience());
        existingDoctor.setRoomNumber(updatedDoctor.getRoomNumber());
        existingDoctor.setEmail(updatedDoctor.getEmail());
        existingDoctor.setUniversity(updatedDoctor.getUniversity());

        saveAllData();
        return true;
    }

    /**
     * Updates an existing appointment while keeping duplicate-ID and scheduling protection.
     */
    public boolean updateAppointment(String originalId, Appointment updatedAppointment) {
        if (!isValidAppointment(updatedAppointment)
                || !isAppointmentIdFormatValid(originalId)
                || isDateInPast(updatedAppointment.getDate())) {
            return false;
        }

        Appointment existingAppointment = findAppointmentById(originalId);
        if (existingAppointment == null) {
            return false;
        }

        if (!sameId(originalId, updatedAppointment.getId()) && hasAppointmentId(updatedAppointment.getId())) {
            return false;
        }

        if (!isDoctorAvailableForUpdate(
                originalId,
                updatedAppointment.getDoctor(),
                updatedAppointment.getDate(),
                updatedAppointment.getTime(),
                updatedAppointment.getDuration()
        )) {
            return false;
        }

        if (!isPatientAvailableForUpdate(
                originalId,
                updatedAppointment.getPatient(),
                updatedAppointment.getDate(),
                updatedAppointment.getTime(),
                updatedAppointment.getDuration()
        )) {
            return false;
        }

        applyAppointmentDefaults(updatedAppointment);
        existingAppointment.setId(normalizeId(updatedAppointment.getId()));
        existingAppointment.setPatient(updatedAppointment.getPatient());
        existingAppointment.setDoctor(updatedAppointment.getDoctor());
        existingAppointment.setDate(updatedAppointment.getDate());
        existingAppointment.setTime(updatedAppointment.getTime());
        existingAppointment.setNotes(updatedAppointment.getNotes());
        existingAppointment.setDuration(updatedAppointment.getDuration());
        existingAppointment.setStatus(updatedAppointment.getStatus());

        saveAllData();
        return true;
    }

    /**
     * Deletes a patient by ID and removes related appointments.
     */
    public boolean deletePatientById(String patientId) {
        if (!isPatientIdFormatValid(patientId)) {
            return false;
        }

        boolean patientRemoved = patients.removeIf(patient -> patient != null && sameId(patient.getId(), patientId));
        if (!patientRemoved) {
            return false;
        }

        appointments.removeIf(appointment -> appointment != null
                && appointment.getPatient() != null
                && sameId(appointment.getPatient().getId(), patientId));

        saveAllData();
        return true;
    }

    /**
     * Deletes a doctor by ID and removes related appointments.
     */
    public boolean deleteDoctorById(String doctorId) {
        if (!isDoctorIdFormatValid(doctorId)) {
            return false;
        }

        boolean doctorRemoved = doctors.removeIf(doctor -> doctor != null && sameId(doctor.getId(), doctorId));
        if (!doctorRemoved) {
            return false;
        }

        appointments.removeIf(appointment -> appointment != null
                && appointment.getDoctor() != null
                && sameId(appointment.getDoctor().getId(), doctorId));

        saveAllData();
        return true;
    }

    /**
     * Deletes an appointment by ID.
     */
    public boolean deleteAppointmentById(String appointmentId) {
        if (!isAppointmentIdFormatValid(appointmentId)) {
            return false;
        }

        boolean appointmentRemoved = appointments.removeIf(appointment -> appointment != null
                && sameId(appointment.getId(), appointmentId));

        if (appointmentRemoved) {
            saveAllData();
        }

        return appointmentRemoved;
    }

    /**
     * Checks whether a doctor is free for the requested time range.
     */
    public boolean isDoctorAvailable(Doctor doctor, LocalDate date, LocalTime time) {
        return isDoctorAvailable(doctor, date, time, 30);
    }

    /**
     * Checks whether a doctor is free for the requested time range and duration.
     */
    public boolean isDoctorAvailable(Doctor doctor, LocalDate date, LocalTime time, int duration) {
        if (doctor == null || date == null || time == null || duration <= 0) {
            return false;
        }

        for (Appointment appointment : appointments) {
            if (appointment != null
                    && appointment.getDoctor() != null
                    && sameId(appointment.getDoctor().getId(), doctor.getId())
                    && date.equals(appointment.getDate())
                    && hasTimeOverlap(time, duration, appointment.getTime(), appointment.getDuration())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Checks whether a patient is free for the requested time range.
     */
    public boolean isPatientAvailable(Patient patient, LocalDate date, LocalTime time) {
        return isPatientAvailable(patient, date, time, 30);
    }

    /**
     * Checks whether a patient is free for the requested time range and duration.
     */
    public boolean isPatientAvailable(Patient patient, LocalDate date, LocalTime time, int duration) {
        if (patient == null || date == null || time == null || duration <= 0) {
            return false;
        }

        for (Appointment appointment : appointments) {
            if (appointment != null
                    && appointment.getPatient() != null
                    && sameId(appointment.getPatient().getId(), patient.getId())
                    && date.equals(appointment.getDate())
                    && hasTimeOverlap(time, duration, appointment.getTime(), appointment.getDuration())) {
                return false;
            }
        }

        return true;
    }

    /**
     * Schedules an appointment when the ID is unique and everyone is available.
     */
    public boolean scheduleAppointment(Appointment appointment) {
        if (!isValidAppointment(appointment)
                || isDateInPast(appointment.getDate())
                || hasAppointmentId(appointment.getId())) {
            return false;
        }

        if (!isDoctorAvailable(appointment.getDoctor(), appointment.getDate(), appointment.getTime(), appointment.getDuration())) {
            return false;
        }

        if (!isPatientAvailable(appointment.getPatient(), appointment.getDate(), appointment.getTime(), appointment.getDuration())) {
            return false;
        }

        applyAppointmentDefaults(appointment);
        appointment.setId(normalizeId(appointment.getId()));
        appointments.add(appointment);
        saveAllData();
        return true;
    }

    /**
     * Saves all current data to the CSV files.
     */
    public void saveAllData() {
        fileManager.savePatients(patients);
        fileManager.saveDoctors(doctors);
        fileManager.saveAppointments(appointments);
    }

    /**
     * Reloads all saved data from the CSV files.
     */
    public void loadAllData() {
        patients = fileManager.loadPatients();
        doctors = fileManager.loadDoctors();
        appointments = fileManager.loadAppointments(patients, doctors);
    }

    public List<Patient> getPatients() {
        return patients;
    }

    public List<Patient> getPatientsSortedByName() {
        List<Patient> sortedPatients = new ArrayList<>(patients);
        sortPatientsByName(sortedPatients);
        return sortedPatients;
    }

    public List<Doctor> getDoctors() {
        return doctors;
    }

    public List<Doctor> getDoctorsSortedByName() {
        List<Doctor> sortedDoctors = new ArrayList<>(doctors);
        sortDoctorsByName(sortedDoctors);
        return sortedDoctors;
    }

    public List<Appointment> getAppointments() {
        return appointments;
    }

    public List<Appointment> getAppointmentsSortedByDateTime() {
        List<Appointment> sortedAppointments = new ArrayList<>(appointments);
        sortedAppointments.sort(Comparator
                .comparing(Appointment::getDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Appointment::getTime, Comparator.nullsLast(Comparator.naturalOrder())));
        return sortedAppointments;
    }

    public List<Appointment> getAppointmentsByDate(LocalDate date) {
        List<Appointment> matchingAppointments = new ArrayList<>();

        if (date == null) {
            return matchingAppointments;
        }

        for (Appointment appointment : appointments) {
            if (appointment != null && date.equals(appointment.getDate())) {
                matchingAppointments.add(appointment);
            }
        }

        return matchingAppointments;
    }

    /**
     * Searches appointments by patient, doctor, appointment ID, date, and status.
     */
    public List<Appointment> searchAppointments(String searchText, LocalDate date, String status) {
        List<Appointment> matchingAppointments = new ArrayList<>();
        String normalizedNameSearch = ValidationUtils.normalizeForSmartSearch(searchText);
        String normalizedIdSearch = ValidationUtils.normalizeForIdSearch(searchText);
        String selectedStatus = normalizeText(status);

        for (Appointment appointment : appointments) {
            if (appointment == null) {
                continue;
            }

            if (date != null && !date.equals(appointment.getDate())) {
                continue;
            }

            if (!selectedStatus.isEmpty()
                    && !selectedStatus.equalsIgnoreCase("All")
                    && !normalizeStatus(appointment.getStatus()).equalsIgnoreCase(selectedStatus)) {
                continue;
            }

            if (!appointmentMatchesSearchText(appointment, normalizedNameSearch, normalizedIdSearch)) {
                continue;
            }

            matchingAppointments.add(appointment);
        }

        matchingAppointments.sort(Comparator
                .comparing(Appointment::getDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Appointment::getTime, Comparator.nullsLast(Comparator.naturalOrder())));
        return matchingAppointments;
    }

    /**
     * Returns all appointments for the selected doctor, sorted by date and time.
     */
    public List<Appointment> getAppointmentsForDoctor(Doctor doctor) {
        List<Appointment> doctorAppointments = new ArrayList<>();

        if (doctor == null) {
            return doctorAppointments;
        }

        for (Appointment appointment : appointments) {
            if (appointment != null
                    && appointment.getDoctor() != null
                    && sameId(appointment.getDoctor().getId(), doctor.getId())) {
                doctorAppointments.add(appointment);
            }
        }

        doctorAppointments.sort(Comparator
                .comparing(Appointment::getDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Appointment::getTime, Comparator.nullsLast(Comparator.naturalOrder())));
        return doctorAppointments;
    }

    /**
     * Returns all appointments for the selected patient, sorted by date and time.
     */
    public List<Appointment> getAppointmentsForPatient(Patient patient) {
        List<Appointment> patientAppointments = new ArrayList<>();

        if (patient == null) {
            return patientAppointments;
        }

        for (Appointment appointment : appointments) {
            if (appointment != null
                    && appointment.getPatient() != null
                    && sameId(appointment.getPatient().getId(), patient.getId())) {
                patientAppointments.add(appointment);
            }
        }

        patientAppointments.sort(Comparator
                .comparing(Appointment::getDate, Comparator.nullsLast(Comparator.naturalOrder()))
                .thenComparing(Appointment::getTime, Comparator.nullsLast(Comparator.naturalOrder())));
        return patientAppointments;
    }

    public List<Doctor> searchDoctorsBySpecialization(String specialization) {
        List<Doctor> matchingDoctors = new ArrayList<>();
        String searchText = safeLowerCase(specialization);

        for (Doctor doctor : doctors) {
            if (safeLowerCase(doctor.getSpecialization()).contains(searchText)) {
                matchingDoctors.add(doctor);
            }
        }

        sortDoctorsByName(matchingDoctors);
        return matchingDoctors;
    }

    public List<Patient> searchPatientsByName(String name) {
        List<Patient> matchingPatients = new ArrayList<>();
        String searchText = safeLowerCase(name);

        for (Patient patient : patients) {
            if (safeLowerCase(patient.getFullName()).contains(searchText)) {
                matchingPatients.add(patient);
            }
        }

        sortPatientsByName(matchingPatients);
        return matchingPatients;
    }

    /**
     * Searches patients by name or ID with Greek and Greeklish-friendly name matching.
     */
    public List<Patient> searchPatientsByNameSmart(String searchText) {
        String normalizedSearchText = ValidationUtils.normalizeForSmartSearch(searchText);
        String normalizedIdSearchText = ValidationUtils.normalizeForIdSearch(searchText);
        if (normalizedSearchText.isEmpty() && normalizedIdSearchText.isEmpty()) {
            return getPatientsSortedByName();
        }

        List<Patient> exactIdMatches = new ArrayList<>();
        List<Patient> startsWithMatches = new ArrayList<>();
        List<Patient> containsMatches = new ArrayList<>();

        for (Patient patient : patients) {
            if (patient == null) {
                continue;
            }

            String normalizedName = ValidationUtils.normalizeForSmartSearch(patient.getFullName());
            String normalizedPatientId = ValidationUtils.normalizeForIdSearch(patient.getId());

            if (isExactIdMatch(normalizedPatientId, normalizedIdSearchText)) {
                exactIdMatches.add(patient);
            } else if (startsWithIdOrName(normalizedPatientId, normalizedName, normalizedIdSearchText, normalizedSearchText)) {
                startsWithMatches.add(patient);
            } else if (containsIdOrName(normalizedPatientId, normalizedName, normalizedIdSearchText, normalizedSearchText)) {
                containsMatches.add(patient);
            }
        }

        sortPatientsByName(exactIdMatches);
        sortPatientsByName(startsWithMatches);
        sortPatientsByName(containsMatches);
        exactIdMatches.addAll(startsWithMatches);
        exactIdMatches.addAll(containsMatches);
        return exactIdMatches;
    }

    /**
     * Searches doctors by name or ID with Greek and Greeklish-friendly name matching.
     */
    public List<Doctor> searchDoctorsByNameSmart(String searchText) {
        String normalizedSearchText = ValidationUtils.normalizeForSmartSearch(searchText);
        String normalizedIdSearchText = ValidationUtils.normalizeForIdSearch(searchText);
        if (normalizedSearchText.isEmpty() && normalizedIdSearchText.isEmpty()) {
            return getDoctorsSortedByName();
        }

        List<Doctor> exactIdMatches = new ArrayList<>();
        List<Doctor> startsWithMatches = new ArrayList<>();
        List<Doctor> containsMatches = new ArrayList<>();

        for (Doctor doctor : doctors) {
            if (doctor == null) {
                continue;
            }

            String normalizedName = ValidationUtils.normalizeForSmartSearch(doctor.getFullName());
            String normalizedDoctorId = ValidationUtils.normalizeForIdSearch(doctor.getId());

            if (isExactIdMatch(normalizedDoctorId, normalizedIdSearchText)) {
                exactIdMatches.add(doctor);
            } else if (startsWithIdOrName(normalizedDoctorId, normalizedName, normalizedIdSearchText, normalizedSearchText)) {
                startsWithMatches.add(doctor);
            } else if (containsIdOrName(normalizedDoctorId, normalizedName, normalizedIdSearchText, normalizedSearchText)) {
                containsMatches.add(doctor);
            }
        }

        sortDoctorsByName(exactIdMatches);
        sortDoctorsByName(startsWithMatches);
        sortDoctorsByName(containsMatches);
        exactIdMatches.addAll(startsWithMatches);
        exactIdMatches.addAll(containsMatches);
        return exactIdMatches;
    }
    /**
     * Returns the next available appointment ID in APT1234 format.
     */
    public String generateNextAppointmentId() {
        int highestNumber = 0;

        for (Appointment appointment : appointments) {
            highestNumber = Math.max(highestNumber, extractIdNumber(appointment != null ? appointment.getId() : null, APPOINTMENT_ID_PATTERN));
        }

        return formatGeneratedId("APT", highestNumber + 1);
    }

    /**
     * Returns the next available patient ID in PAT1234 format.
     */
    public String generateNextPatientId() {
        int highestNumber = 0;
        boolean foundPatientId = false;

        for (Patient patient : patients) {
            int idNumber = extractFormattedIdNumber(patient != null ? patient.getId() : null, PATIENT_ID_PATTERN);
            if (idNumber > 0) {
                highestNumber = Math.max(highestNumber, idNumber);
                foundPatientId = true;
            }
        }

        int nextNumber = foundPatientId ? highestNumber + 1 : 7001;
        return findAvailablePatientId(nextNumber);
    }

    /**
     * Returns the next available doctor ID in DOC1234 format.
     */
    public String generateNextDoctorId() {
        int highestNumber = 0;
        boolean foundDoctorId = false;

        for (Doctor doctor : doctors) {
            int idNumber = extractFormattedIdNumber(doctor != null ? doctor.getId() : null, DOCTOR_ID_PATTERN);
            if (idNumber > 0) {
                highestNumber = Math.max(highestNumber, idNumber);
                foundDoctorId = true;
            }
        }

        int nextNumber = foundDoctorId ? highestNumber + 1 : 1001;
        return findAvailableDoctorId(nextNumber);
    }

    public boolean hasPatientId(String patientId) {
        return findPatientById(patientId) != null;
    }

    public boolean hasDoctorId(String doctorId) {
        return findDoctorById(doctorId) != null;
    }

    public boolean hasAppointmentId(String appointmentId) {
        return findAppointmentById(appointmentId) != null;
    }

    /**
     * Checks whether a room number already belongs to another doctor.
     */
    public boolean isRoomNumberAssignedToAnotherDoctor(String roomNumber, String ignoredDoctorId) {
        String normalizedRoomNumber = normalizeText(roomNumber);
        if (normalizedRoomNumber.isEmpty()) {
            return false;
        }

        for (Doctor doctor : doctors) {
            if (doctor == null) {
                continue;
            }

            if (sameId(doctor.getId(), ignoredDoctorId)) {
                continue;
            }

            if (normalizedRoomNumber.equalsIgnoreCase(normalizeText(doctor.getRoomNumber()))) {
                return true;
            }
        }

        return false;
    }

    public boolean isPatientIdFormatValid(String patientId) {
        return matchesPattern(patientId, PATIENT_ID_PATTERN);
    }

    public boolean isDoctorIdFormatValid(String doctorId) {
        return matchesPattern(doctorId, DOCTOR_ID_PATTERN);
    }

    public boolean isAppointmentIdFormatValid(String appointmentId) {
        return matchesPattern(appointmentId, APPOINTMENT_ID_PATTERN);
    }

    public void addSampleDataIfEmpty() {
        boolean dataAdded = false;

        if (patients.isEmpty()) {
            patients.addAll(createGreekSamplePatients());
            dataAdded = true;
        }

        if (doctors.isEmpty()) {
            doctors.addAll(createGreekSampleDoctors());
            dataAdded = true;
        }

        if (appointments.isEmpty() && !patients.isEmpty() && !doctors.isEmpty()) {
            dataAdded = addGreekSampleAppointments() || dataAdded;
        }

        if (dataAdded) {
            saveAllData();
        }
    }

    /**
     * Replaces the current in-memory data with the full sample dataset.
     */
    public void replaceWithSampleData() {
        patients.clear();
        doctors.clear();
        appointments.clear();

        patients.addAll(createGreekSamplePatients());
        doctors.addAll(createGreekSampleDoctors());
        addGreekSampleAppointments();
        saveAllData();
    }
    private List<Doctor> createGreekSampleDoctors() {
        List<Doctor> sampleDoctors = new ArrayList<>();
        String[] doctorNames = {
                "Nikos Argyrakis", "Paraskevi Tzavara", "Giannis Papadopoulos", "Maria Dimitriou",
                "Eleni Karagianni", "Konstantinos Stamatiou", "Anastasia Manolaki", "Spyros Theodoridis",
                "Aikaterini Vlachou", "Christos Kalogerakis", "Sofia Alexiou", "Dimitris Antonopoulos",
                "Vasiliki Ioannou", "Michalis Petridis", "Ioanna Kostopoulou", "Theodoros Nikolaou",
                "Katerina Stefanidou", "Panagiotis Lampropoulos", "Despina Chatzigeorgiou", "Alexandros Mavridis"
        };
        String[] specializations = {
                "Cardiologist", "Dentist", "Dermatologist", "Neurologist", "General Practitioner",
                "Orthodontist", "Gynecologist", "Periodontist", "Pediatric Dentist", "Endodontist",
                "Prosthodontist", "Oral Surgeon", "Dentist", "Dermatologist", "Cardiologist",
                "Neurologist", "General Practitioner", "Pediatric Dentist", "Gynecologist", "Orthodontist"
        };
        String[] universities = {
                "EKPA", "Aristotle University of Thessaloniki", "University of Patras", "University of Crete",
                "University of Oxford", "University of Cambridge", "Harvard Medical School", "Karolinska Institute",
                "University of Milan", "EKPA", "Aristotle University of Thessaloniki", "University of Patras",
                "University of Crete", "University of Oxford", "University of Cambridge", "Harvard Medical School",
                "Karolinska Institute", "University of Milan", "EKPA", "University of Crete"
        };

        for (int i = 0; i < doctorNames.length; i++) {
            int doctorNumber = 1001 + i;
            sampleDoctors.add(new Doctor(
                    formatGeneratedId("DOC", doctorNumber),
                    doctorNames[i],
                    specializations[i],
                    String.format("69%08d", 300001 + i),
                    6 + (i % 19),
                    "Room " + (101 + i),
                    String.format("doctor%04d@smilezone.gr", doctorNumber),
                    universities[i]
            ));
        }

        return sampleDoctors;
    }

    private List<Patient> createGreekSamplePatients() {
        List<Patient> samplePatients = new ArrayList<>();
        String[] maleFirstNames = {
                "Nikos", "Giorgos", "Dimitris", "Kostas", "Panagiotis", "Christos",
                "Michalis", "Antonis", "Spyros", "Vasilis", "Thanasis", "Alexandros"
        };
        String[] femaleFirstNames = {
                "Maria", "Eleni", "Anna", "Sofia", "Katerina", "Paraskevi",
                "Despina", "Vasiliki", "Anastasia", "Ioanna", "Evangelia", "Christina"
        };
        String[] maleLastNames = {
                "Papadopoulos", "Nikolaou", "Dimitriou", "Karagiannis", "Antoniou",
                "Georgiou", "Vasileiou", "Stamatiou", "Michailidis", "Athanasiou",
                "Lampropoulos", "Theodoridis", "Mavridis", "Petridis", "Ioannidis"
        };
        String[] femaleLastNames = {
                "Papadopoulou", "Nikolaou", "Dimitriou", "Karagianni", "Antoniou",
                "Georgiou", "Vasileiou", "Stamatiou", "Michailidou", "Athanasiou",
                "Lampropoulou", "Theodoridou", "Mavridou", "Petridou", "Ioannidou"
        };
        String[] streets = {
                "Fokionos Negri", "Solonos", "Tsimiski", "Ermou", "Patision", "Kifisias",
                "Egnatia", "Mitropoleos", "25is Martiou", "Venizelou", "Dimokratias", "Agiou Dimitriou"
        };
        String[] cities = {
                "Athens", "Thessaloniki", "Patras", "Heraklion", "Larisa",
                "Volos", "Ioannina", "Kalamata", "Chania", "Alexandroupoli"
        };
        String[] postalCodes = {"11361", "54622", "26221", "71202", "41221", "38221", "45221", "24100", "73131", "68100"};
        String[] regions = {
                "ATTICA", "CENTRAL MACEDONIA", "WESTERN GREECE", "CRETE", "THESSALY",
                "THESSALY", "EPIRUS", "PELOPONNESE", "CRETE", "EAST MACEDONIA AND THRACE"
        };
        String[] bloodTypes = {"A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"};
        String[] allergies = {"", "Penicillin", "", "Pollen", "", "Dust", "", "Seafood", "", "Lactose"};
        String[] medicalNotes = {
                "Annual preventive check-up.", "Needs follow-up blood tests.", "History of migraines.",
                "Under thyroid medication.", "Reports mild back pain.", "No significant medical history.",
                "Monitoring blood pressure.", "Seasonal allergies noted."
        };
        String[] emergencyNames = {"Eleni", "Giorgos", "Sofia", "Kostas", "Anna", "Manolis", "Despina", "Vasilis"};

        for (int i = 0; i < 100; i++) {
            boolean male = i < 50;
            String[] firstNames = male ? maleFirstNames : femaleFirstNames;
            String[] lastNames = male ? maleLastNames : femaleLastNames;
            String firstName = firstNames[i % firstNames.length];
            String lastName = lastNames[(i * 7) % lastNames.length];
            int patientNumber = 7001 + i;
            int locationIndex = i % cities.length;
            String address = streets[i % streets.length] + " " + (10 + (i * 3) % 90)
                    + ", " + cities[locationIndex]
                    + ", " + postalCodes[locationIndex]
                    + ", " + regions[locationIndex];
            String emergencyContact = emergencyNames[i % emergencyNames.length]
                    + " " + lastName
                    + " - " + String.format("69%08d", 600001 + i);

            samplePatients.add(new Patient(
                    formatGeneratedId("PAT", patientNumber),
                    firstName + " " + lastName,
                    18 + (i * 7) % 68,
                    String.format("69%08d", 100001 + i),
                    address,
                    bloodTypes[i % bloodTypes.length],
                    allergies[i % allergies.length],
                    medicalNotes[i % medicalNotes.length],
                    emergencyContact,
                    String.format("patient%04d@smilezone.gr", patientNumber),
                    male ? "Male" : "Female"
            ));
        }

        return samplePatients;
    }

    private boolean addGreekSampleAppointments() {
        boolean appointmentAdded = false;
        int[] durations = {15, 30, 45, 60, 90, 120};
        String[] appointmentNotes = {
                "Routine follow-up consultation.", "Cleaning and preventive dental visit.", "Dermatology review appointment.",
                "Neurology assessment follow-up.", "General health monitoring visit.", "Short re-examination visit."
        };
        int doctorLimit = Math.min(Math.min(doctors.size(), patients.size() / 2), 20);
        int appointmentNumber = 4001;

        for (int i = 0; i < doctorLimit; i++) {
            Doctor doctor = doctors.get(i);
            Patient firstPatient = patients.get(i * 2);
            Patient secondPatient = patients.get(i * 2 + 1);
            LocalDate appointmentDate = LocalDate.now().plusDays(1 + (i % 10));
            LocalTime firstTime = LocalTime.of(9 + (i % 3), (i % 2) * 15);
            LocalTime secondTime = LocalTime.of(14 + (i % 2), (i % 2) * 15);

            appointmentAdded = addSampleAppointment(new Appointment(
                    formatGeneratedId("APT", appointmentNumber++),
                    firstPatient,
                    doctor,
                    appointmentDate,
                    firstTime,
                    i % 5 == 0 ? "" : appointmentNotes[i % appointmentNotes.length],
                    durations[i % durations.length],
                    "Scheduled"
            )) || appointmentAdded;

            appointmentAdded = addSampleAppointment(new Appointment(
                    formatGeneratedId("APT", appointmentNumber++),
                    secondPatient,
                    doctor,
                    appointmentDate,
                    secondTime,
                    i % 4 == 0 ? "" : appointmentNotes[(i + 2) % appointmentNotes.length],
                    durations[(i + 2) % durations.length],
                    i % 7 == 0 ? "Cancelled" : "Scheduled"
            )) || appointmentAdded;
        }

        return appointmentAdded;
    }
    private Patient findPatientById(String patientId) {
        String normalizedPatientId = normalizeId(patientId);
        for (Patient patient : patients) {
            if (patient != null && sameId(patient.getId(), normalizedPatientId)) {
                return patient;
            }
        }

        return null;
    }

    private Doctor findDoctorById(String doctorId) {
        String normalizedDoctorId = normalizeId(doctorId);
        for (Doctor doctor : doctors) {
            if (doctor != null && sameId(doctor.getId(), normalizedDoctorId)) {
                return doctor;
            }
        }

        return null;
    }

    private Appointment findAppointmentById(String appointmentId) {
        String normalizedAppointmentId = normalizeId(appointmentId);
        for (Appointment appointment : appointments) {
            if (appointment != null && sameId(appointment.getId(), normalizedAppointmentId)) {
                return appointment;
            }
        }

        return null;
    }

    private void updateAppointmentPatientReferences(String originalPatientId, Patient updatedPatient) {
        for (Appointment appointment : appointments) {
            if (appointment.getPatient() != null && sameId(appointment.getPatient().getId(), originalPatientId)) {
                appointment.setPatient(updatedPatient);
            }
        }
    }

    private void updateAppointmentDoctorReferences(String originalDoctorId, Doctor updatedDoctor) {
        for (Appointment appointment : appointments) {
            if (appointment.getDoctor() != null && sameId(appointment.getDoctor().getId(), originalDoctorId)) {
                appointment.setDoctor(updatedDoctor);
            }
        }
    }

    public boolean isDoctorAvailableForUpdate(String originalAppointmentId, Doctor doctor, LocalDate date, LocalTime time, int duration) {
        if (doctor == null || date == null || time == null || duration <= 0) {
            return false;
        }

        for (Appointment appointment : appointments) {
            if (appointment == null || sameId(appointment.getId(), originalAppointmentId)) {
                continue;
            }

            if (appointment.getDoctor() != null
                    && sameId(appointment.getDoctor().getId(), doctor.getId())
                    && date.equals(appointment.getDate())
                    && hasTimeOverlap(time, duration, appointment.getTime(), appointment.getDuration())) {
                return false;
            }
        }

        return true;
    }

    public boolean isPatientAvailableForUpdate(String originalAppointmentId, Patient patient, LocalDate date, LocalTime time, int duration) {
        if (patient == null || date == null || time == null || duration <= 0) {
            return false;
        }

        for (Appointment appointment : appointments) {
            if (appointment == null || sameId(appointment.getId(), originalAppointmentId)) {
                continue;
            }

            if (appointment.getPatient() != null
                    && sameId(appointment.getPatient().getId(), patient.getId())
                    && date.equals(appointment.getDate())
                    && hasTimeOverlap(time, duration, appointment.getTime(), appointment.getDuration())) {
                return false;
            }
        }

        return true;
    }

    private boolean isDateInPast(LocalDate date) {
        return date != null && date.isBefore(LocalDate.now());
    }

    // Doctors and patients cannot have overlapping appointments on the same date.
    private boolean hasTimeOverlap(LocalTime requestedStart, int requestedDuration, LocalTime existingStart, int existingDuration) {
        if (requestedStart == null || existingStart == null || requestedDuration <= 0) {
            return false;
        }

        int safeExistingDuration = existingDuration > 0 ? existingDuration : 30;
        LocalTime requestedEnd = requestedStart.plusMinutes(requestedDuration);
        LocalTime existingEnd = existingStart.plusMinutes(safeExistingDuration);

        return requestedStart.isBefore(existingEnd) && requestedEnd.isAfter(existingStart);
    }

    private boolean addSampleAppointment(Appointment appointment) {
        if (!isValidAppointment(appointment) || hasAppointmentId(appointment.getId())) {
            return false;
        }

        if (!isDoctorAvailable(appointment.getDoctor(), appointment.getDate(), appointment.getTime(), appointment.getDuration())) {
            return false;
        }

        if (!isPatientAvailable(appointment.getPatient(), appointment.getDate(), appointment.getTime(), appointment.getDuration())) {
            return false;
        }

        applyAppointmentDefaults(appointment);
        appointments.add(appointment);
        return true;
    }

    private boolean isValidAppointment(Appointment appointment) {
        return appointment != null
                && isAppointmentIdFormatValid(appointment.getId())
                && appointment.getPatient() != null
                && appointment.getDoctor() != null
                && appointment.getDate() != null
                && appointment.getTime() != null
                && appointment.getDuration() > 0;
    }

    private void applyAppointmentDefaults(Appointment appointment) {
        appointment.setId(normalizeId(appointment.getId()));
        appointment.setNotes(normalizeText(appointment.getNotes()));

        if (appointment.getDuration() <= 0) {
            appointment.setDuration(30);
        }

        appointment.setStatus(normalizeStatus(appointment.getStatus()));
    }

    private String normalizeStatus(String status) {
        String normalizedStatus = normalizeText(status);

        if (normalizedStatus.equalsIgnoreCase("Completed")) {
            return "Completed";
        }

        if (normalizedStatus.equalsIgnoreCase("Cancelled")) {
            return "Cancelled";
        }

        return "Scheduled";
    }

    private boolean matchesPattern(String value, Pattern pattern) {
        return pattern.matcher(normalizeId(value)).matches();
    }

    private int extractIdNumber(String id, Pattern pattern) {
        String normalizedId = normalizeId(id);
        Matcher matcher = pattern.matcher(normalizedId);
        if (matcher.matches()) {
            return Integer.parseInt(matcher.group(1));
        }

        if (normalizedId.matches("\\d+")) {
            return Integer.parseInt(normalizedId);
        }

        return 0;
    }

    private int extractFormattedIdNumber(String id, Pattern pattern) {
        String normalizedId = normalizeId(id);
        Matcher matcher = pattern.matcher(normalizedId);
        return matcher.matches() ? Integer.parseInt(matcher.group(1)) : 0;
    }

    private String formatGeneratedId(String prefix, int number) {
        return prefix + String.format("%04d", number);
    }

    private String findAvailablePatientId(int startingNumber) {
        for (int number = startingNumber; number <= 9999; number++) {
            String patientId = formatGeneratedId("PAT", number);
            if (!hasPatientId(patientId)) {
                return patientId;
            }
        }

        for (int number = 1; number < startingNumber && number <= 9999; number++) {
            String patientId = formatGeneratedId("PAT", number);
            if (!hasPatientId(patientId)) {
                return patientId;
            }
        }

        return "";
    }

    private String findAvailableDoctorId(int startingNumber) {
        for (int number = startingNumber; number <= 9999; number++) {
            String doctorId = formatGeneratedId("DOC", number);
            if (!hasDoctorId(doctorId)) {
                return doctorId;
            }
        }

        for (int number = 1; number < startingNumber && number <= 9999; number++) {
            String doctorId = formatGeneratedId("DOC", number);
            if (!hasDoctorId(doctorId)) {
                return doctorId;
            }
        }

        return "";
    }

    private boolean sameId(String firstId, String secondId) {
        return normalizeId(firstId).equals(normalizeId(secondId));
    }

    private String normalizeId(String id) {
        return id == null ? "" : id.trim().toUpperCase();
    }

    private String normalizeText(String text) {
        return text == null ? "" : text.trim();
    }

    private boolean appointmentMatchesSearchText(Appointment appointment, String normalizedNameSearch, String normalizedIdSearch) {
        if (normalizedNameSearch.isEmpty() && normalizedIdSearch.isEmpty()) {
            return true;
        }

        Patient patient = appointment.getPatient();
        Doctor doctor = appointment.getDoctor();

        String patientName = patient != null ? ValidationUtils.normalizeForSmartSearch(patient.getFullName()) : "";
        String doctorName = doctor != null ? ValidationUtils.normalizeForSmartSearch(doctor.getFullName()) : "";
        String appointmentId = ValidationUtils.normalizeForIdSearch(appointment.getId());
        String patientId = patient != null ? ValidationUtils.normalizeForIdSearch(patient.getId()) : "";
        String doctorId = doctor != null ? ValidationUtils.normalizeForIdSearch(doctor.getId()) : "";

        boolean nameMatches = !normalizedNameSearch.isEmpty()
                && (patientName.contains(normalizedNameSearch) || doctorName.contains(normalizedNameSearch));
        boolean idMatches = !normalizedIdSearch.isEmpty()
                && (appointmentId.contains(normalizedIdSearch)
                || patientId.contains(normalizedIdSearch)
                || doctorId.contains(normalizedIdSearch));

        return nameMatches || idMatches;
    }

    private boolean startsWithAnyNamePart(String normalizedName, String normalizedSearchText) {
        if (normalizedName == null || normalizedSearchText == null || normalizedSearchText.isEmpty()) {
            return false;
        }

        if (normalizedName.startsWith(normalizedSearchText)) {
            return true;
        }

        for (String namePart : normalizedName.split("\\s+")) {
            if (namePart.startsWith(normalizedSearchText)) {
                return true;
            }
        }

        return false;
    }

    private boolean isExactIdMatch(String normalizedId, String normalizedIdSearchText) {
        return shouldUseIdMatching(normalizedIdSearchText) && normalizedId.equals(normalizedIdSearchText);
    }

    private boolean startsWithIdOrName(
            String normalizedId,
            String normalizedName,
            String normalizedIdSearchText,
            String normalizedSearchText
    ) {
        boolean idStartsWith = shouldUseIdMatching(normalizedIdSearchText) && normalizedId.startsWith(normalizedIdSearchText);
        boolean nameStartsWith = !normalizedSearchText.isEmpty() && startsWithAnyNamePart(normalizedName, normalizedSearchText);
        return idStartsWith || nameStartsWith;
    }

    private boolean containsIdOrName(
            String normalizedId,
            String normalizedName,
            String normalizedIdSearchText,
            String normalizedSearchText
    ) {
        boolean idContains = shouldUseIdMatching(normalizedIdSearchText) && normalizedId.contains(normalizedIdSearchText);
        boolean nameContains = !normalizedSearchText.isEmpty() && normalizedName.contains(normalizedSearchText);
        return idContains || nameContains;
    }

    private boolean shouldUseIdMatching(String normalizedIdSearchText) {
        return !normalizedIdSearchText.isEmpty() && containsDigit(normalizedIdSearchText);
    }

    private boolean containsDigit(String text) {
        for (int i = 0; i < text.length(); i++) {
            if (Character.isDigit(text.charAt(i))) {
                return true;
            }
        }

        return false;
    }
    private void sortPatientsByName(List<Patient> patientsToSort) {
        patientsToSort.sort(Comparator.comparing(patient -> safeLowerCase(patient != null ? patient.getFullName() : "")));
    }

    private void sortDoctorsByName(List<Doctor> doctorsToSort) {
        doctorsToSort.sort(Comparator.comparing(doctor -> safeLowerCase(doctor != null ? doctor.getFullName() : "")));
    }

    private String safeLowerCase(String text) {
        return text == null ? "" : text.toLowerCase();
    }
}
