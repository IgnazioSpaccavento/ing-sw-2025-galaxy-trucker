package org.example.Network.Client;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;
import java.io.FileWriter;

import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleEngine;
import org.example.Game;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.ComponentDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.ShipBuildingStateSnapshot;
import org.example.Network.DTO.Component.EmptyData;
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

    // NUOVO: Buffer per lo stato pendente quando il contesto non è ancora pronto
    private String pendingStateName = null;

    // NUOVO: Logger per debug
    private PrintWriter logWriter;

    // NUOVO: Lock per sincronizzare input e output
    private final Object messageLock = new Object();
    private boolean isProcessingMessage = false;

    public TCPClient(Socket socket, ViewController ui) throws IOException {
        this.socket = socket;
        this.ui = ui;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);

        // Inizializza il logger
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

        // Server/Client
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

        // Client/Server
        String input;
        do {
            // Aspetta che non ci siano messaggi in elaborazione
            synchronized (messageLock) {
                while (isProcessingMessage) {
                    try {
                        messageLock.wait(10); // Aspetta max 10ms
                    } catch (InterruptedException e) {
                        // Ignora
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
            } else if (message.startsWith("PLAYER_ACTION:")) {
                String actionData = message.substring("PLAYER_ACTION:".length()).trim();
                handlePlayerActionMessage(actionData);
            } else if (message.startsWith("SHIP_UPDATE:")) {
                String playerNick = message.substring("SHIP_UPDATE:".length()).trim();
                handleShipUpdate(playerNick);
            } else if (message.startsWith("COMPONENTS_UPDATE")) {
                handleComponentsUpdate();
            } else if (message.startsWith("REFRESH_VIEW")) {
                handleRefreshView();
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

                // NUOVO: Aggiungi immediatamente il giocatore al localGame se esiste
                if (localGame != null) {
                    localGame.setNewPlayer(associatedPlayer);
                    log("TCPClient: Added current player " + associatedPlayer.getNickname() + " to localGame immediately after association");

                    // Forza l'aggiornamento della view per mostrare "Connected players: 1/2"
                    if (ui instanceof org.example.View.TUI.TUIController) {
                        org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;

                        GameStateSnapshot snapshot = new GameStateSnapshot();
                        snapshot.setLevel(localGame.getLevel());
                        snapshot.setNumPlayers(localGame.getNumPlayers());
                        snapshot.setStateName(localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "No Action");
                        snapshot.setPlayerNickname(associatedPlayer.getNickname());

                        // Crea allPlayersData con il giocatore corrente
                        java.util.Map<String, org.example.Network.DTO.PlayerShipData> allPlayersData = new java.util.HashMap<>();
                        org.example.Network.DTO.PlayerShipData playerShipData = new org.example.Network.DTO.PlayerShipData();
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

                    // Forza l'aggiornamento della TUI con uno snapshot locale
                    forceTUIUpdateWithLocalSnapshot();

                    // NUOVO: Richiedi esplicitamente uno snapshot dal server per ottenere i giocatori già connessi
                    log("TCPClient: Requesting snapshot after player association for " + nickname);

                    // NUOVO: Usa un delay per assicurarsi che il client sia pronto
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

                    // NUOVO: Applica lo stato pendente se presente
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

            // Inizializza il gioco con uno stato di default per evitare NullPointerException
            this.localGame.setLevel(1);
            this.localGame.setNumPlayers(2);

            // Imposta uno stato di default "No action" per evitare errori di rendering
            try {
                org.example.GameState defaultState = new org.example.States.NoActionState(this.localGame);
                this.localGame.forceUpdateGameState(defaultState);
            } catch (Exception e) {
                log("Error setting default game state: " + e.getMessage());
            }

            ui.displayMessage("Game name set: " + gameNameFromMessage);

            // NUOVO: Aggiungi immediatamente il giocatore al localGame se esiste
            if (associatedPlayer != null) {
                localGame.setNewPlayer(associatedPlayer);
                log("TCPClient: Added current player " + associatedPlayer.getNickname() + " to localGame during setup");

                // Forza l'aggiornamento della view per mostrare "Connected players: 1/2"
                if (ui instanceof org.example.View.TUI.TUIController) {
                    org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;

                    GameStateSnapshot snapshot = new GameStateSnapshot();
                    snapshot.setLevel(localGame.getLevel());
                    snapshot.setNumPlayers(localGame.getNumPlayers());
                    snapshot.setStateName(localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "No Action");
                    snapshot.setPlayerNickname(associatedPlayer.getNickname());

                    // Crea allPlayersData con il giocatore corrente
                    java.util.Map<String, org.example.Network.DTO.PlayerShipData> allPlayersData = new java.util.HashMap<>();
                    org.example.Network.DTO.PlayerShipData playerShipData = new org.example.Network.DTO.PlayerShipData();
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

                // Forza l'aggiornamento della TUI con uno snapshot locale
                forceTUIUpdateWithLocalSnapshot();

                // NUOVO: Applica lo stato pendente se presente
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
            if (ui instanceof org.example.View.TUI.TUIController && localGame != null && associatedPlayer != null) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;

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
                // Aggiorna level e numPlayers dal JSON
                String levelStr = extractJsonValue(json, "level");
                if (levelStr != null) {
                    localGame.setLevel(Integer.parseInt(levelStr));
                }

                String numPlayersStr = extractJsonValue(json, "numPlayers");
                if (numPlayersStr != null) {
                    localGame.setNumPlayers(Integer.parseInt(numPlayersStr));
                    log("TCPClient: Set numPlayers to " + numPlayersStr);
                }

                // Aggiorna lo stato del gioco
                String stateName = extractJsonValue(json, "stateName");
                if (stateName != null) {
                    String cleanStateName = stateName.replace("\"", "");
                    updateLocalGameState(cleanStateName);
                } else {
                    if (localGame.getCurrState() == null) {
                        try {
                            org.example.GameState defaultState = new org.example.States.NoActionState(localGame);
                            localGame.forceUpdateGameState(defaultState);
                        } catch (Exception e) {
                            log("Error setting default state: " + e.getMessage());
                        }
                    }
                }

                // IMPORTANTE: Pulisci i giocatori prima di aggiungere quelli nuovi (come in RMIClient)
                log("TCPClient: Clearing players before adding new ones from JSON");
                localGame.clearPlayers();

                // Aggiungi il giocatore corrente
                if (associatedPlayer != null) {
                    localGame.setNewPlayer(associatedPlayer);
                    log("TCPClient: Added current player " + associatedPlayer.getNickname() + " to localGame");
                }

                // Aggiungi gli altri giocatori dal JSON
                addOtherPlayersFromJson(json);

                log("TCPClient: After adding all players, connected players count: " + localGame.getConnectedPlayers());
                log("TCPClient: Connected players list: " + localGame.getConnectedPlayersList().stream().map(p -> p.getNickname()).toList());

                // Crea e applica lo snapshot alla TUI (come in RMIClient)
                if (ui instanceof org.example.View.TUI.TUIController) {
                    GameStateSnapshot snapshot = createGameStateSnapshotFromJson(json);
                    if (snapshot != null) {
                        org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;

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
            // Gestione oggetti JSON
            int braceCount = 1;
            endIndex = startIndex + 1;
            while (endIndex < json.length() && braceCount > 0) {
                if (json.charAt(endIndex) == '{') braceCount++;
                else if (json.charAt(endIndex) == '}') braceCount--;
                endIndex++;
            }
        } else if (json.charAt(startIndex) == '[') {
            // NUOVO: Gestione array JSON
            int bracketCount = 1;
            endIndex = startIndex + 1;
            while (endIndex < json.length() && bracketCount > 0) {
                if (json.charAt(endIndex) == '[') bracketCount++;
                else if (json.charAt(endIndex) == ']') bracketCount--;
                endIndex++;
            }
        } else {
            // Gestione valori semplici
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
            log("TCPClient: otherPlayersStr from JSON: " + otherPlayersStr);

            if (otherPlayersStr != null && !otherPlayersStr.equals("[]")) {
                // Parse the otherPlayers array properly
                // The format is: [{"nickname":"player1","color":"red"},{"nickname":"player2","color":"blue"}]
                int startIndex = otherPlayersStr.indexOf('[');
                int endIndex = otherPlayersStr.lastIndexOf(']');

                if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                    String playersContent = otherPlayersStr.substring(startIndex + 1, endIndex);
                    log("TCPClient: playersContent: " + playersContent);

                    // Split by player objects (each player is in braces {})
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
                                // Extract player object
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
            e.printStackTrace(); // Aggiungo stack trace per debug
        }
    }

    private void addPlayerFromJson(String playerJson) {
        try {
            String nickname = extractJsonValue(playerJson, "nickname");
            String colorStr = extractJsonValue(playerJson, "color");

            if (nickname != null && colorStr != null) {
                // Clean up the values
                nickname = nickname.replace("\"", "");
                colorStr = colorStr.replace("\"", "");

                // NUOVO: Controlla se il giocatore esiste già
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
            e.printStackTrace(); // Aggiungo stack trace per debug
        }
    }

    private void requestGameSnapshot() {
        if (associatedPlayer != null && gameName != null) {
            String command = "REQUEST_SNAPSHOT " + gameName + " " + associatedPlayer.getNickname();
            out.println(command);
            out.flush();
            log("TCPClient: Requested snapshot for " + associatedPlayer.getNickname());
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

    private String getColorName(String colorCode) {
        return switch (colorCode.toLowerCase()) {
            case "r" -> "red";
            case "g" -> "green";
            case "b" -> "blue";
            case "y" -> "yellow";
            default -> colorCode;
        };
    }

    private void updateLocalGameState(String stateName) {
        try {
            if (localGame != null) {
                localGame.setLevel(1);
                localGame.setNumPlayers(2);

                if (ui instanceof org.example.View.TUI.TUIController) {
                    try {
                        // Crea uno stato mock appropriato per il nome dello stato ricevuto
                        org.example.GameState mockState;

                        if ("Populate Ship State".equals(stateName)) {
                            // Per il PopulateShipState, crea uno stato che simuli la schermata "Waiting players"
                            mockState = new org.example.States.NoActionState(localGame) {
                                @Override
                                public String stateToString() {
                                    return "Waiting Players";
                                }
                            };
                            ui.displayMessage("Waiting for all players to be ready...");
                        } else if ("Draw Card".equals(stateName)) {
                            // Per il DrawCardState, crea uno stato appropriato
                            mockState = new org.example.States.NoActionState(localGame) {
                                @Override
                                public String stateToString() {
                                    return "Draw Card";
                                }
                            };
                            ui.displayMessage("Game is starting! Draw a card to begin...");
                        } else {
                            // Per altri stati, usa il nome ricevuto
                            mockState = new org.example.States.NoActionState(localGame) {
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

            // Estrai i dati base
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

            // Crea PlayerShipData usando i dati dal JSON del server
            String playerShipStr = extractJsonValue(json, "playerShip");
            if (playerShipStr != null && associatedPlayer != null) {
                PlayerShipData playerShipData = new PlayerShipData();

                // Estrai credit dal JSON
                String creditStr = extractJsonValue(playerShipStr, "credit");
                if (creditStr != null) {
                    playerShipData.setCredit(Integer.parseInt(creditStr));
                } else {
                    playerShipData.setCredit(associatedPlayer.getCredit());
                }

                // Estrai numAstronaut dal JSON
                String numAstronautStr = extractJsonValue(playerShipStr, "numAstronaut");
                if (numAstronautStr != null) {
                    playerShipData.setNumAstronaut(Integer.parseInt(numAstronautStr));
                } else {
                    playerShipData.setNumAstronaut(associatedPlayer.getShip().getNumAstronaut());
                }

                // Estrai tookComponent dal JSON
                /*
                String tookComponentStr = extractJsonValue(playerShipStr, "tookComponent");
                if (tookComponentStr != null && !tookComponentStr.equals("null")) {
                    String componentType = extractJsonValue(tookComponentStr, "type");
                    String componentId = extractJsonValue(tookComponentStr, "id");
                    if (componentType != null) {
                        ComponentData tookComponentData = createMockComponentData(componentType.replace("\"", ""));
                        if (componentId != null) {
                            tookComponentData.setId(Integer.parseInt(componentId));
                        }
                        playerShipData.setTookComponent(tookComponentData);
                    }
                }
                */

                // Estrai bookedComponents dal JSON
                String bookedComponentsStr = extractJsonValue(playerShipStr, "bookedComponents");
                if (bookedComponentsStr != null && !bookedComponentsStr.equals("[]")) {
                    List<ComponentData> bookedComponents = new ArrayList<>();
                    // Parse booked components array [id1,id2,id3]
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

            // NUOVO: Crea allPlayersData usando i dati del localGame
            if (localGame != null) {
                // NUOVO: Aggiorna il localGame con i giocatori dal JSON prima di contare
                updateLocalGameFromJson(json);

                java.util.Map<String, org.example.Network.DTO.PlayerShipData> allPlayersData = new java.util.HashMap<>();

                // Itera su tutti i giocatori connessi nel gioco locale
                for (Player player : localGame.getConnectedPlayersList()) {
                    org.example.Network.DTO.PlayerShipData playerData = new org.example.Network.DTO.PlayerShipData();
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

            // Se siamo nello stato Ship Building, crea il ShipBuildingStateSnapshot
            if ("Ship Building".equals(snapshot.getStateName())) {
                ShipBuildingStateSnapshot shipBuildingSnapshot = new ShipBuildingStateSnapshot();

                // Estrai i componenti scoperti dal JSON se presenti
                String uncoveredComponentsStr = extractJsonValue(json, "uncoveredComponents");
                if (uncoveredComponentsStr != null && !uncoveredComponentsStr.equals("[]")) {
                    List<ComponentData> uncoveredComponents = parseUncoveredComponents(uncoveredComponentsStr);
                    shipBuildingSnapshot.setUncoveredComponents(uncoveredComponents);
                    log("TCPClient: Added " + uncoveredComponents.size() + " uncovered components to snapshot");
                } else {
                    // Se non ci sono componenti nel JSON, usa una lista vuota
                    shipBuildingSnapshot.setUncoveredComponents(new ArrayList<>());
                    log("TCPClient: No uncovered components in JSON");
                }

                // Estrai componentsCount dal JSON
                String componentsCountStr = extractJsonValue(json, "componentsCount");
                if (componentsCountStr != null) {
                    shipBuildingSnapshot.setComponentsCount(Integer.parseInt(componentsCountStr));
                    log("TCPClient: Components count from JSON: " + componentsCountStr);
                }

                // Imposta il numero di small decks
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

    private ComponentData convertComponentToData(org.example.Components.Component component) {
        if (component == null) return null;

        // Usa la factory per creare il DTO appropriato
        return ComponentDataFactory.createComponentData(component);
    }

    private List<ComponentData> parseUncoveredComponents(String uncoveredComponentsStr) {
        List<ComponentData> uncoveredComponents = new ArrayList<>();

        try {
            // Rimuovi le parentesi quadre esterne
            String content = uncoveredComponentsStr.trim();
            if (content.startsWith("[") && content.endsWith("]")) {
                content = content.substring(1, content.length() - 1);
            }

            if (content.isEmpty()) {
                return uncoveredComponents;
            }

            // Dividi per le parentesi graffe per ottenere ogni componente
            String[] componentStrings = content.split("\\}\\s*,\\s*\\{");

            for (String componentStr : componentStrings) {
                // Rimuovi le parentesi graffe
                componentStr = componentStr.replaceAll("[{}]", "");

                // Estrai type e id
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
                        // Usa EmptyData per creare un DTO generico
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
            // Log per debug
            log("TCPClient: Received GAME_STATE: " + newStateName);
            log("TCPClient: Context ready? localGame=" + (localGame != null) + ", associatedPlayer=" + (associatedPlayer != null) + ", gameContextSet=" + gameContextSet);

            // Se il contesto non è ancora pronto, bufferizza lo stato
            if (localGame == null || associatedPlayer == null || !gameContextSet) {
                log("TCPClient: Context not ready, buffering state: " + newStateName);
                pendingStateName = newStateName;
                return;
            }

            // Contesto pronto, applica lo stato
            log("TCPClient: Context ready, applying state: " + newStateName);
            ui.displayMessage("Game state changed to: " + newStateName);

            // Aggiorna lo stato locale del gioco
            if (localGame != null) {
                updateLocalGameState(newStateName);
            }

            // IMPORTANTE: Richiedi snapshot dal server (come in RMIClient)
            log("TCPClient: Requesting snapshot after game state change");
            requestGameSnapshot();

            // Forza l'aggiornamento della view
            if (ui instanceof org.example.View.TUI.TUIController) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                tuiController.forceUpdate();

                // NUOVO: Verifica che la view sia effettivamente aggiornata
                log("TCPClient: TUI updated, current state: " +
                    (localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "null"));
            }

            // Se siamo passati a "Draw Card", significa che tutti i giocatori sono pronti
            if ("Draw Card".equals(newStateName)) {
                ui.displayMessage("All players are ready! Game is starting...");

                // NUOVO: Forza un aggiornamento completo del localGame
                forceCompleteGameUpdate();
            }

        } catch (Exception e) {
            ui.displayError("Error handling game state change: " + e.getMessage());
        }
    }

    private void handlePlayerActionMessage(String actionData) {
        try {
            String[] parts = actionData.split("\\|");
            if (parts.length >= 2) {
                String playerNick = parts[0];
                String action = parts[1];
                String details = parts.length > 2 ? parts[2] : "";

                if ("SYSTEM".equals(playerNick)) {
                    ui.displayMessage("System: " + details);

                    // NUOVO: Se è un messaggio di sistema per playerJoined, aggiorna la view
                    if ("playerJoined".equals(action)) {
                        // Estrai il nickname del nuovo giocatore dal messaggio
                        String newPlayerNick = details.replace(" joined the game", "").trim();

                        log("Processing playerJoined for: " + newPlayerNick);
                        log("Current localGame connected players: " + (localGame != null ? localGame.getConnectedPlayers() : "null"));

                        // IMPORTANTE: Richiedi snapshot dal server (come in RMIClient)
                        log("TCPClient: Requesting snapshot after player joined");
                        requestGameSnapshot();

                        // Crea un nuovo snapshot usando i dati reali del gioco
                        if (ui instanceof org.example.View.TUI.TUIController && localGame != null && associatedPlayer != null) {
                            org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;

                            GameStateSnapshot snapshot = new GameStateSnapshot();
                            snapshot.setLevel(localGame.getLevel());
                            snapshot.setNumPlayers(localGame.getNumPlayers());
                            snapshot.setStateName(localGame.getCurrState() != null ? localGame.getCurrState().stateToString() : "No Action");
                            snapshot.setPlayerNickname(associatedPlayer.getNickname());

                            // Usa i dati reali del gioco per creare allPlayersData
                            java.util.Map<String, org.example.Network.DTO.PlayerShipData> allPlayersData = new java.util.HashMap<>();

                            // Itera su tutti i giocatori connessi nel gioco
                            for (Player player : localGame.getConnectedPlayersList()) {
                                org.example.Network.DTO.PlayerShipData playerData = new org.example.Network.DTO.PlayerShipData();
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

                            // Aggiorna la view con il nuovo snapshot
                            tuiController.updateSnapshot(snapshot);
                            tuiController.forceUpdate();
                            tuiController.refreshView();

                            log("Updated TUI with manual snapshot");

                            // Se abbiamo abbastanza giocatori, mostra il messaggio
                            if (localGame.getConnectedPlayers() >= localGame.getNumPlayers()) {
                                ui.displayMessage("All players have joined! You can now start the game.");

                                // NUOVO: Forza un aggiornamento completo del localGame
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

                // IMPORTANTE: Richiedi snapshot dal server per azioni critiche (come in RMIClient)
                if (shouldForceSyncForAction(action)) {
                    log("TCPClient: Requesting snapshot after critical action: " + action);
                    requestGameSnapshot();
                }
            }
        } catch (Exception e) {
            ui.displayError("Error handling player action message: " + e.getMessage());
        }
    }

    private void handleShipUpdate(String playerNick) {
        try {
            if (associatedPlayer != null && playerNick.equals(associatedPlayer.getNickname())) {
                ui.displayMessage("Your ship has been updated!");
            } else {
                ui.displayMessage(playerNick + "'s ship has been updated");
            }

            // IMPORTANTE: Richiedi snapshot dal server (come in RMIClient)
            log("TCPClient: Requesting snapshot after ship update");
            requestGameSnapshot();

            // Forza l'aggiornamento della view
            if (ui instanceof org.example.View.TUI.TUIController) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                tuiController.forceUpdate();
            }
        } catch (Exception e) {
            ui.displayError("Error handling ship update: " + e.getMessage());
        }
    }

    private void handleComponentsUpdate() {
        try {
            ui.displayMessage("Components have been updated!");

            // IMPORTANTE: Richiedi snapshot dal server (come in RMIClient)
            log("TCPClient: Requesting snapshot after components update");
            requestGameSnapshot();

            // Forza l'aggiornamento della view
            if (ui instanceof org.example.View.TUI.TUIController) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                tuiController.forceUpdate();
            }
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

            // Forza l'aggiornamento della view
            if (ui instanceof org.example.View.TUI.TUIController) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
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
            performImmediateSync();
            if (ui instanceof org.example.View.TUI.TUIController) {
                ((org.example.View.TUI.TUIController) ui).forceUpdate();
            }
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
                // Assicurati che il giocatore corrente sia presente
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

                // Aggiungi sempre i giocatori dal JSON
                addOtherPlayersFromJson(json);

                log("TCPClient: After adding other players, connected players count: " + localGame.getConnectedPlayers());
                log("TCPClient: Connected players list: " + localGame.getConnectedPlayersList().stream().map(p -> p.getNickname()).toList());
            }
        } catch (Exception e) {
            log("Error updating localGame from JSON: " + e.getMessage());
        }
    }
}
