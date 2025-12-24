package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import service.AuthService;
import utils.DataManager;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller responsable de l'inscription
 * des candidats (étudiant / alumni) et des entreprises.
 */
public class RegisterController {

    /* ===================== Composants FXML ===================== */

    // Icône affichée en haut (👤 ou 🏢)
    @FXML private Text iconText;

    // Titre de la page
    @FXML private Label lblTitle;

    // Conteneur pour le choix étudiant / alumni
    @FXML private VBox candidatTypeContainer;
    @FXML private ToggleButton btnEtudiant;
    @FXML private ToggleButton btnAlumni;

    /* ===================== Champs communs ===================== */

    // CIN (uniquement pour les candidats)
    @FXML private Label lblCIN;
    @FXML private TextField txtCIN;

    // Nom (ou nom de l’entreprise)
    @FXML private TextField txtNom;

    // Label dynamique (Prénom ou Secteur)
    @FXML private Label lblField2;
    @FXML private TextField txtField2;

    // Informations de contact
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelephone;
    @FXML private PasswordField txtPassword;

    /* ===================== Champs spécifiques ===================== */

    @FXML private Label lblSpecific1;
    @FXML private TextField txtSpecific1;

    @FXML private Label lblSpecific2;
    @FXML private TextField txtSpecific2;

    @FXML private Label lblSpecific3;
    @FXML private TextField txtSpecific3;

    /* ===================== Autres composants ===================== */

    // Message d’erreur
    @FXML private Label lblError;

    // Lien vers la page de connexion
    @FXML private Label lblLoginLink;

    // Boutons
    @FXML private Button btnRegister;
    @FXML private Button btnBack;

    /* ===================== Données métier ===================== */

    // Type d’utilisateur : candidat ou entreprise
    private String userType;

    // Type de candidat : étudiant ou alumni
    private String candidatType = "etudiant";

    // Service d’authentification
    private AuthService authService;

    /**
     * Méthode appelée automatiquement au chargement du FXML.
     */
    @FXML
    public void initialize() {

        // Récupération du service d’authentification
        authService = DataManager.getInstance().getAuthService();

        // Masquer le message d’erreur au départ
        lblError.setVisible(false);

        // Regrouper les boutons étudiant / alumni
        ToggleGroup group = new ToggleGroup();
        btnEtudiant.setToggleGroup(group);
        btnAlumni.setToggleGroup(group);

        // Étudiant sélectionné par défaut
        btnEtudiant.setSelected(true);
    }

    /**
     * Définit le type d’utilisateur choisi depuis l’écran précédent.
     */
    public void setUserType(String userType) {
        this.userType = userType;
        updateUI();
    }

    /**
     * Gère le changement entre étudiant et alumni.
     */
    @FXML
    private void handleTypeChange() {
        if (btnEtudiant.isSelected()) {
            candidatType = "etudiant";
        } else if (btnAlumni.isSelected()) {
            candidatType = "alumni";
        }
        updateSpecificFields();
    }

    /**
     * Met à jour l’interface selon le type d’utilisateur
     * (candidat ou entreprise).
     */
    private void updateUI() {

        if ("candidat".equals(userType)) {

            // Paramètres visuels
            iconText.setText("👤");
            lblTitle.setText("Inscription Candidat");

            // Afficher le choix étudiant / alumni
            candidatTypeContainer.setVisible(true);
            candidatTypeContainer.setManaged(true);

            // Afficher le CIN
            lblCIN.setVisible(true);
            txtCIN.setVisible(true);
            lblCIN.setManaged(true);
            txtCIN.setManaged(true);

            // Champ prénom
            lblField2.setText("Prénom *");
            txtField2.setPromptText("Prénom");

            updateSpecificFields();

        } else if ("entreprise".equals(userType)) {

            iconText.setText("🏢");
            lblTitle.setText("Inscription Entreprise");

            // Masquer le choix étudiant / alumni
            candidatTypeContainer.setVisible(false);
            candidatTypeContainer.setManaged(false);

            // Masquer le CIN
            lblCIN.setVisible(false);
            txtCIN.setVisible(false);
            lblCIN.setManaged(false);
            txtCIN.setManaged(false);

            // Champs adaptés à l’entreprise
            lblField2.setText("Secteur *");
            txtField2.setPromptText("Ex: Informatique, Finance...");

            lblSpecific1.setText("Adresse *");
            txtSpecific1.setPromptText("Adresse complète");

            // Masquer les champs inutiles
            lblSpecific2.setVisible(false);
            txtSpecific2.setVisible(false);
            lblSpecific2.setManaged(false);
            txtSpecific2.setManaged(false);

            lblSpecific3.setVisible(false);
            txtSpecific3.setVisible(false);
            lblSpecific3.setManaged(false);
            txtSpecific3.setManaged(false);
        }
    }

    /**
     * Met à jour les champs spécifiques selon étudiant ou alumni.
     */
    private void updateSpecificFields() {

        if ("etudiant".equals(candidatType)) {

            lblSpecific1.setText("Niveau *");
            txtSpecific1.setPromptText("Ex: Licence 3");

            lblSpecific2.setText("Filière *");
            txtSpecific2.setPromptText("Ex: Informatique");

            lblSpecific3.setText("Établissement *");
            txtSpecific3.setPromptText("Ex: HEC Carthage");

            lblSpecific2.setVisible(true);
            txtSpecific2.setVisible(true);
            lblSpecific3.setVisible(true);
            txtSpecific3.setVisible(true);

            lblSpecific2.setManaged(true);
            txtSpecific2.setManaged(true);
            lblSpecific3.setManaged(true);
            txtSpecific3.setManaged(true);

        } else if ("alumni".equals(candidatType)) {

            lblSpecific1.setText("Année diplôme *");
            txtSpecific1.setPromptText("Ex: 2020");

            lblSpecific2.setText("Poste actuel");
            txtSpecific2.setPromptText("Ex: Développeur");

            lblSpecific3.setText("Entreprise actuelle");
            txtSpecific3.setPromptText("Ex: Google");

            lblSpecific2.setVisible(true);
            txtSpecific2.setVisible(true);
            lblSpecific3.setVisible(true);
            txtSpecific3.setVisible(true);

            lblSpecific2.setManaged(true);
            txtSpecific2.setManaged(true);
            lblSpecific3.setManaged(true);
            txtSpecific3.setManaged(true);
        }
    }

