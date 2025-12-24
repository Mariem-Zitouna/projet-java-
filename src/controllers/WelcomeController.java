package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Controller de la page d’accueil de l’application HecRecruit.
 * Cette page permet à l’utilisateur de choisir entre
 * se connecter ou s’inscrire.
 */
public class WelcomeController {

    /* ===================== Composants FXML ===================== */

    // Bouton menant à l’écran de connexion
    @FXML
    private Button btnLogin;

    // Bouton menant à l’écran d’inscription
    @FXML
    private Button btnRegister;

    /**
     * Action déclenchée lorsque l’utilisateur clique sur "Se connecter".
     */
    @FXML
    private void handleLogin() {
        // Navigation vers la sélection du type d’utilisateur en mode connexion
        navigateToTypeSelection("login");
    }

    /**
     * Action déclenchée lorsque l’utilisateur clique sur "S’inscrire".
     */
    @FXML
    private void handleRegister() {
        // Navigation vers la sélection du type d’utilisateur en mode inscription
        navigateToTypeSelection("register");
    }

    /**
     * Navigation vers l’écran de sélection du profil
     * en précisant le mode (login ou register).
     */
    private void navigateToTypeSelection(String mode) {
        try {
            // Chargement de la vue TypeSelection
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/TypeSelectionView.fxml"));
            VBox root = loader.load();

            // Passage du mode (login / register) au controller
            TypeSelectionController controller = loader.getController();
            controller.setMode(mode);

            // Création de la scène
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css")
                            .toExternalForm());

            // Changement de scène
            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Sélection du profil");

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Erreur navigation: " + e.getMessage());
        }
    }
}
