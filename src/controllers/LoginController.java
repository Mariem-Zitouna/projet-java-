package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import service.AuthService;
import utils.DataManager;

/**
 * Contrôleur de la page de connexion.
 * Gère la connexion des candidats et des entreprises,
 * la validation des champs et la redirection vers le bon dashboard.
 */
public class LoginController {

    /* ===================== COMPOSANTS FXML ===================== */

    // Icône affichée selon le type d'utilisateur (👤 ou 🏢)
    @FXML private Text iconText;

    // Titre de la page (Connexion Candidat / Entreprise)
    @FXML private Label lblTitle;

    // Champ email
    @FXML private TextField txtEmail;

    // Champ mot de passe
    @FXML private PasswordField txtPassword;

    // Label d'erreur
    @FXML private Label lblError;

    // Lien vers l'inscription
    @FXML private Label lblRegisterLink;

    // Boutons
    @FXML private Button btnLogin;
    @FXML private Button btnBack;

    /* ===================== DONNÉES ET SERVICES ===================== */

    // Type d'utilisateur sélectionné ("candidat" ou "entreprise")
    private String userType;

    // Service d'authentification
    private AuthService authService;

    /**
     * Méthode appelée automatiquement au chargement du FXML.
     * Initialise le service d'authentification et masque le message d'erreur.
     */
    @FXML
    public void initialize() {
        authService = DataManager.getInstance().getAuthService();
        lblError.setVisible(false);
    }

    /**
     * Méthode appelée depuis la vue précédente
     * pour définir le type d'utilisateur.
     */
    public void setUserType(String userType) {
        this.userType = userType;
        updateUI();
    }

    /**
     * Met à jour l'interface selon le type d'utilisateur :
     * - icône
     * - titre
     */
    private void updateUI() {
        if ("candidat".equals(userType)) {
            iconText.setText("👤");
            lblTitle.setText("Connexion Candidat");
        } else if ("entreprise".equals(userType)) {
            iconText.setText("🏢");
            lblTitle.setText("Connexion Entreprise");
        }
    }

    /**
     * Action du bouton "Connexion".
     * Vérifie les champs, tente la connexion et redirige
     * vers le dashboard approprié.
     */
    @FXML
    private void handleLogin() {

        String email = txtEmail.getText().trim();
        String password = txtPassword.getText().trim();

        // Vérification des champs obligatoires
        if (email.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs");
            return;
        }

        boolean success = false;

        // Tentative de connexion selon le type d'utilisateur
        if ("candidat".equals(userType)) {
            success = authService.loginCandidat(email, password);
        } else if ("entreprise".equals(userType)) {
            success = authService.loginEntreprise(email, password);
        }

        if (success) {
            // Sauvegarde de l'état après connexion
            DataManager.getInstance().sauvegarder();

            // Redirection vers le bon dashboard
            if ("candidat".equals(userType)) {
                navigateToCandidatDashboard();
            } else {
                navigateToEntrepriseDashboard();
            }

        } else {
            showError("Email ou mot de passe incorrect");
        }
    }

    /**
     * Redirection vers le dashboard candidat
     */
    private void navigateToCandidatDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/CandidatDashboardView.fxml")
            );
            BorderPane root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm()
            );

            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Espace Candidat");
            stage.setMaximized(true);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de navigation: " + e.getMessage());
        }
    }

    /**
     * Redirection vers le dashboard entreprise
     */
    private void navigateToEntrepriseDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/EntrepriseDashboardView.fxml")
            );
            BorderPane root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm()
            );

            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Espace Entreprise");
            stage.setMaximized(true);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de navigation: " + e.getMessage());
        }
    }

    /**
     * Redirection vers la page d'inscription
     * en conservant le type d'utilisateur.
     */
    @FXML
    private void handleGoToRegister(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/RegisterView.fxml"));
            javafx.scene.layout.VBox root = loader.load();

            // Transmettre le type d'utilisateur à l'inscription
            RegisterController controller = loader.getController();
            controller.setUserType(userType);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm()
            );

            Stage stage = (Stage) lblRegisterLink.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Inscription");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Retour à la page de sélection du type de profil
     */
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/TypeSelectionView.fxml")
            );
            javafx.scene.layout.VBox root = loader.load();

            // Définir le mode login
            TypeSelectionController controller = loader.getController();
            controller.setMode("login");

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm()
            );

            Stage stage = (Stage) btnBack.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Sélection du profil");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche un message d'erreur dans l'interface
     */
    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
    }
}
