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

/**
 *
 * @author ULYSSES
 */
public class StudentDashboardController implements Initializable {

    @FXML
    private Button logoutButton;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Schedule> scheduleTable;

    @FXML
    private ComboBox<String> departmentComboBox;

    @FXML
    private ComboBox<String> courseComboBox;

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

    private ObservableList<Schedule> scheduleData = FXCollections.observableArrayList();
    private FilteredList<Schedule> filteredData;

    /**
     * Sets the student info to display on the dashboard.
     * Note: Most labels were removed from the UI design.
     */
    public void setStudentInfo(String studentId, String firstName, String lastName, String username) {
        // Obsolete UI elements removed by user
    }

    /**
     * Sets a custom status message on the dashboard banner.
     * Note: Label removed from UI design.
     */
    public void setStatusMessage(String message) {
        // Obsolete UI elements removed by user
    }

    @FXML
    private void handleLogoutAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("StudentLogin.fxml"));
            Stage stage = (Stage) logoutButton.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Scheduling System - Student Login");
        } catch (IOException e) {
            System.err.println("Error loading student login screen: " + e.getMessage());
        }
    }

    @FXML
    public void loadScheduleData() {
        scheduleData.clear();
        String sql = "SELECT * FROM schedule2 ORDER BY created_at DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {
            
            while (rs.next()) {
                scheduleData.add(new Schedule(
                    rs.getInt("id"),
                    rs.getString("teacher_name"),
                    rs.getString("department"),
                    rs.getString("course"),
                    rs.getString("subject"),
                    rs.getString("room_name"),
                    rs.getString("day_of_week"),
                    rs.getString("time_range"),
                    rs.getTimestamp("created_at") != null ? rs.getTimestamp("created_at").toString() : ""
                ));
            }
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
        }
    }

    private void setupSearch() {
        filteredData = new FilteredList<>(scheduleData, p -> true);
        
        // Combined Listener for Search, Department, and Course
        searchField.textProperty().addListener((o, oldV, newV) -> updateFilter());
        departmentComboBox.valueProperty().addListener((o, oldV, newV) -> updateFilter());
        courseComboBox.valueProperty().addListener((o, oldV, newV) -> updateFilter());

        SortedList<Schedule> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(scheduleTable.comparatorProperty());
        scheduleTable.setItems(sortedData);
    }

    @FXML
    public void handleRefreshAction(ActionEvent event) {
        // Clear filters
        searchField.clear();
        departmentComboBox.setValue(null);
        courseComboBox.setValue(null);
        courseComboBox.setDisable(true);
        
        // Reload data
        loadScheduleData();
        
        // Predicate will update automatically via listeners on searchField and ComboBoxes
    }

    private void updateFilter() {
        String search = searchField.getText() == null ? "" : searchField.getText().toLowerCase();
        String dept = departmentComboBox.getValue();
        String course = courseComboBox.getValue();

        filteredData.setPredicate(schedule -> {
            // Search filter
            boolean matchesSearch = search.isEmpty() ||
                schedule.getSubject().toLowerCase().contains(search) ||
                schedule.getTeacherName().toLowerCase().contains(search) ||
                schedule.getRoomName().toLowerCase().contains(search) ||
                schedule.getDay().toLowerCase().contains(search);

            // Department filter
            boolean matchesDept = dept == null || schedule.getDepartment().equals(dept);

            // Course filter: If "BSCPE-1" is selected, match records where course starts with "BSCPE-1"
            boolean matchesCourse = course == null || schedule.getCourse().toLowerCase().contains(course.toLowerCase());

            return matchesSearch && matchesDept && matchesCourse;
        });
    }

    private void setupSelectionLogic() {
        // Populate Departments
        departmentComboBox.setItems(FXCollections.observableArrayList("COE", "CEDAS", "CABE", "CHS"));

        // Department listener to enable Course
        departmentComboBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean hasValue = newVal != null;
            courseComboBox.setDisable(!hasValue);
            courseComboBox.setValue(null);
            
            if (hasValue) {
                if ("COE".equals(newVal)) {
                    List<String> coeCourses = new ArrayList<>();
                    String[] coursePrefixes = {"BSCE", "BSECE", "BSCPE"};
                    for (String prefix : coursePrefixes) {
                        for (int year = 1; year <= 4; year++) {
                            coeCourses.add(prefix + "-" + year + " (1ST SEM)");
                            coeCourses.add(prefix + "-" + year + " (2ND SEM)");
                            if ("BSCE".equals(prefix) && year == 3) {
                                coeCourses.add(prefix + "-" + year + " (SUMMER)");
                            }
                        }
                    }
                    courseComboBox.setItems(FXCollections.observableArrayList(coeCourses));
                } else {
                    List<String> otherCourses = new ArrayList<>();
                    String[] otherPrefixes = {"CABE", "CEDAS", "CHS"};
                    for (String prefix : otherPrefixes) {
                        for (int year = 1; year <= 4; year++) {
                            otherCourses.add(prefix + "-" + year + " (1ST SEM)");
                            otherCourses.add(prefix + "-" + year + " (2ND SEM)");
                        }
                    }
                    courseComboBox.setItems(FXCollections.observableArrayList(otherCourses));
                }
            } else {
                courseComboBox.getItems().clear();
            }
        });

        // Click handler for sequential warning
        courseComboBox.setOnMouseClicked(e -> {
            if (departmentComboBox.getValue() == null) {
                showAlert(AlertType.WARNING, "Selection Required", "Please select Department first.");
            }
        });
    }

    private void showAlert(AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Setup Table Columns
        teacherColumn.setCellValueFactory(new PropertyValueFactory<>("teacherName"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
        courseColumn.setCellValueFactory(new PropertyValueFactory<>("course"));
        subjectColumn.setCellValueFactory(new PropertyValueFactory<>("subject"));
        roomColumn.setCellValueFactory(new PropertyValueFactory<>("roomName"));
        dayColumn.setCellValueFactory(new PropertyValueFactory<>("day"));
        timeColumn.setCellValueFactory(new PropertyValueFactory<>("timeRange"));

        // Initialize selections
        setupSelectionLogic();

        // Load data
        loadScheduleData();
        setupSearch();
    }
}