    /**
     * Gère l’action d’inscription.
     */
    @FXML
    private void handleRegister() {

        // Récupération des champs communs
        String nom = txtNom.getText().trim();
        String field2 = txtField2.getText().trim();
        String email = txtEmail.getText().trim();
        String telephone = txtTelephone.getText().trim();
        String password = txtPassword.getText().trim();

        // Validation minimale
        if (nom.isEmpty() || field2.isEmpty() || email.isEmpty()
                || telephone.isEmpty() || password.isEmpty()) {
            showError("Veuillez remplir tous les champs obligatoires");
            return;
        }

        boolean success;

        // Inscription selon le type d’utilisateur
        if ("candidat".equals(userType)) {
            success = registerCandidat(nom, field2, email, telephone, password);
        } else {
            success = registerEntreprise(nom, field2, email, telephone, password);
        }

        if (success) {
            DataManager.getInstance().sauvegarder();

            if ("candidat".equals(userType)) {
                navigateToCandidatDashboard();
            } else {
                navigateToEntrepriseDashboard();
            }
        }
    }

    /**
     * Inscription d’un candidat (étudiant ou alumni).
     */
    private boolean registerCandidat(String nom, String prenom, String email,
                                     String telephone, String password) {

        String cinStr = txtCIN.getText().trim();
        String specific1 = txtSpecific1.getText().trim();
        String specific2 = txtSpecific2.getText().trim();
        String specific3 = txtSpecific3.getText().trim();

        // Validation du CIN
        if (cinStr.isEmpty()) {
            showError("Le CIN est obligatoire");
            return false;
        }

        int cin;
        try {
            cin = Integer.parseInt(cinStr);
            if (cin < 10000000 || cin > 99999999) {
                showError("Le CIN doit être un nombre de 8 chiffres");
                return false;
            }
        } catch (NumberFormatException e) {
            showError("Le CIN doit être un nombre valide");
            return false;
        }

        // Validation des champs spécifiques
        if (specific1.isEmpty()) {
            showError("Veuillez remplir tous les champs obligatoires");
            return false;
        }

        // Informations supplémentaires stockées dans une map
        Map<String, String> infosSuppl = new HashMap<>();
        infosSuppl.put("id", String.valueOf(cin));

        if ("etudiant".equals(candidatType)) {

            if (specific2.isEmpty() || specific3.isEmpty()) {
                showError("Veuillez remplir tous les champs obligatoires");
                return false;
            }

            infosSuppl.put("niveau", specific1);
            infosSuppl.put("filiere", specific2);
            infosSuppl.put("etablissement", specific3);

        } else {

            try {
                int annee = Integer.parseInt(specific1);
                if (annee < 1900 || annee > 2025) {
                    showError("Année de diplôme invalide");
                    return false;
                }
                infosSuppl.put("anneeDiplome", specific1);
            } catch (NumberFormatException e) {
                showError("L'année de diplôme doit être un nombre valide");
                return false;
            }

            infosSuppl.put("posteActuel", specific2);
            infosSuppl.put("entrepriseActuelle", specific3);
        }

        boolean success = authService.registerCandidat(
                nom, prenom, email, telephone, password, candidatType, infosSuppl);

        if (!success) {
            showError("Erreur: Cet email ou ce CIN est déjà utilisé");
        }

        return success;
    }

    /**
     * Inscription d’une entreprise.
     */
    private boolean registerEntreprise(String nom, String secteur, String email,
                                       String telephone, String password) {

        String adresse = txtSpecific1.getText().trim();

        if (adresse.isEmpty()) {
            showError("L'adresse est obligatoire");
            return false;
        }

        boolean success = authService.registerEntreprise(
                nom, secteur, adresse, email, telephone, password);

        if (!success) {
            showError("Erreur: Cet email est déjà utilisé");
        }

        return success;
    }

    /* ===================== Navigation ===================== */

    private void navigateToCandidatDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/CandidatDashboardView.fxml"));
            BorderPane root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm());

            Stage stage = (Stage) btnRegister.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Espace Candidat");
            stage.setMaximized(true);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de navigation: " + e.getMessage());
        }
    }

    private void navigateToEntrepriseDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/EntrepriseDashboardView.fxml"));
            BorderPane root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm());

            Stage stage = (Stage) btnRegister.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Espace Entreprise");
            stage.setMaximized(true);

        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur de navigation: " + e.getMessage());
        }
    }

    /**
     * Redirection vers la page de connexion.
     */
    @FXML
    private void handleGoToLogin(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/LoginView.fxml"));
            VBox root = loader.load();

            LoginController controller = loader.getController();
            controller.setUserType(userType);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm());

            Stage stage = (Stage) lblLoginLink.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Connexion");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Retour à la sélection du type de profil.
     */
    @FXML
    private void handleBack() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/views/TypeSelectionView.fxml"));
            VBox root = loader.load();

            TypeSelectionController controller = loader.getController();
            controller.setMode("register");

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm());

            Stage stage = (Stage) btnBack.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Sélection du profil");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche un message d’erreur à l’écran.
     */
    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
    }
}
