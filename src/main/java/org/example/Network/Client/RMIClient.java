package org.example.Network.Client;

import java.rmi.server.*;
import java.awt.Color;
import java.util.*;
import java.rmi.*;

import org.example.Components.Component;
import org.example.Network.RequestHandlers.*;
import org.example.Network.Server.*;
import org.example.*;
import org.example.View.ViewController;
import org.example.View.TUI.TUIController;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.DTO.ComponentData;
import org.example.States.NoActionState;

public class RMIClient extends UnicastRemoteObject implements VirtualView {
    private final VirtualServer stub;
    private final ViewController ui;
    private Player associatedPlayer;
    private String gameName;
    private Game localGame;
    private boolean tuiSetupDone = false;
    private boolean isConnected = false;
    private final Object syncLock = new Object();

    private long lastSyncTime = 0;
    private static final long MIN_SYNC_INTERVAL = 1000;
    private final Timer syncTimer;
    private TimerTask pendingSyncTask = null;

    public RMIClient(VirtualServer stub, ViewController ui) throws RemoteException {
        this.stub = stub;
        this.ui = ui;
        this.syncTimer = new Timer(true);

        if (ui instanceof TUIController) {
            ((TUIController) ui).setRemoteClient(true);
        }
    }

    @Override
    public void run() throws RemoteException {
        boolean joined = false;
        do {
            try {
                stub.connect(this);
                stub.registerForUpdates(gameName, this);
                setupTUIAfterConnection();
                joined = true;
                isConnected = true;
                ui.displayMessage("✅ Successfully connected to server!");
            } catch (IllegalAccessException e) {
                receiveError("Connection failed: " + e.getMessage());
                try {
                    Thread.sleep(2000);
                } catch (InterruptedException ie) {
                    Thread.currentThread().interrupt();
                    throw new RemoteException("Connection interrupted", ie);
                }
            }
        } while (!joined);

        runCommandLoop();
    }

    private void runCommandLoop() throws RemoteException {
        if (associatedPlayer == null) {
            receiveError("No associated player found!");
            return;
        }

        String nickname = associatedPlayer.getNickname();
        String input;

        ui.displayMessage("🎮 Connected! Type '-help' for available commands or 'quit' to exit.");

        do {
            try {
                input = ui.getUserInput("> ");
                if (input == null || input.trim().isEmpty()) continue;

                input = input.trim();

                if (input.equals("quit")) {
                    break;
                }

                processCommand(input, nickname);

            } catch (Exception e) {
                ui.displayError("Command failed: " + e.getMessage());
                System.err.println("Command processing error: " + e.getMessage());
                e.printStackTrace();
            }

        } while (true);

        cleanup();
    }

    private void scheduleDelayedSync() {
        synchronized (syncLock) {
            if (pendingSyncTask != null) {
                pendingSyncTask.cancel();
            }

            pendingSyncTask = new TimerTask() {
                @Override
                public void run() {
                    try {
                        performSync();
                    } catch (Exception e) {
                        ui.displayError("Sync error: " + e.getMessage());
                    }
                }
            };

            syncTimer.schedule(pendingSyncTask, 100);
        }
    }

    private void performSync() throws RemoteException {
        synchronized (syncLock) {
            long currentTime = System.currentTimeMillis();

            if (currentTime - lastSyncTime < MIN_SYNC_INTERVAL) {
                return;
            }

            if (associatedPlayer != null && gameName != null) {
                GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

                if (snapshot != null) {
                    syncLocalGameWithSnapshot(snapshot);
                    lastSyncTime = currentTime;
                    updateUIView();
                    ui.displayMessage("🔄 Synchronized");
                }
            }
        }
    }

