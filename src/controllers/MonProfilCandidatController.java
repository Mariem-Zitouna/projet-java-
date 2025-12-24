package controllers;

// Imports JavaFX
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

// Imports métier
import models.*;
import service.*;
import utils.DataManager;

// Collections Java
import java.util.HashMap;
import java.util.Map;

/**
 * Controller du profil candidat
 * Permet au candidat (Étudiant ou Alumni) de :
 *  - consulter ses informations personnelles
 *  - modifier certaines informations
 *  - sauvegarder les changements
 */
public class MonProfilCandidatController {

    /* =======================
       Champs FXML (communs)
       ======================= */

    @FXML private Label lblCIN;
    @FXML private Label lblNom;
    @FXML private Label lblPrenom;
    @FXML private Label lblEmail;
    @FXML private TextField txtTelephone;

    /* ==========================
       Champs spécifiques (VBox)
       ========================== */

    @FXML private VBox containerSpecific;
    @FXML private Label lblTitleSpecific;

    @FXML private Label lblField1;
    @FXML private TextField txtField1;

    @FXML private Label lblField2;
    @FXML private TextField txtField2;

    @FXML private Label lblField3;
    @FXML private TextField txtField3;

    // Message de confirmation
    @FXML private Label lblMessage;

    /* =======================
       Services & utilisateur
       ======================= */

    private AuthService authService;
    private CandidatService candidatService;
    private Candidat candidatConnecte;

    /**
     * Méthode appelée automatiquement au chargement du FXML
     */
    @FXML
    public void initialize() {
        // Récupération des services via le DataManager (Singleton)
        authService = DataManager.getInstance().getAuthService();
        candidatService = DataManager.getInstance().getCandidatService();

        // Récupération du candidat connecté
        candidatConnecte = authService.getCandidatConnecte();

        // Chargement des données du profil
        if (candidatConnecte != null) {
            loadProfilData();
        }
    }

    /**
     * Charge les données du candidat dans l'interface
     * (différencie Étudiant et Alumni)
     */
    private void loadProfilData() {

        /* -------- Informations de base -------- */
        lblCIN.setText(String.valueOf(candidatConnecte.getId()));
        lblNom.setText(candidatConnecte.getNom());
        lblPrenom.setText(candidatConnecte.getPrenom());
        lblEmail.setText(candidatConnecte.getEmail());
        txtTelephone.setText(candidatConnecte.getTelephone());

        /* -------- Informations spécifiques -------- */
        if (candidatConnecte instanceof Etudiant) {

            // Cas Étudiant
            Etudiant etud = (Etudiant) candidatConnecte;

            lblTitleSpecific.setText("🎓 Informations académiques");

            lblField1.setText("Niveau:");
            txtField1.setText(etud.getNiveau());

            lblField2.setText("Filière:");
            txtField2.setText(etud.getFiliere());

            lblField3.setText("Établissement:");
            txtField3.setText(etud.getEtablissement());

        } else if (candidatConnecte instanceof Alumni) {

            // Cas Alumni
            Alumni alumni = (Alumni) candidatConnecte;

            lblTitleSpecific.setText("💼 Informations professionnelles");

            lblField1.setText("Année de diplôme:");
            txtField1.setText(String.valueOf(alumni.getAnneeDiplome()));
            txtField1.setDisable(true); // Champ non modifiable

            lblField2.setText("Poste actuel:");
            txtField2.setText(alumni.getPosteActuel());

            lblField3.setText("Entreprise actuelle:");
            txtField3.setText(alumni.getEntrepriseActuelle());
        }
    }

    /**
     * Sauvegarde les modifications du profil
     */
    @FXML
    private void handleSave() {
        try {
            // Map contenant les nouvelles valeurs
            Map<String, String> nouvellesInfos = new HashMap<>();

            /* -------- Téléphone (commun) -------- */
            String telephone = txtTelephone.getText().trim();
            if (telephone.isEmpty()) {
                showError("Le téléphone ne peut pas être vide");
                return;
            }
            nouvellesInfos.put("telephone", telephone);

            /* -------- Champs spécifiques -------- */
            if (candidatConnecte instanceof Etudiant) {

                String niveau = txtField1.getText().trim();
                String filiere = txtField2.getText().trim();
                String etablissement = txtField3.getText().trim();

                if (niveau.isEmpty() || filiere.isEmpty() || etablissement.isEmpty()) {
                    showError("Tous les champs doivent être remplis");
                    return;
                }

                nouvellesInfos.put("niveau", niveau);
                nouvellesInfos.put("filiere", filiere);
                nouvellesInfos.put("etablissement", etablissement);

            } else if (candidatConnecte instanceof Alumni) {

                String poste = txtField2.getText().trim();
                String entreprise = txtField3.getText().trim();

                nouvellesInfos.put("posteActuel", poste);
                nouvellesInfos.put("entrepriseActuelle", entreprise);
            }

            /* -------- Mise à jour via le service -------- */
            boolean success = candidatService.modifierProfil(
                candidatConnecte,
                nouvellesInfos
            );

            if (success) {
                DataManager.getInstance().sauvegarder();
                showMessage("Profil mis à jour avec succès !");
            } else {
                showError("Erreur lors de la mise à jour du profil");
            }

        } catch (Exception e) {
            showError("Erreur: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Annule les modifications et recharge les données originales
     */
    @FXML
    private void handleCancel() {
        loadProfilData();
        hideMessage();
    }

    /**
     * Retour au dashboard candidat
     */
    @FXML
    private void handleRetour() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/CandidatDashboardView.fxml")
            );
            BorderPane root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(
                getClass().getResource("/application/application.css").toExternalForm()
            );

            Stage stage = (Stage) txtTelephone.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Dashboard Candidat");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* =======================
       Méthodes utilitaires UI
       ======================= */

    private void showMessage(String message) {
        lblMessage.setText(message);
        lblMessage.setVisible(true);
        lblMessage.setStyle("-fx-text-fill: #2ECC71;");
    }

    private void hideMessage() {
        lblMessage.setVisible(false);
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Erreur");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}

