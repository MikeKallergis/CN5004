package ui;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.stage.Modality;
import manager.*;
import model.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

public class MainApp extends Application {

    private AppointmentManager appManager = new AppointmentManager();
    private ObservableList<Patient> patients = FXCollections.observableArrayList();
    private ObservableList<Doctor> doctors = FXCollections.observableArrayList();
    private TextArea infoArea = new TextArea();
    private ListView<Appointment> appointmentListView = new ListView<>();

    private ComboBox<Patient> patientComboBox = new ComboBox<>();
    private ComboBox<Doctor> doctorComboBox = new ComboBox<>();

    private Map<Integer, Color> doctorColors = new HashMap<>();

    private final Color[] availableColors = {
            Color.web("#3498db"), Color.web("#2ecc71"), Color.web("#e74c3c"),
            Color.web("#f39c12"), Color.web("#9b59b6"), Color.web("#1abc9c"),
            Color.web("#e67e22"), Color.web("#34495e"), Color.web("#16a085")
    };

    private int colorIndex = 0;

    @Override
    public void start(Stage stage) {

        // Load data
        patients.addAll(FileManager.loadPatients());
        doctors.addAll(FileManager.loadDoctors());
        FileManager.loadAppointments(appManager, patients, doctors);

        for (Doctor d : doctors) {
            if (!doctorColors.containsKey(d.getId())) {
                doctorColors.put(d.getId(), availableColors[colorIndex % availableColors.length]);
                colorIndex++;
            }
        }

        refreshAppointmentList();

        // ===== Sidebar =====
        VBox sidebar = new VBox(10);
        sidebar.setPadding(new Insets(20));
        sidebar.setPrefWidth(280);
        sidebar.setStyle("-fx-background-color: linear-gradient(to bottom, #1a4d8c, #0a2c4e);");

        Label logo = new Label("🏥 DENTAL CLINIC");
        logo.setTextFill(Color.WHITE);
        logo.setFont(Font.font("System", FontWeight.BOLD, 20));

        Label subtitle = new Label("Management System v2.0");
        subtitle.setTextFill(Color.web("#cccccc"));
        subtitle.setFont(Font.font("System", 11));

        Button btnDashboard = createSidebarBtn("📊 Dashboard");
        Button btnAllApps = createSidebarBtn("📅 Όλα τα Ραντεβού");
        Button btnToday = createSidebarBtn("📌 Σήμερα");
        Button btnAllDocs = createSidebarBtn("👨‍⚕️ Γιατροί");
        Button btnAllPatients = createSidebarBtn("👥 Ασθενείς");
        Button btnAddDoctor = createSidebarBtn("➕ Νέος Γιατρός");
        Button btnAddPatient = createSidebarBtn("➕ Νέος Ασθενής");
        Button btnSearch = createSidebarBtn("🔍 Αναζήτηση");
        Button btnRefresh = createSidebarBtn("🔄 Ανανέωση");

        Separator sep1 = new Separator();
        sep1.setStyle("-fx-background-color: #ffffff30;");

        sidebar.getChildren().addAll(
                logo, subtitle, sep1,
                btnDashboard, btnAllApps, btnToday,
                btnAllDocs, btnAllPatients,
                btnAddDoctor, btnAddPatient,
                new Separator(), btnSearch, btnRefresh
        );

        // ===== Main content with ScrollPane =====
        ScrollPane mainScrollPane = new ScrollPane();
        mainScrollPane.setFitToWidth(true);
        mainScrollPane.setStyle("-fx-background-color: transparent; -fx-background: transparent;");

        VBox main = new VBox(15);
        main.setPadding(new Insets(25));
        main.setStyle("-fx-background-color: linear-gradient(to bottom, #f0f2f5, #e4e6e9);");

        // ===== STATS CARDS (όπως στον πρώτο κώδικα) =====
        HBox stats = new HBox(15);
        stats.setAlignment(Pos.CENTER);

        VBox patientCard = createCard("👥 ΑΣΘΕΝΕΙΣ", String.valueOf(patients.size()), "#2ecc71");
        VBox doctorCard = createCard("👨‍⚕️ ΓΙΑΤΡΟΙ", String.valueOf(doctors.size()), "#3498db");
        VBox appointmentCard = createCard("📅 ΡΑΝΤΕΒΟΥ", String.valueOf(appManager.getAllAppointments().size()), "#e67e22");

        stats.getChildren().addAll(patientCard, doctorCard, appointmentCard);

        // ===== DASHBOARD SECTION (αρχική σελίδα) =====
        VBox dashboardSection = new VBox(15);
        dashboardSection.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-padding: 20; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 2);");

        Label welcomeLabel = new Label("Καλωσήρθες στο Σύστημα Διαχείρισης Οδοντιατρικής Κλινικής");
        welcomeLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        welcomeLabel.setTextFill(Color.web("#1a4d8c"));

        Label infoLabel2 = new Label("Εδώ μπορείς να διαχειριστείς όλα τα ραντεβού, τους γιατρούς και τους ασθενείς σου.");
        infoLabel2.setFont(Font.font("System", 13));
        infoLabel2.setTextFill(Color.web("#666"));

        dashboardSection.getChildren().addAll(welcomeLabel, infoLabel2);

        GridPane quickStats = new GridPane();
        quickStats.setHgap(15);
        quickStats.setVgap(15);
        quickStats.setAlignment(Pos.CENTER);

