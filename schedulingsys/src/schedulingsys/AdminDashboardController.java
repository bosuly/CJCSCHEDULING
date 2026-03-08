/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXML2.java to edit this template
 */
package schedulingsys;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ResourceBundle;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Separator;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.layout.Region;

/**
 *
 * @author ULYSSES
 */
public class AdminDashboardController implements Initializable {

    @FXML
    private Label welcomeLabel;

    @FXML
    private Label usernameLabel;

    @FXML
    private Label statusLabel;

    @FXML
    private Button logoutButton;

    @FXML
    private TextField teacherNameField;

    @FXML
    private ComboBox<String> subjectComboBox;

    @FXML
    private ComboBox<String> departmentComboBox;

    @FXML
    private TextField roomNameField;

    @FXML
    private ComboBox<String> dayComboBox;

    @FXML
    private ComboBox<String> startTimeComboBox;

    @FXML
    private ComboBox<String> endTimeComboBox;

    @FXML
    private Label formMessageLabel;

    @FXML
    private Button saveButton;

    @FXML
    private TableView<Schedule> scheduleTable;

    @FXML
    private TableColumn<Schedule, String> teacherColumn;

    @FXML
    private TableColumn<Schedule, String> departmentColumn;

    @FXML
    private TableColumn<Schedule, String> courseColumn;

    @FXML
    private TableColumn<Schedule, String> subjectColumn;

    @FXML
    private TableColumn<Schedule, String> roomColumn;

    @FXML
    private TableColumn<Schedule, String> dayColumn;

    @FXML
    private TableColumn<Schedule, String> timeColumn;

    @FXML
    private TableColumn<Schedule, String> timestampColumn;

    @FXML
    private ComboBox<String> courseComboBox;

    @FXML
    private TextField searchField;

    @FXML
    private Label totalSchedulesLabel;

    @FXML
    private Label totalDeptsLabel;

    @FXML
    private Label totalRoomsLabel;

    @FXML
    private Label alertsCountLabel;

    @FXML
    private Label alertsDetailLabel;

    @FXML
    private Button tableViewBtn;

    @FXML
    private Button calendarViewBtn;

    @FXML
    private VBox tableContainer;

    @FXML
    private VBox calendarContainer;

    @FXML
    private GridPane calendarGrid;

    @FXML
    private GridPane calendarHeaderGrid;

    @FXML
    private ScrollPane calendarHeaderScroll;

    @FXML
    private ScrollPane calendarBodyScroll;

    private ObservableList<Schedule> scheduleList = FXCollections.observableArrayList();
    private FilteredList<Schedule> filteredData;
    private String calendarSearchText = ""; // tracks current search term for calendar

    private String currentUsername = "Admin";

    @FXML
    private void handleShowTableView(ActionEvent event) {
        tableContainer.setVisible(true);
        tableContainer.setManaged(true);
        calendarContainer.setVisible(false);
        calendarContainer.setManaged(false);
        tableViewBtn.getStyleClass().add("toggle-button-active");
        calendarViewBtn.getStyleClass().remove("toggle-button-active");
    }

    @FXML
    private void handleShowCalendarView(ActionEvent event) {
        tableContainer.setVisible(false);
        tableContainer.setManaged(false);
        calendarContainer.setVisible(true);
        calendarContainer.setManaged(true);
        calendarViewBtn.getStyleClass().add("toggle-button-active");
        tableViewBtn.getStyleClass().remove("toggle-button-active");
        renderCalendarView();
    }

