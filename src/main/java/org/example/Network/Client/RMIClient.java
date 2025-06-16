package org.example.Network.Client;

import java.rmi.server.*;
import java.awt.Color;
import java.util.*;
import java.rmi.*;

import org.example.Components.Component;
import org.example.Network.DTO.ComponentData;
import org.example.Network.RequestHandlers.*;
import org.example.Network.Server.*;
import org.example.*;
import org.example.Ship.Ship;
import org.example.View.ViewController;
import org.example.View.TUI.TUIController;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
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

        String input;
        ui.displayMessage("Connected! Type '-help' for available commands or 'quit' to exit.");

        do {
            try {
                input = ui.getUserInput("> ");
                if (input == null || input.trim().isEmpty())
                    continue;

                input = input.trim();

                if (input.equals("quit")) {
                    break;
                }

                processCommand(input, associatedPlayer.getNickname());

            } catch (Exception e) {
                ui.displayError("Command failed: " + e.getMessage());
                System.err.println("Command processing error: " + e.getMessage());
                e.printStackTrace();
            }

        } while (true);

        cleanup();
    }

    private void scheduleDelayedSync() {
        scheduleDelayedSyncWithDelay(100);
    }

    private void scheduleDelayedSyncWithDelay(long delayMs) {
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

            syncTimer.schedule(pendingSyncTask, delayMs);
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
                case "activate" -> handleActivateCommand(phrase, nickname);
                case "add" -> handleAddCommand(phrase, nickname);
                case "book" -> handleBookCommand(phrase, nickname);
                case "leave" -> handleLeaveCommand(phrase, nickname);
                case "put" -> handlePutCommand(phrase, nickname);
                case "shift" -> handleShiftCommand(phrase, nickname);
                case "take" -> handleTakeCommand(phrase, nickname);
                case "choose" -> handleChooseCommand(phrase, nickname);
                case "declare" -> handleDeclareCommand(phrase, nickname);
                case "deselect" -> handleDeselectCommand(phrase, nickname);
                case "draw" -> handleDrawCommand(phrase, nickname);
                case "state" -> stub.createNewRequest(gameName, new GetCurrentStateRequest(nickname));
                case "pass" -> stub.createNewRequest(gameName, new PassRequest(nickname));
                case "pick" -> handlePickCommand(phrase, nickname);
                case "ready" -> stub.createNewRequest(gameName, new ReadyRequest(nickname));
                case "remove" -> handleRemoveCommand(phrase, nickname);
                case "start" -> handleStartCommand(phrase, nickname);
                case "throw" -> handleThrowCommand(phrase, nickname);
                case "-chat" -> handleChatCommand(input, nickname);
                case "refresh" -> {
                    performImmediateSync();
                    ui.displayMessage("Manual refresh completed");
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
        if (phrase.length == 2 && phrase[1].equals("component")) {
            System.out.println("DEBUG: Sending take component request for " + nickname);

            stub.createNewRequest(gameName, new TakeComponentRequest(nickname));

            Component beforeTook = associatedPlayer.getShip().getTookComponent();
            System.out.println("DEBUG: Before sync - took component: " +
                    (beforeTook != null ? beforeTook.getId() : "null"));

            new Thread(() -> {
                try {
                    Thread.sleep(300);
                    System.out.println("DEBUG: Starting sync after take...");
                    performImmediateSync();

                    Component afterTook = associatedPlayer.getShip().getTookComponent();
                    System.out.println("DEBUG: After sync - took component: " +
                            (afterTook != null ? afterTook.getId() : "null"));
                } catch (Exception e) {
                    ui.displayError("Error syncing after take: " + e.getMessage());
                    e.printStackTrace();
                }
            }).start();

        } else if (phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")) {
            try {
                stub.createNewRequest(gameName, new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: take booked component <integer>");
            }
        } else {
            ui.displayError("Usage: 'take component' or 'take booked component <integer>'");
        }
    }

    private void handlePutCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 4 && phrase[1].equals("component")) {
            try {
                stub.createNewRequest(gameName, new PutComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));

                new Thread(() -> {
                    try {
                        Thread.sleep(200);
                        performImmediateSync();
                    } catch (Exception e) {
                        ui.displayError("Error syncing after put: " + e.getMessage());
                    }
                }).start();

            } catch (NumberFormatException e) {
                ui.displayError("Usage: put component <row> <col>");
            }
        } else {
            ui.displayError("Usage: put component <row> <col>");
        }
    }

    private void handleBookCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            Component currentComponent = associatedPlayer.getShip().getTookComponent();
            stub.createNewRequest(gameName, new BookComponentRequest(nickname));

            new Thread(() -> {
                try {
                    Thread.sleep(200);
                    if (currentComponent != null) {
                        try {
                            associatedPlayer.getShip().bookComponent(currentComponent);
                            if (ui instanceof TUIController) {
                                ((TUIController) ui).forceUpdate();
                            } else {
                                updateUIView();
                            }
                        } catch (Exception e) {
                            ui.displayError("Error in local book simulation: " + e.getMessage());
                        }
                    }
                } catch (Exception e) {
                    ui.displayError("Error in local book simulation: " + e.getMessage());
                }
            }).start();
        } else {
            ui.displayError("Usage: book component");
        }
    }

    private void handleLeaveCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new LeaveComponentRequest(nickname));
        } else {
            ui.displayError("Usage: leave component");
        }
    }

    private void handleShiftCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new ShiftComponentRequest(nickname));
        } else {
            ui.displayError("Usage: shift component");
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
                ui.displayMessage("Took component ID: " + shipData.getTookComponent());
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
                stub.createNewRequest(gameName, new ChooseCabineRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose cabin <row> <col>");
            }
        } else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine")
                && phrase[5].equals("+") && phrase[6].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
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
                    stub.createNewRequest(gameName, new DeclareDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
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
        scheduleDelayedSync();
    }

    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        if (ui instanceof TUIController) {
            ((TUIController) ui).onPlayerAction(playerNick, action, details);
        } else {
            if (playerNick.equals("SYSTEM")) {
                ui.displayMessage(details);
            } else if (!playerNick.equals(associatedPlayer.getNickname())) {
                ui.displayMessage(playerNick + " " + action +
                        (details != null && !details.isEmpty() ? " - " + details : ""));
            }
        }
    }

    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        if (ui instanceof TUIController) {
            ((TUIController) ui).onShipUpdated(playerNick);
        } else {
            if (playerNick.equals(associatedPlayer.getNickname())) {
                ui.displayMessage("Your ship has been updated!");
            } else {
                ui.displayMessage(playerNick + "'s ship has been updated");
            }
        }

        if (playerNick.equals(associatedPlayer.getNickname())) {
            scheduleDelayedSyncWithDelay(150);
        }
    }

    @Override
    public void onComponentsUpdated() throws RemoteException {
        if (ui instanceof TUIController) {
            ((TUIController) ui).onComponentsUpdated();
        } else {
            ui.displayMessage("Available components updated");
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

            if (shipData.getShipGrid() != null) {
                updateShipGrid(shipData.getShipGrid());
            }

            if (shipData.getCargoList() != null) {
                associatedPlayer.getShip().getCargo().clear();
                for (String colorStr : shipData.getCargoList()) {
                    associatedPlayer.getShip().getCargo().add(getColorFromString(colorStr));
                }
            }

        } catch (Exception e) {
            ui.displayError("Error updating player: " + e.getMessage());
        }
    }

    private void updateShipGrid(ComponentData[][] serverGrid) {
        if (serverGrid == null || associatedPlayer == null || associatedPlayer.getShip() == null) {
            return;
        }

        try {
            Ship ship = associatedPlayer.getShip();
            Component[][] localGrid = ship.getShipMatrix();

            for (int i = 0; i < Math.min(serverGrid.length, localGrid.length); i++) {
                if (serverGrid[i] != null && localGrid[i] != null) {
                    for (int j = 0; j < Math.min(serverGrid[i].length, localGrid[i].length); j++) {
                        ComponentData serverComponent = serverGrid[i][j];

                        if (serverComponent != null && serverComponent.getId() > 0) {
                            if (localGrid[i][j] == null || localGrid[i][j].getId() != serverComponent.getId()) {
                                Component newComponent = createComponentFromData(serverComponent);
                                if (newComponent != null) {
                                    ship.forceSetComponent(i, j, newComponent);
                                }
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            ui.displayError("Error updating ship grid: " + e.getMessage());
        }
    }

    private Component createComponentFromData(ComponentData data) {
        if (data == null) return null;

        try {
            org.example.EnumerationType.ConnectionType front = parseConnectionType(data.getFrontConnection());
            org.example.EnumerationType.ConnectionType right = parseConnectionType(data.getRightConnection());
            org.example.EnumerationType.ConnectionType back = parseConnectionType(data.getBackConnection());
            org.example.EnumerationType.ConnectionType left = parseConnectionType(data.getLeftConnection());

            System.err.println("CLIENT: Creating component ID " + data.getId() +
                    " type '" + data.getType() + "' name '" + data.getName() + "'");

            Component component = null;

            switch (data.getType()) {
                case "SingleEngine":
                    component = new org.example.Components.SingleEngine(front, left, right, back, data.getId());
                    break;
                case "DoubleEngine":
                    component = new org.example.Components.DoubleEngine(front, left, right, back, data.getId());
                    break;
                case "SingleCannon":
                    component = new org.example.Components.SingleCannon(front, left, right, back, data.getId());
                    break;
                case "DoubleCannon":
                    component = new org.example.Components.DoubleCannon(front, left, right, back, data.getId());
                    break;
                case "Cabine":
                    boolean isCentral = data.isCentral();
                    System.err.println("CLIENT: Cabine - isCentral: " + isCentral);

                    org.example.Components.Cabine cabine = new org.example.Components.Cabine(
                            front, left, right, back, data.getId(), isCentral);

                    if (data.getNumAstronauts() > 0) {
                        cabine.setNumAstronauts(data.getNumAstronauts());

                        if (data.isHasPurpleAlien()) {
                            cabine.addAlien(Color.PINK);
                            System.err.println("CLIENT: Added purple alien to Cabine");
                        } else if (data.isHasBrownAlien()) {
                            cabine.addAlien(Color.BLACK); // o il colore appropriato per brown
                            System.err.println("CLIENT: Added brown alien to Cabine");
                        }
                    }

                    component = cabine;
                    break;
                case "BatteryComponent":
                    int capacity = data.getBatteryCapacity() > 0 ? data.getBatteryCapacity() : 3; // default capacity 3
                    System.err.println("CLIENT: BatteryComponent - capacity: " + capacity);

                    org.example.Components.BatteryComponent batteryComp = new org.example.Components.BatteryComponent(
                            front, left, right, back, data.getId(), capacity);

                    if (data.getBatteryAvailable() >= 0) {
                        batteryComp.setAvailable(data.getBatteryAvailable());
                        System.err.println("CLIENT: Set battery available to: " + data.getBatteryAvailable());
                    }

                    component = batteryComp;
                    break;
                case "Shield":
                    component = new org.example.Components.Shield(front, left, right, back, data.getId());
                    break;
                case "StructuralModules":
                    component = new org.example.Components.StructuralModules(front, left, right, back, data.getId());
                    break;
                case "VitalSupport":
                    Color alienColor = Color.BLACK;
                    if (data.getAlienColor() != null) {
                        alienColor = getColorFromString(data.getAlienColor());
                        System.err.println("CLIENT: VitalSupport using alien color: " + data.getAlienColor());
                    } else {
                        System.err.println("CLIENT: VitalSupport using default color (BLACK)");
                    }
                    component = new org.example.Components.VitalSupport(front, left, right, back, data.getId(), alienColor);
                    break;
                case "CargoHold":
                    boolean isSpecial = data.isSpecialCargo();
                    int size = data.getCargoSize() > 0 ? data.getCargoSize() : 2; // default size 2

                    System.err.println("CLIENT: CargoHold - isSpecial: " + isSpecial + ", size: " + size);

                    org.example.Components.CargoHold cargoHold = new org.example.Components.CargoHold(
                            front, left, right, back, data.getId(), isSpecial, size);

                    if (data.getCargoColors() != null && !data.getCargoColors().isEmpty()) {
                        System.err.println("CLIENT: Adding " + data.getCargoColors().size() + " cargo items");
                        for (String colorStr : data.getCargoColors()) {
                            Color cargoColor = getColorFromString(colorStr);
                            cargoHold.addCargo(cargoColor);
                            System.err.println("CLIENT: Added cargo color: " + colorStr);
                        }
                    } else {
                        System.err.println("CLIENT: No cargo to add");
                    }

                    component = cargoHold;
                    break;
                case "NotPlaceble":
                    component = new org.example.Components.NotPlaceble(front, left, right, back, data.getId());
                    break;
                case "Empty":
                    component = new org.example.Components.Empty(front, left, right, back, data.getId());
                    break;
                default:
                    System.err.println("WARNING: Unknown component type: " + data.getType() + ", creating generic Component");
                    component = new Component(front, left, right, back, data.getId()) {
                        @Override
                        public String printEnemyComponent() {
                            return getComponentSymbol(data.getType());
                        }

                        @Override
                        public String printComponent() {
                            return getComponentSymbol(data.getType()) + data.getId();
                        }

                        @Override
                        public String toString() {
                            return data.getType() != null ? data.getType() : "Component";
                        }
                    };
            }

            if (component != null && data.isDiscovered()) {
                component.discoverComponent();
            }

            System.err.println("CLIENT: Successfully created component - ID: " +
                    (component != null ? component.getId() : "null") +
                    " Class: " + (component != null ? component.getClass().getSimpleName() : "null"));

            return component;

        } catch (Exception e) {
            ui.displayError("Error creating component from data: " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private org.example.EnumerationType.ConnectionType parseConnectionType(String connectionStr) {
        if (connectionStr == null || connectionStr.trim().isEmpty()) {
            return org.example.EnumerationType.ConnectionType.SMOOTH;
        }

        try {
            return org.example.EnumerationType.ConnectionType.valueOf(connectionStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return org.example.EnumerationType.ConnectionType.SMOOTH;
        }
    }

    private String getComponentSymbol(String componentType) {
        if (componentType == null || componentType.trim().isEmpty()) {
            System.err.println("WARNING: Component type is null or empty!");
            return "";
        }

        return switch (componentType.toLowerCase()) {
            case "cabine" -> "🛸";
            case "singlecannon" -> "🔫";
            case "doublecannon" -> "🔫D";
            case "singleengine" -> "🚂";
            case "doubleengine" -> "🚂D";
            case "batterycomponent" -> "🔋";
            case "shield" -> "🛡️";
            case "structuralmodules" -> "⚙️";
            case "vitalsupport" -> "👽";
            case "cargohold" -> "📦";
            default -> {
                System.err.println("WARNING: Unknown component type: " + componentType);
                yield "⚙️";
            }
        };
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

                    syncTookComponentFromSnapshot(snapshot);
                }

                if (snapshot.getOtherPlayersShips() != null) {
                    for (Map.Entry<String, PlayerShipData> entry : snapshot.getOtherPlayersShips().entrySet()) {
                        if (!entry.getKey().equals(associatedPlayer.getNickname())) {
                            Player otherPlayer = createPlayerFromShipData(entry.getValue());
                            if (otherPlayer != null) {
                                localGame.setNewPlayer(otherPlayer);
                            }
                        }
                    }
                }

                GameState mockState = createMockState(snapshot.getStateName());
                localGame.forceUpdateGameState(mockState);

            } catch (Exception e) {
                ui.displayError("Error syncing game state: " + e.getMessage());
            }
        }
    }

    private void syncTookComponentFromSnapshot(GameStateSnapshot snapshot) {
        try {
            Ship playerShip = associatedPlayer.getShip();
            Component currentTookComponent = playerShip.getTookComponent();

            if (snapshot.getTookComponent() != null) {
                ComponentData serverTookData = snapshot.getTookComponent();

                System.err.println("CLIENT: Server took component data - ID: " + serverTookData.getId() +
                        " Type: '" + serverTookData.getType() +
                        "' Name: '" + serverTookData.getName() + "'");

                if (currentTookComponent == null || currentTookComponent.getId() != serverTookData.getId()) {
                    if (currentTookComponent != null) {
                        playerShip.leaveComponent();
                    }

                    Component realComponent = createComponentFromData(serverTookData);
                    if (realComponent != null) {
                        playerShip.takeComponent(realComponent);

                        System.err.println("CLIENT: Created component - ID: " + realComponent.getId() +
                                " Class: " + realComponent.getClass().getSimpleName());
                    }
                }
            } else {
                if (currentTookComponent != null) {
                    playerShip.leaveComponent();
                }
            }

        } catch (Exception e) {
            ui.displayError("Error syncing took component: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private Player createPlayerFromShipData(PlayerShipData shipData) {
        try {
            Player player = new Player(
                    shipData.getPlayerNickname(),
                    getColorFromString(shipData.getPlayerColor()),
                    localGame.getLevel()
            );

            player.setCredit(shipData.getCredit());

            if (player.getShip() != null) {
                player.getShip().setNumAstronaut(shipData.getNumAstronaut());

                if (shipData.getShipGrid() != null) {
                    updateOtherPlayerShipGrid(player.getShip(), shipData.getShipGrid());
                }

                if (shipData.getCargoList() != null) {
                    player.getShip().getCargo().clear();
                    for (String colorStr : shipData.getCargoList()) {
                        player.getShip().getCargo().add(getColorFromString(colorStr));
                    }
                }
            }

            return player;

        } catch (Exception e) {
            ui.displayError("Error creating player from ship data: " + e.getMessage());
            return null;
        }
    }

    private void updateOtherPlayerShipGrid(Ship ship, ComponentData[][] serverGrid) {
        if (serverGrid == null || ship == null) {
            return;
        }

        try {
            Component[][] localGrid = ship.getShipMatrix();

            for (int i = 0; i < Math.min(serverGrid.length, localGrid.length); i++) {
                if (serverGrid[i] != null && localGrid[i] != null) {
                    for (int j = 0; j < Math.min(serverGrid[i].length, localGrid[i].length); j++) {
                        ComponentData serverComponent = serverGrid[i][j];

                        if (serverComponent != null && serverComponent.getId() > 0) {
                            Component newComponent = createComponentFromData(serverComponent);
                            if (newComponent != null) {
                                ship.forceSetComponent(i, j, newComponent);
                            }
                        }
                    }
                }
            }

        } catch (Exception e) {
            ui.displayError("Error updating other player ship grid: " + e.getMessage());
        }
    }

    private Color getColorFromString(String colorStr) {
        if (colorStr == null || colorStr.trim().isEmpty() || "unknown".equals(colorStr)) {
            return Color.BLACK;
        }

        return switch (colorStr.toLowerCase()) {
            case "red" -> Color.RED;
            case "green" -> Color.GREEN;
            case "blue" -> Color.BLUE;
            case "yellow" -> Color.YELLOW;
            case "black" -> Color.BLACK;
            case "pink" -> Color.PINK;
            default -> {
                System.err.println("CLIENT: Unknown color string: " + colorStr + ", using BLACK");
                yield Color.BLACK;
            }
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
        if (tuiSetupDone)
            return;

        try {
            this.localGame = new Game();
            GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

            syncLocalGameWithSnapshot(snapshot);
            ui.setGameContext(localGame, associatedPlayer);

            tuiSetupDone = true;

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

            ui.displayMessage("Disconnected from server. Goodbye!");

        } catch (RemoteException e) {
            System.err.println("Error during cleanup: " + e.getMessage());
        }

        System.exit(0);
    }

    @Override
    public void setGameName(String gameName) throws RemoteException {
        this.gameName = gameName;
        ui.displayMessage("Game name set to: " + gameName);
    }

    @Override
    public void associatePlayer(String nick, String color, int level) throws RemoteException {
        Color pColor = getColorFromString(color);
        this.associatedPlayer = new Player(nick, pColor, level);
        ui.displayMessage("Player associated: " + nick + " (" + color + ", Level " + level + ")");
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