package controllers;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import models.*;
import service.*;
import utils.DataManager;

/**
 * Contrôleur du Forum.
 * Permet aux candidats et aux entreprises :
 * - de consulter les messages du forum
 * - de publier un message
 * - de revenir vers leur dashboard respectif
 */
public class ForumController {

    /* ===================== COMPOSANTS FXML ===================== */

    // Liste affichant tous les messages du forum
    @FXML private ListView<String> listMessages;

    // Zone de saisie du message
    @FXML private TextArea txtMessage;

    /* ===================== SERVICES ===================== */

    private ForumService forumService;
    private AuthService authService;

    /**
     * Méthode appelée automatiquement au chargement du FXML.
     * Initialise les services et charge les messages existants.
     */
    @FXML
    public void initialize() {

        // Récupération des services via le DataManager
        forumService = DataManager.getInstance().getForumService();
        authService = DataManager.getInstance().getAuthService();

        // Charger tous les messages du forum
        loadMessages();
    }

    /**
     * Charge et affiche tous les messages du forum
     * dans la ListView.
     */
    private void loadMessages() {

        // Nettoyer la liste avant de recharger
        listMessages.getItems().clear();

        // Parcourir tous les commentaires enregistrés
        for (Forum f : forumService.getAllCommentaires()) {

            // Identifier le type d'auteur (candidat ou entreprise)
            String type = f.isEstEtudiant() ? "👤 Candidat" : "🏢 Entreprise";

            // Formatage du message affiché
            String msg = String.format(
                "[%s] %s (%s):\n%s\n[%s]\n",
                type,
                f.getAuteur(),
                f.getEmailAuteur(),
                f.getMessage(),
                f.getDatePublication().toString()
            );

            // Ajouter le message à la liste
            listMessages.getItems().add(msg);
        }
    }

    /**
     * Publier un nouveau message dans le forum
     */
    @FXML
    private void handlePublier() {

        String msg = txtMessage.getText().trim();

        // Vérification : message non vide
        if (msg.isEmpty()) {
            showError("Le message ne peut pas être vide");
            return;
        }

        String auteur = "";
        String email = "";
        boolean estEtudiant = false;

        // Si un candidat est connecté
        if (authService.estCandidatConnecte()) {
            Candidat c = authService.getCandidatConnecte();
            auteur = c.getPrenom() + " " + c.getNom();
            email = c.getEmail();
            estEtudiant = true;

        // Si une entreprise est connectée
        } else if (authService.estEntrepriseConnectee()) {
            Entreprise e = authService.getEntrepriseConnectee();
            auteur = e.getNom();
            email = e.getEmail();
            estEtudiant = false;
        }

        // Appel du service pour ajouter le commentaire
        boolean success = forumService.ajouterCommentaire(
                auteur,
                email,
                msg,
                estEtudiant
        );

        if (success) {
            // Sauvegarder les données
            DataManager.getInstance().sauvegarder();

            // Réinitialiser le champ et rafraîchir la liste
            txtMessage.clear();
            loadMessages();

            showSuccess("Message publié avec succès !");
        }
    }

    /**
     * Rafraîchir manuellement les messages du forum
     */
    @FXML
    private void handleRefresh() {
        loadMessages();
    }

    /**
     * Retourner vers le dashboard approprié
     * (candidat ou entreprise selon l'utilisateur connecté)
     */
    @FXML
    private void handleRetour() {

        try {
            // Choix dynamique de la vue selon le type d'utilisateur connecté
            String fxml = authService.estCandidatConnecte()
                    ? "/views/CandidatDashboardView.fxml"
                    : "/views/EntrepriseDashboardView.fxml";

            String title = authService.estCandidatConnecte()
                    ? "Dashboard Candidat"
                    : "Dashboard Entreprise";

            FXMLLoader loader = new FXMLLoader(getClass().getResource(fxml));
            BorderPane root = loader.load();

            Scene scene = new Scene(root, 1000, 700);
            scene.getStylesheets().add(
                    getClass().getResource("/application/application.css").toExternalForm()
            );

            Stage stage = (Stage) listMessages.getScene().getWindow();
            stage.setScene(scene);
            stage.setTitle("HecRecruit - " + title);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    /* ===================== BOITES DE DIALOGUE ===================== */

    /**
     * Affiche un message de succès
     */
    private void showSuccess(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setContentText(msg);
        a.showAndWait();
    }

    /**
     * Affiche un message d'erreur
     */
    private void showError(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR);
        a.setContentText(msg);
        a.showAndWait();
    }
}
