package org.example.Network.Client;

import java.awt.Color;
import static java.lang.Integer.parseInt;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Timer;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.Components.Shield;
import org.example.Components.SingleCannon;
import org.example.Components.SingleEngine;
import org.example.Components.StructuralModules;
import org.example.Components.VitalSupport;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.GameState;
import org.example.Network.DTO.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.RequestHandlers.ActivateRequest;
import org.example.Network.RequestHandlers.AddBatteryRequest;
import org.example.Network.RequestHandlers.AddCargoRequest;
import org.example.Network.RequestHandlers.BookComponentRequest;
import org.example.Network.RequestHandlers.ChooseCabineRequest;
import org.example.Network.RequestHandlers.ChooseDoubleEngineRequest;
import org.example.Network.RequestHandlers.ChoosePartShipRequest;
import org.example.Network.RequestHandlers.ChoosePlanetRequest;
import org.example.Network.RequestHandlers.DeclareDoubleCannon2Request;
import org.example.Network.RequestHandlers.DeclareDoubleCannonRequest;
import org.example.Network.RequestHandlers.DeselectDoubleCannonRequest;
import org.example.Network.RequestHandlers.DeselectDoubleEngineRequest;
import org.example.Network.RequestHandlers.DrawCardRequest;
import org.example.Network.RequestHandlers.FinishShipRequest;
import org.example.Network.RequestHandlers.LeaveComponentRequest;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.PickSmallDeckRequest;
import org.example.Network.RequestHandlers.PutComponentRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.RequestHandlers.RemoveBatteryRequest;
import org.example.Network.RequestHandlers.RemoveCargoRequest;
import org.example.Network.RequestHandlers.ShiftComponentRequest;
import org.example.Network.RequestHandlers.StartGameRequest;
import org.example.Network.RequestHandlers.TakeBookedComponentRequest;
import org.example.Network.RequestHandlers.TakeComponentRequest;
import org.example.Network.RequestHandlers.ThrowComponentRequest;
import org.example.Network.RequestHandlers.ThrowDicesRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.NoActionState;
import org.example.View.TUI.TUIController;
import org.example.View.TUI.TUIRenderer;
import org.example.View.ViewController;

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
    private static final long STANDARD_SYNC_DELAY = 100;
    private final Timer syncTimer;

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
            }

        } while (true);

        cleanup();
    }

    private void scheduleDelayedSync() {
        scheduleDelayedSyncWithDelay(100);
    }

    private void scheduleDelayedSyncWithDelay(long delay) {
        new Thread(() -> {
            try {
                Thread.sleep(delay);
                performImmediateSync();
            } catch (Exception e) {
                ui.displayError("Sync error: " + e.getMessage());
            }
        }).start();
    }

    /**
     * Sincronizza lo stato locale con il server richiedendo snapshot aggiornati
     */
    private void performSync() throws RemoteException {
        synchronized (syncLock) {
            try {
                if (stub == null || !isConnected || associatedPlayer == null || gameName == null) {
                    return;
                }

                long currentTime = System.currentTimeMillis();
                
                // Richiedi sempre uno snapshot fresco per garantire sincronizzazione
                GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

                if (snapshot != null) {
                    // Aggiorna lo stato locale
                    syncLocalGameWithSnapshot(snapshot);

                    // Aggiorna la UI immediatamente
                    updateUIView();

                    // Aggiorna il renderer con il nuovo snapshot
                    if (ui instanceof org.example.View.TUI.TUIController) {
                        org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                        TUIRenderer renderer = tuiController.getRenderer();
                        if (renderer != null) {
                            renderer.updateServerSnapshot(snapshot);
                        }
                    }

                    lastSyncTime = currentTime;
                }

            } catch (Exception e) {
                System.err.println("CLIENT: Error during sync: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Sincronizzazione immediata (per eventi critici)
     */
    private void performImmediateSync() throws RemoteException {
        synchronized (syncLock) {
            try {
                if (stub == null || !isConnected || associatedPlayer == null || gameName == null) {
                    return;
                }

                // Richiedi uno snapshot immediato
                GameStateSnapshot snapshot = stub.getGameSnapshot(gameName, associatedPlayer.getNickname());

                if (snapshot != null) {
                    // Aggiorna immediatamente lo stato locale
                    syncLocalGameWithSnapshot(snapshot);

                    // Forza l'aggiornamento immediato della UI
                    if (ui instanceof org.example.View.TUI.TUIController) {
                        org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                        TUIRenderer renderer = tuiController.getRenderer();
                        if (renderer != null) {
                            renderer.updateServerSnapshot(snapshot);
                            tuiController.forceUpdate();
                        }
                    }

                    updateUIView();
                    lastSyncTime = System.currentTimeMillis();
                }

            } catch (Exception e) {
                System.err.println("CLIENT: Error during immediate sync: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    private void processCommand(String input, String nickname) throws RemoteException {
        String[] phrase = input.split("\\s+");
        String actionToBePerformed = phrase[0];

        try {
            switch (actionToBePerformed) {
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
                case "pass" -> stub.createNewRequest(gameName, new PassRequest(nickname));
                case "pick" -> handlePickCommand(phrase, nickname);
                case "ready" -> stub.createNewRequest(gameName, new ReadyRequest(nickname));
                case "remove" -> handleRemoveCommand(phrase, nickname);
                case "start" -> handleStartCommand(phrase, nickname);
                case "throw" -> handleThrowCommand(phrase, nickname);
                case "finish" -> handleFinishCommand(phrase, nickname);
                case "refresh" -> {
                    performImmediateSync();
                    ui.displayMessage("Manual refresh completed");
                }
                default -> ui.displayMessage("Unknown command: " + input);
            }
        } catch (RemoteException e) {
            ui.displayError("Network error: " + e.getMessage());
            throw e;
        }
    }

    private void handleFinishCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3 && phrase[1].equals("ship")) {
            stub.createNewRequest(gameName, new FinishShipRequest(nickname, parseInt(phrase[2])));

        } else {
            ui.displayError("Usage: finish ship");
        }
    }

    private void handleTakeCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new TakeComponentRequest(nickname));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        }
        else if (phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")) {
            stub.createNewRequest(gameName, new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        } else ui.displayError("Usage: 'take component' or 'take booked component <integer>'");
    }

    private void handlePutCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 4 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new PutComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
            try {
                stub.createNewRequest(gameName, new PutComponentRequest(nickname, parseInt(phrase[2]), parseInt(phrase[3])));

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
            stub.createNewRequest(gameName, new BookComponentRequest(nickname));
            scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
        } else {
            ui.displayError("Usage: book component");
        }
    }

    private void handleLeaveCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new LeaveComponentRequest(nickname));

            new Thread(() -> {
                try {
                    Thread.sleep(150);
                    performImmediateSync();
                } catch (Exception e) {
                    ui.displayError("Error syncing after leave: " + e.getMessage());
                }
            }).start();

        } else {
            ui.displayError("Usage: leave component");
        }
    }

    private void handleShiftCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new ShiftComponentRequest(nickname));

            new Thread(() -> {
                try {
                    Thread.sleep(600);
                    performImmediateSync();
                } catch (Exception e) {
                    ui.displayError("Error syncing after shift: " + e.getMessage());
                }
            }).start();

        } else {
            ui.displayError("Usage: shift component");
        }
    }

    private void handleActivateCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length == 3) {
            try {
                int x = parseInt(phrase[1]);
                int y = parseInt(phrase[2]);
                stub.createNewRequest(gameName, new ActivateRequest(nickname, x, y));

                scheduleDelayedSyncWithDelay(250);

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
                        parseInt(phrase[3]), parseInt(phrase[4])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: add cargo <color> <row> <col>");
            }
        } else if (phrase.length == 4 && phrase[1].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new AddBatteryRequest(nickname,
                        parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: add battery <row> <col>");
            }
        } else {
            ui.displayError("Usage: 'add battery <row> <col>' or 'add cargo <color> <row> <col>'");
        }
    }

    private void handleChooseCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase[1].equals("cabin") && phrase.length == 4) {
            try {
                stub.createNewRequest(gameName, new ChooseCabineRequest(nickname, parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose cabin <row> <col>");
            }
        } else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine")
                && phrase[5].equals("+") && phrase[6].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new ChooseDoubleEngineRequest(nickname, parseInt(phrase[3]), parseInt(phrase[4]), parseInt(phrase[7]), parseInt(phrase[8])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose double engine <r> <c> + battery <r> <c>");
            }
        } else if (phrase.length == 3 && phrase[1].equals("planet")) {
            try {
                stub.createNewRequest(gameName, new ChoosePlanetRequest(nickname,
                        parseInt(phrase[2])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose planet <index>");
            }
        } else if (phrase.length == 4 && phrase[1].equals("part") && phrase[2].equals("ship")) {
            try {
                stub.createNewRequest(gameName, new ChoosePartShipRequest(nickname, parseInt(phrase[3])));
            } catch (NumberFormatException e) {
                ui.displayError("Usage: choose part ship <choice>");
            }
        } else {
            ui.displayError("Invalid 'choose' command.");
        }
    }

    private void handleDeclareCommand(String[] phrase, String nickname) throws RemoteException {
        if (phrase.length >= 3 && phrase[1].equals("double") && phrase[2].equals("cannon")) {
            if (phrase.length == 5) {
                try {
                    stub.createNewRequest(gameName, new DeclareDoubleCannonRequest(nickname, parseInt(phrase[3]), parseInt(phrase[4])));

                    scheduleDelayedSyncWithDelay(200);

                } catch (NumberFormatException e) {
                    ui.displayError("Usage: declare double cannon <row> <col>");
                }
            } else if (phrase.length == 9 && phrase[5].equals("+") && phrase[6].equals("battery")) {
                try {
                    stub.createNewRequest(gameName, new DeclareDoubleCannon2Request(nickname,
                            parseInt(phrase[3]), parseInt(phrase[4]),
                            parseInt(phrase[7]), parseInt(phrase[8])));

                    scheduleDelayedSyncWithDelay(200);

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
                        parseInt(phrase[3]), parseInt(phrase[4]),
                        parseInt(phrase[7]), parseInt(phrase[8])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: deselect double cannon <r> <c> + battery <r> <c>");
            }
        } else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine")
                && phrase[5].equals("+") && phrase[6].equals("battery")) {
            try {
                stub.createNewRequest(gameName, new DeselectDoubleEngineRequest(nickname,
                        parseInt(phrase[3]), parseInt(phrase[4]),
                        parseInt(phrase[7]), parseInt(phrase[8])));

                scheduleDelayedSyncWithDelay(200);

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
                        parseInt(phrase[2])));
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
                        parseInt(phrase[2]), parseInt(phrase[3])));

                scheduleDelayedSyncWithDelay(200);

            } catch (NumberFormatException e) {
                ui.displayError("Usage: remove battery <row> <col>");
            }
        } else if (phrase.length >= 2 && phrase[1].equals("cargo") && phrase.length == 5) {
            try {
                stub.createNewRequest(gameName, new RemoveCargoRequest(nickname, phrase[2],
                        parseInt(phrase[3]), parseInt(phrase[4])));

                scheduleDelayedSyncWithDelay(200);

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
        } else if (phrase.length == 2 && phrase[1].equals("component")) {
            stub.createNewRequest(gameName, new ThrowComponentRequest(nickname));
        } else {
            ui.displayError("Usage: throw dices");
        }
    }

    @Override
    public void onGameStateChanged(String newStateName) throws RemoteException {
        // I cambi di stato richiedono sincronizzazione immediata per evitare
        // frame intermedi con lo stato precedente durante le transizioni
        performImmediateSync();
    }

    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        try {

            // Per azioni critiche che modificano i componenti, forza sincronizzazione immediata
            if (shouldForceSyncForAction(action)) {
                performImmediateSync();
            } else {
                // Per altre azioni, programma una sincronizzazione con un breve delay
                scheduleDelayedSyncWithDelay(STANDARD_SYNC_DELAY);
            }
            
            if (ui instanceof TUIController) {
                ((TUIController) ui).onPlayerAction(playerNick, action, details);
            }
        } catch (Exception e) {
            System.err.println("CLIENT: Error handling player action: " + e.getMessage());
        }
    }

    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        try {

            // Le modifiche alla nave richiedono sempre sincronizzazione immediata
            performImmediateSync();
            
            if (ui instanceof TUIController) {
                ((TUIController) ui).onShipUpdated(playerNick);
            }
        } catch (Exception e) {
            System.err.println("CLIENT: Error handling ship update: " + e.getMessage());
        }
    }

    @Override
    public void onComponentsUpdated() throws RemoteException {
        try {

            // Gli aggiornamenti dei componenti richiedono sempre sincronizzazione immediata
            // perché possono modificare gli uncovered components
            performImmediateSync();
            
            if (ui instanceof TUIController) {
                ((TUIController) ui).onComponentsUpdated();
            }
        } catch (Exception e) {
            System.err.println("CLIENT: Error handling components update: " + e.getMessage());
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

        Ship ship = associatedPlayer.getShip();

        try {
            associatedPlayer.setCredit(shipData.getCredit());
            //associatedPlayer.getShip().setNumAstronaut(shipData.getNumAstronaut());
            //ship.setNumAstronaut(shipData.getNumAstronaut());

            if (shipData.getShipGrid() != null) {
                updateShipGrid(shipData.getShipGrid());
            }

            if (shipData.getCargoList() != null) {
                ship.getCargo().clear();
                for (String colorStr : shipData.getCargoList()) {
                    ship.getCargo().add(getColorFromString(colorStr));
                }
            }
            
            // Sincronizza i componenti prenotati
            if (shipData.getBookedComponents() != null) {
                // Cancella i componenti prenotati attuali impostando a null
                List<Component> bookedList = ship.getBookedComponents();
                bookedList.set(0, null);
                bookedList.set(1, null);
                
                // Aggiunge i componenti prenotati dallo snapshot
                int index = 0;
                for (ComponentData bookedData : shipData.getBookedComponents()) {
                    if (bookedData != null && index < 2) {
                        Component bookedComponent = createComponentFromData(bookedData);
                        if (bookedComponent != null) {
                            bookedList.set(index, bookedComponent);
                            index++;
                        }
                    }
                }
                
                System.out.println("CLIENT: Synchronized " + shipData.getBookedComponents().size() + " booked components");
            }
            
            // Sincronizza il componente preso
            if (shipData.getTookComponent() != null) {
                Component tookComponent = createComponentFromData(shipData.getTookComponent());
                if (tookComponent != null) {
                    ship.takeComponent(tookComponent);
                }
            } else {
                // Se non c'è componente preso, cancella quello attuale se presente
                if (ship.getTookComponent() != null) {
                    ship.leaveComponent();
                }
            }
            
        } catch (Exception e) {
            ui.displayError("Error updating player: " + e.getMessage());
            e.printStackTrace();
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
            ConnectionType front = parseConnectionType(data.getFrontConnection());
            ConnectionType right = parseConnectionType(data.getRightConnection());
            ConnectionType back = parseConnectionType(data.getBackConnection());
            ConnectionType left = parseConnectionType(data.getLeftConnection());

            Component component;

            switch (data.getType()) {
                case "SingleEngine":
                    component = new SingleEngine(front, left, right, back, data.getId());
                    break;
                case "DoubleEngine":
                    component = new DoubleEngine(front, left, right, back, data.getId());
                    break;
                case "SingleCannon":
                    component = new SingleCannon(front, left, right, back, data.getId());
                    break;
                case "DoubleCannon":
                    component = new DoubleCannon(front, left, right, back, data.getId());
                    break;
                case "Cabine":
                    boolean isCentral = data.isCentral();

                    Cabine cabine = new Cabine(front, left, right, back, data.getId(), isCentral);

                    if (data.getNumAstronauts() > 0) {
                        cabine.setNumAstronauts(data.getNumAstronauts());

                        if (data.isHasPurpleAlien()) {
                            cabine.addAlien(Color.PINK);
                        } else if (data.isHasBrownAlien()) {
                            cabine.addAlien(Color.BLACK);
                        }
                    }

                    component = cabine;
                    break;
                case "BatteryComponent":
                    int capacity = data.getBatteryCapacity() > 0 ? data.getBatteryCapacity() : 3;

                    BatteryComponent batteryComp = new BatteryComponent(front, left, right, back, data.getId(), capacity);

                    if (data.getBatteryAvailable() >= 0) {
                        batteryComp.setAvailable(data.getBatteryAvailable());
                    }

                    component = batteryComp;
                    break;
                case "Shield":
                    component = new Shield(front, left, right, back, data.getId());
                    break;
                case "StructuralModules":
                    component = new StructuralModules(front, left, right, back, data.getId());
                    break;
                case "VitalSupport":
                    Color alienColor = Color.BLACK;
                    if (data.getAlienColor() != null) {
                        alienColor = getColorFromString(data.getAlienColor());
                    }
                    component = new VitalSupport(front, left, right, back, data.getId(), alienColor);
                    break;
                case "CargoHold":
                    boolean isSpecial = data.isSpecialCargo();
                    int size = data.getCargoSize() > 0 ? data.getCargoSize() : 2;

                    CargoHold cargoHold = new CargoHold(front, left, right, back, data.getId(), isSpecial, size);

                    if (data.getCargoColors() != null && !data.getCargoColors().isEmpty()) {
                        for (String colorStr : data.getCargoColors()) {
                            Color cargoColor = getColorFromString(colorStr);
                            cargoHold.addCargo(cargoColor);
                        }
                    }

                    component = cargoHold;
                    break;
                case "NotPlaceble":
                    component = new NotPlaceble(front, left, right, back, data.getId());
                    break;
                case "Empty":
                    component = new Empty(front, left, right, back, data.getId());
                    break;
                default:
                    System.err.println("WARNING: Unknown component type: " + data.getType() + ", creating generic Component");
                    component = new Component(front, left, right, back, data.getId()) {

                        @Override
                        public String toString() {
                            return data.getType() != null ? data.getType() : "Component";
                        }
                    };
            }

            if (data.isDiscovered()) {
                component.discoverComponent();
            }

            return component;

        } catch (Exception e) {
            ui.displayError("Error creating component from data: " + e.getMessage());
            return null;
        }
    }

    private ConnectionType parseConnectionType(String connectionStr) {
        if (connectionStr == null || connectionStr.trim().isEmpty()) {
            return ConnectionType.SMOOTH;
        }

        try {
            return ConnectionType.valueOf(connectionStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            return ConnectionType.SMOOTH;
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
                
                // Passa lo snapshot al TUIController per aggiornare il renderer
                if (ui instanceof org.example.View.TUI.TUIController) {
                    org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                    tuiController.updateSnapshot(snapshot);
                }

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

                if (currentTookComponent == null || currentTookComponent.getId() != serverTookData.getId()) {
                    if (currentTookComponent != null) {
                        playerShip.leaveComponent();
                    }
                    Component realComponent = createComponentFromData(serverTookData);
                    if (realComponent != null) {
                        playerShip.takeComponent(realComponent);
                    }
                } else {
                    playerShip.leaveComponent();
                    Component realComponent = createComponentFromData(serverTookData);
                    if (realComponent != null) {
                        playerShip.takeComponent(realComponent);
                    }
                }
            } else {
                if (currentTookComponent != null) {
                    playerShip.leaveComponent();
                }
            }
        } catch (Exception e) {
            ui.displayError("Error syncing took component: " + e.getMessage());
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
                //player.getShip().setNumAstronaut(shipData.getNumAstronaut());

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
            default -> throw new IllegalStateException("Unexpected value: " + colorStr.toLowerCase());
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
            
            // Passa lo snapshot iniziale al TUIController
            if (ui instanceof org.example.View.TUI.TUIController && snapshot != null) {
                org.example.View.TUI.TUIController tuiController = (org.example.View.TUI.TUIController) ui;
                tuiController.updateSnapshot(snapshot);
            }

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
            ui.displayMessage("Enter your nickname: ");
            nickname = ui.getUserInput("");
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
            ui.displayMessage("Enter game name to join: ");
            gameName = ui.getUserInput("");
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
            ui.displayMessage("Enter new game name: ");
            newGameName = ui.getUserInput("");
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
            ui.displayMessage("Select level (1 or 2): ");
            level = ui.getIntInput("");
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
            ui.displayMessage("Select number of players (2-4): ");
            playersNumber = ui.getIntInput("");
            if (playersNumber >= 2 && playersNumber <= 4) {
                return playersNumber;
            }
            ui.displayError("Invalid number. Please select between 2 and 4.");
        } while (true);
    }

    @Override
    public String selectColor(List<String> availableColors) throws RemoteException {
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

    /**
     * Determina se un'azione richiede sincronizzazione immediata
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
}