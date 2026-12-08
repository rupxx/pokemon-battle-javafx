package player;

import battle.BattleWindow;
import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.Random;

public class creating_player extends Application {
    private final ObservableList<String> allPokemon = FXCollections.observableArrayList();
    private final ObservableList<String> teamPokemon = FXCollections.observableArrayList();
    private final ImageView spriteView = new ImageView();


    @Override
    public void start(Stage primaryStage) throws Exception {
        fetchPokemonNames();

        ListView<String> allListView = new ListView<>(allPokemon);
        ListView<String> teamListView = new ListView<>(teamPokemon);
        teamListView.setPrefWidth(150);


        allListView.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                int id = allPokemon.indexOf(newVal) + 1;
                String imageUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" + id + ".png";
                spriteView.setImage(new Image(imageUrl));
            }
        });

        MenuBar menuBar = new MenuBar();
        Menu fileMenu = new Menu("File");
        MenuItem loadTeamItem = new MenuItem("Load Saved Team");
        fileMenu.getItems().add(loadTeamItem);
        menuBar.getMenus().add(fileMenu);

        spriteView.setFitHeight(120);
        spriteView.setPreserveRatio(true);

        Button addButton = new Button("Add to Team");
        Button startBattleButton = new Button("Start Battle");
        startBattleButton.setVisible(false);
        Button removeButton = new Button("Remove from Team");
        removeButton.setVisible(false);

        addButton.setOnAction(e -> {
            String selected = allListView.getSelectionModel().getSelectedItem();
            if (selected != null && !teamPokemon.contains(selected) && teamPokemon.size() < 6) {
                teamPokemon.add(selected);
                removeButton.setVisible(true);
            }

            if (teamPokemon.size() == 6) {
                startBattleButton.setVisible(true);
            }

        });

        startBattleButton.setOnAction(e -> {
            if (teamPokemon == null || teamPokemon.isEmpty()) {
                System.out.println("Error: teamPokemon is null or empty in creating_player!");
                Alert alert = new Alert(Alert.AlertType.ERROR, "Your team is empty. Please add Pokémon to your team before starting the battle.");
                alert.showAndWait();
                return;
            }

            System.out.println("teamPokemon contents in creating_player: " + teamPokemon);



            int enemyId = new Random().nextInt(151) + 1;
            int enemyHP = 100;
            int currentIndex = 0;
            int playerHP = 100; // or whatever the default is


            BattleWindow battleWindow = new BattleWindow(teamPokemon, currentIndex, enemyId, enemyHP, playerHP);            int playerId = allPokemon.indexOf(teamPokemon.get(currentIndex)) + 1;
            battleWindow.setPlayerId(playerId);
            battleWindow.setPlayerHP(100);
            battleWindow.start(new Stage());
            primaryStage.close();
        });

        removeButton.setOnAction(e -> {
            String selected = teamListView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                teamPokemon.remove(selected);
                if (teamPokemon.isEmpty()) {
                    removeButton.setVisible(false);
                }
            }
            if (teamPokemon.size() < 6) {
                enableAddButton(addButton);
                startBattleButton.setVisible(false);
            }
        });

        loadTeamItem.setOnAction(e -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Open Saved Team");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
            File file = fileChooser.showOpenDialog(primaryStage);

            if (file != null) {
                try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
                    teamPokemon.clear();
                    String line;
                    while ((line = reader.readLine()) != null && teamPokemon.size() < 6) {
                        String capName = capitalize(line.trim());
                        if (allPokemon.contains(capName)) {
                            teamPokemon.add(capName);
                        }
                    }
                } catch (IOException ex) {
                    ex.printStackTrace();
                }
            }else {
                Alert alert = new Alert(Alert.AlertType.ERROR, "Failed to load team. Please try again.");
                alert.showAndWait();
            }

            if (teamPokemon.size() == 6) {
                dissableAddButton(addButton);
                removeButton.setVisible(true);
                startBattleButton.setVisible(true);
            } else {
                enableAddButton(addButton);
                removeButton.setVisible(!teamPokemon.isEmpty());
                startBattleButton.setVisible(teamPokemon.size() == 6);
            }
        });

        VBox middleBox = new VBox(10, spriteView, addButton, removeButton, startBattleButton);
        middleBox.setStyle("-fx-alignment: center;");
        middleBox.setPrefWidth(150);

        HBox layout = new HBox(20, allListView, middleBox, teamListView);
        layout.setStyle("-fx-alignment: center;");
        VBox root = new VBox(menuBar, layout);


        Scene scene = new Scene(root, 800, 400);
        primaryStage.setTitle("Pokemon Team Builder");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void dissableAddButton(Button addButton) {
        addButton.setDisable(true);
    }

    private void enableAddButton(Button addButton) {
        addButton.setDisable(false);
    }

    private void fetchPokemonNames() throws Exception {
        URL url = new   URL("https://pokeapi.co/api/v2/pokemon?limit=151");
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestMethod("GET");

        BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder json = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            json.append(line);
        }
        reader.close();
        conn.disconnect();

        String[] entries = json.toString().split("\\{\"name\":\"");
        for (int i = 1; i <= 151; i++) {
            String name = entries[i].split("\"")[0];
            allPokemon.add(capitalize(name));
        }
    }

    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
