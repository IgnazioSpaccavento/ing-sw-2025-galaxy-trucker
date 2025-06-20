package org.example.View.GUI;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.View.ViewController;

import java.beans.PropertyChangeEvent;
import java.util.*;
import java.util.concurrent.CompletableFuture;

public class GUIController implements ViewController {

    @FXML private VBox serverIpVBox;
    @FXML private TextField serverIpField;
    @FXML private VBox createGameBox;
    @FXML private TextField gameNameField;
    @FXML private TextField nicknameField;
    @FXML private VBox joinGameBox;
    @FXML private ComboBox<String> availableGamesCombo;
    @FXML private VBox gameDetailsBox;
    @FXML private Label gameDetailsLabel;
    @FXML private TextField joinNicknameField;
    @FXML private Label statusLabel;
    @FXML private HBox modeSelectionBox;

    @FXML private VBox genericInputBox;
    @FXML private Label inputPromptLabel;
    @FXML private TextField inputTextField;
    @FXML private ComboBox<String> inputOptionsComboBox;

    @FXML private HBox numPlayersButtonsBox;
    @FXML private Button numPlayers2Button;
    @FXML private Button numPlayers3Button;
    @FXML private Button numPlayers4Button;
    @FXML private HBox createColorButtonsBox;
    @FXML private HBox joinColorButtonsBox;

    @FXML private VBox selectNicknameBox;
    @FXML private Label selectNicknamePromptLabel;
    @FXML private TextField selectNicknameField;

    @FXML private VBox selectGameNameInputBox;
    @FXML private Label selectGameNameInputPromptLabel;
    @FXML private TextField selectGameNameTextField;
    @FXML private ComboBox<String> selectGameNameComboBox;

    @FXML private VBox selectLevelBox;
    @FXML private Label selectLevelPromptLabel;
    @FXML private HBox selectLevelButtonsBox;
    @FXML private Button level1Button;
    @FXML private Button level2Button;

    @FXML private VBox selectPlayersNumberBox;
    @FXML private Label selectPlayersNumberPromptLabel;
    @FXML private HBox selectPlayersNumberButtonsBox;
    @FXML private Button players2Button;
    @FXML private Button players3Button;
    @FXML private Button players4Button;

    @FXML private VBox selectColorBox;
    @FXML private Label selectColorPromptLabel;
    @FXML private HBox selectColorButtonsBox;

    @FXML private Label welcomeLabel;
    @FXML private VBox gameCreatedBox;
    @FXML private Label gameCreatedLabel;
    @FXML private Button startGameButton;
    @FXML private Label playersWaitingLabel;

    @FXML private VBox gameCommandBox;

    @FXML private ScrollPane shipTilesScrollPane;
    @FXML private GridPane shipTilesGridPane;
    @FXML private Label shipInfoLabel;
    @FXML private Button finishBuildingButton;
    @FXML private Button resetShipButton;
    @FXML private Button backToLobbyButton;
    @FXML private Label buildingStatusLabel;
    @FXML private Label selectedTileLabel;
    @FXML private Label componentsCountLabel;

    private Stage stage;
    private CompletableFuture<String> userInputFuture;
    private CompletableFuture<Integer> intInputFuture;
    private CompletableFuture<Integer> selectOptionFuture;
    private CompletableFuture<Integer> gameModeSelectionFuture;

    private Integer selectedNumPlayers;
    private String selectedCreateColor;
    private String selectedJoinColor;
    private Integer selectedLevelInput;
    private Integer selectedPlayersNumberInput;
    private String selectedGeneralColorInput;
    private List<String> currentSelectColorOptions;

    private List<Region> allMainContentPanes;
    private Set<String> activeGameNames = new HashSet<>();
    private boolean gameStarted = false;

    private Stage shipBuildingStage;


