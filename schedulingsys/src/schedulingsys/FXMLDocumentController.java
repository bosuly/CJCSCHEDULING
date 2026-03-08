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
public class FXMLDocumentController implements Initializable {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    private Button loginButton;



    @FXML
    private Hyperlink studentLink;

    @FXML
    private void handleLoginAction(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Please enter both username and password.");
            return;
        }

        // Authenticate against the database
        String sql = "SELECT * FROM admin_users WHERE username = ? AND password = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, username);
            pstmt.setString(2, password);
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                // Navigate to Admin Dashboard
                FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminDashboard.fxml"));
                Parent dashRoot = loader.load();
                AdminDashboardController dashboardController = loader.getController();
                dashboardController.setUsername(username);
                dashboardController.setStatusMessage("Welcome back, " + username + "! You are now logged in.");

                Stage stage = (Stage) loginButton.getScene().getWindow();
                stage.getScene().setRoot(dashRoot);
                stage.setTitle("Scheduling System - Admin Dashboard");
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



    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Initialize
    }

    @FXML
    private void handleStudentLoginAction(ActionEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("StudentLogin.fxml"));
            Stage stage = (Stage) studentLink.getScene().getWindow();
            stage.getScene().setRoot(root);
            stage.setTitle("Scheduling System - Student Login");
        } catch (IOException e) {
            messageLabel.setStyle("-fx-text-fill: #e94560; -fx-font-size: 11;");
            messageLabel.setText("Error loading student login screen.");
        }
    }
}
