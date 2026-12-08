package battle;

import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

import java.util.Map;



public class BattleWindow {

    private int playerId;
    private int playerHP;
    private int enemyId;
    private int enemyHP;

    private Label battleText;


    private Label playerNameLabel = new Label("Loading...");
    private Label enemyNameLabel = new Label("Loading...");
    private ImageView playerImageView = new ImageView();
    private ImageView enemyImageView = new ImageView();
    private VBox moveButtonsBox = new VBox(5);
    private Button backBtn = new Button("BACK");

    private Button fightBtn;

    private Button switchBtn;

    private List<Move> enemyMoves = new java.util.ArrayList<>();

    private List<String> playerTeam;

    private Map<String, Integer> teamHPMap = new java.util.HashMap<>();

    public static List<String> lastUsedTeam;

    public BattleWindow(ObservableList<String> teamPokemon, int currentIndex, int enemyId, int enemyHP, int playerHP) {
        if (teamPokemon == null || teamPokemon.isEmpty()) {
            System.out.println("Error: teamPokemon is null or empty in BattleWindow constructor!");
        } else {
            System.out.println("teamPokemon contents in BattleWindow: " + teamPokemon);
        }

        this.playerTeam = teamPokemon;
        this.currentIndex = currentIndex;
        this.enemyId = enemyId;
        this.enemyHP = enemyHP;
        this.playerHP = playerHP;

        lastUsedTeam = teamPokemon; // Store the last used team
    }

    public static List<String> getLastUsedTeam() {
        return lastUsedTeam;
    }

    private Rectangle playerHealthBar;
    private Rectangle enemyHealthBar;

    private String selectedPokemon;

    private int currentIndex;

    private List<Move> moves;
    private Stage stage;

    private int defeatedCount = 0;
    private Label defeatedCounterLabel = new Label("Defeated: 0");


    public void setPlayerId(int playerId) {
        this.playerId = playerId;
    }

    public void setPlayerHP(int playerHP) {
        this.playerHP = playerHP;
    }

    public void start(Stage stage) {
        this.stage = stage;
        // Background
        Image bgImage = new Image("file:src/ressources/img/images.jpg"); // Make sure this path is correct
        BackgroundSize backgroundSize = new BackgroundSize(1, 1, true, true, false, false);
        BackgroundImage bg = new BackgroundImage(bgImage, BackgroundRepeat.NO_REPEAT, BackgroundRepeat.NO_REPEAT, BackgroundPosition.CENTER, backgroundSize);
        StackPane root = new StackPane();
        root.setBackground(new Background(bg));

        // Position player Pokémon (bottom left patch)
        playerImageView.setFitHeight(170);
        playerImageView.setPreserveRatio(true);
        HBox playerHPRow = healthBar(true); // Create the player's health bar
        playerHPRow.setTranslateX(320); // Move the HP bar to the right
        playerHPRow.setTranslateY(0);
        VBox playerBox = new VBox(5, playerNameLabel, playerHPRow, playerImageView); // Add it to the player's box
        playerBox.setAlignment(Pos.CENTER);
        playerBox.setTranslateX(-200);
        playerBox.setTranslateY(130);

        // Position enemy Pokémon (top right patch)
        enemyImageView.setFitHeight(155);
        enemyImageView.setPreserveRatio(true);
        HBox enemyHPRow = healthBar(false); // Create the player's health bar
        enemyHPRow.setTranslateX(320); // Move the HP bar to the right
        enemyHPRow.setTranslateY(0);
        VBox enemyBox = new VBox(5, enemyNameLabel, enemyHPRow, enemyImageView);
        enemyBox.setAlignment(Pos.CENTER);
        enemyBox.setTranslateX(175);
        enemyBox.setTranslateY(-70);

        // Bottom bar
        battleText = new Label("What will you do?");
        battleText.setStyle("-fx-font-size: 15px; -fx-padding: 10px;");
        fightBtn = new Button("FIGHT");
        fightBtn.setStyle("-fx-padding: 5px;");
        switchBtn = new Button("SWITCH");
        switchBtn.setStyle("-fx-padding: 5px;");

        fightBtn.setOnAction(e -> showMoveButtons());
        switchBtn.setOnAction(e -> {
            if (selectedPokemon != null && !selectedPokemon.equalsIgnoreCase(playerTeam.get(currentIndex))) {

                switchPokemon(selectedPokemon);
            }
            disableFightButton(false);
        });
        backBtn.setOnAction(e -> {
            moveButtonsBox.getChildren().clear();
            moveButtonsBox.setVisible(false);
            backBtn.setVisible(false);
        });
        backBtn.setVisible(false);

        HBox menuButtons = new HBox(10, fightBtn, switchBtn);
        menuButtons.setAlignment(Pos.CENTER);

        VBox bottomBox = new VBox(10, battleText, moveButtonsBox, backBtn, menuButtons);
        bottomBox.setMinHeight(140);

        // Pokémon list on the right
        ListView<String> teamList = new ListView<>();
        teamList.getItems().addAll(playerTeam);
        teamList.setMaxWidth(120);
        teamList.setMinWidth(120);
        teamList.setPrefHeight(220);
        teamList.setTranslateX(340);
        teamList.setTranslateY(0);


        teamList.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                int hp = teamHPMap.getOrDefault(newVal, 100); // Replace `teamHPMap` with your actual HP tracking map
                if (hp > 0) {
                    if (!newVal.equalsIgnoreCase(playerTeam.get(currentIndex))) {
                        selectedPokemon = newVal;
                        battleText.setText("Selected " + capitalize(newVal) + ". Ready to switch!");
                        disableSwitchButton(false); // Enable the switch button
                    } else {
                        battleText.setText("You cannot switch to the current Pokémon.");
                        disableSwitchButton(true); // Disable the switch button
                    }
                } else {
                    battleText.setText(capitalize(newVal) + " has fainted and cannot be selected.");
                    selectedPokemon = null;
                    disableSwitchButton(true); // Disable the switch button
                }
            }
        });

        System.out.println("Player HP bar: " + playerHealthBar);
        System.out.println("Enemy HP bar: " + enemyHealthBar);
        System.out.println("Player HP label: " + playerHealthBar.getUserData());
        System.out.println("Enemy HP label: " + enemyHealthBar.getUserData());