    @FXML
    public void initialize() {
        allMainContentPanes = new ArrayList<>(Arrays.asList(
                serverIpVBox, modeSelectionBox, createGameBox, joinGameBox, genericInputBox,
                selectNicknameBox, selectGameNameInputBox, selectLevelBox, selectPlayersNumberBox, selectColorBox,
                statusLabel
        ));

        if (gameCreatedBox != null) allMainContentPanes.add(gameCreatedBox);
        if (gameCommandBox != null) allMainContentPanes.add(gameCommandBox);

        for (Region pane : allMainContentPanes) {
            if (pane != null) {
                pane.setVisible(false);
                pane.setManaged(false);
            }
        }

        selectedNumPlayers = null;
        selectedCreateColor = null;
        selectedJoinColor = null;
        selectedLevelInput = null;
        selectedPlayersNumberInput = null;
        selectedGeneralColorInput = null;

        if (createColorButtonsBox != null) {
            populateButtons(createColorButtonsBox, Arrays.asList("Red", "Blue", "Green", "Yellow"), this::handleCreateColorSelection);
        }
        if (joinColorButtonsBox != null) {
            populateButtons(joinColorButtonsBox, Arrays.asList("Orange", "Purple", "Cyan", "White"), this::handleJoinGameColorSelection);
        }
        if (selectColorButtonsBox != null) {
            populateButtons(selectColorButtonsBox, Arrays.asList("Red", "Green", "Blue", "Yellow", "Orange", "Purple"), this::handleSelectPlayerColorSelection);
        }

        String buttonStyle = "-fx-background-color: linear-gradient(to bottom, #f7c52c, #e6a800); -fx-text-fill: #0e0c94; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15;";

        if (startGameButton != null) startGameButton.setStyle(buttonStyle);
        if (numPlayers2Button != null) numPlayers2Button.setStyle(buttonStyle);
        if (numPlayers3Button != null) numPlayers3Button.setStyle(buttonStyle);
        if (numPlayers4Button != null) numPlayers4Button.setStyle(buttonStyle);
        if (level1Button != null) level1Button.setStyle(buttonStyle);
        if (level2Button != null) level2Button.setStyle(buttonStyle);
        if (players2Button != null) players2Button.setStyle(buttonStyle);
        if (players3Button != null) players3Button.setStyle(buttonStyle);
        if (players4Button != null) players4Button.setStyle(buttonStyle);

        if (inputTextField != null) {
            inputTextField.textProperty().addListener((observable, oldValue, newValue) -> {
                if (intInputFuture != null && !intInputFuture.isDone()) {
                    if (!newValue.matches("\\d*")) {
                        Platform.runLater(() -> inputTextField.setText(oldValue));
                    }
                }
            });
        }

        if (serverIpVBox != null) {
            serverIpVBox.setVisible(true);
            serverIpVBox.setManaged(true);
        }
        if (modeSelectionBox != null) {
            modeSelectionBox.setVisible(true);
            modeSelectionBox.setManaged(true);
        }
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void showOnlySection(Region sectionToShow) {
        for (Region pane : allMainContentPanes) {
            if (pane != null) {
                pane.setVisible(false);
                pane.setManaged(false);
            }
        }
        if (sectionToShow != null) {
            sectionToShow.setVisible(true);
            sectionToShow.setManaged(true);
        }
    }

    private void transitionToSection(Region sectionToShow) {
        Platform.runLater(() -> {
            showOnlySection(sectionToShow);
            if (sectionToShow != null) {
                FadeTransition fadeIn = new FadeTransition(Duration.millis(300), sectionToShow);
                fadeIn.setFromValue(0.0);
                fadeIn.setToValue(1.0);
                fadeIn.setOnFinished(event -> sectionToShow.setOpacity(1.0));
                fadeIn.play();
            }
        });
    }

    private void showStatusMessage(String message, boolean isError) {
        Platform.runLater(() -> {
            if (statusLabel != null) {
                statusLabel.setText(message);
                statusLabel.setStyle("-fx-text-fill: " + (isError ? "red" : "white") + "; -fx-background-color: rgba(0,0,0,0.5); -fx-padding: 10;");
                statusLabel.setVisible(true);
                statusLabel.setManaged(true);
            }
        });
    }

    @FXML
    private void handleCreateGame() {
        transitionToSection(createGameBox);
        if (serverIpVBox != null) {
            serverIpVBox.setVisible(false);
            serverIpVBox.setManaged(false);
        }
        if (welcomeLabel != null) welcomeLabel.setVisible(false);

        if (gameNameField != null) gameNameField.clear();
        if (nicknameField != null) nicknameField.clear();
        resetButtonSelection(numPlayersButtonsBox);
        resetButtonSelection(createColorButtonsBox);
        selectedNumPlayers = null;
        selectedCreateColor = null;

        if (gameModeSelectionFuture != null && !gameModeSelectionFuture.isDone()) {
            gameModeSelectionFuture.complete(1);
        }
    }

    @FXML
    private void handleJoinGame() {
        transitionToSection(joinGameBox);
        if (serverIpVBox != null) {
            serverIpVBox.setVisible(false);
            serverIpVBox.setManaged(false);
        }
        if (welcomeLabel != null) welcomeLabel.setVisible(false);

        if (availableGamesCombo != null) availableGamesCombo.getSelectionModel().clearSelection();
        if (gameDetailsBox != null) {
            gameDetailsBox.setVisible(false);
            gameDetailsBox.setManaged(false);
        }
        if (joinNicknameField != null) joinNicknameField.clear();
        resetButtonSelection(joinColorButtonsBox);
        selectedJoinColor = null;

        if (gameModeSelectionFuture != null && !gameModeSelectionFuture.isDone()) {
            gameModeSelectionFuture.complete(0);
        }
    }

    @FXML
    private void handleConfirmCreate() {
        String serverIp = serverIpField != null ? serverIpField.getText() : "";
        String gameName = gameNameField != null ? gameNameField.getText() : "";
        String nickname = nicknameField != null ? nicknameField.getText() : "";

        if (serverIp.isEmpty() || gameName.isEmpty() || selectedNumPlayers == null ||
                nickname.isEmpty() || selectedCreateColor == null) {
            displayError("Please fill in all fields (including selections) to create a game.");
            return;
        }

        displayMessage("Creating game: " + gameName + " with " + selectedNumPlayers + " players...");

        if (createGameBox != null) {
            createGameBox.setVisible(false);
            createGameBox.setManaged(false);
        }
        if (welcomeLabel != null) welcomeLabel.setVisible(false);

        showGameCreatedScreen(gameName, selectedNumPlayers, nickname, selectedCreateColor);
    }

    private void showGameCreatedScreen(String gameName, Integer numPlayers, String nickname, String color) {
        Platform.runLater(() -> {
            if (gameCreatedBox != null && gameCreatedLabel != null && playersWaitingLabel != null) {
                gameCreatedLabel.setText("Game '" + gameName + "' created successfully!\n" +
                        "Players: 1/" + numPlayers + "\n" +
                        "Your nickname: " + nickname + "\n" +
                        "Your color: " + color);

                playersWaitingLabel.setText("Waiting for other players to join...");
                transitionToSection(gameCreatedBox);
            } else {
                displayMessage("Game '" + gameName + "' created successfully! Waiting for other players...");
            }
        });
    }

    @FXML
    private void handleConfirmJoin() {
        String serverIp = serverIpField != null ? serverIpField.getText() : "";
        String selectedGame = availableGamesCombo != null ? availableGamesCombo.getValue() : null;
        String nickname = joinNicknameField != null ? joinNicknameField.getText() : "";

        if (serverIp.isEmpty() || selectedGame == null || nickname.isEmpty() || selectedJoinColor == null) {
            displayError("Please select a game, enter your nickname, and choose a color to join.");
            return;
        }

        displayMessage("Attempting to join game: " + selectedGame + " with nickname " + nickname + ", color " + selectedJoinColor);
        if (joinGameBox != null) {
            joinGameBox.setVisible(false);
            joinGameBox.setManaged(false);
        }
    }

    @FXML
    private void handleRefreshGames() {
        displayMessage("Refreshing available games...");
        List<String> games = List.of("Game A (3/4 players)", "Game B (1/2 players)", "Game C (0/3 players)");
        Platform.runLater(() -> {
            if (availableGamesCombo != null) {
                availableGamesCombo.setItems(FXCollections.observableArrayList(games));
                if (!games.isEmpty()) {
                    displayMessage("Games refreshed. Select one from the dropdown.");
                } else {
                    displayMessage("No games available. Try creating one!");
                }
            }
        });
    }

    @FXML
    private void handleGameSelection() {
        String selectedGame = availableGamesCombo != null ? availableGamesCombo.getValue() : null;
        if (selectedGame != null && !selectedGame.isEmpty() && gameDetailsLabel != null && gameDetailsBox != null) {
            String details = "Details for " + selectedGame + ":\n" +
                    "Players: " + (selectedGame.contains("Game A") ? "3/4" : selectedGame.contains("Game B") ? "1/2" : "0/3") + "\n" +
                    "Level: " + (selectedGame.contains("Game A") ? "Normal" : "Easy") + "\n" +
                    "Status: Waiting for players";
            gameDetailsLabel.setText(details);
            gameDetailsBox.setVisible(true);
            gameDetailsBox.setManaged(true);
            List<String> availableColors = List.of("Orange", "Purple", "Cyan", "White");
            populateButtons(joinColorButtonsBox, availableColors, this::handleJoinGameColorSelection);
            selectedJoinColor = null;
        } else if (gameDetailsBox != null) {
            gameDetailsBox.setVisible(false);
            gameDetailsBox.setManaged(false);
        }
    }

    @FXML
    private void handleBack() {
        transitionToSection(modeSelectionBox);
        if (serverIpVBox != null) {
            serverIpVBox.setVisible(true);
            serverIpVBox.setManaged(true);
        }
    }

    @FXML
    private void handleBackFromGameCreated() {
        transitionToSection(modeSelectionBox);
        if (serverIpVBox != null) {
            serverIpVBox.setVisible(true);
            serverIpVBox.setManaged(true);
        }
        if (welcomeLabel != null) welcomeLabel.setVisible(true);
        if (startGameButton != null) {
            startGameButton.setDisable(false);
            startGameButton.setText("Start Game");
        }
    }

    @FXML
    private void handleStartGame() {
        try {
            System.out.println("DEBUG: handleStartGame called");
            displayMessage("Starting ship building phase...");

            if (startGameButton != null) {
                startGameButton.setDisable(true);
                startGameButton.setText("Starting...");
            }

            gameStarted = true;

            if (userInputFuture != null && !userInputFuture.isDone()) {
                System.out.println("DEBUG: Completing userInputFuture with 'start game'");
                userInputFuture.complete("start game");
            }

            Platform.runLater(() -> {
                openShipBuildingWindow();
            });

        } catch (Exception e) {
            System.err.println("ERROR in handleStartGame: " + e.getMessage());
            e.printStackTrace();
            displayError("Error starting game: " + e.getMessage());

            if (startGameButton != null) {
                startGameButton.setDisable(false);
                startGameButton.setText("Start Game");
            }
        }
    }

    private void openShipBuildingWindow() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/org/example/View/GUI/ShipBuildingGUIView.fxml"));

            loader.setController(this);

            Parent root = loader.load();

            debugShipBuildingElements();

            shipBuildingStage = new Stage();
            shipBuildingStage.setTitle("Galaxy Trucker - Ship Building");
            shipBuildingStage.setScene(new Scene(root, 1200, 800));
            shipBuildingStage.setResizable(true);
            shipBuildingStage.setOnCloseRequest(event -> {
                gameStarted = false;
                if (startGameButton != null) {
                    startGameButton.setDisable(false);
                    startGameButton.setText("Start Game");
                }
            });

            shipBuildingStage.show();
            Platform.runLater(() -> {
                try {
                    Thread.sleep(500);
                    debugShipBuildingElements();

                    if (shipTilesGridPane == null) {
                        javafx.scene.Node foundGridPane = shipBuildingStage.getScene().lookup("#shipTilesGridPane");
                        if (foundGridPane instanceof GridPane) {
                            createTilesGridInPane((GridPane) foundGridPane);
                        }
                    } else {
                        initializeShipBuilding();
                    }

                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });

        } catch (Exception e) {
            e.printStackTrace();

            gameStarted = false;
            if (startGameButton != null) {
                startGameButton.setDisable(false);
                startGameButton.setText("Start Game");
            }
        }
    }