    private void renderCalendarView() {
        calendarGrid.getChildren().clear();
        calendarGrid.getColumnConstraints().clear();
        calendarGrid.getRowConstraints().clear();
        calendarHeaderGrid.getChildren().clear();
        calendarHeaderGrid.getColumnConstraints().clear();
        calendarHeaderGrid.getRowConstraints().clear();

        String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

        // -- Sticky header row (in calendarHeaderGrid) --
        javafx.scene.layout.ColumnConstraints timeColH = new javafx.scene.layout.ColumnConstraints();
        timeColH.setMinWidth(80);
        timeColH.setPrefWidth(80);
        timeColH.setMaxWidth(80);
        calendarHeaderGrid.getColumnConstraints().add(timeColH);
        VBox corner = new VBox();
        corner.getStyleClass().add("calendar-time-cell");
        corner.setStyle("-fx-background-color: #f8fafc;");
        calendarHeaderGrid.add(corner, 0, 0);

        double dayFixedWith = 160.0;
        for (int i = 0; i < days.length; i++) {
            VBox header = new VBox();
            header.getStyleClass().add("calendar-header-cell");
            Label label = new Label(days[i]);
            label.getStyleClass().add("calendar-header-label");
            header.getChildren().add(label);
            calendarHeaderGrid.add(header, i + 1, 0);

            javafx.scene.layout.ColumnConstraints cc = new javafx.scene.layout.ColumnConstraints();
            cc.setMinWidth(dayFixedWith);
            cc.setPrefWidth(dayFixedWith);
            cc.setMaxWidth(dayFixedWith);
            calendarHeaderGrid.getColumnConstraints().add(cc);
        }

        // -- Scrollable body (in calendarGrid): time column + day columns --
        javafx.scene.layout.ColumnConstraints timeCol = new javafx.scene.layout.ColumnConstraints();
        timeCol.setMinWidth(80);
        timeCol.setPrefWidth(80);
        timeCol.setMaxWidth(80);
        calendarGrid.getColumnConstraints().add(timeCol);
        for (int i = 0; i < days.length; i++) {
            javafx.scene.layout.ColumnConstraints cc = new javafx.scene.layout.ColumnConstraints();
            cc.setMinWidth(dayFixedWith);
            cc.setPrefWidth(dayFixedWith);
            cc.setMaxWidth(dayFixedWith);
            calendarGrid.getColumnConstraints().add(cc);
        }

        double totalWidth = 80 + (dayFixedWith * days.length);
        calendarHeaderGrid.setMaxWidth(totalWidth);
        calendarGrid.setMaxWidth(totalWidth);

        // Time Slots (6am to 10pm)
        int row = 0;
        for (int hour = 6; hour <= 22; hour++) {
            for (int min : new int[]{0, 30}) {
                if (hour == 22 && min == 30) break;

                VBox timeCell = new VBox();
                timeCell.getStyleClass().add("calendar-time-cell");
                Label timeLabel = new Label(formatTime(hour, min));
                timeLabel.getStyleClass().add("calendar-time-label");
                timeCell.getChildren().add(timeLabel);
                calendarGrid.add(timeCell, 0, row);

                for (int col = 1; col <= days.length; col++) {
                    Region slot = new Region();
                    slot.getStyleClass().add("calendar-slot");
                    calendarGrid.add(slot, col, row);
                }
                row++;
            }
        }

        // Synchronize horizontal scrolling between header and body
        calendarHeaderScroll.hvalueProperty().bind(calendarBodyScroll.hvalueProperty());

        // -- If no search term, leave calendar blank (just the empty grid) --
        String search = calendarSearchText == null ? "" : calendarSearchText.trim();
        if (search.isEmpty()) {
            // Show a hint label in the center
            Label hint = new Label("Search by teacher name or course to view schedules");
            hint.setStyle("-fx-text-fill: #b2bec3; -fx-font-size: 13; -fx-font-style: italic;");
            hint.setWrapText(true);
            hint.setMaxWidth(dayFixedWith * 4); // Keep it centered but not stretching
            calendarGrid.add(hint, 1, 0, days.length, 1);
            return;
        }

        String lowerSearch = search.toLowerCase();

        // -- Populate Schedules filtered by teacher name OR course name --
        java.util.Map<String, java.util.List<Schedule>> slotMap = new java.util.LinkedHashMap<>();
        for (Schedule s : scheduleList) {
            // Filter: match teacher name OR course name
            boolean matchesTeacher = s.getTeacherName() != null && s.getTeacherName().toLowerCase().contains(lowerSearch);
            boolean matchesCourse = s.getCourse() != null && s.getCourse().toLowerCase().contains(lowerSearch);
            if (!matchesTeacher && !matchesCourse) continue;

            int dayIndex = -1;
            for (int i = 0; i < days.length; i++) {
                if (days[i].equalsIgnoreCase(s.getDay())) {
                    dayIndex = i + 1;
                    break;
                }
            }
            if (dayIndex == -1) continue;

            String[] range = s.getTimeRange().split("-");
            if (range.length != 2) continue;

            int startMin = timeToMinutes(range[0]);
            int startRow = ((startMin - (6 * 60)) / 30);
            if (startRow < 0) continue;

            String key = dayIndex + ":" + startRow + ":" + s.getTimeRange();
            slotMap.computeIfAbsent(key, k -> new java.util.ArrayList<>()).add(s);
        }

        // Now render one block per slot group
        for (java.util.Map.Entry<String, java.util.List<Schedule>> entry : slotMap.entrySet()) {
            String[] keyParts = entry.getKey().split(":");
            int dayIndex = Integer.parseInt(keyParts[0]);
            int startRow = Integer.parseInt(keyParts[1]);
            java.util.List<Schedule> group = entry.getValue();
            Schedule first = group.get(0);

            String[] range = first.getTimeRange().split("-");
            int startMin = timeToMinutes(range[0]);
            int endMin = timeToMinutes(range[1]);
            int span = Math.max(1, (endMin - startMin) / 30);

            VBox block = new VBox(2);
            block.getStyleClass().addAll("schedule-block", getRandomColorClass(first.getSubject()));
            block.setMaxWidth(dayFixedWith - 4); // Strict limit matching column width

            // Collect all unique full course names
            java.util.List<String> courseNames = new java.util.ArrayList<>();
            for (Schedule s : group) {
                if (!courseNames.contains(s.getCourse())) {
                    courseNames.add(s.getCourse());
                }
            }

            // Course header band showing all courses
            VBox coursesBand = new VBox(1);
            coursesBand.setStyle("-fx-background-color: rgba(0,0,0,0.20); -fx-padding: 4 8 3 8;");
            for (String courseName : courseNames) {
                Label cLbl = new Label("\uD83C\uDF93 " + courseName);
                cLbl.getStyleClass().add("schedule-block-course");
                cLbl.setWrapText(true);
                cLbl.setStyle("-fx-font-size: 10px; -fx-font-weight: 900; -fx-text-fill: white;");
                coursesBand.getChildren().add(cLbl);
            }

            // Subject
            Label subjectLbl = new Label("\uD83D\uDCDA " + first.getSubject());
            subjectLbl.getStyleClass().add("schedule-block-title");
            subjectLbl.setWrapText(true);

            // Teacher
            Label teacherLbl = new Label("\uD83D\uDC64 " + first.getTeacherName());
            teacherLbl.getStyleClass().add("schedule-block-subtitle");
            teacherLbl.setWrapText(true);

            // Time
            Label timeLbl = new Label("\u23F0 " + first.getTimeRange());
            timeLbl.getStyleClass().add("schedule-block-time");

            block.getChildren().addAll(coursesBand, subjectLbl, teacherLbl, timeLbl);
            calendarGrid.add(block, dayIndex, startRow, 1, span);
        }
    }


    private String getRandomColorClass(String seed) {
        String[] colors = {"bg-blue", "bg-purple", "bg-orange", "bg-green", "bg-pink", "bg-indigo", "bg-cyan"};
        return colors[Math.abs(seed.hashCode()) % colors.length];
    }

    private String shortenCourse(String course) {
        if (course == null || course.isEmpty()) return "";
        // Extract acronym from words (e.g. "Bachelor of Science in Computer Science" -> "BSCS")
        String[] words = course.split("\\s+");
        if (words.length <= 2) return course;
        StringBuilder sb = new StringBuilder();
        for (String w : words) {
            if (!w.equalsIgnoreCase("of") && !w.equalsIgnoreCase("in") && !w.equalsIgnoreCase("and") && !w.equalsIgnoreCase("the")) {
                sb.append(w.charAt(0));
            }
        }
        String acronym = sb.toString().toUpperCase();
        return acronym.length() >= 2 ? acronym : course;
    }

    @FXML
    private void handleImportCSV(ActionEvent event) {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Import Schedules");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        java.io.File file = fileChooser.showOpenDialog(saveButton.getScene().getWindow());
        
        if (file != null) {
            try (java.io.BufferedReader br = new java.io.BufferedReader(new java.io.FileReader(file))) {
                String line;
                br.readLine(); // skip header
                int count = 0;
                while ((line = br.readLine()) != null) {
                    String[] data = line.split(",");
                    if (data.length >= 8) {
                        saveScheduleSilently(data[0], data[1], data[2], data[3], data[4], data[5], data[6], data[7]);
                        count++;
                    }
                }
                showAlert(AlertType.INFORMATION, "Import Success", "Successfully imported " + count + " schedules.");
                loadScheduleData();
                updateStatistics();
            } catch (IOException e) {
                showAlert(AlertType.ERROR, "Import Error", "Failed to import CSV: " + e.getMessage());
            }
        }
    }

    @FXML
    private void handleExportCSV(ActionEvent event) {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Export Schedules");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        java.io.File file = fileChooser.showSaveDialog(saveButton.getScene().getWindow());

        if (file != null) {
            try (java.io.PrintWriter pw = new java.io.PrintWriter(file)) {
                pw.println("Teacher,Department,Course,Subject,Room,Day,StartTime,EndTime");
                for (Schedule s : scheduleList) {
                    String[] times = s.getTimeRange().split("-");
                    pw.printf("%s,%s,%s,%s,%s,%s,%s,%s\n", 
                        s.getTeacherName(), s.getDepartment(), s.getCourse(), s.getSubject(), 
                        s.getRoomName(), s.getDay(), times[0], times[1]);
                }
                showAlert(AlertType.INFORMATION, "Export Success", "Schedules exported successfully to " + file.getName());
            } catch (IOException e) {
                showAlert(AlertType.ERROR, "Export Error", "Failed to export CSV: " + e.getMessage());
            }
        }
    }

