/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXML2.java to edit this template
 */
package schedulingsys;

import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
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
public class RegisterController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField repeatPasswordField;

    @FXML
    private Label messageLabel;

    @FXML
    private Button registerButton;

    @FXML
    private Hyperlink loginLink;

    @FXML
    private void handleRegisterAction(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();
        String repeatPassword = repeatPasswordField.getText().trim();

        // Validate empty fields
        if (username.isEmpty() || password.isEmpty() || repeatPassword.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Please fill in all fields.");
            return;
        }

        // Validate username length
        if (username.length() < 4) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Username must be at least 4 characters.");
            return;
        }

        // Validate password length
        if (password.length() < 6) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Password must be at least 6 characters.");
            return;
        }

        // Validate passwords match
        if (!password.equals(repeatPassword)) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Passwords do not match.");
            return;
        }

        // Insert admin account into the database
        String sql = "INSERT INTO admin_users (username, password) VALUES (?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            pstmt.executeUpdate();

            // Navigate to Admin Dashboard
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminDashboard.fxml"));
            Parent root = loader.load();
            AdminDashboardController dashboardController = loader.getController();
            dashboardController.setUsername(username);
            dashboardController.setStatusMessage("Account created successfully! Welcome aboard, " + username + "!");

            Stage stage = (Stage) registerButton.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Scheduling System - Admin Dashboard");

        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate")) {
                messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
                messageLabel.setText("Username already exists. Please choose another.");
            } else {
                messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
                messageLabel.setText("Database error: " + e.getMessage());
            }
        } catch (IOException e) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Error loading dashboard: " + e.getMessage());
        }
    }

    @FXML
    private void handleBackToLoginAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("FXMLDocument.fxml"));
            Stage stage = (Stage) loginLink.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Scheduling System - Login");
        } catch (IOException e) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Error loading login screen.");
        }
    }

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize
    }
}
