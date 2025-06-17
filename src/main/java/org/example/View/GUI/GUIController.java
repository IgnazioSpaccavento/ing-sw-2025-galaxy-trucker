package org.example.View.GUI;

import javafx.animation.FadeTransition;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.stage.Stage;
import javafx.util.Duration;
import org.example.View.ViewController;

import java.util.List;
import java.util.ArrayList;
import java.util.concurrent.CompletableFuture;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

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

    // Stage reference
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

    @FXML
    public void initialize() {
        allMainContentPanes = new ArrayList<>(Arrays.asList(
                serverIpVBox, modeSelectionBox, createGameBox, joinGameBox, genericInputBox,
                selectNicknameBox, selectGameNameInputBox, selectLevelBox, selectPlayersNumberBox, selectColorBox,
                statusLabel
        ));

        for (Region pane : allMainContentPanes) {
            pane.setVisible(false);
            pane.setManaged(false);

        }

        selectedNumPlayers = null;
        selectedCreateColor = null;
        selectedJoinColor = null;
        selectedLevelInput = null;
        selectedPlayersNumberInput = null;
        selectedGeneralColorInput = null;

        populateButtons(createColorButtonsBox, Arrays.asList("Red", "Blue", "Green", "Yellow"), this::handleCreateColorSelection);
        populateButtons(joinColorButtonsBox, Arrays.asList("Orange", "Purple", "Cyan", "White"), this::handleJoinGameColorSelection);
        populateButtons(selectColorButtonsBox, Arrays.asList("Red", "Green", "Blue", "Yellow", "Orange", "Purple"), this::handleSelectPlayerColorSelection);

        String buttonStyle = "-fx-background-color: linear-gradient(to bottom, #f7c52c, #e6a800); -fx-text-fill: #0e0c94; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15;";
        numPlayers2Button.setStyle(buttonStyle);
        numPlayers3Button.setStyle(buttonStyle);
        numPlayers4Button.setStyle(buttonStyle);
        level1Button.setStyle(buttonStyle);
        level2Button.setStyle(buttonStyle);
        players2Button.setStyle(buttonStyle);
        players3Button.setStyle(buttonStyle);
        players4Button.setStyle(buttonStyle);

        inputTextField.textProperty().addListener((observable, oldValue, newValue) -> {
            if (intInputFuture != null && !intInputFuture.isDone()) {
                if (!newValue.matches("\\d*")) {
                    Platform.runLater(() -> inputTextField.setText(oldValue));
                }
            }
        });
        selectNicknameField.textProperty().addListener((observable, oldValue, newValue) -> {
        });
        selectGameNameTextField.textProperty().addListener((observable, oldValue, newValue) -> {
        });

        serverIpVBox.setVisible(true);
        serverIpVBox.setManaged(true);
        modeSelectionBox.setVisible(true);
        modeSelectionBox.setManaged(true);
    }

    public void setStage(Stage stage) {
        this.stage = stage;
    }

    private void showOnlySection(Region sectionToShow) {
        for (Region pane : allMainContentPanes) {
            pane.setVisible(false);
            pane.setManaged(false);
        }

        sectionToShow.setVisible(true);
        sectionToShow.setManaged(true);
    }

    private void transitionToSection(Region sectionToShow) {
        Platform.runLater(() -> {
            showOnlySection(sectionToShow);

            FadeTransition fadeIn = new FadeTransition(Duration.millis(300), sectionToShow);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.setOnFinished(event -> {
                sectionToShow.setOpacity(1.0);
            });
            fadeIn.play();
        });
    }

    private void showStatusMessage(String message, boolean isError) {
        Platform.runLater(() -> {
            statusLabel.setText(message);
            statusLabel.setStyle("-fx-text-fill: " + (isError ? "red" : "white") + "; -fx-background-color: rgba(0,0,0,0.5); -fx-padding: 10;");
            statusLabel.setVisible(true);
            statusLabel.setManaged(true);
        });
    }

    @FXML
    private void handleCreateGame() {
        transitionToSection(createGameBox);
        serverIpVBox.setVisible(false);
        serverIpVBox.setManaged(false);
        welcomeLabel.setVisible(false);
        gameNameField.clear();
        nicknameField.clear();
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
        serverIpVBox.setVisible(false);
        serverIpVBox.setManaged(false);
        welcomeLabel.setVisible(false);
        availableGamesCombo.getSelectionModel().clearSelection();
        gameDetailsBox.setVisible(false);
        gameDetailsBox.setManaged(false);
        joinNicknameField.clear();
        resetButtonSelection(joinColorButtonsBox);
        selectedJoinColor = null;

        if (gameModeSelectionFuture != null && !gameModeSelectionFuture.isDone()) {
            gameModeSelectionFuture.complete(0); // 0 for "Join existing game"
        }
    }

    @FXML
    private void handleConfirmCreate() {
        String serverIp = serverIpField.getText();
        String gameName = gameNameField.getText();
        Integer numPlayers = selectedNumPlayers;
        String nickname = nicknameField.getText();
        String color = selectedCreateColor;

        if (serverIp.isEmpty() || gameName.isEmpty() || numPlayers == null || nickname.isEmpty() || color == null) {
            displayError("Please fill in all fields (including selections) to create a game.");
            return;
        }

        displayMessage("Attempting to create game: " + gameName + " with " + numPlayers + " players, nickname " + nickname + ", color " + color + " on server " + serverIp);
        createGameBox.setVisible(false);
        createGameBox.setManaged(false);
        welcomeLabel.setVisible(false);
    }

    @FXML
    private void handleConfirmJoin() {
        String serverIp = serverIpField.getText(); // Read server IP one last time before it's hidden
        String selectedGame = availableGamesCombo.getValue();
        String nickname = joinNicknameField.getText();
        String color = selectedJoinColor;

        if (serverIp.isEmpty() || selectedGame == null || nickname.isEmpty() || color == null) {
            displayError("Please select a game, enter your nickname, and choose a color to join.");
            return;
        }

        displayMessage("Attempting to join game: " + selectedGame + " with nickname " + nickname + ", color " + color + " on server " + serverIp);
        joinGameBox.setVisible(false);
        joinGameBox.setManaged(false);
    }

    @FXML
    private void handleRefreshGames() {
        displayMessage("Refreshing available games...");
        List<String> games = List.of("Game A (3/4 players)", "Game B (1/2 players)", "Game C (0/3 players)");
        Platform.runLater(() -> {
            availableGamesCombo.setItems(FXCollections.observableArrayList(games));
            if (!games.isEmpty()) {
                displayMessage("Games refreshed. Select one from the dropdown.");
            } else {
                displayMessage("No games available. Try creating one!");
            }
        });
    }

    @FXML
    private void handleGameSelection() {
        String selectedGame = availableGamesCombo.getValue();
        if (selectedGame != null && !selectedGame.isEmpty()) {
            String details = "Details for " + selectedGame + ":\n" +
                    "Players: " + (selectedGame.contains("Game A") ? "3/4" : selectedGame.contains("Game B") ? "1/2" : "0/3") + "\n" +
                    "Level: " + (selectedGame.contains("Game A") ? "Normal" : "Easy") + "\n" +
                    "Status: Waiting for players";
            gameDetailsLabel.setText(details);
            gameDetailsBox.setVisible(true);
            gameDetailsBox.setManaged(true);
            List<String> availableColors = List.of("Orange", "Purple", "Cyan", "White");
            populateButtons(joinColorButtonsBox, availableColors, this::handleJoinGameColorSelection); // Use specific handler
            selectedJoinColor = null; // Reset color selection for new game details
        } else {
            gameDetailsBox.setVisible(false);
            gameDetailsBox.setManaged(false);
        }
    }

    @FXML
    private void handleBack() {
        transitionToSection(modeSelectionBox);
        serverIpVBox.setVisible(true); // Re-show server IP as we are back to the initial splash screen
        serverIpVBox.setManaged(true);
    }

    @FXML
    private void handleSelectNicknameConfirm() {
        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete(selectNicknameField.getText());
            System.out.println("DEBUG: Nickname confirmed: " + selectNicknameField.getText());
        }
        selectNicknameBox.setVisible(false);
        selectNicknameBox.setManaged(false);
    }

    @FXML
    private void handleSelectGameNameInputConfirm() {
        String selectedValue = null;
        if (selectGameNameTextField.isVisible()) { // If TextField is visible, it's for creating a new name
            selectedValue = selectGameNameTextField.getText();
            System.out.println("DEBUG: Game Name to create confirmed: " + selectedValue);
        } else if (selectGameNameComboBox.isVisible()) { // If ComboBox is visible, it's for joining
            selectedValue = selectGameNameComboBox.getValue();
            System.out.println("DEBUG: Game selected to join: " + selectedValue);
        }

        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete(selectedValue != null ? selectedValue : ""); // Complete with selected value or empty string
        }
        selectGameNameInputBox.setVisible(false);
        selectGameNameInputBox.setManaged(false);
    }

    @FXML
    private void handleSelectLevelInput(ActionEvent event) {
        Button sourceButton = (Button) event.getSource();
        selectedLevelInput = Integer.parseInt(sourceButton.getText());
        highlightSelectedButton(selectLevelButtonsBox, sourceButton);
        System.out.println("DEBUG: Level button clicked: " + selectedLevelInput);
        if (intInputFuture != null && !intInputFuture.isDone()) {
            intInputFuture.complete(selectedLevelInput);
        }
        selectLevelBox.setVisible(false);
        selectLevelBox.setManaged(false);
    }

    @FXML
    private void handlePlayersNumberSelectionInput(ActionEvent event) {
        Button sourceButton = (Button) event.getSource();
        selectedPlayersNumberInput = Integer.parseInt(sourceButton.getText());
        highlightSelectedButton(selectPlayersNumberButtonsBox, sourceButton);
        System.out.println("DEBUG: Players Number button clicked: " + selectedPlayersNumberInput);
        if (intInputFuture != null && !intInputFuture.isDone()) {
            intInputFuture.complete(selectedPlayersNumberInput);
        }
        selectPlayersNumberBox.setVisible(false);
        selectPlayersNumberBox.setManaged(false);
    }

    @FXML
    private void handleSelectColorConfirm() {
        System.out.println("DEBUG: handleSelectColorConfirm called. selectedGeneralColorInput: " + selectedGeneralColorInput);
        if (selectOptionFuture != null && !selectOptionFuture.isDone()) {
            if (selectedGeneralColorInput != null) {
                int index = currentSelectColorOptions.indexOf(selectedGeneralColorInput);
                if (index != -1) {
                    selectOptionFuture.complete(index);
                    System.out.println("DEBUG: Color confirmed: " + selectedGeneralColorInput + ", index: " + index);
                } else {
                    displayError("Selected color '" + selectedGeneralColorInput + "' not found in available options. Please re-select.");
                    System.out.println("DEBUG: Selected color '" + selectedGeneralColorInput + "' not found in currentSelectColorOptions. Options were: " + currentSelectColorOptions);
                    return;
                }
            } else {
                displayError("Please select a color before confirming.");
                System.out.println("DEBUG: selectedGeneralColorInput is NULL, displaying error.");
                return;
            }
        }
        selectColorBox.setVisible(false);
        selectColorBox.setManaged(false);
    }

    @FXML
    private void handleSelectColorCancel() {
        System.out.println("DEBUG: handleSelectColorCancel called.");
        if (selectOptionFuture != null && !selectOptionFuture.isDone()) {
            selectOptionFuture.complete(-1);
        }
        selectColorBox.setVisible(false);
        selectColorBox.setManaged(false);
    }

    @FXML
    private void handleGenericConfirm() {
        System.out.println("DEBUG: handleGenericConfirm called.");
        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete(inputTextField.getText());
        } else if (intInputFuture != null && !intInputFuture.isDone()) {
            try {
                int value = Integer.parseInt(inputTextField.getText());
                intInputFuture.complete(value);
            } catch (NumberFormatException e) {
                displayError("Invalid number. Please enter a valid integer.");
                return;
            }
        } else if (selectOptionFuture != null && !selectOptionFuture.isDone()) {
            String selected = inputOptionsComboBox.getValue();
            if (selected != null) {
                int index = inputOptionsComboBox.getItems().indexOf(selected);
                selectOptionFuture.complete(index);
            } else {
                displayError("Please select an option.");
                return;
            }
        }
        genericInputBox.setVisible(false);
        genericInputBox.setManaged(false);
    }

    @FXML
    private void handleGenericCancel() {
        System.out.println("DEBUG: handleGenericCancel called.");
        if (userInputFuture != null && !userInputFuture.isDone()) {
            userInputFuture.complete("");
        } else if (intInputFuture != null && !intInputFuture.isDone()) {
            intInputFuture.complete(-1);
        } else if (selectOptionFuture != null && !selectOptionFuture.isDone()) {
            selectOptionFuture.complete(-1);
        }
        genericInputBox.setVisible(false);
        genericInputBox.setManaged(false);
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
        selectedGeneralColorInput = sourceButton.getText(); // This is the correct variable for generic color input
        highlightSelectedButton(selectColorButtonsBox, sourceButton);
        System.out.println("DEBUG: Generic Color Input selected: " + selectedGeneralColorInput);
    }

    private void populateButtons(HBox hbox, List<String> options, EventHandler<ActionEvent> handler) {
        hbox.getChildren().clear(); // Clear existing buttons to avoid duplicates
        String buttonStyle = "-fx-background-color: linear-gradient(to bottom, #f7c52c, #e6a800); -fx-text-fill: #0e0c94; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15;";

        for (String option : options) {
            Button button = new Button(option);
            button.setStyle(buttonStyle); // Apply default style
            button.setUserData(option); // Store the option as user data if needed later
            button.setOnAction(handler); // Assign the common handler
            hbox.getChildren().add(button);
        }
        System.out.println("DEBUG: Populated HBox '" + hbox.getId() + "' with " + options.size() + " buttons.");
    }

    private void highlightSelectedButton(HBox parentHBox, Button selectedButton) {
        // Define default and selected button styles for visual feedback
        String defaultStyle = "-fx-background-color: linear-gradient(to bottom, #f7c52c, #e6a800); -fx-text-fill: #0e0c94; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15;";
        String selectedStyle = "-fx-background-color: linear-gradient(to bottom, #e6a800, #f7c52c); -fx-text-fill: #8B0000; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15; -fx-border-color: #FFD700; -fx-border-width: 2;"; // Darker background, red text, gold border

        for (javafx.scene.Node node : parentHBox.getChildren()) {
            if (node instanceof Button) {
                Button button = (Button) node;
                if (button == selectedButton) {
                    button.setStyle(selectedStyle); // Apply selected style to the clicked button
                } else {
                    button.setStyle(defaultStyle); // Apply default style to all other buttons in the group
                }
            }
        }
        System.out.println("DEBUG: Button '" + selectedButton.getText() + "' highlighted in HBox '" + parentHBox.getId() + "'.");
    }

    private void resetButtonSelection(HBox parentHBox) {
        String defaultStyle = "-fx-background-color: linear-gradient(to bottom, #f7c52c, #e6a800); -fx-text-fill: #0e0c94; -fx-font-size: 14px; -fx-font-family: 'Baloo Da 2 ExtraBold'; -fx-background-radius: 15; -fx-padding: 5 15;";
        for (javafx.scene.Node node : parentHBox.getChildren()) {
            if (node instanceof Button) {
                ((Button) node).setStyle(defaultStyle); // Reset style to default
            }
        }
        System.out.println("DEBUG: Buttons in HBox '" + parentHBox.getId() + "' reset to default style.");
    }

    @Override
    public void displayMessage(String message) {
        // Accumulate "Room: " messages for active games list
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
            System.out.println("DEBUG: getUserInput called with prompt: '" + prompt + "'"); // CRITICAL DEBUG PRINT
            switch (prompt) {
                case "Select a nickname: ":
                    transitionToSection(selectNicknameBox);
                    selectNicknamePromptLabel.setText(prompt);
                    selectNicknameField.clear();
                    break;
                // Corrected prompt string for joining an existing game (added trailing space)
                case "Insert the name of the game you want to join: ":
                    transitionToSection(selectGameNameInputBox);
                    selectGameNameInputPromptLabel.setText(prompt);
                    // Ensure only ComboBox is visible
                    selectGameNameTextField.setVisible(false);
                    selectGameNameTextField.setManaged(false);
                    selectGameNameComboBox.setVisible(true);
                    selectGameNameComboBox.setManaged(true);
                    // Populate ComboBox with accumulated active game names
                    selectGameNameComboBox.setItems(FXCollections.observableArrayList(activeGameNames));
                    selectGameNameComboBox.getSelectionModel().clearSelection();
                    // Clear accumulated active games after displaying them, as they are now in the ComboBox
                    activeGameNames.clear();
                    break;
                case "Insert your game's name: ": // This prompt is for CREATING a new game (TextField)
                    transitionToSection(selectGameNameInputBox);
                    selectGameNameInputPromptLabel.setText(prompt);
                    // Ensure only TextField is visible
                    selectGameNameTextField.setVisible(true);
                    selectGameNameTextField.setManaged(true);
                    selectGameNameTextField.clear();
                    selectGameNameComboBox.setVisible(false);
                    selectGameNameComboBox.setManaged(false);
                    break;
                default:
                    // Fallback for any other unexpected or truly generic text input
                    transitionToSection(genericInputBox);
                    inputPromptLabel.setText(prompt);
                    inputTextField.setVisible(true);
                    inputTextField.setManaged(true);
                    inputTextField.clear();
                    inputOptionsComboBox.setVisible(false);
                    inputOptionsComboBox.setManaged(false);
                    break;
            }
        });
        try {
            return userInputFuture.get(); // Blocks until the specific confirm handler completes it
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
            System.out.println("DEBUG: getIntInput called with prompt: '" + prompt + "'");
            switch (prompt) {
                case "Select level (1 or 2): ":
                    transitionToSection(selectLevelBox);
                    selectLevelPromptLabel.setText(prompt);
                    resetButtonSelection(selectLevelButtonsBox); // Clear previous selection visuals
                    selectedLevelInput = null; // Reset internal state
                    break;
                case "Select the number of players (2-4): ":
                    transitionToSection(selectPlayersNumberBox);
                    selectPlayersNumberPromptLabel.setText(prompt);
                    resetButtonSelection(selectPlayersNumberButtonsBox); // Clear previous selection visuals
                    selectedPlayersNumberInput = null; // Reset internal state
                    break;
                default:
                    // Fallback for any other unexpected or truly generic integer input
                    transitionToSection(genericInputBox);
                    inputPromptLabel.setText(prompt);
                    inputTextField.setVisible(true);
                    inputTextField.setManaged(true);
                    inputTextField.clear();
                    inputOptionsComboBox.setVisible(false);
                    inputOptionsComboBox.setManaged(false);
                    break;
            }
        });
        try {
            return intInputFuture.get(); // Blocks until specific confirm handler completes it
        } catch (Exception e) {
            System.err.println("Error getting integer input for prompt '" + prompt + "': " + e.getMessage());
            Thread.currentThread().interrupt();
            return -1;
        }
    }

    @Override
    public int selectFromOptions(String prompt, List<String> options) {
        selectOptionFuture = new CompletableFuture<>();
        Platform.runLater(() -> {
            System.out.println("DEBUG: selectFromOptions called with prompt: '" + prompt + "' and options: " + options);
            switch (prompt) {
                case "Choose mode:":
                    transitionToSection(modeSelectionBox); // Transition directly to mode selection buttons
                    serverIpVBox.setVisible(true); // Server IP is part of the initial mode selection screen
                    serverIpVBox.setManaged(true);
                    break;
                case "Select player color:":
                    transitionToSection(selectColorBox);
                    selectColorPromptLabel.setText(prompt);
                    List<String> displayColors = new java.util.ArrayList<>();
                    for (String opt : options) {
                        displayColors.add(opt);
                    }
                    populateButtons(selectColorButtonsBox, displayColors, this::handleSelectPlayerColorSelection);
                    selectedGeneralColorInput = null; // Reset internal state BEFORE selection
                    currentSelectColorOptions = options; // Store original options from RMIClient to map back index
                    break;
                default:
                    transitionToSection(genericInputBox);
                    inputPromptLabel.setText(prompt);
                    inputTextField.setVisible(false);
                    inputTextField.setManaged(false);
                    inputOptionsComboBox.setVisible(true);
                    inputOptionsComboBox.setManaged(true);
                    inputOptionsComboBox.setItems(FXCollections.observableArrayList(options));
                    inputOptionsComboBox.getSelectionModel().clearSelection();
                    break;
            }
        });
        try {
            if ("Choose mode:".equals(prompt)) {
                return getGameModeSelection().get(); // Special future for mode selection
            } else {
                return selectOptionFuture.get(); // Generic future for other selectFromOptions
            }
        } catch (Exception e) {
            System.err.println("Error selecting from options for prompt '" + prompt + "': " + e.getMessage());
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
}