    private void saveScheduleSilently(String teacher, String dept, String course, String sub, String room, String day, String start, String end) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            String sql = "INSERT INTO schedule2 (teacher_name, department, course, subject, room_name, day_of_week, time_range) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, teacher);
                pstmt.setString(2, dept);
                pstmt.setString(3, course);
                pstmt.setString(4, sub);
                pstmt.setString(5, room);
                pstmt.setString(6, day);
                pstmt.setString(7, start + "-" + end);
                pstmt.executeUpdate();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    /**
     * Sets the username to display on the dashboard.
     * Call this method after loading the FXML to personalize the welcome message.
     * @param username the admin username
     */
    public void setUsername(String username) {
        this.currentUsername = username;
        if (welcomeLabel != null) {
            welcomeLabel.setText("Hello, " + username + "!");
        }
        if (usernameLabel != null) {
            usernameLabel.setText(username);
        }
    }

    /**
     * Sets a custom status message on the dashboard banner.
     * @param message the status message to display
     */
    public void setStatusMessage(String message) {
        if (statusLabel != null) {
            statusLabel.setText(message);
        }
    }

    @FXML
    public void handleSaveSchedule(ActionEvent event) {
        String teacherName = teacherNameField.getText();
        String department = departmentComboBox.getValue();
        String course = courseComboBox.getValue();
        String subject = subjectComboBox.getValue();
        String roomName = roomNameField.getText();
        String day = dayComboBox.getValue();
        String startTime = startTimeComboBox.getValue();
        String endTime = endTimeComboBox.getValue();

        if (teacherName == null || teacherName.trim().isEmpty() || department == null || course == null || subject == null || roomName == null || roomName.trim().isEmpty() || day == null || startTime == null || endTime == null) {
            String missing = "";
            if (teacherName == null || teacherName.trim().isEmpty()) missing = "Teacher Name";
            else if (department == null) missing = "Department";
            else if (course == null) missing = "Course";
            else if (subject == null) missing = "Subject";
            else if (roomName == null || roomName.trim().isEmpty()) missing = "Room";
            else if (day == null) missing = "Day";
            else if (startTime == null) missing = "Start Time";
            else if (endTime == null) missing = "End Time";
            
            showAlert(AlertType.WARNING, "Missing Information", "Please fill in " + missing + " first.");
            return;
        }

        int newStart = timeToMinutes(startTime);
        int newEnd = timeToMinutes(endTime);

        if (newStart >= newEnd) {
            showAlert(AlertType.ERROR, "Invalid Time", "End time must be after start time.");
            return;
        }

        saveSchedule(teacherName, department, course, subject, roomName, day, startTime, endTime);
    }

