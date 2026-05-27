package com.clinic.clinicmanagementsystem.ui;

import com.clinic.clinicmanagementsystem.model.Appointment;
import com.clinic.clinicmanagementsystem.model.Doctor;
import com.clinic.clinicmanagementsystem.model.Patient;
import com.clinic.clinicmanagementsystem.service.ClinicService;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Control;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Function;

/**
 * Main JavaFX user interface for the Clinic Management System.
 */
public class MainApplication extends Application {
    private static final double FIELD_WIDTH = 320;
    private static final double MAIN_BUTTON_WIDTH = 260;
    private static final double ACTION_BUTTON_WIDTH = 150;
    private static final String WELCOME_MESSAGE = "Welcome to SmileZone Clinic Management System";
    private static final String MAIN_BACKGROUND_STYLE = "-fx-background-color: linear-gradient(to bottom right, #eef7f6, #f7f9fb);";
    private static final String MAIN_CARD_STYLE = "-fx-background-color: rgba(255, 255, 255, 0.96);"
            + "-fx-border-color: #d9eeee;"
            + "-fx-border-radius: 18;"
            + "-fx-background-radius: 18;"
            + "-fx-effect: dropshadow(gaussian, rgba(0, 0, 0, 0.12), 14, 0, 0, 3);";
    private static final String SECTION_CARD_STYLE = "-fx-background-color: #ffffff;"
            + "-fx-border-color: #d9eeee;"
            + "-fx-border-radius: 18;"
            + "-fx-background-radius: 18;"
            + "-fx-effect: dropshadow(gaussian, rgba(71, 85, 105, 0.10), 18, 0.16, 0, 5);";

    private final ClinicService clinicService = new ClinicService();
    private Stage primaryStage;
    private BorderPane mainLayout;
    private Label mainStatusLabel;
    private Button activeNavigationButton;

    /**
     * Starts the application.
     */
    @Override
    public void start(Stage stage) {
        primaryStage = stage;
        showMainDashboard(stage);
    }

    private void showMainDashboard(Stage stage) {
        mainLayout = new BorderPane();
        mainLayout.setPadding(new Insets(28));
        mainLayout.setStyle(MAIN_BACKGROUND_STYLE);

        mainStatusLabel = createStatusLabel("Choose an option from the navigation menu.");

        mainLayout.setTop(createMainHeader());
        mainLayout.setLeft(createNavigationMenu());
        mainLayout.setBottom(mainStatusLabel);
        BorderPane.setMargin(mainLayout.getTop(), new Insets(0, 0, 20, 0));
        BorderPane.setMargin(mainLayout.getLeft(), new Insets(0, 20, 0, 0));
        BorderPane.setMargin(mainStatusLabel, new Insets(20, 0, 0, 0));

        setMainContent(createDashboardView(), "Choose an option from the navigation menu.");

        Scene scene = new Scene(mainLayout, 1320, 860);
        stage.setTitle("Clinic Management System");
        stage.setScene(scene);
        stage.show();
    }