// Add teamList instead of VBox
        root.getChildren().addAll(playerBox, enemyBox, teamList);

        defeatedCounterLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: black;");
        defeatedCounterLabel.setTranslateX(-260);
        defeatedCounterLabel.setTranslateY(-150);
        root.getChildren().add(defeatedCounterLabel);


        BorderPane finalLayout = new BorderPane();
        finalLayout.setCenter(root);
        finalLayout.setBottom(bottomBox);

        Scene scene = new Scene(finalLayout, 800, 600);
        stage.setScene(scene);
        stage.setTitle("Battle!");
        stage.show();

        // Load Pokémon in background
        new Thread(() -> {
            try {
                String playerName = playerTeam.get(currentIndex).toLowerCase();
                int actualPlayerId = fetchPokemonIdByName(playerName);
                playerId = actualPlayerId;

                String playerFetchedName = fetchPokemonName(playerId);
                String enemyFetchedName = fetchPokemonName(enemyId);
                List<Move> fetchedMoves = fetchPokemonMoves(playerId);

                String playerSprite = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/back/" + playerId + ".png";
                String enemySprite = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" + enemyId + ".png";

                Platform.runLater(() -> {
                    playerNameLabel.setText(capitalize(playerFetchedName));
                    enemyNameLabel.setText(capitalize(enemyFetchedName));
                    moves = fetchedMoves;
                    enemyMoves = fetchPokemonMoves(enemyId);

                    playerImageView.setImage(new Image(playerSprite));
                    enemyImageView.setImage(new Image(enemySprite));

                    updateHealthBar(playerHP, playerHealthBar);
                    updateHealthBar(enemyHP, enemyHealthBar);
                    playerHealthBar.setVisible(true);
                    enemyHealthBar.setVisible(true);


                    if (enemyMoves == null || enemyMoves.isEmpty()) {
                        if (moves.isEmpty()) {
                            System.out.println("No moves found for enemyId: " + enemyId + ". Using default moves.");
                            enemyMoves = List.of(
                                    new Move("Tackle", 40),
                                    new Move("Scratch", 40),
                                    new Move("Fire Punch", 80),
                                    new Move("String Shot", 0)
                            );
                        }
                    }
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();


    }

    private void switchPokemon(String name) {
        int newIndex = playerTeam.indexOf(name);
        if (newIndex == -1 || newIndex == currentIndex) return;

        // Save current Pokémon's HP
        teamHPMap.put(playerTeam.get(currentIndex), playerHP);

        currentIndex = newIndex;
        String playerName = name.toLowerCase();

        new Thread(() -> {
            try {
                int newId = fetchPokemonIdByName(playerName);
                String newFetchedName = fetchPokemonName(newId);
                List<Move> newMoves = fetchPokemonMoves(newId);
                String newSpriteUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/back/" + newId + ".png";

                Platform.runLater(() -> {
                    playerId = newId;
                    moves = newMoves;

                    // Restore Pokémon's HP from map or default to 100
                    playerHP = teamHPMap.getOrDefault(name, 100);

                    playerNameLabel.setText(capitalize(newFetchedName));
                    playerImageView.setImage(new Image(newSpriteUrl));
                    updateHealthBar(playerHP, playerHealthBar);

                    moveButtonsBox.getChildren().clear();
                    moveButtonsBox.setVisible(false);
                    backBtn.setVisible(false);
                    enemyAttack();
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
        battleText.setText("Switched to " + capitalize(name) + ". Choose a move!");

    }

    private void showMoveButtons() {
        moveButtonsBox.getChildren().clear();
        moveButtonsBox.setVisible(true);
        backBtn.setVisible(true);

        HBox row = new HBox(10);
        for (Move move : moves) {
            Button moveBtn = new Button(move.getName() + " (" + move.getPower() + ")");
            moveBtn.setPrefWidth(120);
            moveBtn.setOnAction(e -> {
                System.out.println("Used move: " + move.getName());
                applyDamage(true, move.getPower());
            });
            row.getChildren().add(moveBtn);
        }
        moveButtonsBox.getChildren().add(row);
        row.setAlignment(Pos.CENTER);
    }

    private void disableMoves(boolean disable) {
        moveButtonsBox.setDisable(disable);
    }

    private HBox healthBar(boolean isPlayer) {
        Rectangle hpBar = new Rectangle(100, 10, Color.LIMEGREEN);
        hpBar.setArcHeight(5);
        hpBar.setArcWidth(5);

        Label hpLabel = new Label("100/100");
        hpLabel.setStyle("-fx-font-size: 10px; -fx-text-fill: black;");

        HBox box = new HBox(5, hpLabel, hpBar);
        box.setAlignment(Pos.CENTER_LEFT);

        if (isPlayer) {
            playerHealthBar = hpBar;
            playerHealthBar.setUserData(hpLabel);
        } else {
            enemyHealthBar = hpBar;
            enemyHealthBar.setUserData(hpLabel);
        }

        return box;
    }

    private void applyDamage(boolean toEnemy, int movePower) {
        int damage = (int) (movePower * 0.5 + Math.random() * 5);

        if (toEnemy) {
            disableMoves(true);
            enemyHP = Math.max(0, enemyHP - damage);
            updateHealthBar(enemyHP, enemyHealthBar);
            battleText.setText("You used " + moves.get(0).getName() + "! It dealt " + damage + " damage.");
            System.out.println("Enemy HP: " + enemyHP);
            System.out.println("Player HP: " + playerHP);
            if (enemyHP <= 0) {
                battleText.setText("Enemy Pokémon fainted!");
                healPlayer(20);
                loadNewEnemy();
                defeatedCount++;
                defeatedCounterLabel.setText("Defeated: " + defeatedCount);
                disableMoves(false);
            } else {
                new Thread(() -> {
                    try {
                        Thread.sleep(1000);
                        Platform.runLater(() -> {
                            enemyAttack();
                            disableMoves(false);
                        });
                    } catch (InterruptedException ignored) {}
                }).start();
            }
        } else {
            playerHP = Math.max(0, playerHP - damage);
            updateHealthBar(playerHP, playerHealthBar); // Update player's health bar
            battleText.setText("Enemy used " + enemyMoves.get(0).getName() + "! It dealt " + damage + " damage.");
            System.out.println("Enemy HP: " + enemyHP);
            System.out.println("Player HP: " + playerHP);

            if (playerHP == 0) {
                playerNameLabel.setText("");
                playerImageView.setImage(null);
                battleText.setText(capitalize(playerTeam.get(currentIndex)) + " fainted! Choose another Pokémon.");
                moveButtonsBox.setVisible(false);
                backBtn.setVisible(false);
                disableFightButton(true);

                boolean anyAlive = playerTeam.stream()
                        .anyMatch(p -> !p.equalsIgnoreCase(playerTeam.get(currentIndex)) && teamHPMap.getOrDefault(p, 100) > 0);

                if (!anyAlive) {
                    battleText.setText("All your Pokémon have fainted!");
                    disableSwitchButton(true);
                    gameOverStage gameOverStage = new gameOverStage(stage);
                    gameOverStage.start(new Stage());
                    new Thread(() -> {
                        try {
                            Thread.sleep(4000); // Buffer time before closing
                            Platform.runLater(() -> {
                                stage.close();
                            });
                        } catch (InterruptedException ignored) {}
                    }).start();
                }
            }
        }


    }


    private void healPlayer(int percent) {
        int healAmount = (int) (100 * percent / 100.0);
        playerHP = Math.min(100, playerHP + healAmount);
        updateHealthBar(playerHP, playerHealthBar);
    }
    private void loadNewEnemy() {
        new Thread(() -> {
            try {
                int newEnemyId = (int) (Math.random() * 151) + 1;
                String enemyName = fetchPokemonName(newEnemyId);
                enemyMoves = fetchPokemonMoves(newEnemyId);
                String enemySprite = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/" + newEnemyId + ".png";

                Platform.runLater(() -> {
                    enemyId = newEnemyId;
                    enemyHP = 100;
                    enemyNameLabel.setText(capitalize(enemyName));
                    enemyImageView.setImage(new Image(enemySprite));
                    updateHealthBar(enemyHP, enemyHealthBar);
                    battleText.setText("A wild " + capitalize(enemyName) + " appeared!");
                });
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }


    private void enemyAttack() {
        if (enemyMoves == null || enemyMoves.isEmpty()) return;
        int moveIndex = (int) (Math.random() * enemyMoves.size());
        Move enemyMove = enemyMoves.get(moveIndex);
        int damage = (int) (enemyMove.getPower() * 0.5 + Math.random() * 5);
        battleText.setText("Enemy used " + enemyMove.getName() + "! It dealt " + damage + " damage.");
        applyDamage(false, damage);
    }

    private void disableFightButton(boolean disable) {
        fightBtn.setDisable(disable);
    }

    private void disableSwitchButton(boolean disable) {
        switchBtn.setDisable(disable);
    }

    private void updateHealthBar(int hp, Rectangle bar) {
        double percent = Math.max(hp, 0) / 100.0;
        bar.setWidth(100 * percent);
        bar.setFill(percent > 0.5 ? Color.LIMEGREEN : percent > 0.2 ? Color.GOLD : Color.RED);

        // Update the HP label
        if (bar.getUserData() instanceof Label label) {
            label.setText(hp + "/100");
        }
    }




    private String fetchPokemonName(int id) {
        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + id);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
            reader.close();

            String jsonString = json.toString();
            int speciesStart = jsonString.indexOf("\"species\":{\"name\":\"") + 19;
            int speciesEnd = jsonString.indexOf("\"", speciesStart);
            return jsonString.substring(speciesStart, speciesEnd);

        } catch (Exception e) {
            e.printStackTrace();
            return "Unknown";
        }
    }

    private int fetchPokemonIdByName(String name) {
        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + name.toLowerCase());
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
            reader.close();

            String jsonString = json.toString();
            int idStart = jsonString.indexOf("\"id\":") + 5;
            int idEnd = jsonString.indexOf(",", idStart);
            return Integer.parseInt(jsonString.substring(idStart, idEnd));

        } catch (Exception e) {
            e.printStackTrace();
            return 1;
        }
    }

    private List<Move> fetchPokemonMoves(int id) {
        List<Move> moves = new java.util.ArrayList<>();

        try {
            URL url = new URL("https://pokeapi.co/api/v2/pokemon/" + id);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
            reader.close();

            String jsonString = json.toString();
            int index = 0;
            while (moves.size() < 4 && (index = jsonString.indexOf("\"move\":", index)) != -1) {
                int nameStart = jsonString.indexOf("\"name\":\"", index) + 8;
                int nameEnd = jsonString.indexOf("\"", nameStart);
                if (nameStart > 7 && nameEnd > nameStart) {
                    String rawMoveName = jsonString.substring(nameStart, nameEnd);
                    String cleaned = rawMoveName.replace("-", " ");
                    int power = fetchMovePower(rawMoveName);
                    moves.add(new Move(capitalize(cleaned), power));
                }
                index = nameEnd;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
        if (moves.isEmpty()) {
            System.out.println("No moves found for enemyId: " + id + ". Using default moves.");
            return List.of(new Move("Tackle", 40), new Move("Scratch", 40), new Move("Fire punch", 80), new Move("String shot", 0));
        }
        return moves;
    }

    private int fetchMovePower(String moveName) {
        try {
            URL url = new URL("https://pokeapi.co/api/v2/move/" + moveName);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");

            BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
            StringBuilder json = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                json.append(line);
            }
            reader.close();

            String jsonString = json.toString();
            int powerIndex = jsonString.indexOf("\"power\":") + 8;
            int end = jsonString.indexOf(",", powerIndex);
            String powerStr = jsonString.substring(powerIndex, end).trim();
            return powerStr.equals("null") ? 0 : Integer.parseInt(powerStr);

        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
    }

    private String capitalize(String s) {
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }





    //NOTE TO SELF DISABLE BUTTON UNTIL ENEMY DOES ITS MOVE OR ATLEAST ADD A COOL DOWN TIME







}
