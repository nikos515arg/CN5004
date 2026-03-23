module com.clinic.clinicmanagementsystem {
    requires javafx.controls;
    requires javafx.fxml;

    opens com.clinic.clinicmanagementsystem.ui to javafx.fxml;
    exports com.clinic.clinicmanagementsystem.ui;
    exports com.clinic.clinicmanagementsystem.model;
    exports com.clinic.clinicmanagementsystem.service;
    exports com.clinic.clinicmanagementsystem.storage;
    exports com.clinic.clinicmanagementsystem.util;
}