    private void performImmediateSync() throws RemoteException {
        synchronized (syncLock) {
            if (associatedPlayer != null && gameName != null) {
                try {
                    GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());
                    if (snapshot != null) {
                        syncLocalGameWithSnapshot(snapshot);
                        updateUIView();
                        lastSyncTime = System.currentTimeMillis();
                        ui.displayMessage("🔄 Synchronized");
                    }
                } catch (Exception e) {
                    ui.displayError("Sync error: " + e.getMessage());
                }
            }
        }
    }

    private void processCommand(String input, String nickname) throws RemoteException {
        String[] phrase = input.split("\\s+");
        String actionToBePerformed = phrase[0];

        try {
            switch (actionToBePerformed) {
                case "-help" -> stub.createNewRequest(gameName, new GetHelpRequest(nickname));

                case "print" -> handlePrintCommand(phrase, nickname);
                case "activate" -> handleActivateCommand(phrase, nickname);
                case "add" -> handleAddCommand(phrase, nickname);

                case "book" -> {
                    handleBookCommand(phrase, nickname);
                    performImmediateSync();
                }
                case "leave" -> {
                    handleLeaveCommand(phrase, nickname);
                    performImmediateSync();
                }
                case "put" -> {
                    handlePutCommand(phrase, nickname);
                    performImmediateSync();
                }
                case "shift" -> {
                    handleShiftCommand(phrase, nickname);
                    performImmediateSync();
                }
                case "take" -> {
                    handleTakeCommand(phrase, nickname);
                    performImmediateSync();
                }

                case "choose" -> handleChooseCommand(phrase, nickname);
                case "declare" -> handleDeclareCommand(phrase, nickname);
                case "deselect" -> handleDeselectCommand(phrase, nickname);
                case "draw" -> handleDrawCommand(phrase, nickname);
                case "state" -> stub.createNewRequest(gameName, new GetCurrentStateRequest(nickname));
                case "pass" -> stub.createNewRequest(gameName, new PassRequest(nickname));
                case "pick" -> handlePickCommand(phrase, nickname);
                case "ready" -> stub.createNewRequest(gameName, new ReadyRequest(nickname));
                case "remove" -> handleRemoveCommand(phrase, nickname);
                case "show" -> handleShowCommand(phrase, nickname);
                case "start" -> handleStartCommand(phrase, nickname);
                case "throw" -> handleThrowCommand(phrase, nickname);
                case "-chat" -> handleChatCommand(input, nickname);

                case "refresh" -> {
                    performSync();
                    ui.displayMessage("🔄 Manual refresh completed");
                }
                case "status" -> handleStatusCommand(nickname);

                default -> ui.displayMessage("Unknown command: " + input + ". Type '-help' for available commands.");
            }
        } catch (RemoteException e) {
            ui.displayError("Network error: " + e.getMessage());
            throw e;
        }
    }

    private void handleTakeCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 4 && phrase[1].equals("uncovered") && phrase[2].equals("component")) {
            try {
                stub.createNewRequest(gameName, new TakeUncoveredComponent(nickname,
                        Integer.parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: take uncovered component <integer>");
            }
        } else if (phrase.length == 2 && phrase[1].equals("component")) {
            ui.displayMessage("Taking component...");
            stub.createNewRequest(gameName, new TakeComponentRequest(nickname));
        } else if (phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")) {
            try {
                stub.createNewRequest(gameName, new TakeBookedComponentRequest(nickname,
                        Integer.parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: take booked component <integer>");
            }
        } else {
            ui.displayError("Usage: 'take uncovered component <integer>' or 'take component' or 'take booked component <integer>'");
        }
    }

    private void handlePutCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 4 && phrase[1].equals("component")) {
            try {
                ui.displayMessage("Placing component...");
                stub.createNewRequest(gameName, new PutComponentRequest(nickname,
                        Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: put component <row> <col>");
            }
        } else {
            ui.displayError("Usage: put component <row> <col>");
        }
    }

    private void handleBookCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            ui.displayMessage("Booking component...");
            stub.createNewRequest(gameName, new BookComponentRequest(nickname));
        } else {
            ui.displayError("Usage: book component");
        }
    }

    private void handleLeaveCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            ui.displayMessage("Leaving component...");
            stub.createNewRequest(gameName, new LeaveComponentRequest(nickname));
        } else {
            ui.displayError("Usage: leave component");
        }
    }

    private void handleShiftCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            ui.displayMessage("Rotating component...");
            stub.createNewRequest(gameName, new ShiftComponentRequest(nickname));
        } else {
            ui.displayError("Usage: shift component");
        }
    }

    private void handlePrintCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3 && phrase[1].equals("ship") && phrase[2].equals("legend")) {
            stub.createNewRequest(gameName, new GetShipLegend(nickname));
        } else if (phrase.length == 2 && phrase[1].equals("ship")) {
            updateUIView();
        } else {
            ui.displayError("Usage: 'print ship' or 'print ship legend'");
        }
    }

    private void handleShowCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3 && phrase[1].equals("uncovered") && phrase[2].equals("component")) {
            stub.createNewRequest(gameName, new ShowUncoveredComponent(nickname));
        } else if (phrase.length == 3 && phrase[1].equals("booked") && phrase[2].equals("components")) {
            updateUIView();
        } else if (phrase.length == 3 && phrase[1].equals("took") && phrase[2].equals("component")) {
            updateUIView();
        } else {
            ui.displayError("Usage: 'show uncovered component', 'show booked components', or 'show took component'");
        }
    }

    private void handleStatusCommand(String nickname) throws RemoteException {
        try {
            GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, nickname);
            ui.displayMessage("\n=== GAME STATUS ===");
            ui.displayMessage("Game: " + gameName);
            ui.displayMessage("Player: " + nickname);
            ui.displayMessage("State: " + snapshot.getStateName());
            ui.displayMessage("Level: " + snapshot.getLevel());
            ui.displayMessage("Players: " + snapshot.getNumPlayers());
            ui.displayMessage("Connected: " + isConnected);

            if (snapshot.getPlayerShip() != null) {
                PlayerShipData shipData = snapshot.getPlayerShip();
                ui.displayMessage("Has took component: " + shipData.isHasTookComponent());
                ui.displayMessage("Bookable slots left: " + shipData.getBookableComponentsLeft());
                ui.displayMessage("Astronauts: " + shipData.getNumAstronaut());
            }

            ui.displayMessage("Last sync: " + (System.currentTimeMillis() - lastSyncTime) + "ms ago");
            ui.displayMessage("==================");
        } catch (Exception e) {
            ui.displayError("Failed to get game status: " + e.getMessage());
        }
    }

    private void handleActivateCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3) {
            try {
                int x = Integer.parseInt(phrase[1]);
                int y = Integer.parseInt(phrase[2]);
                stub.createNewRequest(gameName, new ActivateRequest(nickname, x, y));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: activate <row> <col>");
            }
        } else {
            ui.displayError("Usage: activate <row> <col>");
        }
    }

    private void handleAddCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length >= 2 && phrase[1].equals("cargo") && phrase.length == 5) {
            try {
                stub.createNewRequest(gameName, new AddCargoRequest(nickname, phrase[2],
                        Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: add cargo <color> <row> <col>");
            }
        } else if (phrase.length == 4 && phrase[1].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new AddBatteryRequest(nickname,
                        Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: add battery <row> <col>");
            }
        } else {
            ui.displayError("Usage: 'add battery <row> <col>' or 'add cargo <color> <row> <col>'");
        }
    }

    private void handleChooseCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length >= 2 && phrase[1].equals("cabin") && phrase.length == 4) {
            try {
                stub.createNewRequest(gameName, new ChooseCabineRequest(nickname,
                        Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose cabin <row> <col>");
            }
        } else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine")
                && phrase[5].equals("+") && phrase[6].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new ChooseDoubleEngineRequest(nickname,
                        Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]),
                        Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose double engine <r> <c> + battery <r> <c>");
            }
        } else if (phrase.length == 3 && phrase[1].equals("planet")) {
            try {
                stub.createNewRequest(gameName, new ChoosePlanetRequest(nickname,
                        Integer.parseInt(phrase[2])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose planet <index>");
            }
        } else {
            ui.displayError("Invalid 'choose' command.");
        }
    }

    private void handleDeclareCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length >= 3 && phrase[1].equals("double") && phrase[2].equals("cannon")) {
            if (phrase.length == 5) {
                try {
                    stub.createNewRequest(gameName, new DeclareDoubleCannonRequest(nickname,
                            Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                } catch (NumberFormatException e) {
                    ui.displayError("Usage: declare double cannon <row> <col>");
                }
            } else if (phrase.length == 9 && phrase[5].equals("+") && phrase[6].equals("battery")) {
                try {
                    stub.createNewRequest(gameName, new DeclareDoubleCannon2Request(nickname,
                            Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]),
                            Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                } catch (NumberFormatException e) {
                    ui.displayError("Usage: declare double cannon <r> <c> + battery <r> <c>");
                }
            } else {
                ui.displayError("Usage: declare double cannon <r> <c> ([+ battery <r> <c>])");
            }
        } else {
            ui.displayError("Usage: declare double cannon <r> <c> ([+ battery <r> <c>])");
        }
    }

    private void handleDeselectCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("cannon")
                && phrase[5].equals("+") && phrase[6].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new DeselectDoubleCannonRequest(nickname,
                        Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]),
                        Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: deselect double cannon <r> <c> + battery <r> <c>");
            }
        } else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine")
                && phrase[5].equals("+") && phrase[6].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new DeselectDoubleEngineRequest(nickname,
                        Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]),
                        Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: deselect double engine <r> <c> + battery <r> <c>");
            }
        } else {
            ui.displayError("Invalid 'deselect' command usage.");
        }
    }

    private void handleDrawCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("card")) {
            stub.createNewRequest(gameName, new DrawCardRequest(nickname));
        } else {
            ui.displayError("Usage: draw card");
        }
    }

    private void handlePickCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3 && phrase[1].equals("deck")) {
            try {
                stub.createNewRequest(gameName, new PickSmallDeckRequest(nickname,
                        Integer.parseInt(phrase[2])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: pick deck <integer>");
            }
        } else {
            ui.displayError("Usage: pick deck <integer>");
        }
    }

    private void handleRemoveCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length >= 2 && phrase[1].equals("battery") && phrase.length == 4) {
            try {
                stub.createNewRequest(gameName, new RemoveBatteryRequest(nickname,
                        Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: remove battery <row> <col>");
            }
        } else if (phrase.length >= 2 && phrase[1].equals("cargo") && phrase.length == 5) {
            try {
                stub.createNewRequest(gameName, new RemoveCargoRequest(nickname, phrase[2],
                        Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: remove cargo <color> <row> <col>");
            }
        } else {
            ui.displayError("Usage: 'remove battery <row> <col>' or 'remove cargo <color> <row> <col>'");
        }
    }

    private void handleStartCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("game")) {
            stub.createNewRequest(gameName, new StartGameRequest(nickname));
        } else {
            ui.displayError("Usage: start game");
        }
    }

    private void handleThrowCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("dices")) {
            stub.createNewRequest(gameName, new ThrowDicesRequest(nickname));
        } else {
            ui.displayError("Usage: throw dices");
        }
    }

    private void handleChatCommand(String input, String nickname) throws RemoteException {
        if (input.length() > 6) {
            String message = input.substring(6);
            stub.chat(gameName, nickname, message);
        } else {
            ui.displayError("Usage: -chat <message>");
        }
    }

    @Override
    public void onGameStateChanged(String newStateName) throws RemoteException {
        ui.displayMessage("🎮 Game state changed to: " + newStateName);
        scheduleDelayedSync();

        if (ui instanceof TUIController) {
            ((TUIController) ui).onGameStateChanged(newStateName);
        }
    }

    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        if (ui instanceof TUIController) {
            ((TUIController) ui).onPlayerAction(playerNick, action, details);
        } else {
            if (playerNick.equals("SYSTEM")) {
                ui.displayMessage("📢 " + details);
            } else if (!playerNick.equals(associatedPlayer.getNickname())) {
                ui.displayMessage("👤 " + playerNick + " " + action +
                        (details != null && !details.isEmpty() ? " - " + details : ""));
            }
        }

        if (playerNick.equals(associatedPlayer.getNickname())) {
            switch (action) {
                case "takeComponent":
                case "putComponent":
                case "bookComponent":
                case "leaveComponent":
                case "shiftComponent":
                    performImmediateSync();
                    break;
            }
        }
    }

    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        if (playerNick.equals(associatedPlayer.getNickname())) {
            performImmediateSync();
        }

        if (ui instanceof TUIController) {
            ((TUIController) ui).onShipUpdated(playerNick);
        } else {
            if (playerNick.equals(associatedPlayer.getNickname())) {
                ui.displayMessage("🚀 Your ship has been updated!");
            } else {
                ui.displayMessage("🚀 " + playerNick + "'s ship has been updated");
            }
        }
    }

    @Override
    public void onComponentsUpdated() throws RemoteException {
        if (ui instanceof TUIController) {
            ((TUIController) ui).onComponentsUpdated();
        } else {
            ui.displayMessage("📦 Available components updated");
        }
    }

    @Override
    public void refreshView() throws RemoteException {
        try {
            performSync();
        } catch (Exception e) {
            ui.displayError("Error refreshing view: " + e.getMessage());
        }

        if (ui instanceof TUIController) {
            ((TUIController) ui).refreshView();
        } else {
            updateUIView();
        }
    }

    private void updatePlayerFromSnapshot(PlayerShipData shipData) {
        if (shipData == null || associatedPlayer == null || associatedPlayer.getShip() == null) {
            return;
        }

        try {
            associatedPlayer.setCredit(shipData.getCredit());
            associatedPlayer.getShip().setNumAstronaut(shipData.getNumAstronaut());

            boolean serverHasTook = shipData.isHasTookComponent();
            Component localTook = associatedPlayer.getShip().getTookComponent();

            if (serverHasTook && shipData.getTookComponent() != null) {
                Integer serverComponentId = shipData.getTookComponent();

                if (localTook == null || localTook.getId() != serverComponentId) {
                    Component serverComponent = createSimpleMockComponentFromId(serverComponentId);
                    if (serverComponent != null) {
                        if (localTook != null) {
                            associatedPlayer.getShip().leaveComponent();
                        }
                        associatedPlayer.getShip().takeComponent(serverComponent);
                        ui.displayMessage("You picked a:");
                        ui.displayMessage(serverComponent.showComponent());
                    }
                }
            } else if (!serverHasTook && localTook != null) {
                associatedPlayer.getShip().leaveComponent();
            }

            if (shipData.getCargoList() != null) {
                associatedPlayer.getShip().getCargo().clear();
                for (String colorStr : shipData.getCargoList()) {
                    associatedPlayer.getShip().getCargo().add(getColorFromString(colorStr));
                }
            }

            syncBookedComponents(shipData);

        } catch (Exception e) {
            ui.displayError("Error updating player: " + e.getMessage());
        }
    }

    private void syncBookedComponents(PlayerShipData shipData) {
        try {
            if (shipData.getBookedComponents() != null) {
                List<Integer> bookedComponentIds = shipData.getBookedComponents();
                for (int i = 0; i < Math.min(2, bookedComponentIds.size()); i++) {
                    Integer componentId = bookedComponentIds.get(i);
                    if (componentId != null) {
                        Component bookedComponent = createSimpleMockComponentFromId(componentId);
                        if (bookedComponent != null) {
                            associatedPlayer.getShip().forceSetBookedComponent(i, bookedComponent);
                        }
                    }
                }
            }
        } catch (Exception e) {
            ui.displayError("Error syncing booked components: " + e.getMessage());
        }
    }

    private Component createSimpleMockComponentFromId(Integer componentId) {
        if (componentId == null) return null;

        try {
            Component mock = new Component(null, null, null, null, componentId) {
                @Override
                public String printEnemyComponent() {
                    return "⚙️";
                }

                @Override
                public String printComponent() {
                    return "⚙️" + componentId;
                }
            };

            mock.discoverComponent();
            return mock;

        } catch (Exception e) {
            ui.displayError("Error creating mock component: " + e.getMessage());
            return null;
        }
    }

    private void syncLocalGameWithSnapshot(GameStateSnapshot snapshot) {
        synchronized (syncLock) {
            try {
                if (localGame == null || snapshot == null) {
                    return;
                }

                localGame.setLevel(snapshot.getLevel());
                localGame.setNumPlayers(snapshot.getNumPlayers());
                localGame.clearPlayers();

                if (snapshot.getPlayerShip() != null) {
                    updatePlayerFromSnapshot(snapshot.getPlayerShip());
                    localGame.setNewPlayer(associatedPlayer);
                }

                if (snapshot.getOtherPlayersShips() != null) {
                    for (Map.Entry<String, PlayerShipData> entry : snapshot.getOtherPlayersShips().entrySet()) {
                        if (!entry.getKey().equals(associatedPlayer.getNickname())) {
                            Player otherPlayer = new Player(entry.getValue().getPlayerNickname(),
                                    getColorFromString(entry.getValue().getPlayerColor()),
                                    localGame.getLevel());
                            localGame.setNewPlayer(otherPlayer);
                        }
                    }
                }

                GameState mockState = createMockState(snapshot.getStateName());
                localGame.forceUpdateGameState(mockState);

            } catch (Exception e) {
                ui.displayError("Error syncing game state: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private Color getColorFromString(String colorStr) {
        if (colorStr == null) return Color.BLACK;
        return switch (colorStr.toLowerCase()) {
            case "red" -> Color.RED;
            case "green" -> Color.GREEN;
            case "blue" -> Color.BLUE;
            case "yellow" -> Color.YELLOW;
            default -> Color.BLACK;
        };
    }

    private GameState createMockState(String stateName) {
        return new NoActionState(localGame) {
            @Override
            public String stateToString() {
                return stateName != null ? stateName : "Unknown";
            }
        };
    }

    private void updateUIView() {
        if (ui != null) {
            try {
                ui.updateGameView();
            } catch (Exception e) {
                ui.displayError("Error updating UI view: " + e.getMessage());
            }
        }
    }

    private void setupTUIAfterConnection() throws RemoteException {
        if (tuiSetupDone) return;

        try {
            this.localGame = new Game();
            GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

            syncLocalGameWithSnapshot(snapshot);
            ui.setGameContext(localGame, associatedPlayer);
            updateUIView();

            tuiSetupDone = true;
            ui.displayMessage("✅ TUI setup completed successfully");

        } catch (Exception e) {
            ui.displayError("Error setting up client: " + e.getMessage());
            throw new RemoteException("Setup failed", e);
        }
    }

    private void cleanup() {
        try {
            isConnected = false;

            if (syncTimer != null) {
                syncTimer.cancel();
            }

            if (stub != null && gameName != null) {
                stub.unregisterFromUpdates(gameName, this);
            }

            if (ui instanceof TUIController) {
                ((TUIController) ui).cleanup();
            }

            ui.displayMessage("👋 Disconnected from server. Goodbye!");

        } catch (RemoteException e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }

        System.exit(0);
    }

    @Override
    public void setGameName(String gameName) throws RemoteException {
        this.gameName = gameName;
        ui.displayMessage("🎮 Game name set to: " + gameName);
    }

    @Override
    public void associatePlayer(String nick, String color, int level) throws RemoteException {
        Color pColor = getColorFromString(color);
        this.associatedPlayer = new Player(nick, pColor, level);
        ui.displayMessage("👤 Player associated: " + nick + " (" + color + ", Level " + level + ")");
    }

    @Override
    public int chooseMode() throws RemoteException {
        List<String> options = Arrays.asList("Join existing game", "Create new game");
        return ui.selectFromOptions("Choose mode:", options) + 1;
    }

    @Override
    public void ping() throws RemoteException {
    }

    @Override
    public void receiveMessage(String message) throws RemoteException {
        if (message != null && !message.trim().isEmpty()) {
            ui.displayMessage(message);
        }
    }

    @Override
    public void receiveError(String err) throws RemoteException {
        if (err != null && !err.trim().isEmpty()) {
            ui.displayError(err);
        }
    }

    @Override
    public String selectNickname() throws RemoteException {
        String nickname;
        do {
            nickname = ui.getUserInput("Enter your nickname: ");
            if (nickname != null && !nickname.trim().isEmpty()) {
                return nickname.trim();
            }
            ui.displayError("Nickname cannot be empty");
        } while (true);
    }

    @Override
    public String selectGame() throws RemoteException {
        String gameName;
        do {
            gameName = ui.getUserInput("Enter game name to join: ");
            if (gameName != null && !gameName.trim().isEmpty()) {
                return gameName.trim();
            }
            ui.displayError("Game name cannot be empty");
        } while (true);
    }

    @Override
    public String selectGameName() throws RemoteException {
        String newGameName;
        do {
            newGameName = ui.getUserInput("Enter new game name: ");
            if (newGameName != null && !newGameName.trim().isEmpty()) {
                this.gameName = newGameName.trim();
                return this.gameName;
            }
            ui.displayError("Game name cannot be empty");
        } while (true);
    }

    @Override
    public int selectLevel() throws RemoteException {
        int level;
        do {
            level = ui.getIntInput("Select level (1 or 2): ");
            if (level == 1 || level == 2) {
                return level;
            }
            ui.displayError("Invalid level. Please select 1 or 2.");
        } while (true);
    }

    @Override
    public int selectPlayersNumber() throws RemoteException {
        int playersNumber;
        do {
            playersNumber = ui.getIntInput("Select number of players (2-4): ");
            if (playersNumber >= 2 && playersNumber <= 4) {
                return playersNumber;
            }
            ui.displayError("Invalid number. Please select between 2 and 4.");
        } while (true);
    }

    @Override
    public String selectColor(List<String> availableColors) throws RemoteException {
        if (availableColors == null || availableColors.isEmpty()) {
            throw new RemoteException("No colors available");
        }

        List<String> colorOptions = new ArrayList<>();
        for (String color : availableColors) {
            switch (color) {
                case "r" -> colorOptions.add("red");
                case "g" -> colorOptions.add("green");
                case "b" -> colorOptions.add("blue");
                case "y" -> colorOptions.add("yellow");
                default -> colorOptions.add(color);
            }
        }

        int choice = ui.selectFromOptions("Select player color:", colorOptions);
        return availableColors.get(choice);
    }

    public boolean isConnected() {
        return isConnected;
    }

    public boolean isTuiSetupDone() {
        return tuiSetupDone;
    }

    public Player getAssociatedPlayer() {
        return associatedPlayer;
    }

    public String getGameName() {
        return gameName;
    }

    public long getLastSyncTime() {
        return lastSyncTime;
    }
}