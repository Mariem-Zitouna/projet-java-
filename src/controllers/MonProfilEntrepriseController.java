package controllers;

// Imports JavaFX
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;

// Imports métier
import models.*;
import service.*;
import utils.DataManager;

// Collections
import java.util.HashMap;
import java.util.Map;

/**
 * Controller du profil entreprise
 * Permet à l'entreprise connectée de :
 *  - consulter ses informations
 *  - modifier son secteur, adresse et téléphone
 *  - sauvegarder les modifications
 */
public class MonProfilEntrepriseController {

    /* ==========================
       Champs liés à l'interface
       ========================== */

    @FXML private Label lblNom;        // Nom de l'entreprise (non modifiable)
    @FXML private Label lblEmail;      // Email de l'entreprise (non modifiable)
    @FXML private Label lblMessage;    // Message de confirmation

    @FXML private TextField txtSecteur;    // Secteur d'activité
    @FXML private TextField txtAdresse;    // Adresse de l'entreprise
    @FXML private TextField txtTelephone;  // Téléphone de contact

    /* ==========================
       Données métier & services
       ========================== */

    private Entreprise entreprise;                 // Entreprise connectée
    private EntrepriseService entrepriseService;   // Service métier entreprise

    /**
     * Méthode appelée automatiquement au chargement du FXML
     */
    @FXML
    public void initialize() {

        // Récupération de l'entreprise connectée via l'AuthService
        entreprise = DataManager
                        .getInstance()
                        .getAuthService()
                        .getEntrepriseConnectee();

        // Récupération du service entreprise
        entrepriseService = DataManager.getInstance().getEntrepriseService();

        // Chargement des données dans l'interface
        if (entreprise != null) {
            loadData();
        }
    }

    /**
     * Charge les informations de l'entreprise dans les champs
     * → Synchronisation modèle → vue
     */
    private void loadData() {
        lblNom.setText(entreprise.getNom());
        lblEmail.setText(entreprise.getEmail());
        txtSecteur.setText(entreprise.getSecteur());
        txtAdresse.setText(entreprise.getAdresse());
        txtTelephone.setText(entreprise.getTelephone());
    }

    /**
     * Sauvegarde les modifications du profil entreprise
     */
    @FXML
    private void handleSave() {

        // Map contenant les nouvelles valeurs à modifier
        Map<String, String> infos = new HashMap<>();
        infos.put("secteur", txtSecteur.getText().trim());
        infos.put("adresse", txtAdresse.getText().trim());
        infos.put("telephone", txtTelephone.getText().trim());

        // Appel du service métier pour mise à jour
        if (entrepriseService.modifierProfil(entreprise, infos)) {

            // Sauvegarde persistante
            DataManager.getInstance().sauvegarder();

            // Message de confirmation utilisateur
            lblMessage.setText("Profil mis à jour avec succès !");
            lblMessage.setVisible(true);
        }
    }

    /**
     * Annule les modifications et recharge les données initiales
     */
    @FXML
    private void handleCancel() {
        loadData();                 // Rechargement depuis le modèle
        lblMessage.setVisible(false);
    }

    /**
     * Retour vers le dashboard entreprise
     */
    @FXML
    private void handleRetour() {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/views/EntrepriseDashboardView.fxml")
            );
            BorderPane root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(
                getClass().getResource("/application/application.css").toExternalForm()
            );

            Stage stage = (Stage) txtSecteur.getScene().getWindow();
            stage.setScene(scene);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
