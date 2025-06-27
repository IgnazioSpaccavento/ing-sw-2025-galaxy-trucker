package org.example.Network.Client;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.io.FileWriter;
import java.util.Map;

import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleEngine;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.ComponentDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Network.DTO.Component.EmptyData;
import org.example.Player;
import org.example.States.NoActionState;
import org.example.View.TUI.TUIController;
import org.example.View.ViewController;

import static org.example.EnumerationType.ConnectionType.SMOOTH;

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

    private String pendingStateName = null;

    private PrintWriter logWriter;

    private final Object messageLock = new Object();
    private boolean isProcessingMessage = false;

    private final DataConverter dataConverter = new DataConverter();

    public TCPClient(Socket socket, ViewController ui) throws IOException {
        this.socket = socket;
        this.ui = ui;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);

        try {
            this.logWriter = new PrintWriter(new FileWriter("tcp_client_debug.log", true));
            logWriter.println("=== TCP Client started ===");
        } catch (IOException e) {
            System.err.println("Could not create log file: " + e.getMessage());
        }

        if (ui instanceof TUIController) {
            ((TUIController) ui).setRemoteClient(true);
        }
    }

    private void log(String message) {
        if (logWriter != null) {
            logWriter.println(System.currentTimeMillis() + " - " + message);
            logWriter.flush();
        }
    }

    public void run() throws IOException {
        isConnected = true;

        new Thread(() -> {
            try {
                String message;
                while (isConnected && (message = in.readLine()) != null) {
                    synchronized (messageLock) {
                        isProcessingMessage = true;
                        handleServerMessage(message);
                        isProcessingMessage = false;
                    }
                }
            } catch (IOException e) {
                if (isConnected) {
                    ui.displayError("Connection lost: " + e.getMessage());
                }
            }
        }).start();

        String input;
        do {
            synchronized (messageLock) {
                while (isProcessingMessage) {
                    try {
                        messageLock.wait(10);
                    } catch (InterruptedException e) {
                    }
                }
            }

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
        try {
            log("TCPClient: Received message: " + message.substring(0, Math.min(message.length(), 100)) + "...");

            if (message.startsWith("PLAYER_ASSOCIATED:")) {
                String playerData = message.substring("PLAYER_ASSOCIATED:".length()).trim();
                handlePlayerAssociation(playerData);
            } else if (message.startsWith("GAME_NAME:")) {
                String gameNameFromMessage = message.substring("GAME_NAME:".length()).trim();
                setupGameContext(gameNameFromMessage);
            } else if (message.startsWith("GAME_SNAPSHOT:")) {
                String snapshotData = message.substring("GAME_SNAPSHOT:".length()).trim();
                handleGameSnapshot(snapshotData);
            } else if (message.startsWith("SNAPSHOT:")) {
                String snapshotData = message.substring("SNAPSHOT:".length()).trim();
                log("TCPClient: Received SNAPSHOT - Length: " + snapshotData.length());
                handleGameSnapshot(snapshotData);
            } else if (message.startsWith("GAME_STATE:")) {
                String newStateName = message.substring("GAME_STATE:".length()).trim();
                handleGameStateChange(newStateName);
                // Forza aggiornamento immediato della vista
                forceCompleteGameUpdate();
            } else if (message.startsWith("PLAYER_ACTION:")) {
                String actionData = message.substring("PLAYER_ACTION:".length()).trim();
                handlePlayerActionMessage(actionData);
                // Forza aggiornamento per azioni importanti
                if (shouldForceSyncForAction(actionData)) {
                    forceCompleteGameUpdate();
                }
            } else if (message.startsWith("SHIP_UPDATE:")) {
                String playerNick = message.substring("SHIP_UPDATE:".length()).trim();
                handleShipUpdate(playerNick);
                // Forza aggiornamento per aggiornamenti della nave
                forceCompleteGameUpdate();
            } else if (message.startsWith("COMPONENTS_UPDATE")) {
                handleComponentsUpdate();
                // Forza aggiornamento per aggiornamenti dei componenti
                forceCompleteGameUpdate();
            } else if (message.startsWith("REFRESH_VIEW")) {
                handleRefreshView();
                // Forza aggiornamento completo
                forceCompleteGameUpdate();
            } else if (message.startsWith("ERROR:")) {
                String errorMessage = message.substring("ERROR:".length()).trim();
                ui.displayError("Server error: " + errorMessage);
            } else if (message.startsWith("MESSAGE:")) {
                String serverMessage = message.substring("MESSAGE:".length()).trim();
                ui.displayMessage("Server: " + serverMessage);
            } else if (message.startsWith("NOTIFICATION ")) {
                String notification = message.substring("NOTIFICATION ".length()).trim();
                notification = notification.replace("=", "").trim();
                ui.displayMessage(notification);
            } else if (message.equals("MODE_SELECTION")) {
                ui.displayMessage("Choose mode:");
                ui.displayMessage("1 -> Join existing game");
                ui.displayMessage("2 -> Create new game");
            } else if (message.equals("SELECT_GAME")) {
                ui.displayMessage("Enter game name to join:");
            } else if (message.startsWith("GAME_NAME_COMMAND")) {
                ui.displayMessage("Enter new game name:");
            } else if (message.equals("GAME_NAME")) {
                ui.displayMessage("Enter new game name:");
            } else if (message.equals("ACTIVE_GAMES_START")) {
                ui.displayMessage("Available games:");
            } else if (message.startsWith("COLOR_SELECTION_START")) {
                ui.displayMessage("Select player color:");
            } else if (message.startsWith("COLOR_OPTION")) {
                String[] parts = message.split(" ");
                if (parts.length >= 4) {
                    String index = parts[1];
                    String colorCode = parts[2];
                    String colorName = parts[3];
                    ui.displayMessage(index + ") " + colorName);
                }
            } else if (message.equals("COLOR_SELECTION_END")) {
                ui.displayMessage("Enter your choice:");
            } else if (message.startsWith("GAME_NAME_SET:")) {
                String gameName = message.substring("GAME_NAME_SET:".length()).trim();
                ui.displayMessage("Game name set to: " + gameName);
            } else {
                if (message.trim().startsWith("{") && message.trim().endsWith("}")) {
                    handleGameSnapshot(message);
                }
            }
        } catch (Exception e) {
            ui.displayError("Error handling server message: " + e.getMessage());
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

                if (localGame != null) {
                    localGame.setNewPlayer(associatedPlayer);
                    log("TCPClient: Added current player " + associatedPlayer.getNickname() + " to localGame immediately after association");

                    if (ui instanceof TUIController) {
                        TUIController tuiController = (TUIController) ui;

                        GameStateSnapshot snapshot = new GameStateSnapshot();
                        snapshot.setLevel(localGame.getLevel());
                        snapshot.setNumPlayers(localGame.getNumPlayers());
                        snapshot.setStateName(localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "No Action");
                        snapshot.setPlayerNickname(associatedPlayer.getNickname());

                        java.util.Map<String, PlayerShipData> allPlayersData = new java.util.HashMap<>();
                        PlayerShipData playerShipData = new PlayerShipData();
                        playerShipData.setCredit(associatedPlayer.getCredit());
                        if (associatedPlayer.getShip() != null) {
                            playerShipData.setNumAstronaut(associatedPlayer.getShip().getNumAstronaut());
                        } else {
                            playerShipData.setNumAstronaut(0);
                        }
                        allPlayersData.put(associatedPlayer.getNickname(), playerShipData);
                        snapshot.setAllPlayersData(allPlayersData);

                        log("TCPClient: Created immediate snapshot with " + allPlayersData.size() + " players for view update");

                        tuiController.updateSnapshot(snapshot);
                        tuiController.forceUpdate();
                        ui.updateGameView();
                    }
                }

                if (localGame != null && !gameContextSet) {
                    ui.setGameContext(localGame, associatedPlayer);
                    gameContextSet = true;

                    forceTUIUpdateWithLocalSnapshot();

                    log("TCPClient: Requesting snapshot after player association for " + nickname);

                    new Thread(() -> {
                        try {
                            Thread.sleep(1000); // 1 secondo di delay
                            log("TCPClient: Actually requesting snapshot after delay for " + nickname);
                            requestGameSnapshot();
                        } catch (InterruptedException e) {
                            Thread.currentThread().interrupt();
                        } catch (Exception e) {
                            log("TCPClient: Error requesting delayed snapshot: " + e.getMessage());
                        }
                    }).start();

                    if (pendingStateName != null) {
                        log("TCPClient: Applying pending state after player association: " + pendingStateName);
                        String stateToApply = pendingStateName;
                        pendingStateName = null; // Reset per evitare loop
                        handleGameStateChange(stateToApply);
                    }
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

            this.localGame.setLevel(1);
            this.localGame.setNumPlayers(2);

            try {
                GameState defaultState = new NoActionState(this.localGame);
                this.localGame.forceUpdateGameState(defaultState);
            } catch (Exception e) {
                log("Error setting default game state: " + e.getMessage());
            }

            ui.displayMessage("Game name set: " + gameNameFromMessage);

            if (associatedPlayer != null) {
                localGame.setNewPlayer(associatedPlayer);
                log("TCPClient: Added current player " + associatedPlayer.getNickname() + " to localGame during setup");

                if (ui instanceof TUIController) {
                    TUIController tuiController = (TUIController) ui;

                    GameStateSnapshot snapshot = new GameStateSnapshot();
                    snapshot.setLevel(localGame.getLevel());
                    snapshot.setNumPlayers(localGame.getNumPlayers());
                    snapshot.setStateName(localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "No Action");
                    snapshot.setPlayerNickname(associatedPlayer.getNickname());

                    Map<String, PlayerShipData> allPlayersData = new HashMap<>();
                    PlayerShipData playerShipData = new PlayerShipData();
                    playerShipData.setCredit(associatedPlayer.getCredit());
                    if (associatedPlayer.getShip() != null) {
                        playerShipData.setNumAstronaut(associatedPlayer.getShip().getNumAstronaut());
                    } else {
                        playerShipData.setNumAstronaut(0);
                    }
                    allPlayersData.put(associatedPlayer.getNickname(), playerShipData);
                    snapshot.setAllPlayersData(allPlayersData);

                    log("TCPClient: Created immediate snapshot with " + allPlayersData.size() + " players during setup");

                    tuiController.updateSnapshot(snapshot);
                    tuiController.forceUpdate();
                    ui.updateGameView();
                }
            }

            if (associatedPlayer != null && !gameContextSet) {
                ui.setGameContext(localGame, associatedPlayer);
                gameContextSet = true;
                ui.displayMessage("Game context initialized for player: " + associatedPlayer.getNickname());

                forceTUIUpdateWithLocalSnapshot();

                if (pendingStateName != null) {
                    log("TCPClient: Applying pending state after game context setup: " + pendingStateName);
                    String stateToApply = pendingStateName;
                    pendingStateName = null; // Reset per evitare loop
                    handleGameStateChange(stateToApply);
                }
            }
        } catch (Exception e) {
            ui.displayError("Error setting up game context: " + e.getMessage());
        }
    }

    private void forceTUIUpdateWithLocalSnapshot() {
        try {
            if (ui instanceof TUIController && localGame != null && associatedPlayer != null) {
                TUIController tuiController = (TUIController) ui;

                GameStateSnapshot snapshot = new GameStateSnapshot();
                snapshot.setLevel(localGame.getLevel());
                snapshot.setNumPlayers(localGame.getNumPlayers());
                snapshot.setStateName(localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "No Action");
                snapshot.setPlayerNickname(associatedPlayer.getNickname());

                tuiController.updateSnapshot(snapshot);
                tuiController.forceUpdate();
                ui.updateGameView();
            }
        } catch (Exception e) {
            ui.displayError("Error forcing TUI update: " + e.getMessage());
        }
    }

    private void handleGameSnapshot(String snapshotData) {
        try {
            log("TCPClient: Received game snapshot");
            parseAndApplySnapshot(snapshotData);
        } catch (Exception e) {
            ui.displayError("Error handling game snapshot: " + e.getMessage());
        }
    }

    private void parseAndApplySnapshot(String json) {
        try {
            log("TCPClient: parseAndApplySnapshot called with JSON length: " + json.length());
            log("TCPClient: localGame=" + (localGame != null) + ", associatedPlayer=" + (associatedPlayer != null));

            if (localGame != null && associatedPlayer != null) {
                String levelStr = extractJsonValue(json, "level");
                if (levelStr != null) {
                    localGame.setLevel(Integer.parseInt(levelStr));
                }
                String numPlayersStr = extractJsonValue(json, "numPlayers");
                if (numPlayersStr != null) {
                    localGame.setNumPlayers(Integer.parseInt(numPlayersStr));
                    log("TCPClient: Set numPlayers to " + numPlayersStr);
                }
                String stateName = extractJsonValue(json, "stateName");
                if (stateName != null) {
                    String cleanStateName = stateName.replace("\"", "");
                    updateLocalGameState(cleanStateName);
                } else {
                    if (localGame.getCurrState() == null) {
                        try {
                            org.example.GameState defaultState = new NoActionState(localGame);
                            localGame.forceUpdateGameState(defaultState);
                        } catch (Exception e) {
                            log("Error setting default state: " + e.getMessage());
                        }
                    }
                }
                log("TCPClient: Clearing players before adding new ones from JSON");
                localGame.clearPlayers();
                if (associatedPlayer != null) {
                    localGame.setNewPlayer(associatedPlayer);
                    log("TCPClient: Added current player " + associatedPlayer.getNickname() + " to localGame");
                }
                addOtherPlayersFromJson(json);
                log("TCPClient: After adding all players, connected players count: " + localGame.getConnectedPlayers());
                log("TCPClient: Connected players list: " + localGame.getConnectedPlayersList().stream().map(p -> p.getNickname()).toList());
                GameStateSnapshot snapshot = createGameStateSnapshotFromJson(json);
                if (snapshot != null && snapshot.getPlayerShip() != null && associatedPlayer != null) {
                    dataConverter.updatePlayerFromSnapshot(snapshot.getPlayerShip(), associatedPlayer);
                    log("TCPClient: Aggiornato associatedPlayer dalla snapshot dopo riconnessione");
                }
                if (ui instanceof TUIController) {
                    if (snapshot != null) {
                        TUIController tuiController = (TUIController) ui;
                        if (!tuiController.isInitialized() && localGame != null && associatedPlayer != null) {
                            ui.setGameContext(localGame, associatedPlayer);
                        }
                        tuiController.updateSnapshot(snapshot);
                        tuiController.forceUpdate();
                        tuiController.refreshView();
                        ui.updateGameView();
                        log("TCPClient: Updated TUI from JSON snapshot with " + snapshot.getAllPlayersData().size() + " players");
                    }
                }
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
        } else if (json.charAt(startIndex) == '[') {
            int bracketCount = 1;
            endIndex = startIndex + 1;
            while (endIndex < json.length() && bracketCount > 0) {
                if (json.charAt(endIndex) == '[') bracketCount++;
                else if (json.charAt(endIndex) == ']') bracketCount--;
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

    private Component createMockComponent(String componentType) {
        try {
            return switch (componentType) {
                case "BatteryComponent" -> new BatteryComponent(
                        SMOOTH,
                        SMOOTH,
                        SMOOTH,
                        SMOOTH,
                        999, 3
                );
                case "CargoHold" -> new CargoHold(
                        SMOOTH,
                        SMOOTH,
                        SMOOTH,
                        SMOOTH,
                        999, false, 2
                );
                case "SingleEngine" -> new SingleEngine(
                        SMOOTH,
                        SMOOTH,
                        SMOOTH,
                        SMOOTH,
                        999
                );
                case "DoubleEngine" -> new DoubleEngine(
                        SMOOTH,
                        SMOOTH,
                        SMOOTH,
                        SMOOTH,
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
            log("TCPClient: otherPlayersStr from JSON: " + otherPlayersStr);

            if (otherPlayersStr != null && !otherPlayersStr.equals("[]")) {
                int startIndex = otherPlayersStr.indexOf('[');
                int endIndex = otherPlayersStr.lastIndexOf(']');

                if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                    String playersContent = otherPlayersStr.substring(startIndex + 1, endIndex);
                    log("TCPClient: playersContent: " + playersContent);

                    int braceCount = 0;
                    int lastStart = 0;
                    for (int i = 0; i < playersContent.length(); i++) {
                        char c = playersContent.charAt(i);
                        if (c == '{') {
                            if (braceCount == 0) {
                                lastStart = i;
                            }
                            braceCount++;
                        } else if (c == '}') {
                            braceCount--;
                            if (braceCount == 0) {
                                String playerObj = playersContent.substring(lastStart, i + 1);
                                log("TCPClient: Adding player from JSON: " + playerObj);

                                addPlayerFromJson(playerObj);
                            }
                        }
                    }
                } else {
                    log("TCPClient: Invalid array format in otherPlayers: " + otherPlayersStr);
                }
            } else {
                log("TCPClient: No other players found in JSON or empty array");
            }
        } catch (Exception e) {
            log("TCPClient: Error parsing other players: " + e.getMessage());
        }
    }

    private void addPlayerFromJson(String playerJson) {
        try {
            String nickname = extractJsonValue(playerJson, "nickname");
            String colorStr = extractJsonValue(playerJson, "color");

            if (nickname != null && colorStr != null) {
                nickname = nickname.replace("\"", "");
                colorStr = colorStr.replace("\"", "");

                boolean playerExists = false;
                for (Player p : localGame.getConnectedPlayersList()) {
                    if (p.getNickname().equals(nickname)) {
                        playerExists = true;
                        log("TCPClient: Player " + nickname + " already exists, skipping");
                        break;
                    }
                }

                if (!playerExists) {
                    Color playerColor = getColorFromString(colorStr);
                    Player mockPlayer = new Player(nickname, playerColor, localGame.getLevel());

                    localGame.setNewPlayer(mockPlayer);
                    log("TCPClient: Successfully added player " + nickname + " to localGame. Total players: " + localGame.getConnectedPlayers());
                }
            } else {
                log("TCPClient: Failed to extract nickname or color from: " + playerJson);
            }
        } catch (Exception e) {
            log("TCPClient: Error adding player from JSON: " + e.getMessage());
        }
    }

    private void requestGameSnapshot() {
        try {
            if (isConnected && out != null) {
                log("TCPClient: Requesting game snapshot from server");
                out.println("REQUEST_SNAPSHOT");
                out.flush();
            }
        } catch (Exception e) {
            log("Error requesting game snapshot: " + e.getMessage());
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

                if (ui instanceof TUIController) {
                    try {
                        GameState mockState;

                        if ("Populate Ship State".equals(stateName)) {
                            mockState = new NoActionState(localGame) {
                                @Override
                                public String stateToString() {
                                    return "Waiting Players";
                                }
                            };
                            ui.displayMessage("Waiting for all players to be ready...");
                        } else if ("Draw Card".equals(stateName)) {
                            mockState = new NoActionState(localGame) {
                                @Override
                                public String stateToString() {
                                    return "Draw Card";
                                }
                            };
                            ui.displayMessage("Game is starting! Draw a card to begin...");
                        } else {
                            mockState = new NoActionState(localGame) {
                                @Override
                                public String stateToString() {
                                    return stateName != null ? stateName : "Unknown";
                                }
                            };
                        }

                        localGame.forceUpdateGameState(mockState);

                    } catch (Exception e) {
                        log("Error updating game state: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            ui.displayError("Error in updateLocalGameState: " + e.getMessage());
        }
    }
    private void cleanup() {
        try {
            isConnected = false;
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
            if (in != null) {
                in.close();
            }
            if (out != null) {
                out.close();
            }
            if (logWriter != null) {
                logWriter.close();
            }
            if (ui instanceof TUIController) {
                ((TUIController) ui).cleanup();
            }
        } catch (Exception e) {
            log("Cleanup error: " + e.getMessage());
        }

        ui.displayMessage("Disconnected from server. Goodbye!");
    }

    private GameStateSnapshot createGameStateSnapshotFromJson(String json) {
        try {
            GameStateSnapshot snapshot = new GameStateSnapshot();

            String levelStr = extractJsonValue(json, "level");
            if (levelStr != null) {
                snapshot.setLevel(Integer.parseInt(levelStr));
            }

            String numPlayersStr = extractJsonValue(json, "numPlayers");
            if (numPlayersStr != null) {
                snapshot.setNumPlayers(Integer.parseInt(numPlayersStr));
            }

            String stateName = extractJsonValue(json, "stateName");
            if (stateName != null) {
                snapshot.setStateName(stateName.replace("\"", ""));
            }

            String playerNickname = extractJsonValue(json, "playerNickname");
            if (playerNickname != null) {
                snapshot.setPlayerNickname(playerNickname.replace("\"", ""));
            }

            String playerShipStr = extractJsonValue(json, "playerShip");
            if (playerShipStr != null && associatedPlayer != null) {
                PlayerShipData playerShipData = new PlayerShipData();

                String creditStr = extractJsonValue(playerShipStr, "credit");
                if (creditStr != null) {
                    playerShipData.setCredit(Integer.parseInt(creditStr));
                } else {
                    playerShipData.setCredit(associatedPlayer.getCredit());
                }

                String numAstronautStr = extractJsonValue(playerShipStr, "numAstronaut");
                if (numAstronautStr != null) {
                    playerShipData.setNumAstronaut(Integer.parseInt(numAstronautStr));
                } else {
                    playerShipData.setNumAstronaut(associatedPlayer.getShip().getNumAstronaut());
                }

                String bookedComponentsStr = extractJsonValue(playerShipStr, "bookedComponents");
                if (bookedComponentsStr != null && !bookedComponentsStr.equals("[]")) {
                    List<ComponentData> bookedComponents = new ArrayList<>();
                    String content = bookedComponentsStr.trim();
                    if (content.startsWith("[") && content.endsWith("]")) {
                        content = content.substring(1, content.length() - 1);
                        if (!content.isEmpty()) {
                            String[] ids = content.split(",");
                            for (String idStr : ids) {
                                try {
                                    int id = Integer.parseInt(idStr.trim());
                                    ComponentData componentData = new EmptyData(id, "Unknown", true);
                                    componentData.setFrontConnection("SMOOTH");
                                    componentData.setRightConnection("SMOOTH");
                                    componentData.setBackConnection("SMOOTH");
                                    componentData.setLeftConnection("SMOOTH");
                                    bookedComponents.add(componentData);
                                } catch (NumberFormatException e) {
                                    log("Error parsing booked component ID: " + idStr);
                                }
                            }
                        }
                    }
                    playerShipData.setBookedComponents(bookedComponents);
                }

                snapshot.setPlayerShip(playerShipData);
            }

            if (localGame != null) {
                updateLocalGameFromJson(json);

                Map<String, PlayerShipData> allPlayersData = new HashMap<>();

                for (Player player : localGame.getConnectedPlayersList()) {
                    PlayerShipData playerData = new PlayerShipData();
                    playerData.setCredit(player.getCredit());
                    if (player.getShip() != null) {
                        playerData.setNumAstronaut(player.getShip().getNumAstronaut());
                    } else {
                        playerData.setNumAstronaut(0);
                    }
                    allPlayersData.put(player.getNickname(), playerData);
                }

                snapshot.setAllPlayersData(allPlayersData);

                log("TCPClient: Created snapshot with " + allPlayersData.size() + " players in allPlayersData");
            }

            if ("Ship Building".equals(snapshot.getStateName())) {
                ShipBuildingStateSnapshot shipBuildingSnapshot = new ShipBuildingStateSnapshot();

                String uncoveredComponentsStr = extractJsonValue(json, "uncoveredComponents");
                if (uncoveredComponentsStr != null && !uncoveredComponentsStr.equals("[]")) {
                    List<ComponentData> uncoveredComponents = parseUncoveredComponents(uncoveredComponentsStr);
                    shipBuildingSnapshot.setUncoveredComponents(uncoveredComponents);
                    log("TCPClient: Added " + uncoveredComponents.size() + " uncovered components to snapshot");
                } else {
                    shipBuildingSnapshot.setUncoveredComponents(new ArrayList<>());
                    log("TCPClient: No uncovered components in JSON");
                }

                String componentsCountStr = extractJsonValue(json, "componentsCount");
                if (componentsCountStr != null) {
                    shipBuildingSnapshot.setComponentsCount(Integer.parseInt(componentsCountStr));
                    log("TCPClient: Components count from JSON: " + componentsCountStr);
                }

                List<Integer> smallDecksCount = new ArrayList<>();
                smallDecksCount.add(4);
                smallDecksCount.add(4);
                smallDecksCount.add(4);
                shipBuildingSnapshot.setSmallDecksCount(smallDecksCount);

                snapshot.setShipBuildingStateSnapshot(shipBuildingSnapshot);
            }

            return snapshot;

        } catch (Exception e) {
            ui.displayError("Error creating GameStateSnapshot: " + e.getMessage());
            return null;
        }
    }

    private List<ComponentData> parseUncoveredComponents(String uncoveredComponentsStr) {
        List<ComponentData> uncoveredComponents = new ArrayList<>();

        try {
            String content = uncoveredComponentsStr.trim();
            if (content.startsWith("[") && content.endsWith("]")) {
                content = content.substring(1, content.length() - 1);
            }

            if (content.isEmpty()) {
                return uncoveredComponents;
            }

            String[] componentStrings = content.split("\\}\\s*,\\s*\\{");

            for (String componentStr : componentStrings) {
                componentStr = componentStr.replaceAll("[{}]", "");

                String type = null;
                String idStr = null;

                String[] fields = componentStr.split(",");
                for (String field : fields) {
                    String[] keyValue = field.split(":");
                    if (keyValue.length == 2) {
                        String key = keyValue[0].trim().replace("\"", "");
                        String value = keyValue[1].trim().replace("\"", "");

                        if ("type".equals(key)) {
                            type = value;
                        } else if ("id".equals(key)) {
                            idStr = value;
                        }
                    }
                }

                if (type != null && idStr != null) {
                    try {
                        int id = Integer.parseInt(idStr);
                        ComponentData componentData = new EmptyData(id, type, true);
                        componentData.setFrontConnection("SMOOTH");
                        componentData.setRightConnection("SMOOTH");
                        componentData.setBackConnection("SMOOTH");
                        componentData.setLeftConnection("SMOOTH");
                        uncoveredComponents.add(componentData);
                    } catch (NumberFormatException e) {
                        log("Error parsing component ID: " + idStr);
                    }
                }
            }
        } catch (Exception e) {
            log("Error parsing uncovered components: " + e.getMessage());
        }

        return uncoveredComponents;
    }

    private void handleGameStateChange(String newStateName) {
        try {
            log("TCPClient: Received GAME_STATE: " + newStateName);
            log("TCPClient: Context ready? localGame=" + (localGame != null) + ", associatedPlayer=" + (associatedPlayer != null) + ", gameContextSet=" + gameContextSet);

            if (localGame == null || associatedPlayer == null || !gameContextSet) {
                log("TCPClient: Context not ready, buffering state: " + newStateName);
                pendingStateName = newStateName;
                return;
            }

            log("TCPClient: Context ready, applying state: " + newStateName);
            ui.displayMessage("Game state changed to: " + newStateName);

            if (localGame != null) {
                updateLocalGameState(newStateName);
            }

            log("TCPClient: Requesting snapshot after game state change");
            requestGameSnapshot();

            if (ui instanceof TUIController) {
                TUIController tuiController = (TUIController) ui;
                tuiController.forceUpdate();

                log("TCPClient: TUI updated, current state: " +
                    (localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "null"));
            }

            if ("Draw Card".equals(newStateName)) {
                ui.displayMessage("All players are ready! Game is starting...");

                forceCompleteGameUpdate();
            }

        } catch (Exception e) {
            ui.displayError("Error handling game state change: " + e.getMessage());
        }
    }

    private void handlePlayerActionMessage(String actionData) {
        try {
            log("TCPClient: handlePlayerActionMessage called with: " + actionData);
            String[] parts = actionData.split("\\|");
            if (parts.length >= 2) {
                String playerNick = parts[0];
                String action = parts[1];
                String details = parts.length > 2 ? parts[2] : "";

                log("TCPClient: Processing action - Player: " + playerNick + ", Action: " + action + ", Details: " + details);

                if ("SYSTEM".equals(playerNick)) {
                    ui.displayMessage("System: " + details);

                    if ("playerJoined".equals(action)) {
                        String newPlayerNick = details.replace(" joined the game", "").trim();

                        log("Processing playerJoined for: " + newPlayerNick);
                        log("Current localGame connected players: " + (localGame != null ? localGame.getConnectedPlayers() : "null"));

                        log("TCPClient: Requesting snapshot after player joined");
                        requestGameSnapshot();

                        if (ui instanceof TUIController && localGame != null && associatedPlayer != null) {
                            TUIController tuiController = (TUIController) ui;

                            GameStateSnapshot snapshot = new GameStateSnapshot();
                            snapshot.setLevel(localGame.getLevel());
                            snapshot.setNumPlayers(localGame.getNumPlayers());
                            snapshot.setStateName(localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "No Action");
                            snapshot.setPlayerNickname(associatedPlayer.getNickname());

                            java.util.Map<String, PlayerShipData> allPlayersData = new java.util.HashMap<>();

                            for (Player player : localGame.getConnectedPlayersList()) {
                                PlayerShipData playerData = new PlayerShipData();
                                playerData.setCredit(player.getCredit());
                                if (player.getShip() != null) {
                                    playerData.setNumAstronaut(player.getShip().getNumAstronaut());
                                } else {
                                    playerData.setNumAstronaut(0);
                                }
                                allPlayersData.put(player.getNickname(), playerData);
                            }

                            snapshot.setAllPlayersData(allPlayersData);

                            log("Created manual snapshot with " + allPlayersData.size() + " players: " + allPlayersData.keySet());

                            tuiController.updateSnapshot(snapshot);
                            tuiController.forceUpdate();
                            tuiController.refreshView();

                            log("Updated TUI with manual snapshot");

                            if (localGame.getConnectedPlayers() >= localGame.getNumPlayers()) {
                                ui.displayMessage("All players have joined! You can now start the game.");

                                forceCompleteGameUpdate();
                            }
                        }
                    }
                } else if (associatedPlayer != null && playerNick.equals(associatedPlayer.getNickname())) {
                    if (!action.contains("Component") && !action.equals("takeComponent") &&
                            !action.equals("putComponent") && !action.equals("bookComponent") &&
                            !action.equals("leaveComponent") && !action.equals("shiftComponent")) {
                        ui.displayMessage(action + " completed");
                    }
                } else {
                    ui.displayMessage(playerNick + " " + action +
                            (details != null && !details.isEmpty() ? " - " + details : ""));
                }

                // Aggiorna immediatamente la vista per azioni importanti (solo per TCP)
                if (shouldForceSyncForAction(action)) {
                    log("TCPClient: Forcing immediate update for critical action: " + action);

                    // Aggiorna immediatamente la vista TUI
                    if (ui instanceof TUIController) {
                        TUIController tuiController = (TUIController) ui;
                        tuiController.forceUpdate();
                        tuiController.refreshView();
                        ui.updateGameView();
                        log("TCPClient: Immediate TUI update completed for action: " + action);
                    }

                    // Richiedi anche una snapshot per sincronizzazione completa
                    requestGameSnapshot();
                }
            }
        } catch (Exception e) {
            ui.displayError("Error handling player action message: " + e.getMessage());
        }
    }

    private void handleShipUpdate(String playerNick) {
        try {
            log("TCPClient: handleShipUpdate called for player: " + playerNick);

            if (associatedPlayer != null && playerNick.equals(associatedPlayer.getNickname())) {
                ui.displayMessage("Your ship has been updated!");
            } else {
                ui.displayMessage(playerNick + "'s ship has been updated");
            }

            // Aggiorna immediatamente la vista TUI
            if (ui instanceof TUIController) {
                TUIController tuiController = (TUIController) ui;
                tuiController.forceUpdate();
                tuiController.refreshView();
                ui.updateGameView();
                log("TCPClient: Immediate TUI update completed for ship update");
            }

            log("TCPClient: Requesting snapshot after ship update");
            requestGameSnapshot();
        } catch (Exception e) {
            ui.displayError("Error handling ship update: " + e.getMessage());
        }
    }

    private void handleComponentsUpdate() {
        try {
            log("TCPClient: handleComponentsUpdate called");
            ui.displayMessage("Components have been updated!");

            // Aggiorna immediatamente la vista TUI
            if (ui instanceof TUIController) {
                TUIController tuiController = (TUIController) ui;
                tuiController.forceUpdate();
                tuiController.refreshView();
                ui.updateGameView();
                log("TCPClient: Immediate TUI update completed for components update");
            }

            log("TCPClient: Requesting snapshot after components update");
            requestGameSnapshot();
        } catch (Exception e) {
            ui.displayError("Error handling components update: " + e.getMessage());
        }
    }

    /**
     * Determina se un'azione richiede sincronizzazione immediata (come in RMIClient)
     */
    private boolean shouldForceSyncForAction(String action) {
        return action != null && (
                action.contains("takeComponent") ||
                        action.contains("putComponent") ||
                        action.contains("leaveComponent") ||
                        action.contains("takeUncoveredComponent") ||
                        action.contains("bookComponent") ||
                        action.contains("throwComponent") ||
                        action.contains("ready") ||
                        action.contains("finishShip")
        );
    }

    private void handleRefreshView() {
        try {
            ui.displayMessage("Refreshing view...");

            if (ui instanceof TUIController) {
                TUIController tuiController = (TUIController) ui;
                tuiController.forceUpdate();
                tuiController.refreshView();
            }
        } catch (Exception e) {
            ui.displayError("Error handling refresh view: " + e.getMessage());
        }
    }

    private void forceCompleteGameUpdate() {
        try {
            log("TCPClient: Forcing complete game update");

            // Richiedi una nuova snapshot dal server
            requestGameSnapshot();

            // Aggiorna la vista TUI
            if (ui instanceof TUIController) {
                TUIController tuiController = (TUIController) ui;
                tuiController.forceUpdate();
                tuiController.refreshView();
                ui.updateGameView();
            }

            log("TCPClient: Complete game update completed");
        } catch (Exception e) {
            log("Error in forceCompleteGameUpdate: " + e.getMessage());
        }
    }

    /**
     * Sincronizza lo stato locale con il server (come in RMIClient)
     */
    private void performSync() throws Exception {
        if (gameName != null && associatedPlayer != null && localGame != null) {
            performImmediateSync();
        }
    }

    /**
     * Sincronizzazione immediata (per eventi critici)
     */
    private void performImmediateSync() throws Exception {
        if (gameName != null && associatedPlayer != null && localGame != null) {
            updateUIView();
        }
    }

    private void updateUIView() {
        if (ui instanceof TUIController) {
            TUIController tuiController = (TUIController) ui;
            tuiController.forceUpdate();
        }
        ui.updateGameView();
    }

    private void updateLocalGameFromJson(String json) {
        try {
            log("TCPClient: Updating localGame from JSON");
            if (localGame != null && associatedPlayer != null) {
                boolean currentPlayerExists = false;
                for (Player p : localGame.getConnectedPlayersList()) {
                    if (p.getNickname().equals(associatedPlayer.getNickname())) {
                        currentPlayerExists = true;
                        break;
                    }
                }
                if (!currentPlayerExists) {
                    localGame.setNewPlayer(associatedPlayer);
                    log("TCPClient: Added current player " + associatedPlayer.getNickname() + " to localGame");
                }

                log("TCPClient: Before adding other players, connected players count: " + localGame.getConnectedPlayers());

                addOtherPlayersFromJson(json);

                log("TCPClient: After adding other players, connected players count: " + localGame.getConnectedPlayers());
                log("TCPClient: Connected players list: " + localGame.getConnectedPlayersList().stream().map(p -> p.getNickname()).toList());
            }
        } catch (Exception e) {
            log("Error updating localGame from JSON: " + e.getMessage());
        }
    }
}