    @FXML
    private void handleSelectNicknameConfirm() {
        if (userInputFuture != null && !userInputFuture.isDone() && selectNicknameField != null) {
            userInputFuture.complete(selectNicknameField.getText());
        }
        if (selectNicknameBox != null) {
            selectNicknameBox.setVisible(false);
            selectNicknameBox.setManaged(false);
        }
    }

    @FXML
    private void handleSelectGameNameInputConfirm() {
        String selectedValue = null;
        if (selectGameNameTextField != null && selectGameNameTextField.isVisible()) {
            selectedValue = selectGameNameTextField.getText();
        } else if (selectGameNameComboBox != null && selectGameNameComboBox.isVisible()) {
            selectedValue = selectGameNameComboBox.getValue();
        }

        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete(selectedValue != null ? selectedValue : "");
        }
        if (selectGameNameInputBox != null) {
            selectGameNameInputBox.setVisible(false);
            selectGameNameInputBox.setManaged(false);
        }
    }

    @FXML
    private void handleSelectLevelInput(ActionEvent event) {
        Button sourceButton = (Button) event.getSource();
        selectedLevelInput = Integer.parseInt(sourceButton.getText());
        highlightSelectedButton(selectLevelButtonsBox, sourceButton);
        if (intInputFuture != null && !intInputFuture.isDone()) {
            intInputFuture.complete(selectedLevelInput);
        }
        if (selectLevelBox != null) {
            selectLevelBox.setVisible(false);
            selectLevelBox.setManaged(false);
        }
    }

    @FXML
    private void handlePlayersNumberSelectionInput(ActionEvent event) {
        Button sourceButton = (Button) event.getSource();
        selectedPlayersNumberInput = Integer.parseInt(sourceButton.getText());
        highlightSelectedButton(selectPlayersNumberButtonsBox, sourceButton);
        if (intInputFuture != null && !intInputFuture.isDone()) {
            intInputFuture.complete(selectedPlayersNumberInput);
        }
        if (selectPlayersNumberBox != null) {
            selectPlayersNumberBox.setVisible(false);
            selectPlayersNumberBox.setManaged(false);
        }
    }

    @FXML
    private void handleSelectColorConfirm() {
        if (selectOptionFuture != null && !selectOptionFuture.isDone()) {
            if (selectedGeneralColorInput != null) {
                int index = currentSelectColorOptions.indexOf(selectedGeneralColorInput);
                if (index != -1) {
                    selectOptionFuture.complete(index);
                } else {
                    displayError("Selected color '" + selectedGeneralColorInput + "' not found in available options. Please re-select.");
                    return;
                }
            } else {
                displayError("Please select a color before confirming.");
                return;
            }
        }
        if (selectColorBox != null) {
            selectColorBox.setVisible(false);
            selectColorBox.setManaged(false);
        }
    }

    @FXML
    private void handleSelectColorCancel() {
        if (selectOptionFuture != null && !selectOptionFuture.isDone()) {
            selectOptionFuture.complete(-1);
        }
        if (selectColorBox != null) {
            selectColorBox.setVisible(false);
            selectColorBox.setManaged(false);
        }
    }

    @FXML
    private void handleGenericConfirm() {
        if (userInputFuture != null && !userInputFuture.isDone() && inputTextField != null) {
            userInputFuture.complete(inputTextField.getText());
        } else if (intInputFuture != null && !intInputFuture.isDone() && inputTextField != null) {
            try {
                int value = Integer.parseInt(inputTextField.getText());
                intInputFuture.complete(value);
            } catch (NumberFormatException e) {
                displayError("Invalid number. Please enter a valid integer.");
                return;
            }
        } else if (selectOptionFuture != null && !selectOptionFuture.isDone() && inputOptionsComboBox != null) {
            String selected = inputOptionsComboBox.getValue();
            if (selected != null) {
                int index = inputOptionsComboBox.getItems().indexOf(selected);
                selectOptionFuture.complete(index);
            } else {
                displayError("Please select an option.");
                return;
            }
        }
        if (genericInputBox != null) {
            genericInputBox.setVisible(false);
            genericInputBox.setManaged(false);
        }
    }

    @FXML
    private void handleGenericCancel() {
        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete("");
        } else if (intInputFuture != null && !intInputFuture.isDone()) {
            intInputFuture.complete(-1);
        } else if (selectOptionFuture != null && !selectOptionFuture.isDone()) {
            selectOptionFuture.complete(-1);
        }
        if (genericInputBox != null) {
            genericInputBox.setVisible(false);
            genericInputBox.setManaged(false);
        }
    }

    @FXML
    private void handleNumPlayersSelection(ActionEvent event) {
        Button sourceButton = (Button) event.getSource();
        selectedNumPlayers = Integer.parseInt(sourceButton.getText());
        highlightSelectedButton(numPlayersButtonsBox, sourceButton);
        System.out.println("DEBUG: Create Game - Num Players selected: " + selectedNumPlayers);
    }

    private void handleCreateColorSelection(ActionEvent event) {
        Button sourceButton = (Button) event.getSource();
        selectedCreateColor = sourceButton.getText();
        highlightSelectedButton(createColorButtonsBox, sourceButton);
        System.out.println("DEBUG: Create Game - Color selected: " + selectedCreateColor);
    }

    private void handleJoinGameColorSelection(ActionEvent event) {
        Button sourceButton = (Button) event.getSource();
        selectedJoinColor = sourceButton.getText();
        highlightSelectedButton(joinColorButtonsBox, sourceButton);
        System.out.println("DEBUG: Join Game - Color selected: " + selectedJoinColor);
    }

    private void handleSelectPlayerColorSelection(ActionEvent event) {
        Button sourceButton = (Button) event.getSource();
        selectedGeneralColorInput = sourceButton.getText();
        highlightSelectedButton(selectColorButtonsBox, sourceButton);
        System.out.println("DEBUG: Generic Color Input selected: " + selectedGeneralColorInput);
    }

    private void populateButtons(HBox hbox, List<String> options, EventHandler<ActionEvent> handler) {
        if (hbox == null) {
            System.err.println("ERROR: HBox is null for options: " + options);
            return;
        }

        hbox.getChildren().clear();
        String buttonStyle = "-fx-background-color: linear-gradient(to bottom, #f7c52c, #e6a800); -fx-text-fill: #0e0c94; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15;";

        for (String option : options) {
            Button button = new Button(option);
            button.setStyle(buttonStyle);
            button.setUserData(option);
            button.setOnAction(handler);
            hbox.getChildren().add(button);
        }
        System.out.println("DEBUG: Populated HBox with " + options.size() + " buttons.");
    }

    private void highlightSelectedButton(HBox parentHBox, Button selectedButton) {
        if (parentHBox == null) return;

        String defaultStyle = "-fx-background-color: linear-gradient(to bottom, #f7c52c, #e6a800); -fx-text-fill: #0e0c94; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15;";
        String selectedStyle = "-fx-background-color: linear-gradient(to bottom, #e6a800, #f7c52c); -fx-text-fill: #8B0000; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15; -fx-border-color: #FFD700; -fx-border-width: 2;";

        for (javafx.scene.Node node : parentHBox.getChildren()) {
            if (node instanceof Button) {
                Button button = (Button) node;
                if (button == selectedButton) {
                    button.setStyle(selectedStyle);
                } else {
                    button.setStyle(defaultStyle);
                }
            }
        }
    }

    private void resetButtonSelection(HBox parentHBox) {
        if (parentHBox == null) return;

        String defaultStyle = "-fx-background-color: linear-gradient(to bottom, #f7c52c, #e6a800); -fx-text-fill: #0e0c94; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15;";
        for (javafx.scene.Node node : parentHBox.getChildren()) {
            if (node instanceof Button) {
                ((Button) node).setStyle(defaultStyle);
            }
        }
    }

    @FXML
    private void handleCommandStartGame() {
        handleGameCommand("start game");
    }

    private void handleGameCommand(String command) {
        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete(command);
        }
    }

    private void showGameCommandInterface() {
        Platform.runLater(() -> {
            if (gameCreatedBox != null && gameCreatedBox.isVisible()) {
                return;
            }
            if (gameCommandBox != null) {
                transitionToSection(gameCommandBox);
            } else {
                displayMessage("Game is ready! You can now send commands.");
            }
        });
    }

    public void updatePlayersCount(int currentPlayers, int maxPlayers) {
        Platform.runLater(() -> {
            if (gameCreatedLabel != null && playersWaitingLabel != null && startGameButton != null) {
                String currentText = gameCreatedLabel.getText();
                String[] lines = currentText.split("\n");
                if (lines.length >= 2) {
                    lines[1] = "Players: " + currentPlayers + "/" + maxPlayers;
                    gameCreatedLabel.setText(String.join("\n", lines));
                }

                startGameButton.setDisable(currentPlayers < 2);

                if (currentPlayers >= 2) {
                    playersWaitingLabel.setText("Ready to start! (Minimum players reached)");
                } else {
                    playersWaitingLabel.setText("Waiting for other players to join...");
                }
            }
        });
    }

    @Override
    public void displayMessage(String message) {
        if (message.startsWith("Room: ")) {
            String gameName = message.substring("Room: ".length()).trim();
            Platform.runLater(() -> {
                activeGameNames.add(gameName);
                System.out.println("DEBUG: Added active game: " + gameName);
            });
        }
        showStatusMessage(message, false);
    }

    @Override
    public void displayError(String error) {
        showStatusMessage("Error: " + error, true);
    }

    @Override
    public String getUserInput(String prompt) {
        userInputFuture = new CompletableFuture<>();
        Platform.runLater(() -> {
            System.out.println("DEBUG: getUserInput called with prompt: '" + prompt + "'");
            switch (prompt) {
                case "Enter server IP (localhost): ":
                    transitionToSection(genericInputBox);
                    if (inputPromptLabel != null) inputPromptLabel.setText("Enter server IP:");
                    if (inputTextField != null) {
                        inputTextField.setVisible(true);
                        inputTextField.setManaged(true);
                        inputTextField.clear();
                        inputTextField.setText("localhost");
                    }
                    if (inputOptionsComboBox != null) {
                        inputOptionsComboBox.setVisible(false);
                        inputOptionsComboBox.setManaged(false);
                    }
                    break;

                case "Select a nickname: ":
                    transitionToSection(selectNicknameBox);
                    if (selectNicknamePromptLabel != null) selectNicknamePromptLabel.setText(prompt);
                    if (selectNicknameField != null) selectNicknameField.clear();
                    break;

                case "Insert the name of the game you want to join: ":
                    transitionToSection(selectGameNameInputBox);
                    if (selectGameNameInputPromptLabel != null) selectGameNameInputPromptLabel.setText(prompt);
                    if (selectGameNameTextField != null) {
                        selectGameNameTextField.setVisible(false);
                        selectGameNameTextField.setManaged(false);
                    }
                    if (selectGameNameComboBox != null) {
                        selectGameNameComboBox.setVisible(true);
                        selectGameNameComboBox.setManaged(true);
                        selectGameNameComboBox.setItems(FXCollections.observableArrayList(activeGameNames));
                        selectGameNameComboBox.getSelectionModel().clearSelection();
                    }
                    activeGameNames.clear();
                    break;

                case "Insert your game's name: ":
                    transitionToSection(selectGameNameInputBox);
                    if (selectGameNameInputPromptLabel != null) selectGameNameInputPromptLabel.setText(prompt);
                    if (selectGameNameTextField != null) {
                        selectGameNameTextField.setVisible(true);
                        selectGameNameTextField.setManaged(true);
                        selectGameNameTextField.clear();
                    }
                    if (selectGameNameComboBox != null) {
                        selectGameNameComboBox.setVisible(false);
                        selectGameNameComboBox.setManaged(false);
                    }
                    break;

                case "> ":
                    System.out.println("DEBUG: Handling command prompt '> ', gameStarted: " + gameStarted);

                    if (gameStarted) {
                        System.out.println("DEBUG: Game started, waiting for commands");
                        if (!isShipBuildingWindowOpen()) {
                            openShipBuildingWindow();
                        }
                        return;
                    }

                    if (!gameStarted) {
                        Platform.runLater(() -> {
                            if (gameCreatedBox != null) {
                                if (gameCreatedLabel != null) {
                                    gameCreatedLabel.setText("Game created successfully!\n" +
                                            "Players: 1/2\n" +
                                            "Your nickname: gre\n" +
                                            "Your color: red");
                                }

                                if (playersWaitingLabel != null) {
                                    playersWaitingLabel.setText("Ready to start! (Minimum players reached)");
                                }

                                if (startGameButton != null) {
                                    startGameButton.setDisable(false);
                                    startGameButton.setText("Start Game");
                                }

                                transitionToSection(gameCreatedBox);
                            } else {
                                if (gameCommandBox != null) {
                                    transitionToSection(gameCommandBox);
                                } else {
                                    displayMessage("Game created! Ready to start. Type 'start game' or click Start Game.");
                                }
                            }
                        });

                        return;
                    }

                    break;

                default:
                    transitionToSection(genericInputBox);
                    if (inputPromptLabel != null) inputPromptLabel.setText(prompt);
                    if (inputTextField != null) {
                        inputTextField.setVisible(true);
                        inputTextField.setManaged(true);
                        inputTextField.clear();
                    }
                    if (inputOptionsComboBox != null) {
                        inputOptionsComboBox.setVisible(false);
                        inputOptionsComboBox.setManaged(false);
                    }
                    break;
            }
        });

        try {
            return userInputFuture.get();
        } catch (Exception e) {
            System.err.println("Error getting user input for prompt '" + prompt + "': " + e.getMessage());
            Thread.currentThread().interrupt();
            return "";
        }
    }

    @Override
    public int getIntInput(String prompt) {
        intInputFuture = new CompletableFuture<>();
        Platform.runLater(() -> {
            switch (prompt) {
                case "Select level (1 or 2): ":
                    transitionToSection(selectLevelBox);
                    if (selectLevelPromptLabel != null) selectLevelPromptLabel.setText(prompt);
                    resetButtonSelection(selectLevelButtonsBox);
                    selectedLevelInput = null;
                    break;
                case "Select the number of players (2-4): ":
                    transitionToSection(selectPlayersNumberBox);
                    if (selectPlayersNumberPromptLabel != null) selectPlayersNumberPromptLabel.setText(prompt);
                    resetButtonSelection(selectPlayersNumberButtonsBox);
                    selectedPlayersNumberInput = null;
                    break;
                default:
                    transitionToSection(genericInputBox);
                    if (inputPromptLabel != null) inputPromptLabel.setText(prompt);
                    if (inputTextField != null) {
                        inputTextField.setVisible(true);
                        inputTextField.setManaged(true);
                        inputTextField.clear();
                    }
                    if (inputOptionsComboBox != null) {
                        inputOptionsComboBox.setVisible(false);
                        inputOptionsComboBox.setManaged(false);
                    }
                    break;
            }
        });
        try {
            return intInputFuture.get();
        } catch (Exception e) {
            System.err.println("Error getting integer input for prompt '" + prompt + "': " + e.getMessage());
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    @Override
    public void updateGameView() {

    }

    @Override
    public void setGameContext(Object game, Object player) {

    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        selectOptionFuture = new CompletableFuture<>();
        Platform.runLater(() -> {
            switch (prompt) {
                case "Choose mode:":
                    transitionToSection(modeSelectionBox);
                    if (serverIpVBox != null) {
                        serverIpVBox.setVisible(true);
                        serverIpVBox.setManaged(true);
                    }
                    break;
                case "Select player color:":
                    transitionToSection(selectColorBox);
                    if (selectColorPromptLabel != null) selectColorPromptLabel.setText(prompt);
                    List<String> displayColors = new ArrayList<>();
                    for (String opt : options) {
                        displayColors.add(opt);
                    }
                    populateButtons(selectColorButtonsBox, displayColors, this::handleSelectPlayerColorSelection);
                    selectedGeneralColorInput = null;
                    currentSelectColorOptions = options;
                    break;
                default:
                    transitionToSection(genericInputBox);
                    if (inputPromptLabel != null) inputPromptLabel.setText(prompt);
                    if (inputTextField != null) {
                        inputTextField.setVisible(false);
                        inputTextField.setManaged(false);
                    }
                    if (inputOptionsComboBox != null) {
                        inputOptionsComboBox.setVisible(true);
                        inputOptionsComboBox.setManaged(true);
                        inputOptionsComboBox.setItems(FXCollections.observableArrayList(options));
                        inputOptionsComboBox.getSelectionModel().clearSelection();
                    }
                    break;
            }
        });
        try {
            if ("Choose mode:".equals(prompt)) {
                return getGameModeSelection().get();
            } else {
                return selectOptionFuture.get();
            }
        } catch (Exception e) {
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    public CompletableFuture<Integer> getGameModeSelection() {
        if (gameModeSelectionFuture == null || gameModeSelectionFuture.isDone()) {
            gameModeSelectionFuture = new CompletableFuture<>();
        }
        return gameModeSelectionFuture;
    }

    public void closeShipBuildingWindow() {
        if (shipBuildingStage != null) {
            shipBuildingStage.close();
            shipBuildingStage = null;
        }
    }

    public boolean isShipBuildingWindowOpen() {
        return shipBuildingStage != null && shipBuildingStage.isShowing();
    }

    @FXML
    private void handleShipFinishBuilding() {
        displayMessage("Ship building completed!");
        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete("finish building");
        }
        closeShipBuildingWindow();
        gameStarted = false;
        if (startGameButton != null) {
            startGameButton.setDisable(false);
            startGameButton.setText("Start Game");
        }
    }

    @FXML
    private void handleShipResetShip() {
        displayMessage("Ship reset successfully!");
        if (shipTilesGridPane != null) {
            createTilesGridInPane(shipTilesGridPane);
        }
        updateShipInfo();
    }

    @FXML
    private void handleShipBackToLobby() {
        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete("back to lobby");
        }
        closeShipBuildingWindow();
        gameStarted = false;
        if (startGameButton != null) {
            startGameButton.setDisable(false);
            startGameButton.setText("Start Game");
        }
        displayMessage("Returned to lobby");
    }

    public void initializeShipBuilding() {
        Platform.runLater(() -> {
            System.out.println("DEBUG: Initializing ship building");
            debugShipBuildingElements();

            if (shipTilesGridPane != null) {
                createTilesGridInPane(shipTilesGridPane);
                updateShipInfo();
            } else {
                System.err.println("ERROR: shipTilesGridPane is null - using lookup fallback");

                if (shipBuildingStage != null && shipBuildingStage.getScene() != null) {
                    javafx.scene.Node gridPane = shipBuildingStage.getScene().lookup("#shipTilesGridPane");
                    if (gridPane instanceof GridPane) {
                        createTilesGridInPane((GridPane) gridPane);

                        updateShipInfoWithLookup();
                    } else {
                        System.err.println("ERROR: Could not find GridPane even with lookup");
                    }
                }
            }
        });
    }

    private void updateShipInfoWithLookup() {
        if (shipBuildingStage != null && shipBuildingStage.getScene() != null) {
            javafx.scene.Node shipInfo = shipBuildingStage.getScene().lookup("#shipInfoLabel");
            javafx.scene.Node buildingStatus = shipBuildingStage.getScene().lookup("#buildingStatusLabel");
            javafx.scene.Node componentsCount = shipBuildingStage.getScene().lookup("#componentsCountLabel");

            if (shipInfo instanceof Label) {
                ((Label) shipInfo).setText("Click on tiles to select components for your ship");
            }
            if (buildingStatus instanceof Label) {
                ((Label) buildingStatus).setText("Ready to build your spaceship!");
            }
            if (componentsCount instanceof Label) {
                ((Label) componentsCount).setText("Components used: 0/156");
            }
        }
    }

    private void createTilesGridInPane(GridPane gridPane) {
        if (gridPane == null) {
            System.err.println("ERROR: GridPane is null");
            return;
        }

        gridPane.getChildren().clear();

        int columns = 13;
        int totalTiles = 156;

        for (int i = 0; i < totalTiles; i++) {
            Button tileButton = new Button();
            tileButton.setPrefSize(40, 40);
            tileButton.setStyle(getShipTileStyle(false));
            tileButton.setText(String.valueOf(i + 1));

            final int tileIndex = i;
            tileButton.setOnAction(event -> handleShipTileClick(tileIndex));

            int row = i / columns;
            int col = i % columns;
            gridPane.add(tileButton, col, row);
        }

        System.out.println("DEBUG: Created ship tiles grid with " + totalTiles + " tiles");
    }

    private String getShipTileStyle(boolean isUsed) {
        if (isUsed) {
            return "-fx-background-color: #666666; -fx-border-color: #333333; -fx-border-width: 1; " +
                    "-fx-text-fill: #999999; -fx-font-size: 8px;";
        } else {
            return "-fx-background-color: #2c2c2c; -fx-border-color: #1a1a1a; -fx-border-width: 1; " +
                    "-fx-text-fill: white; -fx-font-size: 8px; -fx-cursor: hand;";
        }
    }

    private void handleShipTileClick(int tileIndex) {
        displayMessage("Tile " + (tileIndex + 1) + " clicked - component selection logic here");
        updateShipSelectedTileInfo(tileIndex + 1);

        if (userInputFuture != null && !userInputFuture.isDone()) {
            System.out.println("DEBUG: Completing command future with tile selection");
            userInputFuture.complete("tile " + (tileIndex + 1));
        }
    }

    private void updateShipInfo() {
        if (shipInfoLabel != null) {
            shipInfoLabel.setText("Click on tiles to select components for your ship");
        }
        if (buildingStatusLabel != null) {
            buildingStatusLabel.setText("Ready to build your spaceship!");
        }
        if (componentsCountLabel != null) {
            componentsCountLabel.setText("Components used: 0/156");
        }
    }

    private void updateShipSelectedTileInfo(int tileNumber) {
        if (selectedTileLabel != null) {
            selectedTileLabel.setText("Selected: Tile " + tileNumber);
        }
    }

    public void forceShipBuildingTransition() {
        Platform.runLater(() -> {
            System.out.println("DEBUG: Forcing transition to ship building");
            if (!isShipBuildingWindowOpen()) {
                openShipBuildingWindow();
            }
            gameStarted = true;
        });
    }

    private void debugShipBuildingElements() {
        System.out.println("=== DEBUG SHIP BUILDING ELEMENTS ===");
        System.out.println("shipTilesScrollPane: " + (shipTilesScrollPane != null ? "OK" : "NULL"));
        System.out.println("shipTilesGridPane: " + (shipTilesGridPane != null ? "OK" : "NULL"));
        System.out.println("shipInfoLabel: " + (shipInfoLabel != null ? "OK" : "NULL"));
        System.out.println("finishBuildingButton: " + (finishBuildingButton != null ? "OK" : "NULL"));
        System.out.println("resetShipButton: " + (resetShipButton != null ? "OK" : "NULL"));
        System.out.println("backToLobbyButton: " + (backToLobbyButton != null ? "OK" : "NULL"));
        System.out.println("buildingStatusLabel: " + (buildingStatusLabel != null ? "OK" : "NULL"));
        System.out.println("selectedTileLabel: " + (selectedTileLabel != null ? "OK" : "NULL"));
        System.out.println("componentsCountLabel: " + (componentsCountLabel != null ? "OK" : "NULL"));
        System.out.println("shipBuildingStage: " + (shipBuildingStage != null ? "OK" : "NULL"));

        if (shipBuildingStage != null && shipBuildingStage.getScene() != null) {
            System.out.println("Scene root: " + shipBuildingStage.getScene().getRoot());

            javafx.scene.Node gridPane = shipBuildingStage.getScene().lookup("#shipTilesGridPane");
            System.out.println("GridPane trovato con lookup: " + (gridPane != null ? "OK" : "NULL"));

            if (gridPane != null) {
                System.out.println("GridPane class: " + gridPane.getClass().getName());
            }
        }
        System.out.println("=======================================");
    }

    @Override
    public void propertyChange(PropertyChangeEvent evt) {

    }
}