package controllers;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import service.*;
import utils.DataManager;
import models.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Contrôleur JavaFX pour la création d'une nouvelle offre par une entreprise.
 * Gère le formulaire, les champs dynamiques selon le type d'offre,
 * la validation des champs, l'appel au service de création, et la navigation.
 */
public class CreerOffreController {

    /* ===================== COMPOSANTS FXML DU FORMULAIRE ===================== */

    @FXML private TextField txtTitre;                  // Champ pour le titre de l'offre
    @FXML private ComboBox<String> comboType;          // ComboBox pour le type d'offre
    @FXML private TextArea txtDescription;             // Zone de texte pour la description

    @FXML private VBox containerSpecific;              // Conteneur des champs spécifiques (visible selon le type)
    @FXML private Label lblField1;                     // Label du champ spécifique 1
    @FXML private TextField txtField1;                 // Champ spécifique 1
    @FXML private Label lblField2;                     // Label du champ spécifique 2
    @FXML private TextField txtField2;                 // Champ spécifique 2

    @FXML private Label lblError;                      // Label pour afficher les messages d'erreur

    /* ===================== SERVICES ET DONNÉES ===================== */

    private AuthService authService;
    private OffreService offreService;
    private Entreprise entrepriseConnectee;

    /**
     * Méthode appelée automatiquement au chargement du FXML.
     * Initialise les services, récupère l’entreprise connectée, 
     * configure la ComboBox et cache les champs spécifiques au début.
     */
    @FXML
    public void initialize() {
        authService = DataManager.getInstance().getAuthService();
        offreService = DataManager.getInstance().getOffreService();
        entrepriseConnectee = authService.getEntrepriseConnectee();

        // Remplir la liste des types d'offres
        comboType.setItems(FXCollections.observableArrayList(
            "Stage",
            "Alternance",
            "Projet Fin d'Etudes"
        ));

        // Listener : à chaque changement de type, on affiche les champs spécifiques adaptés
        comboType.valueProperty().addListener((obs, oldVal, newVal) -> updateSpecificFields(newVal));

        // Cacher les champs spécifiques au début
        containerSpecific.setVisible(false);
        containerSpecific.setManaged(false);
    }

    /**
     * Affiche les bons labels et placeholders selon le type choisi.
     */
    private void updateSpecificFields(String type) {
        if (type == null) {
            // Aucun type sélectionné → on cache les champs spécifiques
            containerSpecific.setVisible(false);
            containerSpecific.setManaged(false);
            return;
        }

        // Afficher les champs spécifiques
        containerSpecific.setVisible(true);
        containerSpecific.setManaged(true);

        // Adapter les labels et placeholders selon le type
        switch (type) {
            case "Stage":
                lblField1.setText("Domaine *");
                txtField1.setPromptText("Ex: Informatique");
                lblField2.setText("Durée (mois) *");
                txtField2.setPromptText("Ex: 3");
                break;
            case "Alternance":
                lblField1.setText("Rythme *");
                txtField1.setPromptText("Ex: 3 jours/2 jours");
                lblField2.setText("Durée (mois) *");
                txtField2.setPromptText("Ex: 12");
                break;
            case "Projet Fin d'Etudes":
                lblField1.setText("Sujet *");
                txtField1.setPromptText("Ex: Développement application mobile");
                lblField2.setText("Technologies *");
                txtField2.setPromptText("Ex: React Native, Node.js");
                break;
        }
    }

    /**
     * Lors du clic sur "Publier" :
     * - Valide les champs
     * - Crée l'offre via OffreService
     * - Sauvegarde et affiche message
     */
    @FXML
    private void handlePublier() {

        // Lecture des champs généraux
        String titre = txtTitre.getText().trim();
        String type = comboType.getValue();
        String description = txtDescription.getText().trim();

        // Validation de base
        if (titre.isEmpty() || type == null || description.isEmpty()) {
            showError("Veuillez remplir tous les champs obligatoires");
            return;
        }

        // Lecture des champs spécifiques
        String field1 = txtField1.getText().trim();
        String field2 = txtField2.getText().trim();

        if (field1.isEmpty() || field2.isEmpty()) {
            showError("Veuillez remplir tous les champs spécifiques");
            return;
        }

        // Création de la map contenant les infos supplémentaires
        Map<String, String> infosSuppl = new HashMap<>();

        switch (type) {
            case "Stage":
                infosSuppl.put("domaine", field1);
                try {
                    int duree = Integer.parseInt(field2);
                    if (duree <= 0) throw new NumberFormatException();
                    infosSuppl.put("duree", field2);
                } catch (NumberFormatException e) {
                    showError("La durée doit être un nombre positif");
                    return;
                }
                break;
            case "Alternance":
                infosSuppl.put("rythme", field1);
                try {
                    int duree = Integer.parseInt(field2);
                    if (duree <= 0) throw new NumberFormatException();
                    infosSuppl.put("duree", field2);
                } catch (NumberFormatException e) {
                    showError("La durée doit être un nombre positif");
                    return;
                }
                break;
            case "Projet Fin d'Etudes":
                infosSuppl.put("sujet", field1);
                infosSuppl.put("technologies", field2);
                break;
        }

        // Appel du service métier pour créer l'offre
        boolean success = offreService.creerOffre(
                titre,
                description,
                type.toLowerCase(), // stocké en minuscule
                entrepriseConnectee,
                infosSuppl
        );

        if (success) {
            DataManager.getInstance().sauvegarder();
            showSuccessAndReturn("Offre créée avec succès !");
        } else {
            showError("Erreur lors de la création de l'offre");
        }
    }

    /**
     * Réinitialise tous les champs du formulaire
     */
    @FXML
    private void handleReset() {
        txtTitre.clear();
        comboType.setValue(null);
        txtDescription.clear();
        txtField1.clear();
        txtField2.clear();
        lblError.setVisible(false);
    }

    /**
     * Retour à la page des offres
     */
    @FXML
    private void handleRetour() {
        navigateToOffres();
    }

    /**
     * Affiche la vue "MesOffresView"
     */
    private void navigateToOffres() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/MesOffresView.fxml"));
            BorderPane root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(getClass().getResource("/application/application.css").toExternalForm());

            Stage stage = (Stage) txtTitre.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - Mes offres");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /**
     * Affiche un message d'erreur dans le label rouge en bas
     */
    private void showError(String message) {
        lblError.setText(message);
        lblError.setVisible(true);
    }

    /**
     * Affiche une alerte de succès, puis retourne à la liste des offres
     */
    private void showSuccessAndReturn(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Succès");
        alert.setContentText(message);
        alert.showAndWait();
        navigateToOffres();
    }
}