        VBox todayStats = createDashboardCard("📌 Ραντεβού Σήμερα",
                String.valueOf(appManager.getTodayAppointments().size()),
                "#e67e22", "Ραντεβού για σήμερα");
        VBox weekStats = createDashboardCard("📅 Ραντεβού Εβδομάδας",
                String.valueOf(getWeekAppointments()),
                "#3498db", "Ραντεβού τις επόμενες 7 μέρες");
        VBox upcomingStats = createDashboardCard("⏰ Επόμενο Ραντεβού",
                getNextAppointment(),
                "#2ecc71", "Το πλησιέστερο ραντεβού");

        quickStats.add(todayStats, 0, 0);
        quickStats.add(weekStats, 1, 0);
        quickStats.add(upcomingStats, 2, 0);

        dashboardSection.getChildren().add(quickStats);

        // ===== ΝΕΟ ΡΑΝΤΕΒΟΥ =====
        Label newAppointmentLabel = new Label("✏️ ΚΛΕΙΣΕ ΝΕΟ ΡΑΝΤΕΒΟΥ");
        newAppointmentLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        newAppointmentLabel.setTextFill(Color.web("#1a4d8c"));

        Separator sep2 = new Separator();

        GridPane selectionGrid = new GridPane();
        selectionGrid.setHgap(15);
        selectionGrid.setVgap(12);
        selectionGrid.setPadding(new Insets(20));
        selectionGrid.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: #d0d3d8; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 5, 0, 0, 2);");

