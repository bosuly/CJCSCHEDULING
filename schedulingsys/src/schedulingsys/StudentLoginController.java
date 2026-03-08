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
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

/**
 *
 * @author ULYSSES
 */
public class StudentLoginController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private Button loginButton;

    @FXML
    private Hyperlink adminLink;



    @FXML
    private void handleStudentLoginAction(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Please enter both username and password.");
            return;
        }

        // Authenticate against the database
        String sql = "SELECT * FROM student_users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                String studentId = rs.getString("student_id");
                String firstName = rs.getString("first_name");
                String lastName = rs.getString("last_name");

                // Navigate to Student Dashboard
                FXMLLoader loader = new FXMLLoader(getClass().getResource("StudentDashboard.fxml"));
                Parent dashRoot = loader.load();
                StudentDashboardController dashboardController = loader.getController();
                dashboardController.setStudentInfo(studentId, firstName, lastName, username);
                dashboardController.setStatusMessage("Welcome back, " + firstName + "! You are now logged in.");

                Stage stage = (Stage) loginButton.getScene().getWindow();
                stage.getScene().setRoot(dashRoot);
                stage.setTitle("Scheduling System - Student Dashboard");
            } else {
                messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
                messageLabel.setText("Invalid username or password.");
            }

        } catch (SQLException e) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Database error: " + e.getMessage());
        } catch (IOException e) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Error loading dashboard: " + e.getMessage());
        }
    }

    @FXML
    private void handleBackToAdminAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("FXMLDocument.fxml"));
            Stage stage = (Stage) adminLink.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Scheduling System - Login");
        } catch (IOException e) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Error loading admin login screen.");
        }
    }



    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize
    }
}
