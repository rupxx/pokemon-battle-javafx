package battle;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import player.creating_player;

import java.io.File;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.PrintWriter;

public class gameOverStage {
    private Stage battleWindowStage;

    public gameOverStage(Stage battleWindowStage) {
        this.battleWindowStage = battleWindowStage;
    }

    public void start(Stage stage) {
        Stage gameOverStage = new Stage();
        gameOverStage.setTitle("Game Over");
        VBox layout = new VBox(20);
        layout.setAlignment(Pos.CENTER);
        Label gameOverLabel = new Label("Game Over! You have been defeated.");
        gameOverLabel.setStyle("-fx-font-size: 20px; -fx-text-fill: red;");
        Button restartButton = new Button("Restart Game");
        Button exitButton = new Button("Exit Game");
        Button saveButton = new Button("Save Team");


        saveButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Team");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            fileChooser.setInitialFileName("saved_team.csv");

            File file = fileChooser.showSaveDialog(stage);
            if (file != null) {
                try (PrintWriter writer = new PrintWriter(file)) {
                    for (String pokemon : BattleWindow.getLastUsedTeam()) {
                        writer.println(pokemon);
                    }
                } catch (FileNotFoundException ex) {
                    throw new RuntimeException(ex);
                }
            }

        });Button saveTeamButton = new Button("Save Team");

        saveTeamButton.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Your Team");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            fileChooser.setInitialFileName("my_team.csv");

            File file = fileChooser.showSaveDialog(stage);
            if (file != null) {
                try (PrintWriter writer = new PrintWriter(file)) {
                    for (String pokemon : BattleWindow.getLastUsedTeam()) {  // Assuming you expose the team
                        writer.println(pokemon);
                    }
                    Alert alert = new Alert(Alert.AlertType.INFORMATION, "Team saved successfully!");
                    alert.showAndWait();
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }
        });



        restartButton.setOnAction(e -> {
            gameOverStage.close();
            if (battleWindowStage != null) {
                battleWindowStage.close(); // Close the BattleWindow
            }

            creating_player creatingPlayerScreen = new creating_player();
            try {
                creatingPlayerScreen.start(new Stage());
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        exitButton.setOnAction(e -> Platform.exit());

        layout.getChildren().addAll(gameOverLabel, saveTeamButton, restartButton, exitButton);
        Scene scene = new Scene(layout, 300, 200);
        gameOverStage.setScene(scene);
        gameOverStage.show();
    }
}