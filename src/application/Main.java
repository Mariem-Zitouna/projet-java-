package application;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import utils.DataManager;

public class Main extends Application {
    
    @Override
    public void start(Stage primaryStage) {
        try {
            // Initialiser les données au démarrage
            DataManager.getInstance().initialiser();
            
            // Charger la vue d'accueil (WelcomeView)
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/views/WelcomeView.fxml"));
            VBox root = loader.load();
            
            Scene scene = new Scene(root, 700, 600);
            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
            
            primaryStage.setTitle("HecRecruit - Plateforme de Recrutement");
            primaryStage.setScene(scene);
            primaryStage.centerOnScreen();
            primaryStage.show();
            
        } catch(Exception e) {
            e.printStackTrace();
            System.out.println("Erreur au démarrage: " + e.getMessage());
        }
    }
    
    @Override
    public void stop() {
        // Sauvegarder les données avant de quitter
        DataManager.getInstance().sauvegarder();
        System.out.println("✅ Application fermée et données sauvegardées !");
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