    private void saveSchedule(String teacherName, String department, String course, String subject, String roomName, String day, String startTime, String endTime) {
        String timeRange = startTime + "-" + endTime;
        int newStart = timeToMinutes(startTime);
        int newEnd = timeToMinutes(endTime);

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Advanced Conflict Detection: Check overlap in this room OR for this teacher OR for this course on this day
            String checkSql = "SELECT teacher_name, course, subject, room_name, time_range FROM schedule2 WHERE (LOWER(room_name) = LOWER(?) OR LOWER(teacher_name) = LOWER(?) OR LOWER(course) = LOWER(?)) AND day_of_week = ?";
            try (PreparedStatement checkPstmt = conn.prepareStatement(checkSql)) {
                checkPstmt.setString(1, roomName);
                checkPstmt.setString(2, teacherName);
                checkPstmt.setString(3, course);
                checkPstmt.setString(4, day);
                ResultSet rs = checkPstmt.executeQuery();
                
                while (rs.next()) {
                    String existingRange = rs.getString("time_range");
                    String otherTeacher = rs.getString("teacher_name");
                    String otherCourse = rs.getString("course");
                    String otherSubject = rs.getString("subject");
                    String otherRoom = rs.getString("room_name");
                    
                    String[] parts = existingRange.split("-");
                    if (parts.length == 2) {
                        int existStart = timeToMinutes(parts[0]);
                        int existEnd = timeToMinutes(parts[1]);
                        
                        if (newStart < existEnd && newEnd > existStart) {
                            // Overlap detected

                            // Check if it's the specific "Join Class" exception
                            // (Same teacher, same subject, same room, same time, different course)
                            boolean isJoinClass = otherTeacher.equalsIgnoreCase(teacherName) && 
                                                 otherSubject.equalsIgnoreCase(subject) &&
                                                 otherRoom.equalsIgnoreCase(roomName) &&
                                                 existingRange.equals(timeRange) && 
                                                 !otherCourse.equalsIgnoreCase(course);

                            if (isJoinClass) {
                                continue; // Permitted join class
                            }

                            // Otherwise, block saving and show suggestions
                            String conflictMsg = "";
                            if (otherCourse.equalsIgnoreCase(course)) {
                                conflictMsg = "Course Conflict: Course '" + course + "' already has a class scheduled.";
                            } else if (otherRoom.equalsIgnoreCase(roomName)) {
                                conflictMsg = "Room Conflict: '" + roomName + "' is reserved by " + otherTeacher;
                            } else if (otherTeacher.equalsIgnoreCase(teacherName)) {
                                conflictMsg = "Teacher Conflict: '" + teacherName + "' is assigned to " + otherRoom;
                            }

                            showProfessionalResolutionDialog(teacherName, department, course, subject, roomName, day, startTime, endTime, conflictMsg);
                            return; // Stop execution, do not save
                        }
                    }
                }
            }

            // No conflict or resolved, proceed to insert
            String insertSql = "INSERT INTO schedule2 (teacher_name, department, course, subject, room_name, day_of_week, time_range) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement insertPstmt = conn.prepareStatement(insertSql)) {
                insertPstmt.setString(1, teacherName);
                insertPstmt.setString(2, department);
                insertPstmt.setString(3, course);
                insertPstmt.setString(4, subject);
                insertPstmt.setString(5, roomName);
                insertPstmt.setString(6, day);
                insertPstmt.setString(7, timeRange);
                insertPstmt.executeUpdate();

                showAlert(AlertType.INFORMATION, "Success", "Schedule saved successfully!");
                handleClearAction(null);
                loadScheduleData();
                updateStatistics();
                // Auto-refresh calendar view if it is currently visible
                if (calendarContainer.isVisible()) {
                    renderCalendarView();
                }
            }

        } catch (SQLException e) {
            showFormMessage("Database error: " + e.getMessage(), true);
        }
    }

    private void showProfessionalResolutionDialog(String teacher, String dept, String course, String subject, String room, String day, String start, String end, String conflictMsg) {
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle("Conflict Resolution");
        
        DialogPane dialogPane = dialog.getDialogPane();
        dialogPane.getStylesheets().add(getClass().getResource("dashboard.css").toExternalForm());
        dialogPane.getStyleClass().add("custom-dialog-pane");
        
        // Header
        VBox header = new VBox(5);
        header.getStyleClass().add("header-panel");
        Label title = new Label("Conflict Detected");
        title.getStyleClass().add("dialog-header-title");
        Label subtitle = new Label("We found an overlap for the selected schedule.");
        subtitle.getStyleClass().add("dialog-header-subtitle");
        header.getChildren().addAll(title, subtitle);
        
        // Content
        VBox content = new VBox(20);
        content.setPadding(new Insets(20, 30, 20, 30));
        
        // Conflict Reason Card
        VBox reasonCard = new VBox(5);
        reasonCard.getStyleClass().add("conflict-info-card");
        Label reasonLabel = new Label(conflictMsg);
        reasonLabel.getStyleClass().add("conflict-info-text");
        reasonLabel.setWrapText(true);
        reasonCard.getChildren().add(reasonLabel);
        
        // Vacant Times Section
        VBox vacantSection = new VBox(10);
        Label vacantTitle = new Label("Suggested Vacant Times (on " + day + ")");
        vacantTitle.setStyle("-fx-font-weight: bold; -fx-text-fill: #475569;");
        
        FlowPane timeGrid = new FlowPane();
        timeGrid.getStyleClass().add("time-slot-grid");
        
        ScrollPane scrollPane = new ScrollPane(timeGrid);
        scrollPane.setFitToWidth(true);
        scrollPane.setPrefHeight(250);
        scrollPane.getStyleClass().add("dialog-scroll-pane");
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        
        int duration = timeToMinutes(end) - timeToMinutes(start);
        List<String> vacantSlots = getVacantSlots(teacher, room, course, day, duration);
        
        if (vacantSlots.isEmpty()) {
            timeGrid.getChildren().add(new Label("No vacant slots found for " + duration + " mins."));
        } else {
            for (String slot : vacantSlots) {
                Button slotBtn = new Button(slot);
                slotBtn.getStyleClass().add("time-slot-chip");
                slotBtn.setOnAction(e -> {
                    dialog.setResult(new ButtonType(slot, ButtonData.OK_DONE));
                    dialog.close();
                });
                timeGrid.getChildren().add(slotBtn);
            }
        }
        
        vacantSection.getChildren().addAll(vacantTitle, scrollPane);
        content.getChildren().addAll(reasonCard, vacantSection);
        
        // Footer Buttons
        HBox footer = new HBox(10);
        footer.getStyleClass().add("dialog-footer");
        
        Button cancelBtn = new Button("Cancel");
        cancelBtn.getStyleClass().add("resolution-secondary-btn");
        cancelBtn.setOnAction(e -> {
            dialog.setResult(ButtonType.CANCEL);
            dialog.close();
        });
        
        footer.getChildren().addAll(cancelBtn);
        
        VBox layout = new VBox();
        layout.getChildren().addAll(header, content, footer);
        dialogPane.setContent(layout);
        
        dialog.showAndWait().ifPresent(response -> {
            if (response != ButtonType.CANCEL && response.getButtonData() == ButtonData.OK_DONE) {
                String selectedSlot = response.getText();
                String[] parts = selectedSlot.split("-");
                if (parts.length == 2) {
                    startTimeComboBox.setValue(parts[0]);
                    endTimeComboBox.setValue(parts[1]);
                    saveSchedule(teacher, dept, course, subject, room, day, parts[0], parts[1]);
                }
            }
        });
    }

    private List<String> getVacantSlots(String teacher, String room, String course, String day, int duration) {
        List<String> vacantSlots = new ArrayList<>();
        int workStart = 6 * 60;
        int workEnd = 22 * 60; // Up to 10 PM
        List<TimeBlock> busyBlocks = new ArrayList<>();
        
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Check overlaps for room, teacher, or course
            String sql = "SELECT time_range FROM schedule2 WHERE (LOWER(room_name) = LOWER(?) OR LOWER(teacher_name) = LOWER(?) OR LOWER(course) = LOWER(?)) AND day_of_week = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, room);
                pstmt.setString(2, teacher);
                pstmt.setString(3, course);
                pstmt.setString(4, day);
                ResultSet rs = pstmt.executeQuery();
                while (rs.next()) {
                    String[] parts = rs.getString("time_range").split("-");
                    if (parts.length == 2) {
                        busyBlocks.add(new TimeBlock(timeToMinutes(parts[0]), timeToMinutes(parts[1])));
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        busyBlocks.sort((a, b) -> Integer.compare(a.start, b.start));

        int current = workStart;
        for (TimeBlock block : busyBlocks) {
            if (block.start - current >= duration) {
                for (int s = current; s <= block.start - duration; s += 30) {
                    vacantSlots.add(minutesToTime(s) + "-" + minutesToTime(s + duration));
                }
            }
            current = Math.max(current, block.end);
        }
        if (workEnd - current >= duration) {
            for (int s = current; s <= workEnd - duration; s += 30) {
                vacantSlots.add(minutesToTime(s) + "-" + minutesToTime(s + duration));
            }
        }
        return vacantSlots;
    }

    private String minutesToTime(int totalMinutes) {
        int hours = totalMinutes / 60;
        int minutes = totalMinutes % 60;
        return formatTime(hours, minutes);
    }

    private static class TimeBlock {
        int start, end;
        TimeBlock(int s, int e) { this.start = s; this.end = e; }
    }





    @FXML
    public void handleDeleteSchedule(ActionEvent event) {
        ObservableList<Schedule> selectedSchedules = scheduleTable.getSelectionModel().getSelectedItems();
        
        if (selectedSchedules.isEmpty()) {
            showAlert(AlertType.WARNING, "Selection Required", "Please select at least one schedule to delete from the table.");
            return;
        }

        String sql = "DELETE FROM schedule2 WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false);
            for (Schedule schedule : selectedSchedules) {
                pstmt.setInt(1, schedule.getId());
                pstmt.addBatch();
            }
            int[] affectedRows = pstmt.executeBatch();
            conn.commit();

            if (affectedRows.length > 0) {
                showFormMessage("Schedules deleted successfully!", false);
                loadScheduleData(); // Refresh the table
                updateStatistics(); // Refresh statistics
            }

        } catch (SQLException e) {
            showFormMessage("Error deleting schedules: " + e.getMessage(), true);
        }
    }

    @FXML
    public void handleClearAction(ActionEvent event) {
        teacherNameField.setText("");
        departmentComboBox.setValue(null);
        courseComboBox.setValue(null);
        subjectComboBox.setValue(null);
        roomNameField.setText("");
        dayComboBox.setValue(null);
        startTimeComboBox.setValue(null);
        endTimeComboBox.setValue(null);

        // Reset disable states
        teacherNameField.setDisable(true);
        courseComboBox.setDisable(true);
        subjectComboBox.setDisable(true);
        roomNameField.setDisable(true);
        dayComboBox.setDisable(true);
        startTimeComboBox.setDisable(true);
        endTimeComboBox.setDisable(true);

        if (event != null) {
            formMessageLabel.setVisible(false);
        }
    }

    private void showFormMessage(String message, boolean isError) {
        formMessageLabel.setText(message);
        formMessageLabel.setStyle(isError ? "-fx-text-fill: #e94560;" : "-fx-text-fill: #4caf50;");
        formMessageLabel.setVisible(true);
    }

    @FXML
    public void handleLogoutAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("FXMLDocument.fxml"));
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Scheduling System - Login");
        } catch (IOException e) {
            System.err.println("Error loading login screen: " + e.getMessage());
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Populate Department ComboBox
        departmentComboBox.setItems(FXCollections.observableArrayList(
            "COE"
        ));

        // Teacher list population removed as it is now a TextField

        // Course ComboBox will be populated dynamically based on department selection
        courseComboBox.setItems(FXCollections.observableArrayList());

        // Setup Sequential Fill-up Validation and Dependent Logic
        setupSelectionLogic();

        // Room ComboBox population removed as it is now a TextField

        // Populate Day ComboBox
        dayComboBox.setItems(FXCollections.observableArrayList(
            "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"
        ));

        // Populate Time ComboBoxes
        ObservableList<String> times = FXCollections.observableArrayList();
        for (int hour = 6; hour <= 22; hour++) {
            times.add(formatTime(hour, 0));
            if (hour < 22) {
                times.add(formatTime(hour, 30));
            }
        }
        startTimeComboBox.setItems(times);
        endTimeComboBox.setItems(times);

        // Setup TableView columns
        teacherColumn.setCellValueFactory(new PropertyValueFactory<>("teacherName"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
        courseColumn.setCellValueFactory(new PropertyValueFactory<>("course"));
        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subject"));
        roomColumn.setCellValueFactory(new PropertyValueFactory<>("roomName"));
        dayColumn.setCellValueFactory(new PropertyValueFactory<>("day"));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("timeRange"));
        timestampColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));

        scheduleTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        scheduleTable.getSelectionModel().setSelectionMode(javafx.scene.control.SelectionMode.MULTIPLE);

        loadScheduleData();
        updateStatistics();
        setupSearch();

        // Initial View Setup
        handleShowTableView(null);
        
        // Calendar re-render is now handled directly in setupSearch()
        // so no additional predicate listener needed here.
    }

    private void setupSelectionLogic() {
        // Department listener to enable Teacher and filter Courses
        departmentComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasValue = newVal != null;
            teacherNameField.setDisable(!hasValue);
            courseComboBox.setDisable(!hasValue);
            
            if (hasValue) {
                ObservableList<String> filteredCourses = FXCollections.observableArrayList();
                if ("COE".equals(newVal)) {
                    String[] coePrefixes = {"BSCE", "BSECE", "BSCPE"};
                    for (String prefix : coePrefixes) {
                        for (int year = 1; year <= 4; year++) {
                            filteredCourses.add(prefix + "-" + year + " (1ST SEM)");
                            filteredCourses.add(prefix + "-" + year + " (2ND SEM)");
                            
                            // Only add SUMMER for BSCE-3
                            if ("BSCE".equals(prefix) && year == 3) {
                                filteredCourses.add(prefix + "-" + year + " (SUMMER)");
                            }
                        }
                    }
                } else {
                    // Filter for CABE, CEDAS, or CHS
                    for (int year = 1; year <= 4; year++) {
                        filteredCourses.add(newVal + "-" + year + " (1ST SEM)");
                        filteredCourses.add(newVal + "-" + year + " (2ND SEM)");
                    }
                }
                courseComboBox.setItems(filteredCourses);
                courseComboBox.setValue(null); // Reset course selection
            } else {
                courseComboBox.getItems().clear();
                resetFollowingFields(departmentComboBox);
            }
        });

        // Teacher text listener to enable Course
        teacherNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasValue = newVal != null && !newVal.trim().isEmpty();
            courseComboBox.setDisable(!hasValue);
            if (!hasValue) {
                resetFollowingFields(teacherNameField);
            }
        });

        // Course listener to enable Subject
 courseComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
    boolean hasValue = newVal != null;
    subjectComboBox.setDisable(!hasValue);
    
    if (hasValue) {
        ObservableList<String> subjects = FXCollections.observableArrayList();
        
        if ("BSCPE-1 (1ST SEM)".equals(newVal)) {
            subjects.addAll(
                "RS 1 - God's Salvific Act", "CpE 111 - Computer Engineering as a Discipline", 
                "CpE 112 - Programming Logic and Design", "CpE 113 - Computer System Servicing", 
                "EMath 100 - Math of Engineering", "EMath 111 - Calculus 1", 
                "EChem 111 - Chemistry for Engineers", "Gen Ed 4 - Mathematics in the World", 
                "PE 1 - Physical Education 1", "NSTP 1"
            );
        } else if ("BSCPE-1 (2ND SEM)".equals(newVal)) {
            subjects.addAll(
                "RS 2 - Jesus the Kingdom of God", "CpE 121 - Object Oriented Programming", 
                "EMath 121 - Calculus 2", "EMath 122 - Discrete Mathematics", 
                "EPhys 121 - Physics for Engineers", "Gen Ed 1 - Understanding the Self", 
                "GE E1 - General Education Elective 1", "PE 2 - Physical Education 2", "NSTP 2",
                "CpE 122 - Programming Fundamentals"
            );
        } else if ("BSCPE-2 (1ST SEM)".equals(newVal)) {
            subjects.addAll(
                "RS 3 - The Church and Her Celebrations",
                "CpE 211 - Data Structures and Algorithms", 
                "CpE 212 - Fundamentals of Electric Circuits",
                "EMath 211 - Differential Equations", 
                "ES 211 - Engineering Economics",
                "Gen Ed 6 - Arts Appreciation", 
                "Gen Ed 7 - Science, Technology and Society",
                "PE 3 - Physical Education 3", 
                "SkiDrV - Basic Skill in Driving",
                "CpE 213 - Logic Circuits"
            );
        } else if ("BSCPE-2 (2ND SEM)".equals(newVal)) {
            subjects.addAll(
                "RS 4 - Christian Discipleship: Stewardship & Morality",
                    "CpE 221 - Numerical Methods", 
                "CpE 222 - Software Design",
                "CpE 223 - Fundamentals of Electronic Circuits", 
                "ES 221 - Computer-Aided Drafting", 
                "Gen Ed 5 - Purposive Communication", 
                "Gen Ed 8 - Ethics", 
                "PE 4 - Physical Education 4"
             
            );
        } else if ("BSCPE-3 (1ST SEM)".equals(newVal)) {
            subjects.addAll(
                "CpE 311 - Logic Circuits and Design", 
                    "CpE 312 - Methods of Research", 
                "CpE 313 - Data and Digital Communications",
                "CpE 315 - Feedback and Control Systems", 
                "CpE 316 - Fundamentals of Mixed Signals and Sensors", 
                "CpE 317 - Computer Engineering Drafting and Design", 
                "CpE 318 - Computer Architecture and Organization",
                "EMath 311 - Engineering Data Analysis", 
                "GE E2 - General Education Elective 2",
                "CpE 319 - Professional Elective 1"
            );
        } else if ("BSCPE-3 (2ND SEM)".equals(newVal)) {
            subjects.addAll(
                "CpE 321 - Basic Occupational Health and Safety",
                "CpE 322 - Computer Networks and Security", 
                "CpE 323 - Microprocessor", 
                "CpE 324 - Operating System",
                "CpE 325 - Cognate/Elective 1", 
                "CpE 327 - Introduction to HDL",
                "ES 321 - Technopreneurship", 
                "Gen Ed 9 - Life and Works of Rizal"
                
            );
        } else if ("BSCPE-4 (1ST SEM)".equals(newVal)) {
            subjects.addAll(
                "CpE 411 - CpE Practice Design 1",
                    "CpE 413 - Embedded Systems", 
                "CpE 414 - Digital Signal Processing",
                "CpE 415 - Cognate/Elective 2", 
                "CpE 416 - Cognate/Elective 3",
                "FL 1 - Foreign Language", 
                "Gen Ed 2 - Readings in Philippine History",
                "Gend Ed 3 - Contemporary World",
                "CpE 417 - Professional Elective 3", 
                "CpE 418 - Review 1"
            );
        } else if ("BSCPE-4 (2ND SEM)".equals(newVal)) {
            subjects.addAll(
                "CpE 421 - CpE Practice and Design 2",
                    "CpE 422 - Seminars and Field Trips", 
                "CpE 423 - On the Job Training (*240 hours)",
                "CpE 424 - Emerging Technologies in CpE", 
                "CpE 425 - CpE Laws and Professional Practice", 
                "GE E3 - General Education Elective 3"
               
            );
        } if ("BSCE-1 (1ST SEM)".equals(newVal)) {
    subjects.addAll(
        "RS 1 - God's Salvific Act",
        "EMath 100 - Mathematics of Engineering",
        "EMath 111 - Calculus 1 (Differential Calculus)",
        "EDraw 111 - Engineering Drawings and Plans",
        "CE 100 - Civil Engineering Orientation",
        "GEN ED 2 - Readings in Philippine History",
        "GEN ED 3 - Contemporary World",
        "GEN ED 4 - Mathematics in the Modern World",
        "PE 1 - Physical Education 1",
        "NSTP 1"
    );

} else if ("BSCE-1 (2ND SEM)".equals(newVal)) {
    subjects.addAll(
        "RS 2 - Jesus and the Kingdom of God",
        "EMath 121 - Calculus 2 (Integral Calculus)",
        "EPhys 121 - Physics for Engineers",
        "EChem 121 - Chemistry for Engineers",
        "Comp 121 - Computer Fundamentals and Programming",
        "GE L1 - General Elective 1",
        "GEN ED 6 - Arts Appreciation",
        "PE 2 - Physical Education 2",
        "NSTP 2"
    );

} else if ("BSCE-2 (1ST SEM)".equals(newVal)) {
    subjects.addAll(
        "RS 3 - The Church and Her Celebrations",
        "GE L2 - General Elective 2",
        "EMath 211 - Differential Equations",
        "EDraw 211 - Computer-Aided Drafting",
        "ESurv 211 - Fundamentals of Surveying",
        "CE 211 - Statics of Rigid Bodies",
        "CE 212 - Engineering Utilities 1",
        "EGeo 211 - Geology for Engineers",
        "GEN ED 7 - Science, Technology and Society",
        "PE 3 - Physical Education 3"
    );

} else if ("BSCE-2 (2ND SEM)".equals(newVal)) {
    subjects.addAll(
        "RS 4 - Christian Discipleship, Stewardship and Morality",
        "EMath 221 - Numerical Solutions to CE Problems",
        "CE 221 - Dynamics of Rigid Bodies",
        "CE 222 - Mechanics of Deformable Bodies",
        "CE 223 - Engineering Economics",
        "CE 224 - Highway and Railroad Engineering",
        "CE 225 - Engineering Utilities 2",
        "CE 226 - Hydrology",
        "GEN ED 1 - Understanding the Self",
        "PE 4 - Physical Education 4"
    );

} else if ("BSCE-3 (1ST SEM)".equals(newVal)) {
    subjects.addAll(
        "GEN ED 5 - Purposive Communication",
        "EMath 311 - Engineering Data Analysis",
        "CE 311 - Structural Theory",
        "CE 312 - Building Systems Design",
        "CE 313 - Principles of Transportation Engineering",
        "CE 314 - Geotechnical Engineering 1 (Soil Mechanics)",
        "CE 315 - Construction Materials and Testing",
        "CE 316 - Methods of Research for CE",
        "SMAW - Welding Technology"
    );

} else if ("BSCE-3 (2ND SEM)".equals(newVal)) {
    subjects.addAll(
        "GEN ED 8 - Ethics",
        "GEN ED 9 - Life and Works of Rizal",
        "ES 321 - Technopreneurship 101",
        "CE 321 - Principles of Steel Design",
        "CE 322 - Principles of Reinforced/Prestressed Concrete",
        "CE 323 - Hydraulics",
        "CE 324 - Quantity Surveying",
        "CE 325 - Engineering Management",
        "CE 326 - CE Special Topics 1"
    );

} else if ("BSCE-3 (SUMMER)".equals(newVal)) {
    subjects.addAll(
        "GE L3 - General Elective 3",
        "FL 1 - Foreign Languages",
        "CE 400 - Safety Management",
        "SKI DV 1 - Driving Mechanics"
    );

} else if ("BSCE-4 (1ST SEM)".equals(newVal)) {
    subjects.addAll(
        "CE 411 - CE Project 1",
        "CE 412 - Construction Methods and Project Management",
        "CE 413 - CE Laws, Ethics & Contracts",
        "CE 414 - Professional Course Specialized 1",
        "CE 415 - Professional Course Specialized 2",
        "CE 416 - Professional Course Specialized 3",
        "CE 417 - Professional Course Specialized 4",
        "CE 418 - Computer Applications for Civil Engineers",
        "CE 419 - CE Special Topics 2"
    );

} else if ("BSCE-4 (2ND SEM)".equals(newVal)) {
    subjects.addAll(
        "CE 421 - CE Project 2",
        "CE 422 - Seminars and Field Trips",
        "CE 423 - Professional Course Specialized 5",
        "CE 424 - On-the-Job Training",
        "CE 425 - CE Special Topics 3"
    );
}  else if ("BSECE-1 (1ST SEM)".equals(newVal)) {
            subjects.addAll(
                "RS 1 - God's Salvific Act",
                "EMath 100 - Mathematics for Engineers",
                "EMath 111 - Calculus 1",
                "EChem 111 - Chemistry for Engineers",
                "Comp 111 - Basic Computer Programming",
                "Gen Ed 2 - Readings in Philippine History",
                "Gen Ed 4 - Mathematics in the Modern World",
                "PE 1 - Physical Education 1",
                "NSTP 1 - NSTP 1"
            );
        } else if ("BSECE-1 (2ND SEM)".equals(newVal)) {
            subjects.addAll(
                "RS 2 - Jesus and the Kingdom of God",
                "Comp 121 - Computer Programming",
                "EMath 121 - Calculus 2",
                "EPhys 121 - Physics for Engineers",
                "EPhys 122 - Physics 2",
                "ECE 121 - Materials Science and Engineering",
                "EDraw 121 - Computer-Aided Drafting",
                "PE 2 - Physical Education 2",
                "NSTP 2 - NSTP 2"
            );
        } else if ("BSECE-2 (1ST SEM)".equals(newVal)) {
            subjects.addAll(
                "RS 3 - The Church and Her Celebrations",
                "ECE 210 - Electronics Engineering Drafting and Design",
                "EMath 211 - Differential Equations",
                "ECE 211 - Circuits 1",
                "ECE 212 - Electronics 1: Electronics Devices and Circuits",
                "ES 211 - Engineering Management",
                "Gen Ed 3 - The Contemporary World",
                "Gen Ed 6 - Art Appreciation",
                "Gen Ed 7 - Science, Technology and Society",
                "PE 3 - Physical Education 3"
            );
        } else if ("BSECE-2 (2ND SEM)".equals(newVal)) {
            subjects.addAll(
                "RS 4 - Christian Discipleship: Stewardship & Morality",
                "Emath 221 - Advanced Engineering Mathematics for ECE",
                "ECE 221 - Circuits 2",
                "ECE 222 - Electronics 2: Electronics Circuit Analysis and Design",
                "ECE 223 - Communications 1: Principles of Communication Sys",
                "ECE 224 - Electromagnetics",
                "Gen Ed 1 - Understanding the Self",
                "PE 4 - Physical Education 4"
            );
        } else if ("BSECE-3 (1ST SEM)".equals(newVal)) {
            subjects.addAll(
                "ECE 312 - Electronics 3: Electronic Systems and Design",
                "ECE 313 - Communications 2: Modulation and Coding Techniques",
                "ECE 314 - Digital Electronics 1: Logic Circuits and",
                "ECE 315 - Feedback and Control Systems",
                "EMath 311 - Engineering Data Analysis",
                "ES 311 - Engineering Economics",
                "ECE 316 - Methods of Research",
                "GE L1 - General Education Elective 1"
            );
        } else if ("BSECE-3 (2ND SEM)".equals(newVal)) {
            subjects.addAll(
                "ECE 323 - Communications 3: Data Communications",
                "ECE 324 - Communications 4: Transmission Media and Antenna System and Design",
                "ECE 325 - Digital Electronics 2: Microprocessor, Microcontroller System and Design",
                "ECE 326 - Signals, Spectra and Signal Processing",
                "ES 321 - Environmental Science and Engineering",
                "Gen Ed 5 - Purposive Communication",
                "GE L2 - General Education Elective 2",
                "ES 322 - Technopreneurship"
            );
        } else if ("BSECE-4 (1ST SEM)".equals(newVal)) {
            subjects.addAll(
                "ECE 410 - Design 1/Capstone Project 1",
                "ECE L1 - ECE Elective 1",
                "ECE 411 - Seminars/Colloquium",
                "ECE 412 - ECE Laws, Contracts, Ethics, Standards and Safety",
                "ECE 413 - ECE Correlation Course 1",
                "ECE 414 - ECE Correlation Course 2",
                "Gen Ed 8 - Ethics",
                "Gen Ed 9 - Life and Works of Rizal",
                "FL 1 - Foreign Language",
                "Skl Dev 1 - Computer System Servicing",
                "Skl Dev 2 - Driving Mechanics"
            );
        } else if ("BSECE-4 (2ND SEM)".equals(newVal)) {
            subjects.addAll(
                "ECE 420 - Design 2/Capstone Project 2",
                "ECE L2 - ECE Elective 2",
                "GE L3 - General Education Elective 3",
                "ECE 423 - ECE Correlation Course 3",
                "ECE 400 - On-the-Job Training - 320 Hours"
            );
        }
        
        subjectComboBox.setItems(subjects);
        subjectComboBox.getSelectionModel().clearSelection();
        
    } else {
        resetFollowingFields(subjectComboBox);
    }
});

        // Subject listener
        subjectComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasValue = newVal != null;
            roomNameField.setDisable(!hasValue);
            if (!hasValue) {
                resetFollowingFields(roomNameField);
            }
        });

        // Room listener
        roomNameField.textProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasValue = newVal != null && !newVal.trim().isEmpty();
            dayComboBox.setDisable(!hasValue);
            if (!hasValue) {
                resetFollowingFields(dayComboBox);
            }
        });

        // Day listener
        dayComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasValue = newVal != null;
            startTimeComboBox.setDisable(!hasValue);
            if (!hasValue) {
                resetFollowingFields(startTimeComboBox);
            }
        });

        // Start Time listener
        startTimeComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasValue = newVal != null;
            endTimeComboBox.setDisable(!hasValue);
            if (!hasValue) {
                resetFollowingFields(endTimeComboBox);
            }
        });

        setClickHandlers();
    }


    private void setClickHandlers() {
        teacherNameField.setOnMouseClicked(e -> checkAndWarn(departmentComboBox, "Department"));
        courseComboBox.setOnMouseClicked(e -> checkAndWarn(teacherNameField, "Teacher"));
        subjectComboBox.setOnMouseClicked(e -> checkAndWarn(courseComboBox, "Course"));
        roomNameField.setOnMouseClicked(e -> checkAndWarn(subjectComboBox, "Subject"));
        dayComboBox.setOnMouseClicked(e -> checkAndWarn(roomNameField, "Room"));
        startTimeComboBox.setOnMouseClicked(e -> checkAndWarn(dayComboBox, "Day"));
        endTimeComboBox.setOnMouseClicked(e -> checkAndWarn(startTimeComboBox, "Start Time"));
    }

    private void checkAndWarn(javafx.scene.Node dependency, String fieldName) {
        if (dependency.isDisable() || (dependency instanceof TextField && ((TextField)dependency).getText().isEmpty()) || (dependency instanceof ComboBox && ((ComboBox)dependency).getValue() == null)) {
            showAlert(AlertType.WARNING, "Sequential Fill-up Required", "Please fill up " + fieldName + " first.");
        }
    }

    private void resetFollowingFields(javafx.scene.Node startFrom) {
        if (startFrom == departmentComboBox) { teacherNameField.setText(""); teacherNameField.setDisable(true); }
        if (startFrom == departmentComboBox || startFrom == teacherNameField) { courseComboBox.setValue(null); courseComboBox.setDisable(true); }
        if (startFrom == departmentComboBox || startFrom == teacherNameField || startFrom == courseComboBox) { subjectComboBox.setValue(null); subjectComboBox.setDisable(true); }
        if (startFrom == departmentComboBox || startFrom == teacherNameField || startFrom == courseComboBox || startFrom == subjectComboBox) { roomNameField.setText(""); roomNameField.setDisable(true); }
        if (startFrom == departmentComboBox || startFrom == teacherNameField || startFrom == courseComboBox || startFrom == subjectComboBox || startFrom == roomNameField) { dayComboBox.setValue(null); dayComboBox.setDisable(true); }
        if (startFrom == departmentComboBox || startFrom == teacherNameField || startFrom == courseComboBox || startFrom == subjectComboBox || startFrom == roomNameField || startFrom == dayComboBox) { startTimeComboBox.setValue(null); startTimeComboBox.setDisable(true); }
        if (startFrom == departmentComboBox || startFrom == teacherNameField || startFrom == courseComboBox || startFrom == subjectComboBox || startFrom == roomNameField || startFrom == dayComboBox || startFrom == startTimeComboBox) { endTimeComboBox.setValue(null); endTimeComboBox.setDisable(true); }
    }

    private void showAlert(AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void updateStatistics() {
        try (Connection conn = DatabaseConnection.getConnection()) {
            // Get Total Schedules from schedule2
            String sqlCount = "SELECT COUNT(*) FROM schedule2";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlCount)) {
                if (rs.next()) {
                    totalSchedulesLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }

            // Get Unique Departments
            String sqlDepts = "SELECT COUNT(DISTINCT department) FROM schedule2";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlDepts)) {
                if (rs.next()) {
                    int count = rs.getInt(1);
                    // If no schedules yet, show default 4 (COE, CEDAS, CABE, CHS)
                    totalDeptsLabel.setText(count > 0 ? String.valueOf(count) : "4");
                }
            }

            // Get Unique Rooms (Case-Insensitive)
            String sqlRooms = "SELECT COUNT(DISTINCT LOWER(room_name)) FROM schedule2";
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sqlRooms)) {
                if (rs.next()) {
                    totalRoomsLabel.setText(String.valueOf(rs.getInt(1)));
                }
            }

            // Update Alerts Panel (Mock logic for demonstration)
            int totalSchedules = Integer.parseInt(totalSchedulesLabel.getText());
            if (totalSchedules > 0) {
                alertsCountLabel.setText("System Active");
                alertsDetailLabel.setText(totalSchedules + " schedules managed.");
            } else {
                alertsCountLabel.setText("No Data");
                alertsDetailLabel.setText("Add schedules to see insights.");
            }

        } catch (SQLException e) {
            System.err.println("Error updating statistics: " + e.getMessage());
        }
    }

    @FXML
    public void loadScheduleData() {
        scheduleList.clear();
        String sql = "SELECT * FROM schedule2 ORDER BY created_at DESC";
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Schedule schedule = new Schedule(
                    rs.getInt("id"),
                    rs.getString("teacher_name"),
                    rs.getString("department"),
                    rs.getString("course"),
                    rs.getString("subject"),
                    rs.getString("room_name"),
                    rs.getString("day_of_week"),
                    rs.getString("time_range"),
                    rs.getString("created_at")
                );
                scheduleList.add(schedule);
            }

            // Wrap the ObservableList in a FilteredList
            filteredData = new FilteredList<>(scheduleList, p -> true);
            
            // Wrap the FilteredList in a SortedList
            SortedList<Schedule> sortedData = new SortedList<>(filteredData);
            
            // Bind the SortedList comparator to the TableView comparator
            sortedData.comparatorProperty().bind(scheduleTable.comparatorProperty());
            
            // Add sorted (and filtered) data to the table
            scheduleTable.setItems(sortedData);

        } catch (SQLException e) {
            System.err.println("Error loading schedules: " + e.getMessage());
        }
    }

    private void setupSearch() {
        searchField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (filteredData == null) return;

            // Keep track of search text for the calendar view
            calendarSearchText = newValue == null ? "" : newValue;

            filteredData.setPredicate(schedule -> {
                // If filter text is empty, display all schedules in table
                if (newValue == null || newValue.isEmpty()) {
                    return true;
                }

                String lowerCaseFilter = newValue.toLowerCase();

                // Check if teacher name matches
                if (schedule.getTeacherName() != null && schedule.getTeacherName().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Check if course matches
                if (schedule.getCourse() != null && schedule.getCourse().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Check if subject matches
                if (schedule.getSubject() != null && schedule.getSubject().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Check if day matches
                if (schedule.getDay() != null && schedule.getDay().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                // Check if room matches
                if (schedule.getRoomName() != null && schedule.getRoomName().toLowerCase().contains(lowerCaseFilter)) {
                    return true;
                }
                return false; // Does not match
            });

            // Re-render calendar if it is currently visible
            if (calendarContainer != null && calendarContainer.isVisible()) {
                renderCalendarView();
            }
        });
    }

    private String formatTime(int hour, int minute) {
        String period = (hour < 12) ? "am" : "pm";
        int displayHour = hour;
        if (hour > 12) {
            displayHour = hour - 12;
        } else if (hour == 0) {
            displayHour = 12; // Midnight case
        }
        String minText = (minute == 0) ? "00" : String.valueOf(minute);
        return displayHour + ":" + minText + period;
    }

    /**
     * Converts a time string (e.g., "8:30am", "12:00pm", "1:30pm") into total minutes from midnight.
     */
    private int timeToMinutes(String timeStr) {
        if (timeStr == null || timeStr.isEmpty()) return -1;
        try {
            String time = timeStr.toLowerCase().trim();
            boolean isPm = time.endsWith("pm");
            String digits = time.substring(0, time.length() - 2);
            String[] parts = digits.split(":");
            int hours = Integer.parseInt(parts[0]);
            int minutes = Integer.parseInt(parts[1]);

            if (isPm && hours < 12) hours += 12;
            if (!isPm && hours == 12) hours = 0;

            return (hours * 60) + minutes;
        } catch (Exception e) {
            return -1;
        }
    }
}