        // Patient ComboBox
        Label patientLabel = new Label("👤 Ασθενής:");
        patientLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        patientComboBox.setPromptText("Επέλεξε ασθενή...");
        patientComboBox.setPrefWidth(280);
        patientComboBox.setItems(patients);
        patientComboBox.setStyle("-fx-background-radius: 8; -fx-border-radius: 8;");
        patientComboBox.setCellFactory(lv -> new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "👤 " + item.getName() + "  |  📞 " + item.getPhone());
            }
        });
        patientComboBox.setButtonCell(new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "👤 " + item.getName() + "  |  📞 " + item.getPhone());
            }
        });

        // Doctor ComboBox με χρώματα
        Label doctorLabel = new Label("👨‍⚕️ Γιατρός:");
        doctorLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        doctorComboBox.setPromptText("Επέλεξε γιατρό...");
        doctorComboBox.setPrefWidth(280);
        doctorComboBox.setItems(doctors);
        doctorComboBox.setStyle("-fx-background-radius: 8; -fx-border-radius: 8;");

        doctorComboBox.setCellFactory(lv -> new ListCell<Doctor>() {
            @Override
            protected void updateItem(Doctor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText("👨‍⚕️ " + item.getName() + "  |  🏥 " + item.getSpecialty());
                    Color docColor = doctorColors.get(item.getId());
                    if (docColor != null) {
                        setStyle("-fx-background-color: " + toRgbString(docColor) + "20;");
                    }
                }
            }
        });

        doctorComboBox.setButtonCell(new ListCell<Doctor>() {
            @Override
            protected void updateItem(Doctor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("👨‍⚕️ " + item.getName() + "  |  🏥 " + item.getSpecialty());
                }
            }
        });

        // Date and Time
        Label dateLabel = new Label("📅 Ημερομηνία:");
        dateLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        DatePicker dp = new DatePicker(LocalDate.now());
        dp.setPrefWidth(180);
        dp.setStyle("-fx-background-radius: 8; -fx-border-radius: 8;");

        Label timeLabel = new Label("⏰ Ώρα:");
        timeLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        ComboBox<LocalTime> tp = new ComboBox<>();
        for(int i=8; i<=20; i++) tp.getItems().add(LocalTime.of(i,0));
        tp.setValue(LocalTime.of(9, 0));
        tp.setPrefWidth(120);
        tp.setStyle("-fx-background-radius: 8; -fx-border-radius: 8;");

        selectionGrid.add(patientLabel, 0, 0);
        selectionGrid.add(patientComboBox, 1, 0);
        selectionGrid.add(doctorLabel, 2, 0);
        selectionGrid.add(doctorComboBox, 3, 0);
        selectionGrid.add(dateLabel, 0, 1);
        selectionGrid.add(dp, 1, 1);
        selectionGrid.add(timeLabel, 2, 1);
        selectionGrid.add(tp, 3, 1);

        Button bookBtn = new Button("✅ ΚΡΑΤΗΣΗ ΡΑΝΤΕΒΟΥ");
        bookBtn.setStyle("-fx-background-color: linear-gradient(to right, #2ecc71, #27ae60); -fx-text-fill:white; -fx-font-weight:bold; -fx-font-size:14px; -fx-background-radius: 10; -fx-cursor: hand;");
        bookBtn.setPrefWidth(220);
        bookBtn.setPrefHeight(42);
        bookBtn.setOnMouseEntered(e -> bookBtn.setStyle("-fx-background-color: linear-gradient(to right, #27ae60, #229954); -fx-text-fill:white; -fx-font-weight:bold; -fx-font-size:14px; -fx-background-radius: 10;"));
        bookBtn.setOnMouseExited(e -> bookBtn.setStyle("-fx-background-color: linear-gradient(to right, #2ecc71, #27ae60); -fx-text-fill:white; -fx-font-weight:bold; -fx-font-size:14px; -fx-background-radius: 10;"));

        HBox bookBox = new HBox(bookBtn);
        bookBox.setAlignment(Pos.CENTER);
        bookBox.setPadding(new Insets(10, 0, 15, 0));

        // ===== ΛΙΣΤΑ ΡΑΝΤΕΒΟΥ =====
        Label appointmentsLabel = new Label("📋 ΛΙΣΤΑ ΡΑΝΤΕΒΟΥ");
        appointmentsLabel.setFont(Font.font("System", FontWeight.BOLD, 16));
        appointmentsLabel.setTextFill(Color.web("#1a4d8c"));

        HBox listHeader = new HBox(10);
        listHeader.setPadding(new Insets(10, 15, 5, 15));
        listHeader.setStyle("-fx-background-color: #e8eaed; -fx-background-radius: 8 8 0 0;");

        Label colDate = new Label("ΗΜΕΡΟΜΗΝΙΑ");
        colDate.setPrefWidth(110);
        colDate.setFont(Font.font("System", FontWeight.BOLD, 12));
        Label colTime = new Label("ΩΡΑ");
        colTime.setPrefWidth(70);
        colTime.setFont(Font.font("System", FontWeight.BOLD, 12));
        Label colDoctor = new Label("ΓΙΑΤΡΟΣ");
        colDoctor.setPrefWidth(200);
        colDoctor.setFont(Font.font("System", FontWeight.BOLD, 12));
        Label colPatient = new Label("ΑΣΘΕΝΗΣ");
        colPatient.setPrefWidth(200);
        colPatient.setFont(Font.font("System", FontWeight.BOLD, 12));
        Label colActions = new Label("ΕΝΕΡΓΕΙΕΣ");
        colActions.setPrefWidth(100);
        colActions.setFont(Font.font("System", FontWeight.BOLD, 12));

        listHeader.getChildren().addAll(colDate, colTime, colDoctor, colPatient, colActions);

        appointmentListView.setPrefHeight(300);
        appointmentListView.setStyle("-fx-background-color: white; -fx-border-color: #d0d3d8; -fx-border-radius: 0 0 8 8;");

        // ===== INFO PANEL με SCROLL =====
        Label infoTitle = new Label("ℹ️ ΠΛΗΡΟΦΟΡΙΕΣ ΣΥΣΤΗΜΑΤΟΣ");
        infoTitle.setFont(Font.font("System", FontWeight.BOLD, 14));

        infoArea.setWrapText(true);
        infoArea.setEditable(false);
        infoArea.setPrefHeight(150);
        infoArea.setStyle(
                "-fx-background-color: white;" +
                        "-fx-border-color: #d0d3d8;" +
                        "-fx-border-radius: 12;" +
                        "-fx-background-radius: 12;" +
                        "-fx-font-size: 13px;" +
                        "-fx-padding: 10;"
        );

        infoArea.setFocusTraversable(false);

        VBox infoBox = new VBox(8, infoTitle, infoArea);
        infoBox.setStyle("-fx-background-color: transparent;");

        VBox listContainer = new VBox(listHeader, appointmentListView);

        // Προσθήκη όλων στο main
        main.getChildren().addAll(
                stats,
                dashboardSection,
                newAppointmentLabel,
                sep2,
                selectionGrid,
                bookBox,
                appointmentsLabel,
                listContainer,
                infoBox
        );

        mainScrollPane.setContent(main);

        // ===== ACTIONS =====

        btnDashboard.setOnAction(e -> {
            refreshStats(stats);
            refreshDashboardCards(dashboardSection);
            showSuccess("Dashboard ανανεώθηκε");
            mainScrollPane.setVvalue(0);
        });

        btnToday.setOnAction(e -> {
            List<Appointment> today = appManager.getTodayAppointments();
            if(today.isEmpty()) {
                showError("Δεν υπάρχουν ραντεβού σήμερα");
                return;
            }
            today.sort(Comparator.comparing(Appointment::getTime));
            StringBuilder sb = new StringBuilder("📌 ΣΗΜΕΡΙΝΑ ΡΑΝΤΕΒΟΥ\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            sb.append(String.format("%-10s | %-25s | %-25s\n", "ΩΡΑ", "ΑΣΘΕΝΗΣ", "ΓΙΑΤΡΟΣ"));
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            for(Appointment a : today) {
                sb.append(String.format("%-10s | %-25s | %-25s\n",
                        a.getTime(), a.getPatient().getName(), a.getDoctor().getName()));
            }
            infoArea.setText(sb.toString());
            showPopupInfoText(sb.toString(), "Σημερινά Ραντεβού");
        });

        btnAllApps.setOnAction(e -> {
            List<Appointment> all = appManager.getAllAppointments();
            if(all.isEmpty()) {
                showError("Δεν υπάρχουν ραντεβού");
                return;
            }
            all.sort(Comparator.comparing(Appointment::getDate).thenComparing(Appointment::getTime));
            StringBuilder sb = new StringBuilder("📅 ΟΛΑ ΤΑ ΡΑΝΤΕΒΟΥ\n");
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n\n");
            sb.append(String.format("%-12s | %-8s | %-25s | %-25s\n", "ΗΜΕΡΟΜΗΝΙΑ", "ΩΡΑ", "ΑΣΘΕΝΗΣ", "ΓΙΑΤΡΟΣ"));
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            for(Appointment a : all) {
                sb.append(String.format("%-12s | %-8s | %-25s | %-25s\n",
                        a.getDate(), a.getTime(), a.getPatient().getName(), a.getDoctor().getName()));
            }
            infoArea.setText(sb.toString());
            showPopupInfoText(sb.toString(), "Όλα τα Ραντεβού");
        });

        btnAllDocs.setOnAction(e -> {
            if(doctors.isEmpty()) { showError("Δεν υπάρχουν γιατροί"); return; }
            StringBuilder sb = new StringBuilder("👨‍⚕️ ΚΑΤΑΛΟΓΟΣ ΓΙΑΤΡΩΝ\n\n");
            for(Doctor d : doctors) {
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append("🆔 ID: ").append(d.getId()).append("\n");
                sb.append("👤 Όνομα: ").append(d.getName()).append("\n");
                sb.append("🏥 Ειδικότητα: ").append(d.getSpecialty()).append("\n");
                Color docColor = doctorColors.get(d.getId());
                if (docColor != null) {
                    sb.append("🎨 Χρώμα: ").append(colorToName(docColor)).append("\n");
                }
            }
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            infoArea.setText(sb.toString());
            showPopupInfoText(sb.toString(), "Κατάλογος Γιατρών");
        });

        btnAllPatients.setOnAction(e -> {
            if(patients.isEmpty()) { showError("Δεν υπάρχουν ασθενείς"); return; }
            StringBuilder sb = new StringBuilder("👥 ΚΑΤΑΛΟΓΟΣ ΑΣΘΕΝΩΝ\n\n");
            for(Patient p : patients) {
                sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
                sb.append("🆔 ID: ").append(p.getId()).append("\n");
                sb.append("👤 Όνομα: ").append(p.getName()).append("\n");
                sb.append("📞 Τηλέφωνο: ").append(p.getPhone()).append("\n");
            }
            sb.append("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━\n");
            infoArea.setText(sb.toString());
            showPopupInfoText(sb.toString(), "Κατάλογος Ασθενών");
        });

        btnRefresh.setOnAction(e -> {
            refreshAllData();
            refreshStats(stats);
            refreshDashboardCards(dashboardSection);
            showSuccess("Η εφαρμογή ανανεώθηκε!");
        });

        btnAddDoctor.setOnAction(e -> {
            TextInputDialog nameDialog = new TextInputDialog();
            nameDialog.setTitle("Νέος Γιατρός");
            nameDialog.setHeaderText("👨‍⚕️ Προσθήκη Νέου Γιατρού");
            nameDialog.setContentText("Όνομα Γιατρού:");
            nameDialog.showAndWait().ifPresent(name -> {
                if(name.trim().isEmpty()) {
                    showError("Το όνομα δεν μπορεί να είναι κενό");
                    return;
                }
                TextInputDialog specDialog = new TextInputDialog();
                specDialog.setTitle("Νέος Γιατρός");
                specDialog.setHeaderText("🏥 Ειδικότητα");
                specDialog.setContentText("Ειδικότητα:");
                specDialog.showAndWait().ifPresent(spec -> {
                    if(spec.trim().isEmpty()) {
                        showError("Η ειδικότητα δεν μπορεί να είναι κενή");
                        return;
                    }

                    ChoiceDialog<String> colorDialog = new ChoiceDialog<>("Μπλε",
                            "Μπλε", "Πράσινο", "Κόκκινο", "Πορτοκαλί", "Μωβ", "Τυρκουάζ");
                    colorDialog.setTitle("Επιλογή Χρώματος");
                    colorDialog.setHeaderText("🎨 Επίλεξε χρώμα για τον γιατρό");
                    colorDialog.setContentText("Χρώμα:");

                    colorDialog.showAndWait().ifPresent(colorName -> {
                        int newId = doctors.stream().mapToInt(Doctor::getId).max().orElse(0) + 1;
                        Doctor d = new Doctor(newId, name, spec);
                        doctors.add(d);

                        Color selectedColor = getColorFromName(colorName);
                        doctorColors.put(d.getId(), selectedColor);

                        doctorComboBox.setItems(doctors);
                        FileManager.saveDoctor(d);
                        refreshStats(stats);
                        refreshDashboardCards(dashboardSection);
                        refreshAppointmentList();
                        showSuccess("✅ Ο γιατρός " + name + " προστέθηκε!");
                    });
                });
            });
        });

        btnAddPatient.setOnAction(e -> {
            TextInputDialog nameDialog = new TextInputDialog();
            nameDialog.setTitle("Νέος Ασθενής");
            nameDialog.setHeaderText("👤 Προσθήκη Νέου Ασθενούς");
            nameDialog.setContentText("Όνομα Ασθενούς:");
            nameDialog.showAndWait().ifPresent(name -> {
                if(name.trim().isEmpty()) {
                    showError("Το όνομα δεν μπορεί να είναι κενό");
                    return;
                }

                TextInputDialog phoneDialog = new TextInputDialog();
                phoneDialog.setTitle("Νέος Ασθενής");
                phoneDialog.setHeaderText("📞 Στοιχεία Επικοινωνίας");
                phoneDialog.setContentText("Τηλέφωνο (10 ψηφία):");
                phoneDialog.showAndWait().ifPresent(phone -> {
                    if(phone.trim().isEmpty()) {
                        showError("Το τηλέφωνο δεν μπορεί να είναι κενό");
                        return;
                    }
                    if(!phone.matches("\\d{10}")) {
                        showError("Το τηλέφωνο πρέπει να αποτελείται από 10 ψηφία!");
                        return;
                    }
                    int newId = patients.stream().mapToInt(Patient::getId).max().orElse(0) + 1;
                    Patient p = new Patient(newId, name, phone);
                    patients.add(p);
                    patientComboBox.setItems(patients);
                    FileManager.savePatient(p);
                    refreshStats(stats);
                    refreshDashboardCards(dashboardSection);
                    showSuccess("✅ Ο ασθενής " + name + " προστέθηκε!");
                });
            });
        });

        btnSearch.setOnAction(e -> {
            TextInputDialog searchDialog = new TextInputDialog();
            searchDialog.setTitle("Αναζήτηση");
            searchDialog.setHeaderText("🔍 Αναζήτηση Ραντεβού");
            searchDialog.setContentText("Εισάγετε όνομα ασθενούς ή γιατρού:");
            searchDialog.showAndWait().ifPresent(keyword -> {
                if(keyword.trim().isEmpty()) {
                    refreshAppointmentList();
                } else {
                    List<Appointment> results = appManager.searchAppointments(keyword.trim());
                    if(results.isEmpty()) {
                        showError("Δεν βρέθηκαν ραντεβού για: " + keyword);
                        refreshAppointmentList();
                    } else {
                        appointmentListView.setItems(FXCollections.observableArrayList(results));
                        showSuccess("Βρέθηκαν " + results.size() + " ραντεβού");
                    }
                }
            });
        });

        bookBtn.setOnAction(e -> {
            Patient p = patientComboBox.getValue();
            Doctor d = doctorComboBox.getValue();

            if(p == null || d == null || tp.getValue() == null || dp.getValue() == null) {
                showError("Συμπλήρωσε όλα τα πεδία");
                return;
            }

            if(appManager.isDoctorAvailable(d, dp.getValue(), tp.getValue())) {
                Appointment a = new Appointment(p, d, dp.getValue(), tp.getValue());
                appManager.addAppointment(a);
                FileManager.saveAppointment(a);
                refreshAppointmentList();
                refreshStats(stats);
                refreshDashboardCards(dashboardSection);
                showSuccess("✅ Το ραντεβού κλείστηκε επιτυχώς!");
            } else {
                showError("❌ Ο γιατρός δεν είναι διαθέσιμος την ώρα αυτή");
            }
        });

        HBox root = new HBox(sidebar, mainScrollPane);
        Scene scene = new Scene(root, 1450, 900);
        stage.setScene(scene);
        stage.setTitle("🏥 Dental Clinic Management System");
        stage.show();
    }

    private void refreshDashboardCards(VBox dashboardSection) {
        dashboardSection.getChildren().clear();

        Label welcomeLabel = new Label("Καλωσήρθες στο Σύστημα Διαχείρισης Οδοντιατρικής Κλινικής");
        welcomeLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        welcomeLabel.setTextFill(Color.web("#1a4d8c"));

        Label infoLabel = new Label("Εδώ μπορείς να διαχειριστείς όλα τα ραντεβού, τους γιατρούς και τους ασθενείς σου.");
        infoLabel.setFont(Font.font("System", 13));
        infoLabel.setTextFill(Color.web("#666"));

        dashboardSection.getChildren().addAll(welcomeLabel, infoLabel);

        GridPane quickStats = new GridPane();
        quickStats.setHgap(15);
        quickStats.setVgap(15);
        quickStats.setAlignment(Pos.CENTER);

        VBox todayStats = createDashboardCard("📌 Ραντεβού Σήμερα",
                String.valueOf(appManager.getTodayAppointments().size()),
                "#e67e22", "Ραντεβού για σήμερα");
        VBox weekStats = createDashboardCard("📅 Ραντεβού Εβδομάδας",
                String.valueOf(getWeekAppointments()),
                "#3498db", "Ραντεβού τις επόμενες 7 μέρες");
        VBox upcomingStats = createDashboardCard("⏰ Επόμενο Ραντεβού",
                getNextAppointment(),
                "#2ecc71", "Το πλησιέστερο ραντεβού");

        quickStats.add(todayStats, 0, 0);
        quickStats.add(weekStats, 1, 0);
        quickStats.add(upcomingStats, 2, 0);

        dashboardSection.getChildren().add(quickStats);
    }

    private VBox createDashboardCard(String title, String value, String color, String description) {
        VBox card = new VBox(8);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: #e0e0e0; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.05), 5, 0, 0, 1);");
        card.setPrefWidth(180);
        card.setAlignment(Pos.CENTER);

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 13));
        titleLabel.setTextFill(Color.web("#666"));

        Label valueLabel = new Label(value);
        valueLabel.setFont(Font.font("System", FontWeight.BOLD, 28));
        valueLabel.setTextFill(Color.web(color));

        Label descLabel = new Label(description);
        descLabel.setFont(Font.font("System", 10));
        descLabel.setTextFill(Color.web("#999"));

        card.getChildren().addAll(titleLabel, valueLabel, descLabel);
        return card;
    }

    private long getWeekAppointments() {
        LocalDate today = LocalDate.now();
        LocalDate weekLater = today.plusDays(7);
        return appManager.getAllAppointments().stream()
                .filter(a -> a.getDate().isAfter(today.minusDays(1)) && a.getDate().isBefore(weekLater.plusDays(1)))
                .count();
    }

    private String getNextAppointment() {
        LocalDate today = LocalDate.now();
        Optional<Appointment> next = appManager.getAllAppointments().stream()
                .filter(a -> a.getDate().isAfter(today.minusDays(1)))
                .min(Comparator.comparing(Appointment::getDate).thenComparing(Appointment::getTime));

        if (next.isPresent()) {
            return next.get().getDate() + " " + next.get().getTime();
        }
        return "Κανένα";
    }

    private Color getColorFromName(String colorName) {
        switch(colorName) {
            case "Μπλε": return Color.web("#3498db");
            case "Πράσινο": return Color.web("#2ecc71");
            case "Κόκκινο": return Color.web("#e74c3c");
            case "Πορτοκαλί": return Color.web("#f39c12");
            case "Μωβ": return Color.web("#9b59b6");
            case "Τυρκουάζ": return Color.web("#1abc9c");
            default: return Color.web("#3498db");
        }
    }

    private String colorToName(Color color) {
        if (color.equals(Color.web("#3498db"))) return "Μπλε";
        if (color.equals(Color.web("#2ecc71"))) return "Πράσινο";
        if (color.equals(Color.web("#e74c3c"))) return "Κόκκινο";
        if (color.equals(Color.web("#f39c12"))) return "Πορτοκαλί";
        if (color.equals(Color.web("#9b59b6"))) return "Μωβ";
        if (color.equals(Color.web("#1abc9c"))) return "Τυρκουάζ";
        return "Μπλε";
    }

    private String toRgbString(Color color) {
        return String.format("rgb(%d, %d, %d)",
                (int)(color.getRed() * 255),
                (int)(color.getGreen() * 255),
                (int)(color.getBlue() * 255));
    }

    private void showPopupInfo(Appointment appointment) {
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.NONE);
        popupStage.setTitle("ℹ️ Πληροφορίες Ραντεβού");

        VBox popupContent = new VBox(15);
        popupContent.setPadding(new Insets(25));
        popupContent.setStyle("-fx-background-color: white; -fx-background-radius: 20; -fx-border-radius: 20; -fx-border-color: #1a4d8c; -fx-border-width: 2;");

        Label title = new Label("📋 ΛΕΠΤΟΜΕΡΕΙΕΣ ΡΑΝΤΕΒΟΥ");
        title.setFont(Font.font("System", FontWeight.BOLD, 20));
        title.setTextFill(Color.web("#1a4d8c"));

        Separator sep = new Separator();

        GridPane details = new GridPane();
        details.setHgap(20);
        details.setVgap(15);
        details.setPadding(new Insets(15));

        details.add(new Label("👤 Ασθενής:"), 0, 0);
        details.add(new Label(appointment.getPatient().getName()), 1, 0);
        details.add(new Label("🆔 ID Ασθενούς:"), 0, 1);
        details.add(new Label(String.valueOf(appointment.getPatient().getId())), 1, 1);
        details.add(new Label("📞 Τηλέφωνο:"), 0, 2);
        details.add(new Label(appointment.getPatient().getPhone()), 1, 2);

        Separator sep2 = new Separator();
        sep2.setPadding(new Insets(10, 0, 10, 0));

        details.add(new Label("👨‍⚕️ Γιατρός:"), 0, 4);
        details.add(new Label(appointment.getDoctor().getName()), 1, 4);
        details.add(new Label("🏥 Ειδικότητα:"), 0, 5);
        details.add(new Label(appointment.getDoctor().getSpecialty()), 1, 5);

        Separator sep3 = new Separator();
        sep3.setPadding(new Insets(10, 0, 10, 0));

        details.add(new Label("📅 Ημερομηνία:"), 0, 7);
        details.add(new Label(appointment.getDate().toString()), 1, 7);
        details.add(new Label("⏰ Ώρα:"), 0, 8);
        details.add(new Label(appointment.getTime().toString()), 1, 8);

        popupContent.getChildren().addAll(title, sep, details);

        Button closeBtn = new Button("Κλείσιμο");
        closeBtn.setStyle("-fx-background-color: #1a4d8c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> popupStage.close());

        HBox btnBox = new HBox(closeBtn);
        btnBox.setAlignment(Pos.CENTER);
        btnBox.setPadding(new Insets(10, 0, 0, 0));
        popupContent.getChildren().add(btnBox);

        Scene popupScene = new Scene(popupContent);
        popupStage.setScene(popupScene);
        popupStage.show();
    }

    private void showPopupInfoText(String text, String title) {
        Stage popupStage = new Stage();
        popupStage.initModality(Modality.NONE);
        popupStage.setTitle(title);

        VBox popupContent = new VBox(15);
        popupContent.setPadding(new Insets(20));
        popupContent.setStyle("-fx-background-color: white; -fx-background-radius: 15; -fx-border-radius: 15; -fx-border-color: #1a4d8c; -fx-border-width: 2;");

        Label titleLabel = new Label(title);
        titleLabel.setFont(Font.font("System", FontWeight.BOLD, 18));
        titleLabel.setTextFill(Color.web("#1a4d8c"));

        Separator sep = new Separator();

        TextArea textArea = new TextArea(text);
        textArea.setEditable(false);
        textArea.setWrapText(true);
        textArea.setPrefWidth(600);
        textArea.setPrefHeight(450);
        textArea.setStyle("-fx-font-family: monospace; -fx-font-size: 13px; -fx-background-color: #f8f9fa;");

        Button closeBtn = new Button("Κλείσιμο");
        closeBtn.setStyle("-fx-background-color: #1a4d8c; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 8; -fx-cursor: hand;");
        closeBtn.setOnAction(e -> popupStage.close());

        HBox btnBox = new HBox(closeBtn);
        btnBox.setAlignment(Pos.CENTER);

        popupContent.getChildren().addAll(titleLabel, sep, textArea, btnBox);

        Scene popupScene = new Scene(popupContent);
        popupStage.setScene(popupScene);
        popupStage.show();
    }

    private void deleteAppointment(Appointment appointment) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Επιβεβαίωση Διαγραφής");
        confirm.setHeaderText("🗑️ Διαγραφή Ραντεβού");
        confirm.setContentText("Είσαι σίγουρος ότι θέλεις να διαγράψεις αυτό το ραντεβού;\n\n" +
                "📅 " + appointment.getDate() + "  " + appointment.getTime() + "\n" +
                "👨‍⚕️ " + appointment.getDoctor().getName() + "\n" +
                "👤 " + appointment.getPatient().getName());

        Optional<ButtonType> result = confirm.showAndWait();
        if(result.isPresent() && result.get() == ButtonType.OK) {
            appManager.removeAppointment(appointment);
            FileManager.updateAllAppointments(appManager.getAllAppointments());
            refreshAppointmentList();
            refreshStats(null);
            showSuccess("✅ Το ραντεβού διαγράφηκε!");
        }
    }

    private void editAppointment(Appointment appointment) {
        Dialog<Appointment> dialog = new Dialog<>();
        dialog.setTitle("Επεξεργασία Ραντεβού");
        dialog.setHeaderText("✏️ Επεξεργασία ραντεβού");

        ButtonType saveButtonType = new ButtonType("💾 Αποθήκευση", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().addAll(saveButtonType, ButtonType.CANCEL);
        dialog.getDialogPane().setStyle("-fx-background-color: #f0f2f5;");

        GridPane grid = new GridPane();
        grid.setHgap(15);
        grid.setVgap(12);
        grid.setPadding(new Insets(20));

        ComboBox<Patient> patientCombo = new ComboBox<>(patients);
        patientCombo.setValue(appointment.getPatient());
        patientCombo.setCellFactory(lv -> new ListCell<Patient>() {
            @Override
            protected void updateItem(Patient item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? null : "👤 " + item.getName() + "  |  📞 " + item.getPhone());
            }
        });
        patientCombo.setPrefWidth(280);

        ComboBox<Doctor> doctorCombo = new ComboBox<>(doctors);
        doctorCombo.setValue(appointment.getDoctor());
        doctorCombo.setCellFactory(lv -> new ListCell<Doctor>() {
            @Override
            protected void updateItem(Doctor item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                } else {
                    setText("👨‍⚕️ " + item.getName() + "  |  🏥 " + item.getSpecialty());
                    Color docColor = doctorColors.get(item.getId());
                    if (docColor != null) {
                        setStyle("-fx-background-color: " + toRgbString(docColor) + "20;");
                    }
                }
            }
        });
        doctorCombo.setPrefWidth(280);

        DatePicker datePicker = new DatePicker(appointment.getDate());
        datePicker.setPrefWidth(180);

        ComboBox<LocalTime> timeCombo = new ComboBox<>();
        for(int i=8; i<=20; i++) timeCombo.getItems().add(LocalTime.of(i, 0));
        timeCombo.setValue(appointment.getTime());
        timeCombo.setPrefWidth(120);

        grid.add(new Label("👤 Ασθενής:"), 0, 0);
        grid.add(patientCombo, 1, 0);
        grid.add(new Label("👨‍⚕️ Γιατρός:"), 0, 1);
        grid.add(doctorCombo, 1, 1);
        grid.add(new Label("📅 Ημερομηνία:"), 0, 2);
        grid.add(datePicker, 1, 2);
        grid.add(new Label("⏰ Ώρα:"), 0, 3);
        grid.add(timeCombo, 1, 3);

        dialog.getDialogPane().setContent(grid);

        dialog.setResultConverter(dialogButton -> {
            if (dialogButton == saveButtonType) {
                return new Appointment(patientCombo.getValue(), doctorCombo.getValue(),
                        datePicker.getValue(), timeCombo.getValue());
            }
            return null;
        });

        Optional<Appointment> result = dialog.showAndWait();
        result.ifPresent(newAppointment -> {
            if(appManager.isDoctorAvailable(newAppointment.getDoctor(), newAppointment.getDate(), newAppointment.getTime()) ||
                    (newAppointment.getDoctor().equals(appointment.getDoctor()) &&
                            newAppointment.getDate().equals(appointment.getDate()) &&
                            newAppointment.getTime().equals(appointment.getTime()))) {

                appManager.updateAppointment(appointment, newAppointment);
                FileManager.updateAllAppointments(appManager.getAllAppointments());
                refreshAppointmentList();
                refreshStats(null);
                showSuccess("✅ Το ραντεβού ενημερώθηκε!");
            } else {
                showError("❌ Ο γιατρός δεν είναι διαθέσιμος την ώρα αυτή");
            }
        });
    }

    private void refreshAppointmentList() {
        List<Appointment> all = appManager.getAllAppointments();
        all.sort(Comparator.comparing(Appointment::getDate).thenComparing(Appointment::getTime));
        ObservableList<Appointment> observableList = FXCollections.observableArrayList(all);
        appointmentListView.setItems(observableList);

        appointmentListView.setCellFactory(lv -> new ListCell<Appointment>() {
            private final HBox content = new HBox(10);
            private final Label dateLabel = new Label();
            private final Label timeLabel = new Label();
            private final Label doctorLabel = new Label();
            private final Label patientLabel = new Label();
            private final Button editBtn = new Button("✏️");
            private final Button deleteBtn = new Button("❌");
            private final HBox actionBox = new HBox(8, editBtn, deleteBtn);

            {
                dateLabel.setPrefWidth(110);
                dateLabel.setFont(Font.font("System", 13));
                timeLabel.setPrefWidth(70);
                timeLabel.setFont(Font.font("System", 13));
                doctorLabel.setPrefWidth(200);
                doctorLabel.setFont(Font.font("System", 13));
                patientLabel.setPrefWidth(200);
                patientLabel.setFont(Font.font("System", 13));

                editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; -fx-font-size: 14px; -fx-cursor: hand;");
                deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-font-size: 14px; -fx-cursor: hand;");

                editBtn.setOnMouseEntered(e -> editBtn.setStyle("-fx-background-color: #e3f2fd; -fx-text-fill: #3498db; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: hand;"));
                editBtn.setOnMouseExited(e -> editBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #3498db; -fx-font-size: 14px; -fx-cursor: hand;"));
                deleteBtn.setOnMouseEntered(e -> deleteBtn.setStyle("-fx-background-color: #fee; -fx-text-fill: #e74c3c; -fx-font-size: 14px; -fx-background-radius: 5; -fx-cursor: hand;"));
                deleteBtn.setOnMouseExited(e -> deleteBtn.setStyle("-fx-background-color: transparent; -fx-text-fill: #e74c3c; -fx-font-size: 14px; -fx-cursor: hand;"));

                actionBox.setAlignment(Pos.CENTER);
                actionBox.setPrefWidth(100);

                content.setAlignment(Pos.CENTER_LEFT);
                content.setPadding(new Insets(8, 12, 8, 12));
                content.getChildren().addAll(dateLabel, timeLabel, doctorLabel, patientLabel, actionBox);
            }

            @Override
            protected void updateItem(Appointment item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {
                    dateLabel.setText(item.getDate().toString());
                    timeLabel.setText(item.getTime().toString());
                    doctorLabel.setText(item.getDoctor().getName());
                    patientLabel.setText(item.getPatient().getName());

                    if (item.getDate().equals(LocalDate.now())) {
                        setStyle("-fx-background-color: #fff3e0;");
                    } else if (item.getDate().isBefore(LocalDate.now())) {
                        setStyle("-fx-background-color: #f5f5f5;");
                    } else {
                        Color docColor = doctorColors.get(item.getDoctor().getId());
                        if (docColor != null) {
                            setStyle("-fx-background-color: " + toRgbString(docColor) + "10;");
                        } else {
                            setStyle("-fx-background-color: white;");
                        }
                    }

                    editBtn.setOnAction(e -> editAppointment(item));
                    deleteBtn.setOnAction(e -> deleteAppointment(item));

                    setGraphic(content);
                }
            }
        });
    }

    private void refreshAllData() {
        patients.clear();
        doctors.clear();
        patients.addAll(FileManager.loadPatients());
        doctors.addAll(FileManager.loadDoctors());
        appManager = new AppointmentManager();
        FileManager.loadAppointments(appManager, patients, doctors);
        patientComboBox.setItems(patients);
        doctorComboBox.setItems(doctors);
        refreshAppointmentList();
    }

    private void refreshStats(HBox statsBox) {
        if(statsBox != null) {
            statsBox.getChildren().clear();
            statsBox.getChildren().addAll(
                    createCard("👥 ΑΣΘΕΝΕΙΣ", String.valueOf(patients.size()), "#2ecc71"),
                    createCard("👨‍⚕️ ΓΙΑΤΡΟΙ", String.valueOf(doctors.size()), "#3498db"),
                    createCard("📅 ΡΑΝΤΕΒΟΥ", String.valueOf(appManager.getAllAppointments().size()), "#e67e22")
            );
        }
    }

    private Button createSidebarBtn(String text) {
        Button b = new Button(text);
        b.setPrefWidth(240);
        b.setAlignment(Pos.CENTER_LEFT);
        b.setStyle("-fx-background-color: transparent; -fx-text-fill: white; -fx-font-size: 13px; -fx-padding: 8 12; -fx-cursor: hand;");
        b.setOnMouseEntered(e -> b.setStyle("-fx-background-color: #2c6e9e; -fx-text-fill:white; -fx-font-size: 13px; -fx-background-radius: 8; -fx-padding: 8 12;"));
        b.setOnMouseExited(e -> b.setStyle("-fx-background-color: transparent; -fx-text-fill:white; -fx-font-size: 13px; -fx-padding: 8 12;"));
        return b;
    }

    private VBox createCard(String title, String val, String color) {
        VBox v = new VBox(5);
        v.setPadding(new Insets(15));
        v.setStyle("-fx-background-color:white; -fx-background-radius:15; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 8, 0, 0, 2);");
        v.setPrefWidth(150);
        v.setAlignment(Pos.CENTER);
        Label t = new Label(title);
        t.setFont(Font.font("System", FontWeight.NORMAL, 13));
        Label l = new Label(val);
        l.setFont(Font.font("System", FontWeight.BOLD, 30));
        l.setTextFill(Color.web(color));
        v.getChildren().addAll(t, l);
        return v;
    }

    private void showSuccess(String msg) {
        infoArea.setText("✅ " + msg + "\n");
    }

    private void showError(String msg) {
        infoArea.setText("❌ " + msg + "\n");
    }
}