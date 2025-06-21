package org.example.Network.Client;

import java.awt.Color;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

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
        try {
            // Debug molto visibile usando il sistema di messaggi persistenti
            if (ui instanceof org.example.View.TUI.TUIController) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                if (renderer != null) {
                    renderer.updatePersistentMessage("TCP RECEIVED: " + message, org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_YELLOW);
                }
            }

            if (message.startsWith("PLAYER_ASSOCIATED:")) {
                String playerData = message.substring("PLAYER_ASSOCIATED:".length()).trim();
                handlePlayerAssociation(playerData);
            } else if (message.startsWith("GAME_NAME:")) {
                String gameNameFromMessage = message.substring("GAME_NAME:".length()).trim();
                setupGameContext(gameNameFromMessage);
            } else if (message.startsWith("GAME_SNAPSHOT:")) {
                String snapshotData = message.substring("GAME_SNAPSHOT:".length()).trim();
                if (ui instanceof org.example.View.TUI.TUIController) {
                    org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                    org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                    if (renderer != null) {
                        renderer.updatePersistentMessage("SNAPSHOT RECEIVED - LENGTH: " + snapshotData.length(), org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_GREEN);
                    }
                }
                handleGameSnapshot(snapshotData);
            } else if (message.startsWith("ERROR:")) {
                String errorMessage = message.substring("ERROR:".length()).trim();
                ui.displayError("Server error: " + errorMessage);
            } else if (message.startsWith("MESSAGE:")) {
                String serverMessage = message.substring("MESSAGE:".length()).trim();
                ui.displayMessage("Server: " + serverMessage);
            } else {
                if (ui instanceof org.example.View.TUI.TUIController) {
                    org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                    org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                    if (renderer != null) {
                        renderer.updatePersistentMessage("UNKNOWN MESSAGE: " + message, org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_RED);
                    }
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

                if (localGame != null && !gameContextSet) {
                    ui.setGameContext(localGame, associatedPlayer);
                    gameContextSet = true;
                    // Non serve richiedere snapshot, il server li invia automaticamente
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
                System.err.println("Error setting default game state: " + e.getMessage());
            }

            ui.displayMessage("Game name set: " + gameNameFromMessage);

            if (associatedPlayer != null && !gameContextSet) {
                ui.setGameContext(localGame, associatedPlayer);
                gameContextSet = true;
                ui.displayMessage("Game context initialized for player: " + associatedPlayer.getNickname());
                // Non serve richiedere snapshot, il server li invia automaticamente
            }
        } catch (Exception e) {
            ui.displayError("Error setting up game context: " + e.getMessage());
        }
    }

    private void handleGameSnapshot(String snapshotData) {
        ui.displayMessage("DEBUG: Received snapshot, length: " + snapshotData.length());
        parseAndApplySnapshot(snapshotData);
    }

    private void parseAndApplySnapshot(String json) {
        try {
            if (localGame != null && associatedPlayer != null) {
                ui.displayMessage("DEBUG: Parsing snapshot for player: " + associatedPlayer.getNickname());

                String levelStr = extractJsonValue(json, "level");
                if (levelStr != null) {
                    localGame.setLevel(Integer.parseInt(levelStr));
                }

                String numPlayersStr = extractJsonValue(json, "numPlayers");
                if (numPlayersStr != null) {
                    localGame.setNumPlayers(Integer.parseInt(numPlayersStr));
                    ui.displayMessage("DEBUG: Set numPlayers to: " + numPlayersStr);
                }

                String stateName = extractJsonValue(json, "stateName");
                if (stateName != null) {
                    String cleanStateName = stateName.replace("\"", "");
                    updateLocalGameState(cleanStateName);
                    ui.displayMessage("State synchronized: " + cleanStateName);
                } else {
                    // Se non c'è uno stato nel JSON, imposta uno stato di default
                    if (localGame.getCurrState() == null) {
                        try {
                            org.example.GameState defaultState = new org.example.States.NoActionState(localGame);
                            localGame.forceUpdateGameState(defaultState);
                        } catch (Exception e) {
                            System.err.println("Error setting default state: " + e.getMessage());
                        }
                    }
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

                ui.displayMessage("DEBUG: After parsing, connected players: " + localGame.getConnectedPlayers() + "/" + localGame.getNumPlayers());

                // Crea un GameStateSnapshot completo per il TUIController (come fa RMIClient)
                if (ui instanceof org.example.View.TUI.TUIController) {
                    org.example.Network.DTO.GameStateSnapshot snapshot = createGameStateSnapshotFromJson(json);
                    if (snapshot != null) {
                        org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                        tuiController.updateSnapshot(snapshot);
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

            // Debug persistente per il parsing dei giocatori
            if (ui instanceof org.example.View.TUI.TUIController) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                if (renderer != null) {
                    renderer.updatePersistentMessage("otherPlayers JSON: " + otherPlayersStr, org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_CYAN);
                }
            }

            if (otherPlayersStr != null && !otherPlayersStr.equals("[]")) {
                // Parse the otherPlayers array properly
                // The format is: [{"nickname":"player1","color":"red"},{"nickname":"player2","color":"blue"}]
                int startIndex = otherPlayersStr.indexOf('[');
                int endIndex = otherPlayersStr.lastIndexOf(']');

                if (startIndex != -1 && endIndex != -1 && endIndex > startIndex) {
                    String playersContent = otherPlayersStr.substring(startIndex + 1, endIndex);

                    // Debug persistente per il contenuto dei giocatori
                    if (ui instanceof org.example.View.TUI.TUIController) {
                        org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                        org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                        if (renderer != null) {
                            renderer.updatePersistentMessage("playersContent: " + playersContent, org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_BLUE);
                        }
                    }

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

                                // Debug persistente per ogni oggetto giocatore trovato
                                if (ui instanceof org.example.View.TUI.TUIController) {
                                    org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                                    org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                                    if (renderer != null) {
                                        renderer.updatePersistentMessage("Found player object: " + playerObj, org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_GREEN);
                                    }
                                }

                                addPlayerFromJson(playerObj);
                            }
                        }
                    }
                }
            } else {
                // Debug persistente quando non ci sono altri giocatori
                if (ui instanceof org.example.View.TUI.TUIController) {
                    org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                    org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                    if (renderer != null) {
                        renderer.updatePersistentMessage("No other players found in JSON", org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_RED);
                    }
                }
            }
        } catch (Exception e) {
            // Debug persistente per errori di parsing
            if (ui instanceof org.example.View.TUI.TUIController) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                if (renderer != null) {
                    renderer.updatePersistentMessage("Error parsing other players: " + e.getMessage(), org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_RED);
                }
            }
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

                Color playerColor = getColorFromString(colorStr);
                Player mockPlayer = new Player(nickname, playerColor, localGame.getLevel());
                localGame.setNewPlayer(mockPlayer);

                // Debug persistente per giocatore aggiunto
                if (ui instanceof org.example.View.TUI.TUIController) {
                    org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                    org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                    if (renderer != null) {
                        renderer.updatePersistentMessage("Added player " + nickname + " with color " + colorStr + " - Total: " + localGame.getConnectedPlayers(), org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_GREEN);
                    }
                }
            } else {
                // Debug persistente per errore di parsing
                if (ui instanceof org.example.View.TUI.TUIController) {
                    org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                    org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                    if (renderer != null) {
                        renderer.updatePersistentMessage("Failed to extract nickname or color from: " + playerJson, org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_RED);
                    }
                }
            }
        } catch (Exception e) {
            // Debug persistente per errori
            if (ui instanceof org.example.View.TUI.TUIController) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                org.example.View.TUI.TUIRenderer renderer = tuiController.getRenderer();
                if (renderer != null) {
                    renderer.updatePersistentMessage("Error adding player from JSON: " + e.getMessage(), org.example.View.TUI.TUIRenderer.COLOR_BRIGHT_RED);
                }
            }
        }
    }

    private void requestGameSnapshot() {
        if (associatedPlayer != null && gameName != null) {
            String command = "REQUEST_SNAPSHOT " + gameName + " " + associatedPlayer.getNickname();
            out.println(command);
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
                    // Non pulire più i giocatori qui, sono gestiti da addOtherPlayersFromJson
                    // localGame.clearPlayers();
                    // localGame.setNewPlayer(associatedPlayer);

                    // Non aggiungere più un mock player, sono gestiti dal snapshot
                    // if ("Ship Building".equals(stateName) || "No action".equals(stateName)) {
                    //     try {
                    //         Player mockPlayer = new Player("OtherPlayer", java.awt.Color.GREEN, 1);
                    //         localGame.setNewPlayer(mockPlayer);
                    //     } catch (Exception e) {
                    //         System.err.println("Error adding mock player: " + e.getMessage());
                    //     }
                    // }
                    if ("Ship Building".equals(stateName) || "No Action".equals(stateName)) {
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

    private org.example.Network.DTO.GameStateSnapshot createGameStateSnapshotFromJson(String json) {
        try {
            org.example.Network.DTO.GameStateSnapshot snapshot = new org.example.Network.DTO.GameStateSnapshot();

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

            // Crea PlayerShipData per il giocatore corrente
            if (associatedPlayer != null) {
                org.example.Network.DTO.PlayerShipData playerShipData = new org.example.Network.DTO.PlayerShipData();
                playerShipData.setCredit(associatedPlayer.getCredit());
                playerShipData.setNumAstronaut(associatedPlayer.getShip().getNumAstronaut());

                // Aggiungi il componente preso se presente
                if (associatedPlayer.getShip().getTookComponent() != null) {
                    org.example.Network.DTO.ComponentData tookComponentData = convertComponentToData(associatedPlayer.getShip().getTookComponent());
                    playerShipData.setTookComponent(tookComponentData);
                }

                snapshot.setPlayerShip(playerShipData);
            }

            // Se siamo nello stato Ship Building, crea il ShipBuildingStateSnapshot
            if ("Ship Building".equals(snapshot.getStateName())) {
                org.example.Network.DTO.ShipBuildingStateSnapshot shipBuildingSnapshot = new org.example.Network.DTO.ShipBuildingStateSnapshot();

                // Estrai i componenti scoperti dal JSON se presenti
                String uncoveredComponentsStr = extractJsonValue(json, "uncoveredComponents");
                if (uncoveredComponentsStr != null && !uncoveredComponentsStr.equals("[]")) {
                    List<org.example.Network.DTO.ComponentData> uncoveredComponents = parseUncoveredComponents(uncoveredComponentsStr);
                    shipBuildingSnapshot.setUncoveredComponents(uncoveredComponents);
                } else {
                    // Se non ci sono componenti nel JSON, usa una lista vuota
                    shipBuildingSnapshot.setUncoveredComponents(new ArrayList<>());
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

    private org.example.Network.DTO.ComponentData createMockComponentData(String componentType) {
        org.example.Network.DTO.ComponentData componentData = new org.example.Network.DTO.ComponentData();
        componentData.setType(componentType);
        componentData.setId(999); // ID mock
        componentData.setFrontConnection("SMOOTH");
        componentData.setRightConnection("SMOOTH");
        componentData.setBackConnection("SMOOTH");
        componentData.setLeftConnection("SMOOTH");
        return componentData;
    }

    private org.example.Network.DTO.ComponentData convertComponentToData(org.example.Components.Component component) {
        if (component == null) return null;

        org.example.Network.DTO.ComponentData componentData = new org.example.Network.DTO.ComponentData();
        componentData.setType(component.getClass().getSimpleName());
        componentData.setId(component.getId());
        componentData.setFrontConnection(component.getFront().toString());
        componentData.setRightConnection(component.getRight().toString());
        componentData.setBackConnection(component.getBack().toString());
        componentData.setLeftConnection(component.getLeft().toString());
        return componentData;
    }

    private List<org.example.Network.DTO.ComponentData> parseUncoveredComponents(String uncoveredComponentsStr) {
        List<org.example.Network.DTO.ComponentData> uncoveredComponents = new ArrayList<>();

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
                        org.example.Network.DTO.ComponentData componentData = new org.example.Network.DTO.ComponentData();
                        componentData.setType(type);
                        componentData.setId(id);
                        componentData.setFrontConnection("SMOOTH");
                        componentData.setRightConnection("SMOOTH");
                        componentData.setBackConnection("SMOOTH");
                        componentData.setLeftConnection("SMOOTH");
                        uncoveredComponents.add(componentData);
                    } catch (NumberFormatException e) {
                        System.err.println("Error parsing component ID: " + idStr);
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Error parsing uncovered components: " + e.getMessage());
        }

        return uncoveredComponents;
    }
}
