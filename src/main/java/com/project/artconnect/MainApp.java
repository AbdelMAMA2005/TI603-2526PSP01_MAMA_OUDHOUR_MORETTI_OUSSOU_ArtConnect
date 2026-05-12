package com.project.artconnect;

import java.sql.Connection;

import com.project.artconnect.config.DatabaseConfig;
import com.project.artconnect.util.ConnectionManager;
import com.project.artconnect.util.ServiceProvider;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Main entry point for the ArtConnect application.
 * Performs database connection diagnostics before starting the UI.
 */
public class MainApp extends Application {

    // ✅ Déplacer les constantes ici (niveau classe)
    private static final String RESET = "\u001B[0m";
    private static final String CYAN = "\u001B[36m";
    private static final String PURPLE = "\u001B[35m";
    private static final String BOLD = "\u001B[1m";

    @Override
    public void start(Stage stage) throws Exception {

        System.out.println(CYAN + BOLD +
                "\n╔════════════════════════════════════════════════════════╗");
        System.out.println("║" + PURPLE + "        ✨ ArtConnect Pro - Application Starting ✨        " + CYAN + "║");
        System.out.println("╚════════════════════════════════════════════════════════╝"
                + RESET + "\n");

        // Check database connection
        performDatabaseCheck();

        System.out.println("\n✅ Loading application UI...\n");

        // Load login UI first
        FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/com/project/artconnect/ui/LoginView.fxml")
        );

        Scene scene = new Scene(loader.load(), 600, 400);
        scene.getStylesheets().add(
                getClass().getResource("/com/project/artconnect/ui/style.css").toExternalForm()
        );

        stage.setTitle("ArtConnect Pro - Connexion");
        stage.setScene(scene);
        stage.show();
    }

    /**
     * Performs database connection diagnostics to identify issues
     */
    private void performDatabaseCheck() {
        System.out.println("📋 DATABASE DIAGNOSTICS:");
        System.out.println("─".repeat(56));

        // Display current configuration
        System.out.println("Configuration Summary:");
        DatabaseConfig.printConfiguration();
        System.out.println();

        // Test connection
        System.out.println("Testing database connection...");
        try {
            Connection conn = ConnectionManager.getConnection();
            if (conn != null) {
                System.out.println("✅ Database connection SUCCESS");

                try {
                    int count = ServiceProvider.getArtistService().getAllArtists().size();
                    System.out.println("✅ Data query SUCCESS - Retrieved " + count + " artists from database");

                    if (count == 0) {
                        System.out.println("⚠️ WARNING: No artists found in database!");
                        System.out.println("   → Execute: mysql -u root -p Art_connect < SQL/Insert.sql");
                    }
                } catch (Exception e) {
                    System.out.println("❌ Data query FAILED: " + e.getMessage());
                }

                conn.close();
            } else {
                System.out.println("❌ Database connection FAILED - returned null");
            }
        } catch (Exception e) {
            System.out.println("❌ Database connection FAILED");
            System.out.println("   Error: " + e.getMessage());
            System.out.println();
            System.out.println("TROUBLESHOOTING:");
            System.out.println("  1. Verify all parameters in DatabaseConfig.java");
            System.out.println("  2. Check that MySQL is running");
            System.out.println("  3. Verify database exists: mysql -u root -p Art_connect");
            System.out.println("  4. Load sample data: mysql -u root -p Art_connect < SQL/Insert.sql");
        }

        System.out.println("─".repeat(56));
    }

    public static void main(String[] args) {
        launch(args);
    }
}