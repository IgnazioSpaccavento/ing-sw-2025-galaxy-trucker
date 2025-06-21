package org.example.Network.Client;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleEngine;
import org.example.Game;
import org.example.Player;
import org.example.View.TUI.TUIController;
import org.example.View.ViewController;

public class TCPClient {
    private final Socket socket;
    private final ViewController ui;
    private final BufferedReader in;
    private final PrintWriter out;
    private boolean isConnected = false;

    private Game localGame;
    private Player associatedPlayer;
    private String gameName;
    private boolean gameContextSet = false;



    public TCPClient(Socket socket, ViewController ui) throws IOException {
        this.socket = socket;
        this.ui = ui;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);

        if (ui instanceof TUIController) {
            ((TUIController) ui).setRemoteClient(true);
        }
    }


    public void run() throws IOException {
        isConnected = true;

        // Server/Client
        new Thread(() -> {
            try {
                String message;
                while (isConnected && (message = in.readLine()) != null) {
                    handleServerMessage(message);
                }
            } catch (IOException e) {
                if (isConnected) {
                    ui.displayError("Connection lost: " + e.getMessage());
                }
            }
        }).start();

        // Client/Server
        String input;
        do {
            input = ui.getUserInput("");
            if (input != null && !input.isEmpty()) {
                if (input.equals("quit")) {
                    break;
                }
                if (isConnected) {
                    out.println(input);
                }
            }
        } while (isConnected);

        cleanup();
    }

    private void handleServerMessage(String message) {
        if (message.startsWith("NOTIFICATION")) {
            String notificationContent = message.substring(12);

            if (notificationContent.startsWith("COMPONENT_TAKEN:")) {
                String componentInfo = notificationContent.substring(16);
                ui.displayMessage("Component taken: " + componentInfo);

                new Thread(() -> {
                    try {
                        Thread.sleep(500);
                        requestGameSnapshot();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            } else {
                ui.displayMessage(notificationContent);
            }
        }
        else if (message.startsWith("ERROR")) {
            ui.displayError(message.substring(5));
        }
        else if(message.equals("MODE_SELECTION")){
            ui.displayMessage("1 -> Join existing game");
            ui.displayMessage("2 -> Create new game");
            ui.displayMessage("Choose (1-2)");
        }
        else if (message.equals("GAME_NAME")){
            ui.displayMessage("Enter new game name:");
        }
        else if (message.equals("ACTIVE_GAMES_START")){
            ui.displayMessage("Active rooms:");
        }
        else if (message.equals("SELECT_GAME")){
            ui.displayMessage("Enter game name to join:");
        }
        else if (message.equals("COLOR_SELECTION_START")) {
            ui.displayMessage("Please select your color:");
        }
        else if (message.startsWith("COLOR_OPTION ")) {
            String[] parts = message.split(" ", 4);
            if (parts.length >= 4) {
                String index = parts[1];
                String colorName = parts[3];
                ui.displayMessage(index + " -> " + colorName);
            }

        }
        else if (message.equals("COLOR_SELECTION_END")) {
            ui.displayMessage("Choose:");
        }
        else if (message.startsWith("GAME_STATE:")) {
            String newState = message.substring(11);
            ui.displayMessage("Game state: " + newState);
            updateLocalGameState(newState);
            new Thread(() -> {
                try {
                    Thread.sleep(300);
                    requestGameSnapshot();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }).start();
        } else if (message.startsWith("x_UPDATE:")) {
            String playerNick = message.substring(12);

            if (associatedPlayer != null && playerNick.equals(associatedPlayer.getNickname())) {
            } else {
                ui.displayMessage("Ship updated for: " + playerNick);
                requestGameSnapshot();
                updateUI();
            }
        } else if (message.startsWith("COMPONENTS_UPDATE")) {
            ui.displayMessage("Components updated");
            updateUI();
        } else if (message.startsWith("PLAYER_ACTION:")) {
            String actionData = message.substring(14);
            String[] parts = actionData.split("\\|", 3);
            if (parts.length >= 2) {
                String playerNick = parts[0];
                String action = parts[1];
                String details = parts.length > 2 ? parts[2] : "";

                if ("SYSTEM".equals(playerNick)) {
                    ui.displayMessage(details);
                } else {
                    ui.displayMessage("👤 " + playerNick + " " + action +
                            (details.isEmpty() ? "" : " - " + details));
                }
            }
        } else if (message.startsWith("REFRESH_VIEW")) {
            updateUI();
        } else if (message.startsWith("GAME_SNAPSHOT:")) {
            handleGameSnapshot(message.substring(14));
        } else if (message.startsWith("PLAYER_ASSOCIATED:")) {
            handlePlayerAssociation(message.substring(18));
        } else if (message.startsWith("GAME_NAME_SET:")) {
            String gameNameFromMessage = message.substring(14);
            setupGameContext(gameNameFromMessage);
        }
    }

    private void handlePlayerAssociation(String playerData) {
        try {
            String[] parts = playerData.split(",");
            if (parts.length >= 3) {
                String nickname = parts[0];
                String colorStr = parts[1];
                int level = Integer.parseInt(parts[2]);

                Color playerColor = getColorFromString(colorStr);
                this.associatedPlayer = new Player(nickname, playerColor, level);

                ui.displayMessage("Player associated: " + nickname + " (" + colorStr + ", Level " + level + ")");

                if (localGame != null && !gameContextSet) {
                    ui.setGameContext(localGame, associatedPlayer);
                    gameContextSet = true;
                    ui.displayMessage("Game context initialized for player: " + nickname);

                    new Thread(() -> {
                        try {
                            Thread.sleep(1000);
                            requestGameSnapshot();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        }
                    }).start();
                }
            }
        } catch (Exception e) {
            ui.displayError("Error handling player association: " + e.getMessage());
        }
    }

    private void setupGameContext(String gameNameFromMessage) {
        try {
            this.gameName = gameNameFromMessage;
            this.localGame = new Game();

            ui.displayMessage("Game name set: " + gameNameFromMessage);

            if (associatedPlayer != null && !gameContextSet) {
                ui.setGameContext(localGame, associatedPlayer);
                gameContextSet = true;
                ui.displayMessage("Game context initialized for player: " + associatedPlayer.getNickname());

                new Thread(() -> {
                    try {
                        Thread.sleep(1000);
                        requestGameSnapshot();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }).start();
            }
        } catch (Exception e) {
            ui.displayError("Error setting up game context: " + e.getMessage());
        }
    }

    private void handleGameSnapshot(String snapshotData) {
        try {
            if (snapshotData.startsWith("{") && snapshotData.endsWith("}")) {
                String stateName = extractJsonValue(snapshotData, "stateName");

                parseAndApplySnapshot(snapshotData);
            } else if (snapshotData.contains("error")) {
                ui.displayError("Snapshot error: " + snapshotData);
            } else {
                ui.displayMessage("Received legacy snapshot format");
            }
            updateUI();
        } catch (Exception e) {
            ui.displayError("Error handling game snapshot: " + e.getMessage());
        }
    }

    private void parseAndApplySnapshot(String json) {
        try {
            if (localGame != null && associatedPlayer != null) {

                String levelStr = extractJsonValue(json, "level");
                if (levelStr != null) {
                    localGame.setLevel(Integer.parseInt(levelStr));
                }

                String numPlayersStr = extractJsonValue(json, "numPlayers");
                if (numPlayersStr != null) {
                    localGame.setNumPlayers(Integer.parseInt(numPlayersStr));
                }

                String stateName = extractJsonValue(json, "stateName");
                if (stateName != null) {
                    String cleanStateName = stateName.replace("\"", "");
                    updateLocalGameState(cleanStateName);
                    ui.displayMessage("State synchronized: " + cleanStateName);
                }

                String playerShipStr = extractJsonValue(json, "playerShip");
                if (playerShipStr != null) {
                    String tookComponentStr = extractJsonValue(playerShipStr, "tookComponent");

                    if (tookComponentStr != null && !tookComponentStr.equals("null")) {
                        String componentType = extractJsonValue(tookComponentStr, "type");
                        String componentId = extractJsonValue(tookComponentStr, "id");

                        if (componentType != null) {
                            String cleanType = componentType.replace("\"", "");
                            simulateTookComponent(cleanType);
                        }
                    } else {
                        if (associatedPlayer.getShip().getTookComponent() != null) {
                            associatedPlayer.getShip().leaveComponent();
                        }
                    }
                }

                localGame.clearPlayers();
                localGame.setNewPlayer(associatedPlayer);

                addOtherPlayersFromJson(json);

            }
        } catch (Exception e) {
            ui.displayError("Error parsing snapshot: " + e.getMessage());
        }
    }

    private String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) return null;

        startIndex += searchKey.length();
        int endIndex;

        if (json.charAt(startIndex) == '{') {
            int braceCount = 1;
            endIndex = startIndex + 1;
            while (endIndex < json.length() && braceCount > 0) {
                if (json.charAt(endIndex) == '{') braceCount++;
                else if (json.charAt(endIndex) == '}') braceCount--;
                endIndex++;
            }
        } else {
            endIndex = startIndex;
            while (endIndex < json.length() && json.charAt(endIndex) != ',' && json.charAt(endIndex) != '}') {
                endIndex++;
            }
        }

        return json.substring(startIndex, endIndex).trim();
    }

    private void simulateTookComponent(String componentType) {
        try {
            Component mockComponent = createMockComponent(componentType);
            if (mockComponent != null) {
                if (associatedPlayer.getShip().getTookComponent() != null) {
                    associatedPlayer.getShip().leaveComponent();
                }

                associatedPlayer.getShip().takeComponent(mockComponent);

                ui.displayMessage("Took component updated: " + componentType);
            }
        } catch (Exception e) {
            ui.displayError("Error simulating took component: " + e.getMessage());
        }
    }

    private Component createMockComponent(String componentType) {
        try {
            return switch (componentType) {
                case "BatteryComponent" -> new BatteryComponent(
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        999, 3
                );
                case "CargoHold" -> new CargoHold(
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        999, false, 2
                );
                case "SingleEngine" -> new SingleEngine(
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        999
                );
                case "DoubleEngine" -> new DoubleEngine(
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        org.example.EnumerationType.ConnectionType.SMOOTH,
                        999
                );
                default -> null;
            };
        } catch (Exception e) {
            return null;
        }
    }

    private void addOtherPlayersFromJson(String json) {
        try {
            String otherPlayersStr = extractJsonValue(json, "otherPlayers");
            if (otherPlayersStr != null && !otherPlayersStr.equals("[]")) {
                Player mockPlayer = new Player("OtherPlayer", Color.GREEN, localGame.getLevel());
                localGame.setNewPlayer(mockPlayer);
            }
        } catch (Exception e) {
            // Non è critico se fallisce
        }
    }

    private void requestGameSnapshot() {
        if (associatedPlayer != null && gameName != null) {
            String command = "REQUEST_SNAPSHOT " + gameName + " " + associatedPlayer.getNickname();
            out.println(command);
        }
    }

    private void updateUI() {
        try {
            if (ui instanceof TUIController) {
                ((TUIController) ui).forceUpdate();
            } else {
                ui.updateGameView();
            }
        } catch (Exception e) {
            ui.displayError("UI update error: " + e.getMessage());
        }
    }

    private Color getColorFromString(String colorStr) {
        if (colorStr == null || colorStr.trim().isEmpty()) {
            return Color.BLACK;
        }

        return switch (colorStr.toLowerCase()) {
            case "red", "r" -> Color.RED;
            case "green", "g" -> Color.GREEN;
            case "blue", "b" -> Color.BLUE;
            case "yellow", "y" -> Color.YELLOW;
            case "black" -> Color.BLACK;
            case "pink" -> Color.PINK;
            default -> Color.BLACK;
        };
    }

    private void updateLocalGameState(String stateName) {
        try {

            if (localGame != null) {
                localGame.setLevel(1);
                localGame.setNumPlayers(2);

                if (associatedPlayer != null) {
                    localGame.clearPlayers();
                    localGame.setNewPlayer(associatedPlayer);

                    if ("Ship Building".equals(stateName) || "No action".equals(stateName)) {
                        try {
                            Player mockPlayer = new Player("OtherPlayer", java.awt.Color.GREEN, 1);
                            localGame.setNewPlayer(mockPlayer);
                        } catch (Exception e) {
                            System.err.println("Error adding mock player: " + e.getMessage());
                        }
                    }
                }

                if (ui instanceof org.example.View.TUI.TUIController) {
                    try {
                        org.example.GameState mockState = new org.example.States.NoActionState(localGame) {
                            @Override
                            public String stateToString() {
                                return stateName != null ? stateName : "Unknown";
                            }
                        };

                        localGame.forceUpdateGameState(mockState);

                    } catch (Exception e) {
                        System.err.println("Error updating game state: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            ui.displayError("Error in updateLocalGameState: " + e.getMessage());
        }
    }
    private void cleanup() {
        isConnected = false;

        try {

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

            if (ui instanceof TUIController) {
                ((TUIController) ui).cleanup();
            }

        } catch (Exception e) {
            System.err.println("Cleanup error: " + e.getMessage());
        }

        ui.displayMessage("Disconnected from server. Goodbye!");
    }
}