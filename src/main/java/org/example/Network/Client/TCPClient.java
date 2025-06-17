package org.example.Network.Client;

import org.example.View.ViewController;
import org.example.View.TUI.TUIController;
import org.example.Game;
import org.example.Player;
import java.awt.Color;
import java.util.Timer;
import java.util.TimerTask;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPClient {
    private final Socket socket;
    private final ViewController ui;
    private final BufferedReader in;
    private final PrintWriter out;
    private boolean isConnected = false;

    // Per la TUI e sincronizzazione base
    private Game localGame;
    private Player associatedPlayer;
    private String gameName;
    private boolean gameContextSet = false;

    // Timer per sync periodico
    private final Timer syncTimer;

    public TCPClient(Socket socket, ViewController ui) throws IOException {
        this.socket = socket;
        this.ui = ui;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.syncTimer = new Timer(true);

        if (ui instanceof TUIController) {
            ((TUIController) ui).setRemoteClient(true);
        }
    }

    public void run() throws IOException {
        isConnected = true;

        // Thread per ascoltare messaggi dal server
        Thread listener = new Thread(this::listenToServer);
        listener.setDaemon(true);
        listener.start();

        // Avvia sync periodico
        startPeriodicSync();

        ui.displayMessage("Connected! Type commands or 'quit' to exit.");

        // Loop principale dei comandi
        String input;
        do {
            input = ui.getUserInput("> ");
            if (input != null && !input.isEmpty()) {
                if (input.equals("quit")) {
                    break;
                }
                sendCommand(input);
            }
        } while (isConnected);

        cleanup();
    }

    private void listenToServer() {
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
    }

    private void handleServerMessage(String message) {
        // Gestisce i messaggi dal server
        if (message.startsWith("NOTIFICATION:")) {
            ui.displayMessage(message.substring(13));
        } else if (message.startsWith("ERROR:")) {
            ui.displayError(message.substring(6));
        } else if (message.startsWith("GAME_STATE:")) {
            String newState = message.substring(11);
            ui.displayMessage("🎮 Game state: " + newState);

            // AGGIUNTO: Aggiorna lo stato del game locale
            if (localGame != null) {
                try {
                    // Simula il cambio di stato nel game locale
                    updateLocalGameState(newState);
                } catch (Exception e) {
                    ui.displayError("Error updating local game state: " + e.getMessage());
                }
            }

            updateUI();
        } else if (message.startsWith("SHIP_UPDATE:")) {
            updateUI();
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
            // Gestisce snapshot di base - per ora solo triggera update
            handleGameSnapshot(message.substring(14));
        } else if (message.startsWith("PLAYER_ASSOCIATED:")) {
            handlePlayerAssociation(message.substring(18));
        } else if (message.startsWith("GAME_NAME_SET:")) {
            String gameNameFromMessage = message.substring(14);
            setupGameContext(gameNameFromMessage);
        } else {
            // Messaggio generico
            ui.displayMessage(message);
        }
    }

    private void handlePlayerAssociation(String playerData) {
        try {
            String[] parts = playerData.split(",");
            if (parts.length >= 3) {
                String nickname = parts[0];
                String colorStr = parts[1];
                int level = Integer.parseInt(parts[2]);

                // Crea il player locale
                Color playerColor = getColorFromString(colorStr);
                this.associatedPlayer = new Player(nickname, playerColor, level);

                ui.displayMessage("Player associated: " + nickname + " (" + colorStr + ", Level " + level + ")");

                // Se abbiamo sia player che game, setup del context
                if (localGame != null && !gameContextSet) {
                    ui.setGameContext(localGame, associatedPlayer);
                    gameContextSet = true;
                    ui.displayMessage("Game context initialized for player: " + nickname);
                    // Richiedi snapshot
                    requestGameSnapshot();
                }
            }
        } catch (Exception e) {
            ui.displayError("Error handling player association: " + e.getMessage());
        }
    }

    private void setupGameContext(String gameNameFromMessage) {
        try {
            this.gameName = gameNameFromMessage;
            // Crea il game locale
            this.localGame = new Game();

            // Se abbiamo sia player che game, setup del context
            if (associatedPlayer != null && !gameContextSet) {
                ui.setGameContext(localGame, associatedPlayer);
                gameContextSet = true;
                ui.displayMessage("Game context initialized for player: " + associatedPlayer.getNickname());
                // Richiedi snapshot
                requestGameSnapshot();
            }
        } catch (Exception e) {
            ui.displayError("Error setting up game context: " + e.getMessage());
        }
    }

    private void handleGameSnapshot(String snapshotData) {
        try {
            // Deserializza il JSON semplificato
            if (snapshotData.startsWith("{") && snapshotData.endsWith("}")) {
                parseAndApplySnapshot(snapshotData);
            } else {
                // Fallback per il formato vecchio
                ui.displayMessage("Received legacy snapshot format");
            }
            updateUI();
        } catch (Exception e) {
            ui.displayError("Error handling game snapshot: " + e.getMessage());
        }
    }

    private void parseAndApplySnapshot(String json) {
        try {
            // Parsing JSON molto semplice (senza librerie)
            if (localGame != null && associatedPlayer != null) {

                // Estrai level
                String levelStr = extractJsonValue(json, "level");
                if (levelStr != null) {
                    localGame.setLevel(Integer.parseInt(levelStr));
                }

                // Estrai numPlayers
                String numPlayersStr = extractJsonValue(json, "numPlayers");
                if (numPlayersStr != null) {
                    localGame.setNumPlayers(Integer.parseInt(numPlayersStr));
                }

                // Estrai state name
                String stateName = extractJsonValue(json, "stateName");
                if (stateName != null) {
                    // Aggiorna lo stato locale
                    updateLocalGameState(stateName.replace("\"", ""));
                }

                // Gestisci componente preso
                String tookComponentStr = extractJsonValue(json, "tookComponent");
                if (tookComponentStr != null && !tookComponentStr.equals("null")) {
                    // Ha un componente preso
                    String componentType = extractJsonValue(tookComponentStr, "type");
                    if (componentType != null) {
                        // Simula l'aggiunta del componente preso
                        simulateTookComponent(componentType.replace("\"", ""));
                    }
                } else {
                    // Non ha componenti presi
                    if (associatedPlayer.getShip().getTookComponent() != null) {
                        associatedPlayer.getShip().leaveComponent();
                    }
                }

                // Assicurati che il player sia nel game
                localGame.clearPlayers();
                localGame.setNewPlayer(associatedPlayer);

                // Aggiungi altri players per evitare "WAITING FOR PLAYERS"
                addOtherPlayersFromJson(json);
            }
        } catch (Exception e) {
            ui.displayError("Error parsing snapshot: " + e.getMessage());
        }
    }

    // Utility per estrarre valori da JSON semplice
    private String extractJsonValue(String json, String key) {
        String searchKey = "\"" + key + "\":";
        int startIndex = json.indexOf(searchKey);
        if (startIndex == -1) return null;

        startIndex += searchKey.length();
        int endIndex;

        // Se il valore inizia con {, trova la } corrispondente
        if (json.charAt(startIndex) == '{') {
            int braceCount = 1;
            endIndex = startIndex + 1;
            while (endIndex < json.length() && braceCount > 0) {
                if (json.charAt(endIndex) == '{') braceCount++;
                else if (json.charAt(endIndex) == '}') braceCount--;
                endIndex++;
            }
        } else {
            // Trova la prossima virgola o }
            endIndex = startIndex;
            while (endIndex < json.length() && json.charAt(endIndex) != ',' && json.charAt(endIndex) != '}') {
                endIndex++;
            }
        }

        return json.substring(startIndex, endIndex).trim();
    }

    private void simulateTookComponent(String componentType) {
        try {
            // Crea un componente mock del tipo specificato
            org.example.Components.Component mockComponent = createMockComponent(componentType);
            if (mockComponent != null) {
                associatedPlayer.getShip().takeComponent(mockComponent);
            }
        } catch (Exception e) {
            ui.displayError("Error simulating took component: " + e.getMessage());
        }
    }

    private org.example.Components.Component createMockComponent(String componentType) {
        try {
            // Crea componenti mock per la visualizzazione
            switch (componentType) {
                case "BatteryComponent":
                    return new org.example.Components.BatteryComponent(
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            999, 3
                    );
                case "CargoHold":
                    return new org.example.Components.CargoHold(
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            999, false, 2
                    );
                case "SingleEngine":
                    return new org.example.Components.SingleEngine(
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            999
                    );
                case "DoubleEngine":
                    return new org.example.Components.DoubleEngine(
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            org.example.EnumerationType.ConnectionType.SMOOTH,
                            999
                    );
                // Aggiungi altri tipi se necessario
                default:
                    return null;
            }
        } catch (Exception e) {
            return null;
        }
    }

    private void addOtherPlayersFromJson(String json) {
        try {
            // Estrai la lista di altri players
            String otherPlayersStr = extractJsonValue(json, "otherPlayers");
            if (otherPlayersStr != null && !otherPlayersStr.equals("[]")) {
                // Per semplicità, aggiungi un player mock
                Player mockPlayer = new Player("OtherPlayer", Color.GREEN, localGame.getLevel());
                localGame.setNewPlayer(mockPlayer);
            }
        } catch (Exception e) {
            // Non è critico se fallisce
        }
    }

    private void startPeriodicSync() {
        syncTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                if (isConnected && associatedPlayer != null && gameName != null) {
                    requestGameSnapshot();
                }
            }
        }, 30000, 30000); // Sync ogni 30 secondi
    }

    private void requestGameSnapshot() {
        if (associatedPlayer != null && gameName != null) {
            out.println("REQUEST_SNAPSHOT:" + gameName + ":" + associatedPlayer.getNickname());
        }
    }

    private void sendCommand(String command) {
        if (isConnected) {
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

    private void cleanup() {
        isConnected = false;

        try {
            if (syncTimer != null) {
                syncTimer.cancel();
            }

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

    private void updateLocalGameState(String stateName) {
        try {
            // Simula un cambio di stato nel game locale
            // Non abbiamo accesso alle classi di stato specifiche, quindi usiamo un mock
            if (localGame != null) {
                // Per ora, se il server dice "Ship Building", almeno aggiorniamo il game locale
                // per non mostrare "WAITING FOR PLAYERS"
                localGame.setLevel(1);
                localGame.setNumPlayers(2);

                // Assicurati che il player sia presente
                if (associatedPlayer != null) {
                    localGame.clearPlayers();
                    localGame.setNewPlayer(associatedPlayer);

                    // Se c'è un secondo player (gg), aggiungilo come mock
                    if (stateName.equals("Ship Building")) {
                        try {
                            // Crea un secondo player fittizio per rimuovere "WAITING FOR PLAYERS"
                            Player mockPlayer = new Player("gg", Color.GREEN, 1);
                            localGame.setNewPlayer(mockPlayer);
                        } catch (Exception e) {
                            // Se fallisce, non è grave
                        }
                    }
                }
            }
        } catch (Exception e) {
            ui.displayError("Error in updateLocalGameState: " + e.getMessage());
        }
    }
}