    private VBox createMainHeader() {
        Label titleLabel = createWindowTitle("SmileZone Clinic Management System");
        titleLabel.setStyle("-fx-font-size: 32px; -fx-font-weight: bold; -fx-text-fill: #314d57;");

        Label subtitleLabel = new Label("Advanced Programming CN5004 Project");
        subtitleLabel.setStyle("-fx-text-fill: #6a7784; -fx-font-size: 14px;");

        Label welcomeBannerLabel = new Label(WELCOME_MESSAGE);
        welcomeBannerLabel.setStyle("-fx-text-fill: #2f6f6a; -fx-font-size: 14px; -fx-font-weight: bold;");

        VBox headerBox = new VBox(8, titleLabel, subtitleLabel, welcomeBannerLabel);
        headerBox.setAlignment(Pos.CENTER_LEFT);
        headerBox.setPadding(new Insets(24));
        headerBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.98);"
                + "-fx-border-color: #d9eeee;"
                + "-fx-border-width: 0 0 1 0;"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(71, 85, 105, 0.12), 18, 0.18, 0, 4);");
        return headerBox;
    }

    private VBox createNavigationMenu() {
        Button dashboardButton = createNavigationButton("Dashboard");
        Button patientsListButton = createNavigationButton("Patients List");
        Button doctorsListButton = createNavigationButton("Doctors List");
        Button addAppointmentButton = createNavigationButton("Add Appointment");
        Button appointmentsListButton = createNavigationButton("Appointments List");
        Button todaysAppointmentsButton = createNavigationButton("Today's Appointments");
        Button loadSampleDataButton = createNavigationButton("Load Sample Data");
        Button exitButton = createNavigationButton("Exit");

        dashboardButton.setOnAction(event -> switchMainView(dashboardButton, createDashboardView(), "Showing the dashboard."));
        patientsListButton.setOnAction(event -> switchMainView(patientsListButton, createPatientsListView(), "Showing patients list."));
        doctorsListButton.setOnAction(event -> switchMainView(doctorsListButton, createDoctorsListView(), "Showing doctors list."));
        addAppointmentButton.setOnAction(event -> switchMainView(addAppointmentButton, createAddAppointmentView(), "Add a new appointment."));
        appointmentsListButton.setOnAction(event -> switchMainView(appointmentsListButton, createAppointmentsListView(), "Showing appointments list."));
        todaysAppointmentsButton.setOnAction(event -> switchMainView(todaysAppointmentsButton, createTodaysAppointmentsView(), "Showing appointments by date."));
        loadSampleDataButton.setOnAction(event -> {
            if (handleLoadSampleData()) {
                switchMainView(dashboardButton, createDashboardView(), "Sample data loaded successfully.");
            }
        });
        exitButton.setOnAction(event -> primaryStage.close());

        setActiveNavigationButton(dashboardButton);

        Label navigationTitle = new Label("Navigation");
        navigationTitle.setStyle("-fx-font-size: 17px; -fx-font-weight: bold; -fx-text-fill: #4b5563;");

        VBox navigationBox = new VBox(
                16,
                navigationTitle,
                dashboardButton,
                patientsListButton,
                doctorsListButton,
                addAppointmentButton,
                appointmentsListButton,
                todaysAppointmentsButton,
                loadSampleDataButton,
                exitButton
        );
        navigationBox.setAlignment(Pos.TOP_CENTER);
        navigationBox.setPadding(new Insets(22));
        navigationBox.setFillWidth(true);
        navigationBox.setPrefWidth(260);
        navigationBox.setStyle("-fx-background-color: rgba(255, 255, 255, 0.98);"
                + "-fx-border-color: #d9eeee;"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(71, 85, 105, 0.12), 18, 0.18, 0, 4);");
        return navigationBox;
    }

    private Button createNavigationButton(String text) {
        Button button = createMainButton(text);
        button.setPrefWidth(Double.MAX_VALUE);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setPrefHeight(46);
        applyNavigationButtonStyle(button, false, false);
        button.hoverProperty().addListener((observable, wasHovering, isHovering) -> {
            boolean isActive = button == activeNavigationButton;
            applyNavigationButtonStyle(button, isActive, isHovering);
        });
        return button;
    }

    private void switchMainView(Button navigationButton, Node content, String statusMessage) {
        setActiveNavigationButton(navigationButton);
        setMainContent(content, statusMessage);
    }

    private void setActiveNavigationButton(Button selectedButton) {
        if (activeNavigationButton != null && activeNavigationButton != selectedButton) {
            applyNavigationButtonStyle(activeNavigationButton, false, activeNavigationButton.isHover());
        }

        activeNavigationButton = selectedButton;
        if (activeNavigationButton != null) {
            applyNavigationButtonStyle(activeNavigationButton, true, activeNavigationButton.isHover());
        }
    }

    private void applyNavigationButtonStyle(Button button, boolean active, boolean hovering) {
        String backgroundColor;
        String textColor;
        String borderColor;

        if (active) {
            backgroundColor = hovering ? "#2fb7aa" : "#26a69a";
            textColor = "white";
            borderColor = "transparent";
        } else if (hovering) {
            backgroundColor = "rgba(38, 166, 154, 0.18)";
            textColor = "#25635d";
            borderColor = "rgba(38, 166, 154, 0.35)";
        } else {
            backgroundColor = "#ffffff";
            textColor = "#5d6974";
            borderColor = "#cfe1df";
        }

        button.setStyle("-fx-background-color: " + backgroundColor + ";"
                + "-fx-text-fill: " + textColor + ";"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-border-color: " + borderColor + ";"
                + "-fx-border-radius: 16;"
                + "-fx-background-radius: 16;"
                + "-fx-padding: 12 18 12 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(38, 166, 154, 0.10), 14, 0.15, 0, 3);");
    }

    private void setMainContent(Node content, String statusMessage) {
        if (mainLayout != null) {
            mainLayout.setCenter(content);
        }
        updateMainStatus(statusMessage);
    }

    private void updateMainStatus(String message) {
        if (mainStatusLabel != null && message != null && !message.isBlank()) {
            mainStatusLabel.setText(message);
        }
    }

    private Node createDashboardView() {
        DatePicker dashboardDatePicker = new DatePicker(LocalDate.now());
        dashboardDatePicker.setPrefWidth(260);
        dashboardDatePicker.setEditable(false);
        styleDatePicker(dashboardDatePicker);
        configureDashboardDatePicker(dashboardDatePicker);

        Label selectedDateLabel = new Label();
        selectedDateLabel.setStyle("-fx-text-fill: #47606d; -fx-font-size: 14px; -fx-font-weight: bold;");

        Label appointmentSummaryLabel = createStatusLabel("Select a date to review appointments.");
        ListView<Appointment> dashboardAppointmentsListView = createListView(360, this::formatDashboardAppointment);
        dashboardAppointmentsListView.setPlaceholder(createInformationLabel("No appointments scheduled for this date."));
        dashboardAppointmentsListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Appointment selectedAppointment = dashboardAppointmentsListView.getSelectionModel().getSelectedItem();
                if (selectedAppointment != null) {
                    openAppointmentDetailWindow(selectedAppointment);
                    updateMainStatus("Appointment details opened.");
                }
            }
        });

        Button showTodayButton = createActionButton("Jump to Today");
        showTodayButton.setPrefWidth(150);

        VBox calendarSection = createSectionBox(
                "Calendar",
                createInformationLabel("Choose a date to review the clinic schedule. Dates with appointments are highlighted."),
                createFieldBox("Selected Date", dashboardDatePicker),
                selectedDateLabel,
                showTodayButton
        );
        calendarSection.setPrefWidth(340);

        VBox appointmentsSection = createSectionBox(
                "Appointments for Selected Date",
                appointmentSummaryLabel,
                dashboardAppointmentsListView
        );
        appointmentsSection.setMaxWidth(Double.MAX_VALUE);

        HBox dashboardBody = new HBox(20, calendarSection, appointmentsSection);
        dashboardBody.setAlignment(Pos.TOP_LEFT);
        HBox.setHgrow(appointmentsSection, Priority.ALWAYS);

        showDashboardAppointmentsForDate(
                dashboardDatePicker.getValue(),
                dashboardAppointmentsListView,
                appointmentSummaryLabel,
                selectedDateLabel,
                appointmentsSection
        );

        dashboardDatePicker.valueProperty().addListener((observable, oldValue, newValue) ->
                showDashboardAppointmentsForDate(
                        newValue,
                        dashboardAppointmentsListView,
                        appointmentSummaryLabel,
                        selectedDateLabel,
                        appointmentsSection
                )
        );

        showTodayButton.setOnAction(event -> dashboardDatePicker.setValue(LocalDate.now()));

        VBox welcomeSection = createDashboardWelcomeSection();
        HBox summaryCards = createDashboardSummaryCards();

        VBox quickGuideSection = createSectionBox(
                "Quick Guide",
                createInformationLabel("1. Add patients from the Patients List actions panel."),
                createInformationLabel("2. Add doctors from the Doctors List actions panel."),
                createInformationLabel("3. Add appointments after both patients and doctors are available.")
        );

        return createCenterView(
                "Dashboard",
                "Welcome to the SmileZone clinic management workspace.",
                welcomeSection,
                summaryCards,
                dashboardBody,
                quickGuideSection
        );
    }

    private VBox createDashboardWelcomeSection() {
        Label titleLabel = new Label("Clinic Management System");
        titleLabel.setStyle("-fx-text-fill: #314d57; -fx-font-size: 22px; -fx-font-weight: bold;");

        Label subtitleLabel = new Label("Manage patients, doctors, and appointments from one place.");
        subtitleLabel.setWrapText(true);
        subtitleLabel.setStyle("-fx-text-fill: #5f6b75; -fx-font-size: 14px;");

        Label helperLabel = createInformationLabel("Use the navigation menu to review records, open lists, and manage appointments in one workspace.");

        VBox welcomeSection = new VBox(10, titleLabel, subtitleLabel, helperLabel);
        welcomeSection.setPadding(new Insets(22));
        welcomeSection.setStyle("-fx-background-color: linear-gradient(to right, #ffffff, #eefaf8);"
                + "-fx-border-color: #cce7e3;"
                + "-fx-border-radius: 18;"
                + "-fx-background-radius: 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(38, 166, 154, 0.12), 16, 0.16, 0, 4);");
        return welcomeSection;
    }

    private HBox createDashboardSummaryCards() {
        HBox cardsBox = new HBox(16);
        cardsBox.setAlignment(Pos.CENTER_LEFT);

        cardsBox.getChildren().addAll(
                createDashboardStatCard("Total Patients", clinicService.getPatients().size()),
                createDashboardStatCard("Total Doctors", clinicService.getDoctors().size()),
                createDashboardStatCard("Total Appointments", clinicService.getAppointments().size()),
                createDashboardStatCard("Today's Appointments", clinicService.getAppointmentsByDate(LocalDate.now()).size())
        );

        for (Node card : cardsBox.getChildren()) {
            HBox.setHgrow(card, Priority.ALWAYS);
        }

        return cardsBox;
    }

    private VBox createDashboardStatCard(String labelText, int value) {
        Label valueLabel = new Label(String.valueOf(value));
        valueLabel.setStyle("-fx-text-fill: #1f6b64; -fx-font-size: 30px; -fx-font-weight: bold;");

        Label label = new Label(labelText);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: #64727d; -fx-font-size: 13px; -fx-font-weight: bold;");

        VBox card = new VBox(6, valueLabel, label);
        card.setPadding(new Insets(18));
        card.setMinWidth(150);
        card.setMaxWidth(Double.MAX_VALUE);
        card.setStyle("-fx-background-color: #ffffff;"
                + "-fx-border-color: #d9eeee;"
                + "-fx-border-width: 1 1 1 5;"
                + "-fx-border-radius: 16;"
                + "-fx-background-radius: 16;"
                + "-fx-effect: dropshadow(gaussian, rgba(71, 85, 105, 0.10), 14, 0.15, 0, 3);");
        return card;
    }

    private Node createAddPatientView() {
        return createPatientFormView(null);
    }

    private Node createPatientsListView() {
        TextField patientNameSearchField = createTextField("Type name or ID");
        ListView<Patient> patientListView = createListView(420, this::formatPatient);
        patientListView.setPlaceholder(createEmptyStateLabel("No patients found. Use Add Patient to create a new record."));
        patientListView.setCellFactory(param -> createContextMenuCell(
                patientListView,
                this::formatPatient,
                patient -> createPatientContextMenu(patient, patientListView, patientNameSearchField)
        ));
        refreshPatientList(patientListView);

        Button addPatientButton = createActionButton("Add Patient");
        addPatientButton.setPrefWidth(150);
        Button editSelectedPatientButton = createActionButton("Edit Selected Patient");
        editSelectedPatientButton.setPrefWidth(170);
        Button deleteSelectedPatientButton = createActionButton("Delete Selected Patient");
        deleteSelectedPatientButton.setPrefWidth(170);
        Button scheduleAppointmentButton = createActionButton("Schedule Appointment for Selected Patient");
        scheduleAppointmentButton.setPrefWidth(290);
        Button refreshListButton = createActionButton("Refresh List");

        patientNameSearchField.textProperty().addListener((observable, oldValue, newValue) ->
                applyPatientNameSearch(patientListView, newValue)
        );

        patientListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Patient selectedPatient = patientListView.getSelectionModel().getSelectedItem();
                if (selectedPatient != null) {
                    openPatientProfileWindow(selectedPatient);
                    updateMainStatus("Patient profile opened.");
                }
            }
        });

        addPatientButton.setOnAction(event -> setMainContent(createAddPatientView(), "Add a new patient."));
        editSelectedPatientButton.setOnAction(event -> openPatientEditor(patientListView.getSelectionModel().getSelectedItem()));
        deleteSelectedPatientButton.setOnAction(event -> deletePatientFromList(
                patientListView.getSelectionModel().getSelectedItem(),
                patientListView,
                patientNameSearchField
        ));
        scheduleAppointmentButton.setOnAction(event ->
                scheduleAppointmentForPatient(patientListView.getSelectionModel().getSelectedItem())
        );

        refreshListButton.setOnAction(event -> {
            patientNameSearchField.clear();
            refreshPatientList(patientListView);
            updateMainStatus("Patient list refreshed.");
        });

        return createCenterView(
                "Patients List",
                "Review saved patients, right click for actions, and double click to open the profile.",
                createSectionBox(
                        "Search",
                        createFieldBox("Search by Name or ID", patientNameSearchField)
                ),
                createSectionBox("Patients", patientListView),
                createSectionBox(
                        "Actions",
                        createButtonRow(addPatientButton, editSelectedPatientButton, deleteSelectedPatientButton),
                        createButtonRow(scheduleAppointmentButton, refreshListButton)
                )
        );
    }
    private Node createPatientFormView(Patient patientToEdit) {
        boolean editMode = patientToEdit != null;

        TextField idField = createTextField("Enter patient ID (PAT1234)");
        TextField fullNameField = createTextField("Enter full name");
        TextField ageField = createTextField("Enter age");
        TextField phoneField = createTextField("Enter phone number");
        TextField emailField = createTextField("Enter email");
        ComboBox<String> genderComboBox = createSelectionComboBox(
                "Select gender",
                "Male",
                "Female",
                "Other",
                "Prefer not to say"
        );
        ComboBox<String> bloodTypeComboBox = createSelectionComboBox(
                "Select blood type",
                "A+",
                "A-",
                "B+",
                "B-",
                "AB+",
                "AB-",
                "O+",
                "O-",
                "Unknown"
        );
        TextField streetNameField = createTextField("Enter street name");
        TextField streetNumberField = createTextField("Enter street number");
        TextField cityField = createTextField("Enter city");
        TextField postalCodeField = createTextField("Enter postal code");
        ComboBox<String> regionComboBox = createSelectionComboBox(
                "Select region",
                "ATTICA",
                "CENTRAL MACEDONIA",
                "CRETE",
                "THESSALY",
                "WESTERN GREECE",
                "PELOPONNESE",
                "EPIRUS",
                "IONIAN ISLANDS",
                "SOUTH AEGEAN",
                "NORTH AEGEAN",
                "EAST MACEDONIA AND THRACE",
                "WEST MACEDONIA",
                "CENTRAL GREECE"
        );
        TextField allergiesField = createTextField("Enter allergies (optional)");
        Button noAllergiesButton = createActionButton("None");
        noAllergiesButton.setPrefWidth(80);
        noAllergiesButton.setOnAction(event -> allergiesField.setText("None"));
        HBox allergiesInputRow = new HBox(8, allergiesField, noAllergiesButton);
        allergiesInputRow.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(allergiesField, Priority.ALWAYS);
        TextField medicalNotesField = createTextField("Enter medical notes");
        TextField emergencyContactField = createTextField("Enter emergency contact");

        Runnable showNextPatientId = () -> idField.setText(clinicService.generateNextPatientId());
        Runnable clearPatientForm = () -> {
            clearTextFields(
                    idField,
                    fullNameField,
                    ageField,
                    phoneField,
                    emailField,
                    streetNameField,
                    streetNumberField,
                    cityField,
                    postalCodeField,
                    allergiesField,
                    medicalNotesField,
                    emergencyContactField
            );
            genderComboBox.setValue(null);
            bloodTypeComboBox.setValue(null);
            regionComboBox.setValue(null);
            if (!editMode) {
                showNextPatientId.run();
            }
        };

        if (editMode) {
            idField.setText(patientToEdit.getId());
            fullNameField.setText(patientToEdit.getFullName());
            ageField.setText(String.valueOf(patientToEdit.getAge()));
            phoneField.setText(patientToEdit.getPhone());
            emailField.setText(patientToEdit.getEmail());
            bloodTypeComboBox.setValue(patientToEdit.getBloodType());
            genderComboBox.setValue(patientToEdit.getGender());
            populateAddressFields(patientToEdit.getAddress(), streetNameField, streetNumberField, cityField, postalCodeField, regionComboBox);
            allergiesField.setText(patientToEdit.getAllergies());
            medicalNotesField.setText(patientToEdit.getMedicalNotes());
            emergencyContactField.setText(patientToEdit.getEmergencyContact());
        } else {
            showNextPatientId.run();
        }

        setupArrowKeyNavigation(List.of(
                idField,
                fullNameField,
                ageField,
                phoneField,
                emailField,
                genderComboBox,
                bloodTypeComboBox,
                streetNameField,
                streetNumberField,
                cityField,
                postalCodeField,
                regionComboBox,
                allergiesField,
                medicalNotesField,
                emergencyContactField
        ));

        Button primaryButton = createActionButton(editMode ? "Save Patient Changes" : "Add Patient");
        primaryButton.setPrefWidth(170);
        Button secondaryButton = createActionButton(editMode ? "Back to Patients List" : "Clear Form");
        secondaryButton.setPrefWidth(170);

        primaryButton.setOnAction(event -> {
            String patientId = normalizeIdInput(idField.getText());
            String fullName = fullNameField.getText().trim();
            String ageText = ageField.getText().trim();
            String phone = phoneField.getText().trim();
            String email = emailField.getText().trim();
            String streetName = streetNameField.getText().trim();
            String streetNumber = streetNumberField.getText().trim();
            String city = cityField.getText().trim();
            String postalCode = postalCodeField.getText().trim();
            String region = regionComboBox.getValue();
            String bloodType = bloodTypeComboBox.getValue();
            String gender = genderComboBox.getValue();

            if (hasAnyEmptyValue(patientId, fullName, ageText, phone)) {
                updateMainStatus("Please complete the required patient fields.");
                return;
            }

            if (!clinicService.isPatientIdFormatValid(patientId)) {
                updateMainStatus("Patient ID must be in the format PAT1234");
                return;
            }

            if (hasAnyEmptyValue(streetName, streetNumber, city, postalCode) || region == null || region.trim().isEmpty()) {
                updateMainStatus("Please complete the full patient address.");
                return;
            }

            if (bloodType == null || bloodType.trim().isEmpty()) {
                updateMainStatus("Please choose a blood type.");
                return;
            }

            if (gender == null || gender.trim().isEmpty()) {
                updateMainStatus("Please choose a gender.");
                return;
            }

            Integer age = parsePositiveInteger(ageText);
            if (age == null) {
                updateMainStatus("Age must be a positive whole number.");
                return;
            }

            Patient patient = new Patient(
                    patientId,
                    fullName,
                    age,
                    phone,
                    buildPatientAddress(streetName, streetNumber, city, postalCode, region),
                    bloodType,
                    defaultToNone(allergiesField.getText()),
                    medicalNotesField.getText().trim(),
                    emergencyContactField.getText().trim(),
                    email,
                    gender
            );

            if (editMode) {
                if (isPatientIdUsedByAnother(patientToEdit.getId(), patientId)) {
                    updateMainStatus("Update failed: duplicate patient ID.");
                    return;
                }

                boolean updated = clinicService.updatePatient(patientToEdit.getId(), patient);
                if (updated) {
                    setMainContent(createPatientsListView(), "Patient updated successfully.");
                } else {
                    updateMainStatus("Patient update could not be completed.");
                }
            } else {
                if (clinicService.hasPatientId(patientId)) {
                    updateMainStatus("Patient ID already exists.");
                    return;
                }

                boolean added = clinicService.addPatient(patient);
                if (added) {
                    clearPatientForm.run();
                    updateMainStatus("Patient added successfully.");
                } else {
                    updateMainStatus("Patient could not be added.");
                }
            }
        });

        secondaryButton.setOnAction(event -> {
            if (editMode) {
                setMainContent(createPatientsListView(), "Showing patients list.");
            } else {
                clearPatientForm.run();
                updateMainStatus("Patient form cleared.");
            }
        });

        return createCenterView(
                editMode ? "Edit Patient" : "Add Patient",
                editMode ? "Update the selected patient and save the changes." : "Enter patient details and save a new patient.",
                createSectionBox(
                        "Patient Basic Details",
                        createFieldBox("Patient ID", idField),
                        createFieldBox("Full Name", fullNameField),
                        createFieldBox("Age", ageField),
                        createFieldBox("Phone", phoneField),
                        createFieldBox("Email", emailField),
                        createFieldBox("Gender", genderComboBox),
                        createFieldBox("Blood Type", bloodTypeComboBox),
                        createFieldBox("Street Name", streetNameField),
                        createFieldBox("Street Number", streetNumberField),
                        createFieldBox("City", cityField),
                        createFieldBox("Postal Code", postalCodeField),
                        createFieldBox("Region", regionComboBox)
                ),
                createSectionBox(
                        "Medical Details",
                        createFieldBox("Allergies", allergiesInputRow),
                        createFieldBox("Medical Notes", medicalNotesField),
                        createFieldBox("Emergency Contact", emergencyContactField)
                ),
                createSectionBox("Actions", createButtonRow(primaryButton, secondaryButton))
        );
    }

    private Node createAddDoctorView() {
        return createDoctorFormView(null);
    }

    private Node createDoctorsListView() {
        TextField doctorNameSearchField = createTextField("Type name or ID");
        ComboBox<String> searchComboBox = createDoctorSpecializationComboBox("Select specialization to search");
        TextField customSearchField = createTextField("Enter custom specialization");
        customSearchField.setDisable(true);
        configureOtherSpecializationField(searchComboBox, customSearchField);

        ListView<Doctor> doctorListView = createListView(420, this::formatDoctorSummary);
        doctorListView.setPlaceholder(createEmptyStateLabel("No doctors found. Use Add Doctor to create a new record."));
        doctorListView.setCellFactory(param -> createContextMenuCell(
                doctorListView,
                this::formatDoctorSummary,
                doctor -> createDoctorContextMenu(doctor, doctorListView, doctorNameSearchField, searchComboBox, customSearchField)
        ));
        refreshDoctorList(doctorListView);

        Button searchButton = createActionButton("Search by Specialization");
        searchButton.setPrefWidth(190);
        Button refreshListButton = createActionButton("Refresh List");
        Button addDoctorButton = createActionButton("Add Doctor");
        addDoctorButton.setPrefWidth(150);
        Button editSelectedDoctorButton = createActionButton("Edit Selected Doctor");
        editSelectedDoctorButton.setPrefWidth(170);
        Button deleteSelectedDoctorButton = createActionButton("Delete Selected Doctor");
        deleteSelectedDoctorButton.setPrefWidth(170);
        Button scheduleAppointmentButton = createActionButton("Schedule Appointment for Selected Doctor");
        scheduleAppointmentButton.setPrefWidth(290);

        doctorNameSearchField.textProperty().addListener((observable, oldValue, newValue) ->
                applyDoctorFilters(doctorListView, newValue, resolveDoctorSpecialization(searchComboBox, customSearchField))
        );

        doctorListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Doctor selectedDoctor = doctorListView.getSelectionModel().getSelectedItem();
                if (selectedDoctor != null) {
                    openDoctorProfileWindow(selectedDoctor);
                    updateMainStatus("Doctor profile opened.");
                }
            }
        });

        searchButton.setOnAction(event -> {
            String nameSearchText = doctorNameSearchField.getText();
            String specializationSearchText = resolveDoctorSpecialization(searchComboBox, customSearchField);
            if (isOtherSelection(searchComboBox.getValue())
                    && trimSearchText(specializationSearchText).isEmpty()
                    && trimSearchText(nameSearchText).isEmpty()) {
                updateMainStatus("Please enter a specialization to search.");
                return;
            }

            applyDoctorFilters(doctorListView, nameSearchText, specializationSearchText);
        });

        addDoctorButton.setOnAction(event -> setMainContent(createAddDoctorView(), "Add a new doctor."));
        editSelectedDoctorButton.setOnAction(event -> openDoctorEditor(doctorListView.getSelectionModel().getSelectedItem()));
        deleteSelectedDoctorButton.setOnAction(event -> deleteDoctorFromList(
                doctorListView.getSelectionModel().getSelectedItem(),
                doctorListView,
                doctorNameSearchField,
                searchComboBox,
                customSearchField
        ));
        scheduleAppointmentButton.setOnAction(event ->
                scheduleAppointmentForDoctor(doctorListView.getSelectionModel().getSelectedItem())
        );

        refreshListButton.setOnAction(event -> {
            doctorNameSearchField.clear();
            searchComboBox.setValue(null);
            customSearchField.clear();
            customSearchField.setDisable(true);
            refreshDoctorList(doctorListView);
            updateMainStatus("Doctor list refreshed.");
        });

        return createCenterView(
                "Doctors List",
                "Review saved doctors, right click for actions, and double click to open the profile.",
                createSectionBox(
                        "Search",
                        createFieldBox("Search by Name or ID", doctorNameSearchField),
                        createFieldBox("Specialization", searchComboBox),
                        createFieldBox("Custom Specialization", customSearchField),
                        createButtonRow(searchButton, refreshListButton)
                ),
                createSectionBox("Doctors", doctorListView),
                createSectionBox(
                        "Actions",
                        createButtonRow(addDoctorButton, editSelectedDoctorButton, deleteSelectedDoctorButton),
                        createButtonRow(scheduleAppointmentButton)
                )
        );
    }
    private Node createDoctorFormView(Doctor doctorToEdit) {
        boolean editMode = doctorToEdit != null;

        TextField idField = createTextField("Enter doctor ID (DOC1234)");
        TextField fullNameField = createTextField("Enter full name");
        ComboBox<String> specializationComboBox = createDoctorSpecializationComboBox("Select specialization");
        TextField customSpecializationField = createTextField("Enter custom specialization");
        customSpecializationField.setDisable(true);
        configureOtherSpecializationField(specializationComboBox, customSpecializationField);
        TextField phoneField = createTextField("Enter phone number");
        TextField yearsOfExperienceField = createTextField("Enter years of experience");
        TextField roomNumberField = createTextField("Enter room number");
        TextField emailField = createTextField("Enter email");
        TextField universityField = createTextField("Enter university");

        Runnable showNextDoctorId = () -> idField.setText(clinicService.generateNextDoctorId());
        Runnable clearDoctorForm = () -> {
            clearTextFields(
                    idField,
                    fullNameField,
                    customSpecializationField,
                    phoneField,
                    yearsOfExperienceField,
                    roomNumberField,
                    emailField,
                    universityField
            );
            specializationComboBox.setValue(null);
            customSpecializationField.setDisable(true);
            if (!editMode) {
                showNextDoctorId.run();
            }
        };

        if (editMode) {
            idField.setText(doctorToEdit.getId());
            fullNameField.setText(doctorToEdit.getFullName());
            setDoctorSpecializationFields(specializationComboBox, customSpecializationField, doctorToEdit.getSpecialization());
            phoneField.setText(doctorToEdit.getPhone());
            yearsOfExperienceField.setText(String.valueOf(doctorToEdit.getYearsOfExperience()));
            roomNumberField.setText(doctorToEdit.getRoomNumber());
            emailField.setText(doctorToEdit.getEmail());
            universityField.setText(doctorToEdit.getUniversity());
        } else {
            showNextDoctorId.run();
        }

        setupArrowKeyNavigation(List.of(
                idField,
                fullNameField,
                specializationComboBox,
                customSpecializationField,
                phoneField,
                emailField,
                yearsOfExperienceField,
                roomNumberField,
                universityField
        ));

        Button primaryButton = createActionButton(editMode ? "Save Doctor Changes" : "Add Doctor");
        primaryButton.setPrefWidth(170);
        Button secondaryButton = createActionButton(editMode ? "Back to Doctors List" : "Clear Form");
        secondaryButton.setPrefWidth(170);

        primaryButton.setOnAction(event -> {
            String doctorId = normalizeIdInput(idField.getText());
            String fullName = fullNameField.getText().trim();
            String specialization = resolveDoctorSpecialization(specializationComboBox, customSpecializationField);
            String yearsText = yearsOfExperienceField.getText().trim();
            String roomNumber = roomNumberField.getText().trim();

            if (hasAnyEmptyValue(doctorId, fullName)) {
                updateMainStatus("Please complete the required doctor fields.");
                return;
            }

            if (!clinicService.isDoctorIdFormatValid(doctorId)) {
                updateMainStatus("Doctor ID must be in the format DOC1234");
                return;
            }

            if (specialization.isEmpty()) {
                updateMainStatus("Please choose a specialization.");
                return;
            }

            if (roomNumber.isEmpty()) {
                updateMainStatus("Room number is required.");
                return;
            }

            Integer yearsOfExperience = parseOptionalNonNegativeInteger(yearsText);
            if (yearsOfExperience == null) {
                updateMainStatus("Years of experience must be a whole number or empty.");
                return;
            }

            if (clinicService.isRoomNumberAssignedToAnotherDoctor(roomNumber, editMode ? doctorToEdit.getId() : null)) {
                updateMainStatus("This room number is already assigned to another doctor.");
                return;
            }

            Doctor doctor = new Doctor(
                    doctorId,
                    fullName,
                    specialization,
                    phoneField.getText().trim(),
                    yearsOfExperience,
                    roomNumber,
                    emailField.getText().trim(),
                    universityField.getText().trim()
            );

            if (editMode) {
                if (isDoctorIdUsedByAnother(doctorToEdit.getId(), doctorId)) {
                    updateMainStatus("Update failed: duplicate doctor ID.");
                    return;
                }

                boolean updated = clinicService.updateDoctor(doctorToEdit.getId(), doctor);
                if (updated) {
                    setMainContent(createDoctorsListView(), "Doctor updated successfully.");
                } else {
                    updateMainStatus("Doctor update could not be completed.");
                }
            } else {
                if (clinicService.hasDoctorId(doctorId)) {
                    updateMainStatus("Doctor ID already exists.");
                    return;
                }

                boolean added = clinicService.addDoctor(doctor);
                if (added) {
                    clearDoctorForm.run();
                    updateMainStatus("Doctor added successfully.");
                } else {
                    updateMainStatus("Doctor could not be added.");
                }
            }
        });

        secondaryButton.setOnAction(event -> {
            if (editMode) {
                setMainContent(createDoctorsListView(), "Showing doctors list.");
            } else {
                clearDoctorForm.run();
                updateMainStatus("Doctor form cleared.");
            }
        });

        return createCenterView(
                editMode ? "Edit Doctor" : "Add Doctor",
                editMode ? "Update the selected doctor and save the changes." : "Enter doctor details and save a new doctor.",
                createSectionBox(
                        "Doctor Details",
                        createFieldBox("Doctor ID", idField),
                        createFieldBox("Full Name", fullNameField),
                        createFieldBox("Specialization", specializationComboBox),
                        createFieldBox("Custom Specialization", customSpecializationField),
                        createFieldBox("Phone", phoneField),
                        createFieldBox("Email", emailField)
                ),
                createSectionBox(
                        "Professional Details",
                        createFieldBox("Years of Experience", yearsOfExperienceField),
                        createFieldBox("Room Number", roomNumberField),
                        createFieldBox("University", universityField)
                ),
                createSectionBox("Actions", createButtonRow(primaryButton, secondaryButton))
        );
    }

    private Node createAddAppointmentView() {
        return createAddAppointmentView(null, null);
    }

    private Node createAddAppointmentView(Patient preselectedPatient, Doctor preselectedDoctor) {
        return createAppointmentFormView(null, preselectedPatient, preselectedDoctor);
    }
    private Node createAppointmentsListView() {
        TextField appointmentSearchField = createTextField("Search by patient, doctor, or ID");

        DatePicker appointmentDateFilterPicker = new DatePicker();
        appointmentDateFilterPicker.setPromptText("Filter by date");
        appointmentDateFilterPicker.setEditable(false);
        appointmentDateFilterPicker.setPrefWidth(FIELD_WIDTH);
        styleDatePicker(appointmentDateFilterPicker);

        ComboBox<String> appointmentStatusFilterComboBox = createAppointmentStatusFilterComboBox();

        ListView<Appointment> appointmentListView = createListView(420, this::formatAppointment);
        appointmentListView.setPlaceholder(createEmptyStateLabel("No appointments found."));

        Button editSelectedAppointmentButton = createActionButton("Edit Selected Appointment");
        editSelectedAppointmentButton.setPrefWidth(190);
        Button deleteSelectedAppointmentButton = createActionButton("Delete Selected Appointment");
        deleteSelectedAppointmentButton.setPrefWidth(190);
        Button clearFiltersButton = createActionButton("Clear Filters");
        clearFiltersButton.setPrefWidth(140);
        Button refreshListButton = createActionButton("Refresh List");

        appointmentListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Appointment selectedAppointment = appointmentListView.getSelectionModel().getSelectedItem();
                if (selectedAppointment != null) {
                    openAppointmentDetailWindow(selectedAppointment);
                    updateMainStatus("Appointment details opened.");
                }
            }
        });

        editSelectedAppointmentButton.setOnAction(event -> {
            Appointment selectedAppointment = appointmentListView.getSelectionModel().getSelectedItem();
            if (selectedAppointment == null) {
                updateMainStatus("Please select an appointment to edit.");
                return;
            }

            setMainContent(createAppointmentFormView(selectedAppointment), "Appointment loaded for editing.");
        });

        deleteSelectedAppointmentButton.setOnAction(event -> {
            Appointment selectedAppointment = appointmentListView.getSelectionModel().getSelectedItem();
            if (selectedAppointment == null) {
                updateMainStatus("Please select an appointment to delete.");
                return;
            }

            if (!showDeleteConfirmation()) {
                return;
            }

            boolean deleted = clinicService.deleteAppointmentById(selectedAppointment.getId());
            if (deleted) {
                applyAppointmentFilters(
                        appointmentListView,
                        appointmentSearchField,
                        appointmentDateFilterPicker,
                        appointmentStatusFilterComboBox
                );
                updateMainStatus("Appointment deleted successfully.");
            } else {
                updateMainStatus("The selected appointment could not be deleted.");
            }
        });

        appointmentSearchField.textProperty().addListener((observable, oldValue, newValue) ->
                applyAppointmentFilters(
                        appointmentListView,
                        appointmentSearchField,
                        appointmentDateFilterPicker,
                        appointmentStatusFilterComboBox
                )
        );

        appointmentDateFilterPicker.valueProperty().addListener((observable, oldValue, newValue) ->
                applyAppointmentFilters(
                        appointmentListView,
                        appointmentSearchField,
                        appointmentDateFilterPicker,
                        appointmentStatusFilterComboBox
                )
        );

        appointmentStatusFilterComboBox.valueProperty().addListener((observable, oldValue, newValue) ->
                applyAppointmentFilters(
                        appointmentListView,
                        appointmentSearchField,
                        appointmentDateFilterPicker,
                        appointmentStatusFilterComboBox
                )
        );

        clearFiltersButton.setOnAction(event -> {
            appointmentSearchField.clear();
            appointmentDateFilterPicker.setValue(null);
            appointmentStatusFilterComboBox.setValue("All");
            applyAppointmentFilters(
                    appointmentListView,
                    appointmentSearchField,
                    appointmentDateFilterPicker,
                    appointmentStatusFilterComboBox
            );
        });

        refreshListButton.setOnAction(event -> {
            applyAppointmentFilters(
                    appointmentListView,
                    appointmentSearchField,
                    appointmentDateFilterPicker,
                    appointmentStatusFilterComboBox
            );
        });

        applyAppointmentFilters(
                appointmentListView,
                appointmentSearchField,
                appointmentDateFilterPicker,
                appointmentStatusFilterComboBox
        );

        return createCenterView(
                "Appointments List",
                "Review saved appointments and open details with a double click.",
                createSectionBox(
                        "Search and Filters",
                        createFieldBox("Search", appointmentSearchField),
                        createFieldBox("Date", appointmentDateFilterPicker),
                        createFieldBox("Status", appointmentStatusFilterComboBox),
                        createButtonRow(clearFiltersButton, refreshListButton)
                ),
                createSectionBox("Appointments", appointmentListView),
                createSectionBox(
                        "Actions",
                        createButtonRow(editSelectedAppointmentButton, deleteSelectedAppointmentButton)
                )
        );
    }

    private Node createAppointmentFormView(Appointment appointmentToEdit) {
        return createAppointmentFormView(appointmentToEdit, null, null);
    }

    private Node createAppointmentFormView(
            Appointment appointmentToEdit,
            Patient preselectedPatient,
            Doctor preselectedDoctor
    ) {
        boolean editMode = appointmentToEdit != null;

        TextField appointmentIdField = createTextField(editMode ? "Enter appointment ID (APT1234)" : "Auto-generated appointment ID");
        appointmentIdField.setEditable(editMode);
        ComboBox<Patient> patientComboBox = createPatientComboBox("Select patient");
        ComboBox<Doctor> doctorComboBox = createDoctorComboBox("Select doctor");
        loadPatientsIntoComboBox(patientComboBox);
        loadDoctorsIntoComboBox(doctorComboBox);

        DatePicker datePicker = new DatePicker();
        configureFutureDatePicker(datePicker);
        datePicker.setPrefWidth(FIELD_WIDTH);
        styleDatePicker(datePicker);

        ComboBox<String> timeComboBox = createAppointmentTimeComboBox();
        ComboBox<Integer> durationComboBox = createAppointmentDurationComboBox();
        ComboBox<String> statusComboBox = createStatusComboBox();
        TextField notesField = createTextField("Enter notes (optional)");

        Runnable showNextAppointmentId = () -> appointmentIdField.setText(clinicService.generateNextAppointmentId());
        Runnable restorePreselectedSelections = () -> {
            if (editMode) {
                return;
            }

            // Keep the selected patient or doctor visible when the form opens from a contextual action.
            selectPatientInComboBox(patientComboBox, preselectedPatient);
            selectDoctorInComboBox(doctorComboBox, preselectedDoctor);
        };
        Runnable clearAppointmentForm = () -> {
            restorePreselectedSelections.run();
            datePicker.setValue(null);
            timeComboBox.setValue(null);
            durationComboBox.setValue(30);
            notesField.clear();
            statusComboBox.setValue("Scheduled");
            showNextAppointmentId.run();
        };

        if (editMode) {
            appointmentIdField.setText(appointmentToEdit.getId());
            patientComboBox.setValue(appointmentToEdit.getPatient());
            doctorComboBox.setValue(appointmentToEdit.getDoctor());
            datePicker.setValue(appointmentToEdit.getDate());
            setAppointmentTimeValue(timeComboBox, appointmentToEdit.getTime());
            setAppointmentDurationValue(durationComboBox, appointmentToEdit.getDuration());
            statusComboBox.setValue(emptyToDash(appointmentToEdit.getStatus()).equals("-") ? "Scheduled" : appointmentToEdit.getStatus());
            notesField.setText(appointmentToEdit.getNotes() != null ? appointmentToEdit.getNotes() : "");
        } else {
            durationComboBox.setValue(30);
            statusComboBox.setValue("Scheduled");
            restorePreselectedSelections.run();
            showNextAppointmentId.run();
        }

        Button primaryButton = createActionButton(editMode ? "Save Appointment Changes" : "Schedule Appointment");
        primaryButton.setPrefWidth(190);
        Button secondaryButton = createActionButton(editMode ? "Back to Appointments List" : "Clear Form");
        secondaryButton.setPrefWidth(190);

        primaryButton.setOnAction(event -> {
            Patient selectedPatient = patientComboBox.getValue();
            Doctor selectedDoctor = doctorComboBox.getValue();
            LocalDate selectedDate = datePicker.getValue();
            String selectedTime = timeComboBox.getValue();
            Integer selectedDuration = durationComboBox.getValue();
            String notes = notesField.getText().trim();
            String status = statusComboBox.getValue();

            if (selectedPatient == null || selectedDoctor == null || selectedDate == null || selectedTime == null || selectedDuration == null) {
                updateMainStatus(editMode
                        ? "Please complete the appointment ID, patient, doctor, date, time, and duration fields."
                        : "Please complete the patient, doctor, date, time, and duration fields.");
                return;
            }

            if (selectedDate.isBefore(LocalDate.now())) {
                updateMainStatus("Appointments cannot be scheduled in the past.");
                return;
            }

            LocalTime time = parseAppointmentTime(selectedTime, mainStatusLabel);
            if (time == null) {
                return;
            }

            if (editMode) {
                String appointmentId = normalizeIdInput(appointmentIdField.getText());
                if (!clinicService.isAppointmentIdFormatValid(appointmentId)) {
                    updateMainStatus("Appointment ID must be in the format APT1234");
                    return;
                }

                if (isAppointmentIdUsedByAnother(appointmentToEdit.getId(), appointmentId)) {
                    updateMainStatus("Update failed: duplicate appointment ID.");
                    return;
                }

                if (!clinicService.isDoctorAvailableForUpdate(
                        appointmentToEdit.getId(),
                        selectedDoctor,
                        selectedDate,
                        time,
                        selectedDuration
                )) {
                    updateMainStatus("This doctor is not available during the selected time range.");
                    return;
                }

                if (!clinicService.isPatientAvailableForUpdate(
                        appointmentToEdit.getId(),
                        selectedPatient,
                        selectedDate,
                        time,
                        selectedDuration
                )) {
                    updateMainStatus("This patient already has an appointment during the selected time range.");
                    return;
                }

                Appointment updatedAppointment = new Appointment(
                        appointmentId,
                        selectedPatient,
                        selectedDoctor,
                        selectedDate,
                        time,
                        notes,
                        selectedDuration,
                        status
                );
                boolean updated = clinicService.updateAppointment(appointmentToEdit.getId(), updatedAppointment);

                if (updated) {
                    setMainContent(createAppointmentsListView(), "Appointment updated successfully.");
                } else {
                    updateMainStatus("Appointment update could not be completed.");
                }
            } else {
                String appointmentId = clinicService.generateNextAppointmentId();
                appointmentIdField.setText(appointmentId);

                if (!clinicService.isDoctorAvailable(selectedDoctor, selectedDate, time, selectedDuration)) {
                    updateMainStatus("This doctor is not available during the selected time range.");
                    return;
                }

                if (!clinicService.isPatientAvailable(selectedPatient, selectedDate, time, selectedDuration)) {
                    updateMainStatus("This patient already has an appointment during the selected time range.");
                    return;
                }

                Appointment appointment = new Appointment(
                        appointmentId,
                        selectedPatient,
                        selectedDoctor,
                        selectedDate,
                        time,
                        notes,
                        selectedDuration,
                        status
                );
                boolean scheduled = clinicService.scheduleAppointment(appointment);

                if (scheduled) {
                    clearAppointmentForm.run();
                    updateMainStatus("Appointment scheduled successfully.");
                } else {
                    updateMainStatus("Appointment could not be scheduled.");
                }
            }
        });

        secondaryButton.setOnAction(event -> {
            if (editMode) {
                setMainContent(createAppointmentsListView(), "Showing appointments list.");
            } else {
                clearAppointmentForm.run();
                updateMainStatus("Appointment form cleared.");
            }
        });

        String formDescription;
        if (editMode) {
            formDescription = "Update the selected appointment and save the changes.";
        } else if (preselectedPatient != null && preselectedDoctor != null) {
            formDescription = "Enter the remaining details for the selected patient and doctor.";
        } else if (preselectedPatient != null) {
            formDescription = "Enter the remaining details for the selected patient.";
        } else if (preselectedDoctor != null) {
            formDescription = "Enter the remaining details for the selected doctor.";
        } else {
            formDescription = "Enter appointment details and save a new appointment.";
        }

        return createCenterView(
                editMode ? "Edit Appointment" : "Add Appointment",
                formDescription,
                createSectionBox(
                        "Appointment Details",
                        createFieldBox("Appointment ID", appointmentIdField),
                        createFieldBox("Patient", patientComboBox),
                        createFieldBox("Doctor", doctorComboBox),
                        createFieldBox("Appointment Date", datePicker),
                        createFieldBox("Appointment Time", timeComboBox),
                        createFieldBox("Duration (minutes)", durationComboBox),
                        createFieldBox("Status", statusComboBox),
                        createFieldBox("Notes", notesField)
                ),
                createSectionBox("Actions", createButtonRow(primaryButton, secondaryButton))
        );
    }
    private Node createTodaysAppointmentsView() {
        DatePicker datePicker = new DatePicker();
        datePicker.setValue(LocalDate.now());
        datePicker.setPrefWidth(180);
        styleDatePicker(datePicker);

        Button showSelectedDateButton = createActionButton("Show Selected Date");
        showSelectedDateButton.setPrefWidth(170);
        Button showTodayButton = createActionButton("Show Today");

        ListView<Appointment> appointmentListView = createListView(420, this::formatAppointment);
        appointmentListView.setPlaceholder(createEmptyStateLabel("No appointments found."));
        appointmentListView.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Appointment selectedAppointment = appointmentListView.getSelectionModel().getSelectedItem();
                if (selectedAppointment != null) {
                    openAppointmentDetailWindow(selectedAppointment);
                    updateMainStatus("Appointment details opened.");
                }
            }
        });

        showAppointmentsForDate(appointmentListView, LocalDate.now(), mainStatusLabel);

        showSelectedDateButton.setOnAction(event -> {
            LocalDate selectedDate = datePicker.getValue();
            if (selectedDate == null) {
                updateMainStatus("Please choose a date first.");
                return;
            }

            showAppointmentsForDate(appointmentListView, selectedDate, mainStatusLabel);
        });

        showTodayButton.setOnAction(event -> {
            LocalDate today = LocalDate.now();
            datePicker.setValue(today);
            showAppointmentsForDate(appointmentListView, today, mainStatusLabel);
        });

        return createCenterView(
                "Today's Appointments",
                "Filter appointments by today or any selected date.",
                createSectionBox(
                        "Appointments by Date",
                        createFieldBox("Choose Date", datePicker),
                        createButtonRow(showSelectedDateButton, showTodayButton)
                ),
                createSectionBox("Appointments", appointmentListView)
        );
    }

    private Node createCenterView(String title, String description, Node... sections) {
        Label titleLabel = createWindowTitle(title);
        Label descriptionLabel = new Label(description);
        descriptionLabel.setWrapText(true);
        descriptionLabel.setStyle("-fx-text-fill: #5f6b75; -fx-font-size: 13px;");

        VBox contentBox = new VBox(20);
        contentBox.setFillWidth(true);
        contentBox.setPadding(new Insets(28));
        contentBox.setStyle(MAIN_CARD_STYLE);
        contentBox.getChildren().addAll(titleLabel, descriptionLabel);
        contentBox.getChildren().addAll(sections);

        return createContentScrollPane(contentBox);
    }

    private boolean handleLoadSampleData() {
        if (!showConfirmationDialog(
                "Replace Current Data",
                "This will replace all current data with sample data. Continue?"
        )) {
            return false;
        }

        clinicService.replaceWithSampleData();
        return true;
    }

    private void openCategoryWindow(
            String title,
            String firstButtonText,
            Runnable firstAction,
            String secondButtonText,
            Runnable secondAction
    ) {
        Stage categoryStage = new Stage();
        categoryStage.setTitle(title);

        Label titleLabel = createWindowTitle(title);
        Label statusLabel = createStatusLabel("Choose an option to continue.");
        Button firstButton = createMainButton(firstButtonText);
        Button secondButton = createMainButton(secondButtonText);
        Button closeButton = createActionButton("Close");

        firstButton.setOnAction(event -> firstAction.run());
        secondButton.setOnAction(event -> secondAction.run());
        closeButton.setOnAction(event -> categoryStage.close());

        VBox contentBox = createOverlayCard(16, firstButton, secondButton, closeButton);
        contentBox.setMaxWidth(380);

        Scene scene = createWindowScene(titleLabel, contentBox, statusLabel, 520, 380);
        categoryStage.setScene(scene);
        categoryStage.show();
    }

    private ScrollPane createContentScrollPane(Node content) {
        ScrollPane scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");
        return scrollPane;
    }

    private Scene createWindowScene(Label titleLabel, Node contentBox, Label statusLabel, double width, double height) {
        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setStyle(MAIN_BACKGROUND_STYLE);
        root.setTop(titleLabel);
        root.setCenter(contentBox);
        root.setBottom(statusLabel);
        BorderPane.setMargin(titleLabel, new Insets(0, 0, 18, 0));
        BorderPane.setMargin(statusLabel, new Insets(18, 0, 0, 0));
        return new Scene(root, width, height);
    }

    private Label createWindowTitle(String text) {
        Label label = new Label(text);
        label.setStyle("-fx-font-size: 27px; -fx-font-weight: bold; -fx-text-fill: #455a68;");
        return label;
    }

    private Button createMainButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(MAIN_BUTTON_WIDTH);
        button.setPrefHeight(44);
        button.setStyle("-fx-background-color: #ffffff;"
                + "-fx-text-fill: #5d6974;"
                + "-fx-font-size: 14px;"
                + "-fx-font-weight: bold;"
                + "-fx-border-color: #cfe1df;"
                + "-fx-border-radius: 16;"
                + "-fx-background-radius: 16;"
                + "-fx-padding: 12 18 12 18;");
        return button;
    }

    private Button createActionButton(String text) {
        Button button = new Button(text);
        button.setPrefWidth(ACTION_BUTTON_WIDTH);
        button.setPrefHeight(38);
        applyActionButtonStyle(button);
        return button;
    }

    private void applyActionButtonStyle(Button button) {
        button.setStyle("-fx-background-color: #26a69a;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold;"
                + "-fx-border-radius: 16;"
                + "-fx-background-radius: 16;"
                + "-fx-padding: 10 18 10 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(38, 166, 154, 0.20), 14, 0.18, 0, 4);");
        button.setOnMouseEntered(event -> button.setStyle("-fx-background-color: #34b8ac;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold;"
                + "-fx-border-radius: 16;"
                + "-fx-background-radius: 16;"
                + "-fx-padding: 10 18 10 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(38, 166, 154, 0.22), 16, 0.20, 0, 5);"));
        button.setOnMouseExited(event -> button.setStyle("-fx-background-color: #26a69a;"
                + "-fx-text-fill: white;"
                + "-fx-font-size: 13px;"
                + "-fx-font-weight: bold;"
                + "-fx-border-radius: 16;"
                + "-fx-background-radius: 16;"
                + "-fx-padding: 10 18 10 18;"
                + "-fx-effect: dropshadow(gaussian, rgba(38, 166, 154, 0.20), 14, 0.18, 0, 4);"));
    }

    private TextField createTextField(String promptText) {
        TextField textField = new TextField();
        textField.setPromptText(promptText);
        textField.setPrefWidth(FIELD_WIDTH);
        applyInputStyle(textField);
        return textField;
    }

    private void applyInputStyle(Region inputControl) {
        inputControl.setStyle("-fx-background-color: #ffffff;"
                + "-fx-border-color: #cfdde0;"
                + "-fx-border-radius: 14;"
                + "-fx-background-radius: 14;"
                + "-fx-padding: 10 12 10 12;"
                + "-fx-text-fill: #425466;"
                + "-fx-prompt-text-fill: #94a3b8;");
    }

    private void styleDatePicker(DatePicker datePicker) {
        datePicker.setStyle("-fx-background-color: #ffffff;"
                + "-fx-border-color: #cfdde0;"
                + "-fx-border-radius: 14;"
                + "-fx-background-radius: 14;"
                + "-fx-padding: 4 8 4 8;"
                + "-fx-text-fill: #425466;");
    }

    private VBox createOverlayCard(double spacing, Node... children) {
        VBox card = new VBox(spacing);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(28));
        card.setStyle(MAIN_CARD_STYLE);
        card.getChildren().addAll(children);
        return card;
    }

    private ComboBox<Patient> createPatientComboBox(String promptText) {
        ComboBox<Patient> comboBox = new ComboBox<>();
        comboBox.setPromptText(promptText);
        comboBox.setPrefWidth(FIELD_WIDTH);
        applyInputStyle(comboBox);
        configureComboBoxDisplay(comboBox, this::formatPatientSelection);
        return comboBox;
    }

    private ComboBox<Doctor> createDoctorComboBox(String promptText) {
        ComboBox<Doctor> comboBox = new ComboBox<>();
        comboBox.setPromptText(promptText);
        comboBox.setPrefWidth(FIELD_WIDTH);
        applyInputStyle(comboBox);
        configureComboBoxDisplay(comboBox, this::formatDoctorSelection);
        return comboBox;
    }

    private ComboBox<String> createStatusComboBox() {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().addAll("Scheduled", "Completed", "Cancelled");
        comboBox.setValue("Scheduled");
        comboBox.setPrefWidth(FIELD_WIDTH);
        applyInputStyle(comboBox);
        return comboBox;
    }

    private ComboBox<String> createAppointmentStatusFilterComboBox() {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.getItems().addAll("All", "Scheduled", "Completed", "Cancelled");
        comboBox.setValue("All");
        comboBox.setPrefWidth(FIELD_WIDTH);
        applyInputStyle(comboBox);
        return comboBox;
    }

    private ComboBox<String> createAppointmentTimeComboBox() {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.setPromptText("Select appointment time");
        comboBox.setPrefWidth(FIELD_WIDTH);
        comboBox.setVisibleRowCount(12);

        for (int hour = 0; hour < 24; hour++) {
            for (int minute = 0; minute < 60; minute += 5) {
                comboBox.getItems().add(String.format("%02d:%02d", hour, minute));
            }
        }

        applyInputStyle(comboBox);
        return comboBox;
    }

    private ComboBox<Integer> createAppointmentDurationComboBox() {
        ComboBox<Integer> comboBox = new ComboBox<>();
        comboBox.setPromptText("Select duration");
        comboBox.getItems().addAll(15, 30, 45, 60, 90, 120, 180);
        comboBox.setPrefWidth(FIELD_WIDTH);
        comboBox.setVisibleRowCount(7);
        applyInputStyle(comboBox);
        return comboBox;
    }

    private void setAppointmentTimeValue(ComboBox<String> timeComboBox, LocalTime time) {
        if (time == null) {
            timeComboBox.setValue(null);
            return;
        }

        String timeText = time.toString();
        if (!timeComboBox.getItems().contains(timeText)) {
            timeComboBox.getItems().add(timeText);
        }
        timeComboBox.setValue(timeText);
    }

    private void setAppointmentDurationValue(ComboBox<Integer> durationComboBox, int duration) {
        int safeDuration = duration > 0 ? duration : 30;
        if (!durationComboBox.getItems().contains(safeDuration)) {
            durationComboBox.getItems().add(safeDuration);
            durationComboBox.getItems().sort(Comparator.naturalOrder());
        }
        durationComboBox.setValue(safeDuration);
    }
    private ComboBox<String> createSelectionComboBox(String promptText, String... options) {
        ComboBox<String> comboBox = new ComboBox<>();
        comboBox.setPromptText(promptText);
        comboBox.getItems().addAll(options);
        comboBox.setPrefWidth(FIELD_WIDTH);
        applyInputStyle(comboBox);
        return comboBox;
    }

    private <T> ListView<T> createListView(double preferredHeight, Function<T, String> formatter) {
        ListView<T> listView = new ListView<>();
        listView.setPrefHeight(preferredHeight);
        applyListViewStyle(listView);
        listView.setCellFactory(param -> createContextMenuCell(listView, formatter, null));
        return listView;
    }
    private void applyListViewStyle(ListView<?> listView) {
        listView.setStyle("-fx-background-color: #ffffff;"
                + "-fx-control-inner-background: transparent;"
                + "-fx-background-radius: 18;"
                + "-fx-border-radius: 18;"
                + "-fx-border-color: #d9eeee;"
                + "-fx-padding: 8;"
                + "-fx-effect: dropshadow(gaussian, rgba(71, 85, 105, 0.08), 10, 0.12, 0, 2);");
    }

    private void configureFutureDatePicker(DatePicker datePicker) {
        // Past dates are disabled so appointments can only be created for today or later.
        datePicker.setDayCellFactory(param -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);
                setDisable(empty || item == null || item.isBefore(LocalDate.now()));
            }
        });
    }

    private Label createStatusLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setPadding(new Insets(12, 14, 12, 14));
        label.setMaxWidth(Double.MAX_VALUE);
        label.setStyle("-fx-background-color: #ffffff;"
                + "-fx-border-color: #cfe1df;"
                + "-fx-border-radius: 14;"
                + "-fx-background-radius: 14;"
                + "-fx-text-fill: #52606d;"
                + "-fx-font-size: 13px;");
        return label;
    }

    private VBox createSectionBox(String sectionTitle, Node... children) {
        Label sectionLabel = new Label(sectionTitle);
        sectionLabel.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #314d57;");

        VBox box = new VBox(14);
        box.setPadding(new Insets(20));
        box.setStyle(SECTION_CARD_STYLE);
        box.getChildren().add(sectionLabel);
        box.getChildren().addAll(children);
        return box;
    }

    private VBox createFieldBox(String labelText, Node control) {
        Label label = new Label(labelText);
        label.setStyle("-fx-font-weight: bold; -fx-text-fill: #596773; -fx-font-size: 13px;");

        if (control instanceof Region region) {
            region.setMaxWidth(Double.MAX_VALUE);
        }

        VBox box = new VBox(6);
        box.getChildren().addAll(label, control);
        return box;
    }

    private HBox createButtonRow(Button... buttons) {
        HBox buttonRow = new HBox(14);
        buttonRow.setAlignment(Pos.CENTER_LEFT);
        buttonRow.getChildren().addAll(buttons);
        return buttonRow;
    }

    private <T> void configureComboBoxDisplay(ComboBox<T> comboBox, Function<T, String> formatter) {
        comboBox.setCellFactory(param -> createDisplayCell(formatter));
        comboBox.setButtonCell(createDisplayCell(formatter));
    }

    private <T> ListCell<T> createDisplayCell(Function<T, String> formatter) {
        return createContextMenuCell(null, formatter, null);
    }

    private <T> ListCell<T> createContextMenuCell(
            ListView<T> listView,
            Function<T, String> formatter,
            Function<T, ContextMenu> contextMenuFactory
    ) {
        return new ListCell<>() {
            {
                hoverProperty().addListener((observable, oldValue, newValue) -> updateCellStyle());
                selectedProperty().addListener((observable, oldValue, newValue) -> updateCellStyle());
                indexProperty().addListener((observable, oldValue, newValue) -> updateCellStyle());
                setPadding(new Insets(12, 16, 12, 16));
                if (listView != null) {
                    setOnContextMenuRequested(event -> {
                        if (!isEmpty() && getItem() != null) {
                            listView.getSelectionModel().select(getIndex());
                        }
                    });
                }
            }

            @Override
            protected void updateItem(T item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : formatter.apply(item));
                if (empty || item == null || contextMenuFactory == null) {
                    setContextMenu(null);
                } else {
                    setContextMenu(contextMenuFactory.apply(item));
                }
                updateCellStyle();
            }

            private void updateCellStyle() {
                if (isEmpty() || getItem() == null) {
                    setStyle("-fx-background-color: transparent; -fx-text-fill: #4b5563;");
                    return;
                }

                if (isSelected()) {
                    setStyle("-fx-background-color: #26a69a;"
                            + "-fx-text-fill: white;"
                            + "-fx-font-size: 13px;"
                            + "-fx-font-weight: bold;"
                            + "-fx-background-radius: 14;");
                } else if (isHover()) {
                    setStyle("-fx-background-color: #e3f4f1;"
                            + "-fx-text-fill: #28555a;"
                            + "-fx-font-size: 13px;"
                            + "-fx-font-weight: bold;"
                            + "-fx-background-radius: 14;");
                } else {
                    String rowColor = getIndex() % 2 == 0 ? "rgba(255, 255, 255, 0.96)" : "rgba(245, 249, 249, 0.96)";
                    setStyle("-fx-background-color: " + rowColor + ";"
                            + "-fx-text-fill: #4b5563;"
                            + "-fx-font-size: 13px;"
                            + "-fx-font-weight: bold;"
                            + "-fx-background-radius: 14;");
                }
            }
        };
    }
    private LocalTime parseAppointmentTime(String timeText, Label statusLabel) {
        try {
            return LocalTime.parse(timeText.trim());
        } catch (DateTimeParseException e) {
            statusLabel.setText("Time must be in valid HH:mm format.");
            return null;
        }
    }

    private String buildPatientAddress(
            String streetName,
            String streetNumber,
            String city,
            String postalCode,
            String region
    ) {
        return streetName.trim() + " " + streetNumber.trim()
                + ", " + city.trim()
                + ", " + postalCode.trim()
                + ", " + region.trim();
    }

    private void populateAddressFields(
            String address,
            TextField streetNameField,
            TextField streetNumberField,
            TextField cityField,
            TextField postalCodeField,
            ComboBox<String> regionComboBox
    ) {
        streetNameField.clear();
        streetNumberField.clear();
        cityField.clear();
        postalCodeField.clear();
        regionComboBox.setValue(null);

        if (address == null || address.trim().isEmpty()) {
            return;
        }

        String[] parts = address.split("\\s*[;,]\\s*");
        String streetPart = parts.length > 0 ? parts[0].trim() : address.trim();
        String[] streetDetails = splitStreetNameAndNumber(streetPart);
        streetNameField.setText(streetDetails[0]);
        streetNumberField.setText(streetDetails[1]);

        if (parts.length > 1) {
            cityField.setText(parts[1].trim());
        }
        if (parts.length > 2) {
            postalCodeField.setText(parts[2].trim());
        }
        if (parts.length > 3) {
            String region = parts[3].trim();
            regionComboBox.setValue(region);
        }
    }

    private String[] splitStreetNameAndNumber(String streetPart) {
        if (streetPart == null || streetPart.trim().isEmpty()) {
            return new String[]{"", ""};
        }

        String trimmedStreet = streetPart.trim();
        int lastSpaceIndex = trimmedStreet.lastIndexOf(' ');
        if (lastSpaceIndex > 0 && lastSpaceIndex < trimmedStreet.length() - 1) {
            return new String[]{
                    trimmedStreet.substring(0, lastSpaceIndex).trim(),
                    trimmedStreet.substring(lastSpaceIndex + 1).trim()
            };
        }

        return new String[]{trimmedStreet, ""};
    }

    private Integer parsePositiveInteger(String text) {
        try {
            int value = Integer.parseInt(text);
            if (value <= 0) {
                return null;
            }
            return value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer parseOptionalNonNegativeInteger(String text) {
        if (text == null || text.trim().isEmpty()) {
            return 0;
        }

        try {
            int value = Integer.parseInt(text.trim());
            return value < 0 ? null : value;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean hasAnyEmptyValue(String... values) {
        for (String value : values) {
            if (value == null || value.trim().isEmpty()) {
                return true;
            }
        }

        return false;
    }

    private void clearTextFields(TextField... textFields) {
        for (TextField textField : textFields) {
            if (textField != null) {
                textField.clear();
            }
        }
    }

    private void setupArrowKeyNavigation(List<Control> controls) {
        for (int i = 0; i < controls.size(); i++) {
            Control control = controls.get(i);
            int currentIndex = i;

            control.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                if (event.getCode() != KeyCode.DOWN && event.getCode() != KeyCode.UP) {
                    return;
                }

                if (shouldKeepArrowKeyForControl(control)) {
                    return;
                }

                int direction = event.getCode() == KeyCode.DOWN ? 1 : -1;
                moveFocusToNextFormControl(controls, currentIndex, direction);
                event.consume();
            });
        }
    }

    private boolean shouldKeepArrowKeyForControl(Control control) {
        return control instanceof ComboBox<?> comboBox && comboBox.isShowing();
    }

    private void moveFocusToNextFormControl(List<Control> controls, int currentIndex, int direction) {
        int nextIndex = currentIndex + direction;

        while (nextIndex >= 0 && nextIndex < controls.size()) {
            Control nextControl = controls.get(nextIndex);
            if (nextControl != null && nextControl.isVisible() && !nextControl.isDisabled()) {
                nextControl.requestFocus();
                return;
            }

            nextIndex += direction;
        }
    }

    private String normalizeIdInput(String idText) {
        return idText == null ? "" : idText.trim().toUpperCase();
    }

    private String defaultToNone(String text) {
        String cleanedText = text == null ? "" : text.trim();
        return cleanedText.isEmpty() ? "None" : cleanedText;
    }

    private ComboBox<String> createDoctorSpecializationComboBox(String promptText) {
        return createSelectionComboBox(
                promptText,
                "Dentist",
                "Orthodontist",
                "Oral Surgeon",
                "Endodontist",
                "Periodontist",
                "Prosthodontist",
                "Pediatric Dentist",
                "Cardiologist",
                "Dermatologist",
                "Gynecologist",
                "Neurologist",
                "General Practitioner",
                "Other"
        );
    }

    private void configureOtherSpecializationField(ComboBox<String> specializationComboBox, TextField customSpecializationField) {
        specializationComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            boolean otherSelected = isOtherSelection(newValue);
            customSpecializationField.setDisable(!otherSelected);
            if (!otherSelected) {
                customSpecializationField.clear();
            }
        });
    }

    private void setDoctorSpecializationFields(
            ComboBox<String> specializationComboBox,
            TextField customSpecializationField,
            String specialization
    ) {
        String currentSpecialization = specialization == null ? "" : specialization.trim();
        if (currentSpecialization.isEmpty()) {
            specializationComboBox.setValue(null);
            customSpecializationField.clear();
            customSpecializationField.setDisable(true);
            return;
        }

        if (isKnownDoctorSpecialization(currentSpecialization)) {
            specializationComboBox.setValue(currentSpecialization);
            customSpecializationField.clear();
            customSpecializationField.setDisable(true);
        } else {
            specializationComboBox.setValue("Other");
            customSpecializationField.setDisable(false);
            customSpecializationField.setText(currentSpecialization);
        }
    }

    private boolean isKnownDoctorSpecialization(String specialization) {
        ComboBox<String> specializationComboBox = createDoctorSpecializationComboBox("Check");
        return specialization != null
                && !specialization.trim().isEmpty()
                && !"Other".equalsIgnoreCase(specialization.trim())
                && specializationComboBox.getItems().contains(specialization.trim());
    }

    private boolean isOtherSelection(String value) {
        return value != null && value.equalsIgnoreCase("Other");
    }

    private String resolveDoctorSpecialization(ComboBox<String> specializationComboBox, TextField customSpecializationField) {
        String selectedValue = specializationComboBox.getValue();
        if (isOtherSelection(selectedValue)) {
            return customSpecializationField.getText().trim();
        }

        return selectedValue == null ? "" : selectedValue.trim();
    }
    private void openPatientEditor(Patient patient) {
        if (patient == null) {
            updateMainStatus("Please select a patient to edit.");
            return;
        }

        setMainContent(createPatientFormView(patient), "Patient loaded for editing.");
    }

    private void openDoctorEditor(Doctor doctor) {
        if (doctor == null) {
            updateMainStatus("Please select a doctor to edit.");
            return;
        }

        setMainContent(createDoctorFormView(doctor), "Doctor loaded for editing.");
    }

    private void deletePatientFromList(Patient patient, ListView<Patient> patientListView, TextField patientNameSearchField) {
        if (patient == null) {
            updateMainStatus("Please select a patient to delete.");
            return;
        }

        if (!showDeleteConfirmation()) {
            return;
        }

        boolean deleted = clinicService.deletePatientById(patient.getId());
        if (deleted) {
            String searchText = patientNameSearchField.getText();
            List<Patient> matchingPatients = trimSearchText(searchText).isEmpty()
                    ? clinicService.getPatientsSortedByName()
                    : clinicService.searchPatientsByNameSmart(searchText);
            showPatients(patientListView, matchingPatients);
            updateMainStatus("Patient deleted successfully. Related appointments were removed.");
        } else {
            updateMainStatus("The selected patient could not be deleted.");
        }
    }

    private void deleteDoctorFromList(
            Doctor doctor,
            ListView<Doctor> doctorListView,
            TextField doctorNameSearchField,
            ComboBox<String> searchComboBox,
            TextField customSearchField
    ) {
        if (doctor == null) {
            updateMainStatus("Please select a doctor to delete.");
            return;
        }

        if (!showDeleteConfirmation()) {
            return;
        }

        boolean deleted = clinicService.deleteDoctorById(doctor.getId());
        if (deleted) {
            showDoctors(doctorListView, getDoctorsByCurrentFilters(
                    doctorNameSearchField.getText(),
                    resolveDoctorSpecialization(searchComboBox, customSearchField)
            ));
            updateMainStatus("Doctor deleted successfully. Related appointments were removed.");
        } else {
            updateMainStatus("The selected doctor could not be deleted.");
        }
    }

    private void scheduleAppointmentForPatient(Patient patient) {
        if (patient == null) {
            updateMainStatus("Please select a patient first.");
            return;
        }

        openAppointmentFormForSelection(patient, null, "Patient preselected for a new appointment.");
    }

    private void scheduleAppointmentForDoctor(Doctor doctor) {
        if (doctor == null) {
            updateMainStatus("Please select a doctor first.");
            return;
        }

        openAppointmentFormForSelection(null, doctor, "Doctor preselected for a new appointment.");
    }

    private void openAppointmentFormForSelection(Patient preselectedPatient, Doctor preselectedDoctor, String statusMessage) {
        setMainContent(createAddAppointmentView(preselectedPatient, preselectedDoctor), statusMessage);
    }

    private ContextMenu createPatientContextMenu(Patient patient, ListView<Patient> patientListView, TextField patientNameSearchField) {
        MenuItem scheduleAppointmentItem = new MenuItem("Schedule Appointment");
        MenuItem viewProfileItem = new MenuItem("View Profile");
        MenuItem editPatientItem = new MenuItem("Edit Patient");
        MenuItem deletePatientItem = createDestructiveMenuItem("Delete Patient");

        scheduleAppointmentItem.setOnAction(event -> scheduleAppointmentForPatient(patient));
        viewProfileItem.setOnAction(event -> {
            openPatientProfileWindow(patient);
            updateMainStatus("Patient profile opened.");
        });
        editPatientItem.setOnAction(event -> openPatientEditor(patient));
        deletePatientItem.setOnAction(event -> deletePatientFromList(patient, patientListView, patientNameSearchField));

        return new ContextMenu(scheduleAppointmentItem, viewProfileItem, editPatientItem, deletePatientItem);
    }

    private ContextMenu createDoctorContextMenu(
            Doctor doctor,
            ListView<Doctor> doctorListView,
            TextField doctorNameSearchField,
            ComboBox<String> searchComboBox,
            TextField customSearchField
    ) {
        MenuItem scheduleAppointmentItem = new MenuItem("Schedule Appointment");
        MenuItem viewProfileItem = new MenuItem("View Profile");
        MenuItem editDoctorItem = new MenuItem("Edit Doctor");
        MenuItem deleteDoctorItem = createDestructiveMenuItem("Delete Doctor");

        scheduleAppointmentItem.setOnAction(event -> scheduleAppointmentForDoctor(doctor));
        viewProfileItem.setOnAction(event -> {
            openDoctorProfileWindow(doctor);
            updateMainStatus("Doctor profile opened.");
        });
        editDoctorItem.setOnAction(event -> openDoctorEditor(doctor));
        deleteDoctorItem.setOnAction(event -> deleteDoctorFromList(
                doctor,
                doctorListView,
                doctorNameSearchField,
                searchComboBox,
                customSearchField
        ));

        return new ContextMenu(scheduleAppointmentItem, viewProfileItem, editDoctorItem, deleteDoctorItem);
    }

    private MenuItem createDestructiveMenuItem(String text) {
        Label deleteLabel = new Label(text);
        deleteLabel.setStyle("-fx-text-fill: #b91c1c; -fx-font-weight: bold;");

        MenuItem menuItem = new MenuItem();
        menuItem.setGraphic(deleteLabel);
        return menuItem;
    }

    private boolean showDeleteConfirmation() {
        // A simple confirmation keeps accidental context-menu deletions from happening immediately.
        return showConfirmationDialog("Confirm Deletion", "Are you sure?");
    }

    private boolean showConfirmationDialog(String title, String message) {
        ButtonType yesButton = new ButtonType("Yes");
        ButtonType noButton = new ButtonType("No");

        Alert confirmationAlert = new Alert(Alert.AlertType.CONFIRMATION);
        confirmationAlert.setTitle(title);
        confirmationAlert.setHeaderText(null);
        confirmationAlert.setContentText(message);
        confirmationAlert.getButtonTypes().setAll(yesButton, noButton);

        return confirmationAlert.showAndWait().orElse(noButton) == yesButton;
    }
    private void selectPatientInComboBox(ComboBox<Patient> patientComboBox, Patient patient) {
        if (patient == null) {
            patientComboBox.setValue(null);
            return;
        }

        for (Patient comboPatient : patientComboBox.getItems()) {
            if (comboPatient != null && normalizeIdInput(comboPatient.getId()).equals(normalizeIdInput(patient.getId()))) {
                patientComboBox.setValue(comboPatient);
                return;
            }
        }

        patientComboBox.setValue(null);
    }

    private void selectDoctorInComboBox(ComboBox<Doctor> doctorComboBox, Doctor doctor) {
        if (doctor == null) {
            doctorComboBox.setValue(null);
            return;
        }

        for (Doctor comboDoctor : doctorComboBox.getItems()) {
            if (comboDoctor != null && normalizeIdInput(comboDoctor.getId()).equals(normalizeIdInput(doctor.getId()))) {
                doctorComboBox.setValue(comboDoctor);
                return;
            }
        }

        doctorComboBox.setValue(null);
    }
    private void applyPatientNameSearch(ListView<Patient> patientListView, String searchText) {
        List<Patient> matchingPatients = clinicService.searchPatientsByNameSmart(searchText);
        showPatients(patientListView, matchingPatients);
        updatePatientSearchStatus(searchText, matchingPatients.size());
    }

    private void updatePatientSearchStatus(String searchText, int matchCount) {
        String trimmedSearchText = trimSearchText(searchText);
        if (trimmedSearchText.isEmpty()) {
            updateMainStatus("Showing all patients.");
        } else if (matchCount == 0) {
            updateMainStatus("No patient found matching '" + trimmedSearchText + "'.");
        } else {
            updateMainStatus("Found " + matchCount + " patient(s) matching '" + trimmedSearchText + "'.");
        }
    }

    private void applyDoctorFilters(
            ListView<Doctor> doctorListView,
            String nameSearchText,
            String specializationSearchText
    ) {
        List<Doctor> matchingDoctors = getDoctorsByCurrentFilters(nameSearchText, specializationSearchText);
        showDoctors(doctorListView, matchingDoctors);
        updateDoctorSearchStatus(nameSearchText, specializationSearchText, matchingDoctors.size());
    }

    private List<Doctor> getDoctorsByCurrentFilters(String nameSearchText, String specializationSearchText) {
        String trimmedNameSearch = trimSearchText(nameSearchText);
        String trimmedSpecializationSearch = trimSearchText(specializationSearchText);

        List<Doctor> matchingDoctors = trimmedNameSearch.isEmpty()
                ? clinicService.getDoctorsSortedByName()
                : clinicService.searchDoctorsByNameSmart(trimmedNameSearch);

        if (trimmedSpecializationSearch.isEmpty()) {
            return matchingDoctors;
        }

        List<Doctor> filteredDoctors = new ArrayList<>();
        String normalizedSpecialization = safeLowerCase(trimmedSpecializationSearch);
        for (Doctor doctor : matchingDoctors) {
            if (doctor != null && safeLowerCase(doctor.getSpecialization()).contains(normalizedSpecialization)) {
                filteredDoctors.add(doctor);
            }
        }

        return filteredDoctors;
    }

    private void updateDoctorSearchStatus(String nameSearchText, String specializationSearchText, int matchCount) {
        String trimmedNameSearch = trimSearchText(nameSearchText);
        String trimmedSpecializationSearch = trimSearchText(specializationSearchText);
        boolean hasNameSearch = !trimmedNameSearch.isEmpty();
        boolean hasSpecializationSearch = !trimmedSpecializationSearch.isEmpty();

        if (!hasNameSearch && !hasSpecializationSearch) {
            updateMainStatus("Showing all doctors.");
        } else if (matchCount == 0 && hasNameSearch && hasSpecializationSearch) {
            updateMainStatus("No doctors found matching '" + trimmedNameSearch + "' and the selected specialization.");
        } else if (matchCount == 0 && hasNameSearch) {
            updateMainStatus("No doctor found matching '" + trimmedNameSearch + "'.");
        } else if (matchCount == 0) {
            updateMainStatus("No doctors match the selected specialization.");
        } else if (hasNameSearch && hasSpecializationSearch) {
            updateMainStatus("Found " + matchCount + " doctor(s) matching '" + trimmedNameSearch + "' and the selected specialization.");
        } else if (hasNameSearch) {
            updateMainStatus("Found " + matchCount + " doctor(s) matching '" + trimmedNameSearch + "'.");
        } else {
            updateMainStatus("Found " + matchCount + " doctor(s) matching the selected specialization.");
        }
    }

    private String trimSearchText(String text) {
        return text == null ? "" : text.trim();
    }

    private boolean isPatientIdUsedByAnother(String originalId, String newId) {
        String normalizedNewId = normalizeIdInput(newId);
        for (Patient patient : clinicService.getPatients()) {
            if (patient != null
                    && normalizeIdInput(patient.getId()).equals(normalizedNewId)
                    && !normalizeIdInput(patient.getId()).equals(normalizeIdInput(originalId))) {
                return true;
            }
        }

        return false;
    }

    private boolean isDoctorIdUsedByAnother(String originalId, String newId) {
        String normalizedNewId = normalizeIdInput(newId);
        for (Doctor doctor : clinicService.getDoctors()) {
            if (doctor != null
                    && normalizeIdInput(doctor.getId()).equals(normalizedNewId)
                    && !normalizeIdInput(doctor.getId()).equals(normalizeIdInput(originalId))) {
                return true;
            }
        }

        return false;
    }

    private boolean isAppointmentIdUsedByAnother(String originalId, String newId) {
        String normalizedNewId = normalizeIdInput(newId);
        for (Appointment appointment : clinicService.getAppointments()) {
            if (appointment != null
                    && normalizeIdInput(appointment.getId()).equals(normalizedNewId)
                    && !normalizeIdInput(appointment.getId()).equals(normalizeIdInput(originalId))) {
                return true;
            }
        }

        return false;
    }

    private void refreshPatientList(ListView<Patient> patientListView) {
        showPatients(patientListView, clinicService.getPatientsSortedByName());
    }

    private void showPatients(ListView<Patient> patientListView, List<Patient> patients) {
        patientListView.getItems().setAll(patients);
    }

    private void refreshDoctorList(ListView<Doctor> doctorListView) {
        showDoctors(doctorListView, clinicService.getDoctorsSortedByName());
    }

    private void showDoctors(ListView<Doctor> doctorListView, List<Doctor> doctors) {
        doctorListView.getItems().setAll(doctors);
    }

    private void refreshAppointmentWindow(
            ListView<Appointment> appointmentListView,
            ComboBox<Patient> patientComboBox,
            ComboBox<Doctor> doctorComboBox
    ) {
        loadPatientsIntoComboBox(patientComboBox);
        loadDoctorsIntoComboBox(doctorComboBox);
        refreshAppointmentList(appointmentListView);
    }

    private void refreshAppointmentList(ListView<Appointment> appointmentListView) {
        showAppointments(appointmentListView, clinicService.getAppointmentsSortedByDateTime());
    }

    private void applyAppointmentFilters(
            ListView<Appointment> appointmentListView,
            TextField searchField,
            DatePicker dateFilterPicker,
            ComboBox<String> statusFilterComboBox
    ) {
        String searchText = searchField.getText();
        LocalDate selectedDate = dateFilterPicker.getValue();
        String selectedStatus = statusFilterComboBox.getValue();

        List<Appointment> matchingAppointments = clinicService.searchAppointments(searchText, selectedDate, selectedStatus);
        showAppointments(appointmentListView, matchingAppointments);

        if (matchingAppointments.isEmpty()) {
            updateMainStatus("No appointments found for the selected filters.");
        } else {
            updateMainStatus("Found " + matchingAppointments.size() + " appointment(s).");
        }
    }

    private void showAppointments(ListView<Appointment> appointmentListView, List<Appointment> appointments) {
        appointmentListView.getItems().setAll(appointments);
    }

    private void showAppointmentsForDate(ListView<Appointment> appointmentListView, LocalDate date, Label statusLabel) {
        List<Appointment> appointments = clinicService.getAppointmentsByDate(date);
        appointments.sort(Comparator.comparing(Appointment::getTime, Comparator.nullsLast(Comparator.naturalOrder())));
        showAppointments(appointmentListView, appointments);

        if (appointments.isEmpty()) {
            statusLabel.setText("No appointments were found for the selected date.");
        } else if (date.equals(LocalDate.now())) {
            statusLabel.setText("Showing appointments for today.");
        } else {
            statusLabel.setText("Showing appointments for " + date + ".");
        }
    }

    private void showDashboardAppointmentsForDate(
            LocalDate date,
            ListView<Appointment> appointmentListView,
            Label summaryLabel,
            Label selectedDateLabel,
            VBox appointmentsSection
    ) {
        selectedDateLabel.setText(date == null ? "Selected Date: -" : "Selected Date: " + date);

        if (date == null) {
            appointmentListView.getItems().clear();
            summaryLabel.setText("Please choose a date to review appointments.");
            applyDashboardAppointmentSummaryStyle(summaryLabel, false);
            applyDashboardAppointmentSectionStyle(appointmentsSection, false);
            return;
        }

        List<Appointment> appointments = clinicService.getAppointmentsByDate(date);
        appointments.sort(Comparator.comparing(Appointment::getTime, Comparator.nullsLast(Comparator.naturalOrder())));
        showAppointments(appointmentListView, appointments);

        boolean hasAppointments = !appointments.isEmpty();
        if (hasAppointments) {
            summaryLabel.setText("Found " + appointments.size() + " appointment(s) on " + date + ".");
            updateMainStatus("Showing dashboard appointments for " + date + ".");
        } else {
            summaryLabel.setText("No appointments scheduled for " + date + ".");
            updateMainStatus("No appointments scheduled for " + date + ".");
        }

        applyDashboardAppointmentSummaryStyle(summaryLabel, hasAppointments);
        applyDashboardAppointmentSectionStyle(appointmentsSection, hasAppointments);
    }

    private void configureDashboardDatePicker(DatePicker datePicker) {
        // Dashboard dates with appointments are highlighted so the user can spot busier days quickly.
        datePicker.setDayCellFactory(param -> new DateCell() {
            @Override
            public void updateItem(LocalDate item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setStyle("");
                    return;
                }

                if (!clinicService.getAppointmentsByDate(item).isEmpty()) {
                    setStyle("-fx-background-color: rgba(38, 166, 154, 0.18);"
                            + "-fx-text-fill: #1f6b64;"
                            + "-fx-font-weight: bold;"
                            + "-fx-background-radius: 8;");
                } else {
                    setStyle("");
                }
            }
        });
    }

    private void applyDashboardAppointmentSummaryStyle(Label summaryLabel, boolean hasAppointments) {
        if (hasAppointments) {
            summaryLabel.setStyle("-fx-background-color: rgba(38, 166, 154, 0.16);"
                    + "-fx-border-color: rgba(38, 166, 154, 0.35);"
                    + "-fx-border-radius: 14;"
                    + "-fx-background-radius: 14;"
                    + "-fx-padding: 12 14 12 14;"
                    + "-fx-text-fill: #25635d;"
                    + "-fx-font-size: 13px;"
                    + "-fx-font-weight: bold;");
        } else {
            summaryLabel.setStyle("-fx-background-color: rgba(255, 255, 255, 0.84);"
                    + "-fx-border-color: rgba(167, 191, 194, 0.72);"
                    + "-fx-border-radius: 14;"
                    + "-fx-background-radius: 14;"
                    + "-fx-padding: 12 14 12 14;"
                    + "-fx-text-fill: #52606d;"
                    + "-fx-font-size: 13px;");
        }
    }

    private void applyDashboardAppointmentSectionStyle(VBox appointmentsSection, boolean hasAppointments) {
        if (hasAppointments) {
            appointmentsSection.setStyle("-fx-background-color: rgba(245, 255, 253, 0.94);"
                    + "-fx-border-color: rgba(38, 166, 154, 0.40);"
                    + "-fx-border-radius: 20;"
                    + "-fx-background-radius: 20;"
                    + "-fx-effect: dropshadow(gaussian, rgba(38, 166, 154, 0.16), 24, 0.18, 0, 8);");
        } else {
            appointmentsSection.setStyle("-fx-background-color: rgba(255, 255, 255, 0.90);"
                    + "-fx-border-color: rgba(214, 224, 228, 0.95);"
                    + "-fx-border-radius: 20;"
                    + "-fx-background-radius: 20;"
                    + "-fx-effect: dropshadow(gaussian, rgba(71, 85, 105, 0.12), 24, 0.18, 0, 8);");
        }
    }

    private String formatPatient(Patient patient) {
        return patient.getFullName();
    }

    private String formatDoctor(Doctor doctor) {
        return doctor.getFullName() + " - " + doctor.getSpecialization();
    }

    private String formatDoctorSummary(Doctor doctor) {
        return doctor.getFullName() + " - " + doctor.getSpecialization();
    }

    private String formatAppointment(Appointment appointment) {
        String patientName = appointment.getPatient() != null ? appointment.getPatient().getFullName() : "Unknown";
        String doctorName = appointment.getDoctor() != null ? appointment.getDoctor().getFullName() : "Unknown";
        String dateText = appointment.getDate() != null ? appointment.getDate().toString() : "-";
        String timeText = appointment.getTime() != null ? appointment.getTime().toString() : "-";
        return dateText
                + " | " + timeText
                + " | Patient: " + patientName
                + " | Doctor: Dr. " + doctorName
                + " | " + emptyToDash(appointment.getStatus());
    }

    private String formatDashboardAppointment(Appointment appointment) {
        String patientName = appointment.getPatient() != null ? appointment.getPatient().getFullName() : "Unknown";
        String doctorName = appointment.getDoctor() != null ? appointment.getDoctor().getFullName() : "Unknown";
        String timeText = appointment.getTime() != null ? appointment.getTime().toString() : "-";
        String durationText = appointment.getDuration() > 0 ? appointment.getDuration() + " min" : "-";
        return timeText
                + " | Patient: " + patientName
                + " | Doctor: " + doctorName
                + " | Duration: " + durationText
                + " | Status: " + emptyToDash(appointment.getStatus())
                + " | Notes: " + emptyToDash(appointment.getNotes());
    }

    private String formatDoctorProfileAppointment(Appointment appointment) {
        String patientName = appointment.getPatient() != null ? appointment.getPatient().getFullName() : "Unknown";
        return appointment.getDate()
                + " | " + appointment.getTime()
                + " | Patient: " + patientName
                + " | Notes: " + emptyToDash(appointment.getNotes());
    }

    private String formatPatientProfileAppointment(Appointment appointment) {
        String doctorName = appointment.getDoctor() != null ? appointment.getDoctor().getFullName() : "Unknown";
        return appointment.getDate()
                + " | " + appointment.getTime()
                + " | Doctor: " + doctorName
                + " | Notes: " + emptyToDash(appointment.getNotes());
    }

    private String formatPatientSelection(Patient patient) {
        return patient.getFullName();
    }

    private String formatDoctorSelection(Doctor doctor) {
        return doctor.getFullName() + " - " + doctor.getSpecialization();
    }

    private void loadPatientsIntoComboBox(ComboBox<Patient> patientComboBox) {
        patientComboBox.getItems().setAll(clinicService.getPatientsSortedByName());
    }

    private void loadDoctorsIntoComboBox(ComboBox<Doctor> doctorComboBox) {
        doctorComboBox.getItems().setAll(clinicService.getDoctorsSortedByName());
    }

    private void openDoctorProfileWindow(Doctor doctor) {
        Stage profileStage = new Stage();
        profileStage.setTitle("Doctor Profile");

        Label titleLabel = createWindowTitle(doctor.getFullName());
        Label profileStatusLabel = createStatusLabel("Showing doctor profile details.");

        VBox doctorInfoBox = createSectionBox(
                "Doctor Information",
                createInformationLabel("Full Name: " + doctor.getFullName()),
                createInformationLabel("Doctor ID: " + doctor.getId()),
                createInformationLabel("Specialization: " + doctor.getSpecialization()),
                createInformationLabel("Phone: " + emptyToDash(doctor.getPhone())),
                createInformationLabel("Room Number: " + emptyToDash(doctor.getRoomNumber())),
                createInformationLabel("Years of Experience: " + doctor.getYearsOfExperience()),
                createInformationLabel("University: " + emptyToDash(doctor.getUniversity())),
                createInformationLabel("Email: " + emptyToDash(doctor.getEmail()))
        );

        ListView<String> appointmentsListView = new ListView<>();
        appointmentsListView.setPrefHeight(260);
        applyListViewStyle(appointmentsListView);

        List<Appointment> doctorAppointments = clinicService.getAppointmentsForDoctor(doctor);
        for (Appointment appointment : doctorAppointments) {
            appointmentsListView.getItems().add(formatDoctorProfileAppointment(appointment));
        }

        if (doctorAppointments.isEmpty()) {
            profileStatusLabel.setText("No appointments were found for this doctor.");
        }

        Button scheduleAppointmentButton = createActionButton("Schedule Appointment");
        scheduleAppointmentButton.setOnAction(event -> {
            profileStage.close();
            scheduleAppointmentForDoctor(doctor);
        });

        Button closeButton = createActionButton("Close");
        closeButton.setOnAction(event -> profileStage.close());

        VBox contentBox = new VBox(18);
        contentBox.setFillWidth(true);
        contentBox.getChildren().addAll(
                doctorInfoBox,
                createSectionBox("Doctor Appointments", appointmentsListView)
        );

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setTop(titleLabel);
        root.setCenter(createContentScrollPane(contentBox));
        root.setBottom(new VBox(12, profileStatusLabel, createButtonRow(scheduleAppointmentButton, closeButton)));
        BorderPane.setMargin(titleLabel, new Insets(0, 0, 18, 0));
        BorderPane.setMargin(root.getBottom(), new Insets(18, 0, 0, 0));

        Scene scene = new Scene(root, 980, 760);
        profileStage.setScene(scene);
        profileStage.setMinWidth(850);
        profileStage.setMinHeight(620);
        profileStage.show();
    }
    private void openPatientProfileWindow(Patient patient) {
        Stage profileStage = new Stage();
        profileStage.setTitle("Patient Profile");

        Label titleLabel = createWindowTitle(patient.getFullName());
        Label profileStatusLabel = createStatusLabel("Showing patient profile details.");

        VBox patientInfoBox = createSectionBox(
                "Patient Information",
                createInformationLabel("Full Name: " + patient.getFullName()),
                createInformationLabel("Patient ID: " + patient.getId()),
                createInformationLabel("Age: " + patient.getAge()),
                createInformationLabel("Phone: " + emptyToDash(patient.getPhone())),
                createInformationLabel("Address: " + emptyToDash(patient.getAddress())),
                createInformationLabel("Blood Type: " + emptyToDash(patient.getBloodType())),
                createInformationLabel("Allergies: " + emptyToDash(patient.getAllergies())),
                createInformationLabel("Medical Notes: " + emptyToDash(patient.getMedicalNotes())),
                createInformationLabel("Emergency Contact: " + emptyToDash(patient.getEmergencyContact())),
                createInformationLabel("Email: " + emptyToDash(patient.getEmail())),
                createInformationLabel("Gender: " + emptyToDash(patient.getGender()))
        );

        ListView<String> appointmentsListView = new ListView<>();
        appointmentsListView.setPrefHeight(260);
        applyListViewStyle(appointmentsListView);

        List<Appointment> patientAppointments = clinicService.getAppointmentsForPatient(patient);
        for (Appointment appointment : patientAppointments) {
            appointmentsListView.getItems().add(formatPatientProfileAppointment(appointment));
        }

        if (patientAppointments.isEmpty()) {
            profileStatusLabel.setText("No appointments were found for this patient.");
        }

        Button scheduleAppointmentButton = createActionButton("Schedule Appointment");
        scheduleAppointmentButton.setOnAction(event -> {
            profileStage.close();
            scheduleAppointmentForPatient(patient);
        });

        Button closeButton = createActionButton("Close");
        closeButton.setOnAction(event -> profileStage.close());

        VBox contentBox = new VBox(18);
        contentBox.setFillWidth(true);
        contentBox.getChildren().addAll(
                patientInfoBox,
                createSectionBox("Patient Appointments", appointmentsListView)
        );

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setTop(titleLabel);
        root.setCenter(createContentScrollPane(contentBox));
        root.setBottom(new VBox(12, profileStatusLabel, createButtonRow(scheduleAppointmentButton, closeButton)));
        BorderPane.setMargin(titleLabel, new Insets(0, 0, 18, 0));
        BorderPane.setMargin(root.getBottom(), new Insets(18, 0, 0, 0));

        Scene scene = new Scene(root, 980, 780);
        profileStage.setScene(scene);
        profileStage.setMinWidth(850);
        profileStage.setMinHeight(620);
        profileStage.show();
    }
    private void openAppointmentDetailWindow(Appointment appointment) {
        Stage detailStage = new Stage();
        detailStage.setTitle("Appointment Details");

        Label titleLabel = createWindowTitle("Appointment Details");
        VBox detailBox = createSectionBox(
                "Appointment Information",
                createInformationLabel("Patient: " + emptyToDash(appointment.getPatient() != null ? appointment.getPatient().getFullName() : "")),
                createInformationLabel("Doctor: " + emptyToDash(appointment.getDoctor() != null ? appointment.getDoctor().getFullName() : "")),
                createInformationLabel("Date: " + appointment.getDate()),
                createInformationLabel("Time: " + appointment.getTime()),
                createInformationLabel("Duration: " + appointment.getDuration() + " minutes"),
                createInformationLabel("Status: " + emptyToDash(appointment.getStatus())),
                createInformationLabel("Notes: " + emptyToDash(appointment.getNotes()))
        );
        detailBox.setMaxWidth(Double.MAX_VALUE);

        Button closeButton = createActionButton("Close");
        closeButton.setOnAction(event -> detailStage.close());

        BorderPane root = new BorderPane();
        root.setPadding(new Insets(20));
        root.setTop(titleLabel);
        root.setCenter(createContentScrollPane(detailBox));
        root.setBottom(closeButton);
        BorderPane.setMargin(titleLabel, new Insets(0, 0, 18, 0));
        BorderPane.setMargin(closeButton, new Insets(18, 0, 0, 0));

        Scene scene = new Scene(root, 900, 700);
        detailStage.setScene(scene);
        detailStage.setMinWidth(760);
        detailStage.setMinHeight(560);
        detailStage.show();
    }

    private String emptyToDash(String text) {
        return text == null || text.trim().isEmpty() ? "-" : text.trim();
    }

    private Label createInformationLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setStyle("-fx-text-fill: #52606d; -fx-font-size: 13px;");
        return label;
    }

    private Label createEmptyStateLabel(String text) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setPadding(new Insets(18));
        label.setStyle("-fx-text-fill: #64727d; -fx-font-size: 13px; -fx-font-weight: bold;");
        return label;
    }

    private String safeLowerCase(String text) {
        return text == null ? "" : text.toLowerCase();
    }

    /**
     * Starts the JavaFX application.
     */
    public static void main(String[] args) {
        launch(args);
    }
}
