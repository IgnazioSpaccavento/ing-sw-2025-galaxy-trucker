package org.example.Main;

import java.awt.Color;
import static java.awt.Color.blue;
import static java.awt.Color.green;
import static java.awt.Color.red;
import static java.awt.Color.yellow;
import java.awt.Point;
import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameController;
import org.example.Network.Client.VirtualView;
import org.example.Network.RequestHandlers.ClientRequest;
import org.example.Player;
import org.example.Ship.Ship;
import org.json.simple.parser.ParseException;

public class ServerManager {
    private int serverCapacity = 1;

    private Game game;
    private GameController controller;

    private final Map<String, Player> playerMap = new HashMap<>();
    private final Map<String, VirtualView> clientMap = new HashMap<>();
    private final List<VirtualView> clients = new ArrayList<>();
    private final List<String> disconnectedClientsNickname = new ArrayList<>();
    private final Map<String, Player> disconnectedPlayers = new HashMap<>();
    private final Map<String, String> disconnectedPlayerColor = new HashMap<>();
    private final List<String> nicknames = new ArrayList<>();
    private final Queue<ClientRequest> requestQueue = new LinkedList<>();

    public ServerManager() {
        initThreads();
    }

    private void initThreads() {
        new Thread(() -> {
            while (true) {
                ClientRequest request;
                synchronized (requestQueue) {
                    while (requestQueue.isEmpty()) {
                        try {
                            requestQueue.wait();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    request = requestQueue.poll();
                }
                if (request != null) {
                    try {
                        request.handle(this);
                    } catch (RemoteException e) {
                        e.printStackTrace();
                    }
                }
            }
        }).start();

        new Thread(() -> {
            while (true) {
                synchronized (clients) {
                    for (VirtualView client : clients) {
                        try {
                            client.ping();
                        } catch (RemoteException e) {
                            System.out.println("The client has disconnected!");
                            manageDisconnection(client);
                        }
                    }
                }
                try {
                    Thread.sleep(2500);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }
        }).start();
    }

    public synchronized void manageDisconnection(VirtualView client) {
        if (game != null) {
            game.removeConnectedView(client);
        }
        String crashedClient = null;
        for (Map.Entry<String, VirtualView> entry : clientMap.entrySet()) {
            if (entry.getValue().equals(client)) {
                crashedClient = entry.getKey();
                break;
            }
        }
        if (crashedClient != null) {
            disconnectedClientsNickname.add(crashedClient);
            disconnectedPlayers.put(crashedClient, playerMap.get(crashedClient));
            Color color = playerMap.get(crashedClient).getColor();
            String sColor = null;
            if (color.equals(red))
                sColor = "red";
            if (color.equals(green))
                sColor = "green";
            if (color.equals(blue))
                sColor = "blue";
            if (color.equals(yellow))
                sColor = "yellow";
            disconnectedPlayerColor.put(crashedClient, sColor);
            game.disconnectPlayer(playerMap.get(crashedClient));
            clients.remove(client);
            clientMap.remove(crashedClient);
            playerMap.remove(crashedClient);
            nicknames.remove(crashedClient);
            for (VirtualView connectedClients : clients) {
                try {
                    connectedClients.receiveMessage(crashedClient + " has disconnected...");
                } catch (RemoteException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    private String colorToString(Color color) {
        if (color.equals(red)) return "red";
        if (color.equals(green)) return "green";
        if (color.equals(blue)) return "blue";
        if (color.equals(yellow)) return "yellow";

        throw new IllegalArgumentException("Not an available color!");
    }

    private List<String> getAvailableColorCodes() {
        List<String> availableColors = new ArrayList<>();
        availableColors.add("r");
        availableColors.add("g");
        availableColors.add("b");
        availableColors.add("y");

        for (Player player : playerMap.values()) {
            Color playerColor = player.getColor();
            if (playerColor.equals(red)) {
                availableColors.remove("r");
            } else if (playerColor.equals(green)) {
                availableColors.remove("g");
            } else if (playerColor.equals(blue)) {
                availableColors.remove("b");
            } else if (playerColor.equals(yellow)) {
                availableColors.remove("y");
            }
        }

        return availableColors;
    }

    private Color stringToColor(String color) {
        return switch (color) {
            case "r" -> red;
            case "g" -> green;
            case "b" -> blue;
            case "y" -> yellow;
            default -> throw new IllegalArgumentException("Not an available color");
        };
    }

    private void initGame() {
        System.out.println("New instance of Game created!");
        game = new Game();
        controller = new GameController(game);
    }

    private void setViewControllerContext(VirtualView client, String nickname) {
        Player player = playerMap.get(nickname);
        if (player != null && game != null) {
            try {
                if (client.getClass().getSimpleName().equals("RMIClient")) {
                    // Per client RMI
                    java.lang.reflect.Field uiField = client.getClass().getDeclaredField("ui");
                    uiField.setAccessible(true);
                    org.example.View.ViewController controller = (org.example.View.ViewController) uiField.get(client);
                    controller.setGameContext(game, player);
                } else if (client instanceof org.example.Network.Client.ClientHandler) {
                    // Per client TCP - invia il contesto tramite messaggi TCP
                    org.example.Network.Client.ClientHandler tcpClient = (org.example.Network.Client.ClientHandler) client;

                    // Invia il nome del gioco (usando il gameName del ClientHandler)
                    tcpClient.out.println("GAME_NAME:" + tcpClient.getGameName());

                    // Invia l'associazione del player
                    String colorStr = colorToString(player.getColor());
                    tcpClient.out.println("PLAYER_ASSOCIATED:" + player.getNickname() + "," + colorStr + "," + game.getLevel());

                    // Invia lo stato corrente del gioco
                    String currentState = game.getCurrState() != null ? game.getCurrState().stateToString() : "No Action";
                    tcpClient.out.println("GAME_STATE:" + currentState);

                    System.out.println("ServerManager: Sent game context to TCP client " + nickname + " - State: " + currentState);
                }
            } catch (Exception e) {
                System.err.println("Could not set game context for ViewController: " + e.getMessage());
            }
        }
    }

    public void connect(VirtualView client) throws IllegalAccessException {
        synchronized (clients) {
            if (clients.size() == serverCapacity) {
                throw new IllegalAccessException("This room is full.\nChoose another room or create a new Game!");
            }
        }

        try {
            client.receiveMessage("Welcome to Galaxy Trucker!");
        } catch (RemoteException e) {
            manageDisconnection(client);
            return;
        }

        String nickname;
        do {
            try {
                nickname = client.selectNickname();
            } catch (RemoteException e) {
                manageDisconnection(client);
                return;
            }

            synchronized (nicknames) {
                if (disconnectedClientsNickname.contains(nickname)) {
                    Player player = disconnectedPlayers.get(nickname);

                    if (game != null) {
                        game.addConnectedView(client);
                    }
                    String sColor = disconnectedPlayerColor.get(nickname);

                    try {
                        client.associatePlayer(nickname, sColor, game.getLevel());
                    } catch (RemoteException e) {
                        manageDisconnection(client);
                    }
                    game.reconnectPlayer(player);

                    clientMap.put(nickname, client);
                    playerMap.put(nickname, player);
                    nicknames.add(nickname);
                    clients.add(client);

                    disconnectedClientsNickname.remove(nickname);
                    disconnectedPlayers.remove(nickname);
                    disconnectedPlayerColor.remove(nickname);

                    synchronized (clients) {
                        for (VirtualView c : clients) {
                            try {
                                c.receiveMessage(nickname + " rejoined the game!");
                            } catch (RemoteException e) {
                                manageDisconnection(c);
                            }
                        }
                    }

                    setViewControllerContext(client, nickname);

                    // NUOVO: Invia anche uno snapshot a tutti i client esistenti per aggiornare il conteggio
                    synchronized (clients) {
                        System.out.println("SERVER: Sending snapshots to " + clients.size() + " existing clients after player " + nickname + " joined");
                        for (VirtualView c : clients) {
                            try {
                                if (c instanceof org.example.Network.Client.ClientHandler) {
                                    org.example.Network.Client.ClientHandler tcpClient = (org.example.Network.Client.ClientHandler) c;
                                    String clientNickname = tcpClient.getNickname();
                                    String clientGameName = tcpClient.getGameName();
                                    if (clientNickname != null && clientGameName != null && !clientNickname.equals(nickname)) {
                                        System.out.println("SERVER: Sending snapshot to existing client " + clientNickname + " in game " + clientGameName);
                                        tcpClient.sendGameSnapshot(clientGameName, clientNickname);
                                    }
                                }
                            } catch (Exception e) {
                                System.err.println("Error sending snapshot to existing client: " + e.getMessage());
                            }
                        }
                    }

                    return;
                } else if (nicknames.contains(nickname)) {
                    try {
                        client.receiveError("> Nickname already taken and active.");
                    } catch (RemoteException e) {
                        manageDisconnection(client);
                        return;
                    }
                    nickname = null;
                } else {
                    nicknames.add(nickname);
                }
            }
        } while (nickname == null);

        synchronized (clients) {
            if (clients.isEmpty()) {
                initGame();
                try {
                    game.setLevel(client.selectLevel());
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
                try {
                    serverCapacity = client.selectPlayersNumber();
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
                game.setNumPlayers(serverCapacity);
                try {
                    client.receiveMessage("> Set the number of players: " + serverCapacity);
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            }
            clients.add(client);

            synchronized (clientMap) {
                clientMap.put(nickname, client);
            }
        }

        synchronized (clients) {
            for (var c : clients) {
                try {
                    c.receiveMessage(nickname + " joined the Game!");
                } catch (RemoteException e) {
                    manageDisconnection(c);
                }
            }
        }

        String colorChoice = null;
        Color pColor;

        synchronized (playerMap) {
            List<String> availableColors = getAvailableColorCodes();

            try {
                colorChoice = client.selectColor(availableColors);
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
            assert colorChoice != null;
            pColor = stringToColor(colorChoice);

            Player associatedPlayer = new Player(nickname, pColor, game.getLevel());
            playerMap.put(nickname, associatedPlayer);
            game.setNewPlayer(associatedPlayer);

            if (game != null) {
                game.addConnectedView(client);
            }
        }

        try {
            String color = colorToString(pColor);
            try {
                client.associatePlayer(nickname, color, game.getLevel());
            } catch (RemoteException e) {
                manageDisconnection(client);
            }

            setViewControllerContext(client, nickname);

            // NUOVO: Invia anche uno snapshot a tutti i client esistenti per aggiornare il conteggio
            synchronized (clients) {
                System.out.println("SERVER: Sending snapshots to " + clients.size() + " existing clients after player " + nickname + " joined");
                for (VirtualView c : clients) {
                    try {
                        if (c instanceof org.example.Network.Client.ClientHandler) {
                            org.example.Network.Client.ClientHandler tcpClient = (org.example.Network.Client.ClientHandler) c;
                            String clientNickname = tcpClient.getNickname();
                            String clientGameName = tcpClient.getGameName();
                            if (clientNickname != null && clientGameName != null && !clientNickname.equals(nickname)) {
                                System.out.println("SERVER: Sending snapshot to existing client " + clientNickname + " in game " + clientGameName);
                                tcpClient.sendGameSnapshot(clientGameName, clientNickname);
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error sending snapshot to existing client: " + e.getMessage());
                    }
                }
            }

        } catch (IllegalArgumentException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public Game getGame() {
        return game;
    }

    public void createNewRequest(ClientRequest req) {
        synchronized (requestQueue) {
            requestQueue.add(req);
            requestQueue.notifyAll();
        }
    }

    public void activate(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if (ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))) {
            try {
                controller.activate(player, (BatteryComponent) ship.getComponent(x, y));
                try {
                    client.receiveMessage("Activated battery component in [" + x + ", " + y + "]!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e2) {
                    manageDisconnection(client);
                }
            }
        }
    }

    public void addCargo(String nickname, String color, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        Color c = stringToColor(color);
        Point p = new Point(x, y);
        if (ship.isCorrectComponent(CargoHold.class, p)) {
            try {
                controller.addCargo(player, c, (CargoHold) ship.getComponent(x, y));
                try {
                    client.receiveMessage("Added " + colorToString(c) + " cargo!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e2) {
                    manageDisconnection(client);
                }
            }
        } else try {
            client.receiveError("You have to choose a Cargo Hold!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void chooseBattery(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if (ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))) {
            try {
                controller.chooseBattery(player, (BatteryComponent) ship.getComponent(x, y));
                try {
                    client.receiveMessage("You correctly added a battery!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (IllegalStateException | IllegalArgumentException e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e1) {
                    manageDisconnection(client);
                }
            }
        } else try {
            client.receiveError("You must select a battery component!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void bookComponent(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.bookComponent(player);
            game.notifyShipUpdated(nickname);
            game.notifyComponentsUpdated();
            game.notifyAllViews("refresh");
        } catch (IllegalStateException | IllegalCallerException | NullPointerException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void chooseCabine(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if (ship.isCorrectComponent(Cabine.class, new Point(x, y))) {
            try {
                controller.chooseCabine(player, (Cabine) ship.getComponent(x, y));
            } catch (IllegalStateException | IllegalArgumentException e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e1) {
                    manageDisconnection(client);
                }
            }
        } else try {
            client.receiveError("You must select a cabin!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void chooseDoubleEngine(String nickname, int x, int y, int r, int c) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if (ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))) {
            if (ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))) {
                try {
                    controller.chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    try {
                        client.receiveMessage("Correctly selected!");
                    } catch (RemoteException e1) {
                        manageDisconnection(client);
                    }
                } catch (IllegalStateException | IllegalArgumentException e) {
                    try {
                        client.receiveError(e.getMessage());
                    } catch (RemoteException e1) {
                        manageDisconnection(client);
                    }
                }
            } else try {
                client.receiveError("You must select a Battery Component!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } else try {
            client.receiveError("You must select a Double Engine!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void choosePlanet(String nickname, int indexOfPlanet) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.choosePlanet(player, indexOfPlanet);
            try {
                client.receiveMessage("Landing on planet " + indexOfPlanet);
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (IllegalArgumentException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void choosePartShip(String nickname, int choice) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.choosePartShip(player, choice);
            try {
                client.receiveMessage("Choose part of the ship: " + choice);
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (IllegalArgumentException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void declareDoubleCannon(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if (ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))) {
            try {
                controller.declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y));
            } catch (IllegalCallerException e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e1) {
                    manageDisconnection(client);
                }
            }
        } else try {
            client.receiveError("You must select a Double Cannon!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void deselectDoubleEngine(String nickname, int x, int y, int r, int c) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if (ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))) {
            if (ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))) {
                try {
                    controller.chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    try {
                        client.receiveMessage("Correctly deselected!");
                    } catch (RemoteException e) {
                        manageDisconnection(client);
                    }
                } catch (IllegalStateException | IllegalArgumentException e) {
                    try {
                        client.receiveError(e.getMessage());
                    } catch (RemoteException e1) {
                        manageDisconnection(client);
                    }
                }
            } else try {
                client.receiveError("You must select a Battery Component!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } else try {
            client.receiveError("You must select a Double Engine!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void drawCard(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            AdventureCard card = controller.drawCard(player);
            synchronized (clients) {
                for (var c : clients) {
                    try {
                        c.receiveMessage(nickname + " has drawn a card: " + card.getClass().getSimpleName());
                    } catch (RemoteException e) {
                        manageDisconnection(c);
                    }
                }
            }
        } catch (IllegalStateException | NullPointerException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void finishShip(String nickname, int position) {
        try {
            Player player = playerMap.get(nickname);
            VirtualView client = clientMap.get(nickname);

            if (player == null) {
                throw new IllegalStateException("Player not found: " + nickname);
            }

            if (client == null) {
                throw new IllegalStateException("Client not found: " + nickname);
            }

            controller.finishShip(player, position);

            try {
                client.receiveMessage("You're ready, you're at " + position + " position");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (IllegalArgumentException e) {
            VirtualView client = clientMap.get(nickname);
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void leaveComponent(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.leaveComponent(player);
            try {
                client.receiveMessage("Component left successfully!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (IllegalStateException | NullPointerException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void pass(String nickname) {
        VirtualView client = clientMap.get(nickname);
        try {
            Player player = playerMap.get(nickname);
            controller.pass(player);
        } catch (IllegalStateException | IllegalArgumentException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void pickDeck(String nickname, int deckIndex) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            List<AdventureCard> smallDeck = controller.pickDeck(player, deckIndex);
            for (AdventureCard ac : smallDeck) {
                try {
                    client.receiveMessage("Card: " + ac.getClass().getSimpleName());
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void leaveDeck(String nickname) {
        try {
            Player player = playerMap.get(nickname);
            VirtualView client = clientMap.get(nickname);
            
            if (player == null) {
                throw new IllegalStateException("Player not found: " + nickname);
            }
            
            if (client == null) {
                throw new IllegalStateException("Client not found: " + nickname);
            }
            
            // Verifica che il gioco sia nello stato corretto
            if (!(game.getCurrState() instanceof org.example.States.ShipBuildingState)) {
                client.receiveError("You can only leave deck during ship building!");
                return;
            }
            
            org.example.States.ShipBuildingState shipBuildingState = 
                (org.example.States.ShipBuildingState) game.getCurrState();
            
            shipBuildingState.leaveDeck(player);
            
            client.receiveMessage("Successfully left deck view");
            
        } catch (Exception e) {
            VirtualView client = clientMap.get(nickname);
            if (client != null) {
                try {
                    client.receiveError("Error leaving deck: " + e.getMessage());
                } catch (RemoteException re) {
                    manageDisconnection(client);
                }
            }
        }
    }

    public void viewShip(String nickname, String targetPlayerName) {
        try {
            Player player = playerMap.get(nickname);
            VirtualView client = clientMap.get(nickname);
            
            if (player == null) {
                throw new IllegalStateException("Player not found: " + nickname);
            }
            
            if (client == null) {
                throw new IllegalStateException("Client not found: " + nickname);
            }
            
            if (targetPlayerName == null || targetPlayerName.trim().isEmpty()) {
                client.receiveError("Please specify a valid player name");
                return;
            }
            
            // Verifica che il gioco sia nello stato corretto
            if (!(game.getCurrState() instanceof org.example.States.ShipBuildingState)) {
                client.receiveError("You can only view ships during ship building!");
                return;
            }
            
            org.example.States.ShipBuildingState shipBuildingState = 
                (org.example.States.ShipBuildingState) game.getCurrState();
            
            shipBuildingState.viewShip(player, targetPlayerName);
            
            client.receiveMessage("Now viewing " + targetPlayerName + "'s ship in detail");
            
        } catch (Exception e) {
            VirtualView client = clientMap.get(nickname);
            if (client != null) {
                try {
                    client.receiveError("Error viewing ship: " + e.getMessage());
                } catch (RemoteException re) {
                    manageDisconnection(client);
                }
            }
        }
    }

    public void hideEnemyShip(String nickname) {
        try {
            Player player = playerMap.get(nickname);
            VirtualView client = clientMap.get(nickname);
            
            if (player == null) {
                throw new IllegalStateException("Player not found: " + nickname);
            }
            
            if (client == null) {
                throw new IllegalStateException("Client not found: " + nickname);
            }
            
            // Verifica che il gioco sia nello stato corretto
            if (!(game.getCurrState() instanceof org.example.States.ShipBuildingState)) {
                client.receiveError("You can only hide enemy ships during ship building!");
                return;
            }
            
            org.example.States.ShipBuildingState shipBuildingState = 
                (org.example.States.ShipBuildingState) game.getCurrState();
            
            shipBuildingState.hideEnemyShip(player);
            
            client.receiveMessage("Returned to normal view");
            
        } catch (Exception e) {
            VirtualView client = clientMap.get(nickname);
            if (client != null) {
                try {
                    client.receiveError("Error hiding enemy ship: " + e.getMessage());
                } catch (RemoteException re) {
                    manageDisconnection(client);
                }
            }
        }
    }

    public void putComponent(String nickname, int row, int col) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.putComponent(player, row, col);
            game.notifyShipUpdated(nickname);
            try {
                client.receiveMessage("Component placed successfully!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (NullPointerException | IllegalArgumentException | IllegalStateException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void ready(String nickname) {
        VirtualView client = clientMap.get(nickname);
        try {
            Player player = playerMap.get(nickname);
            controller.ready(player);
        } catch (IllegalStateException | IllegalArgumentException e) {
            try {
                client.receiveError("You can't declare ready in this state!");
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void removeBattery(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if (ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))) {
            try {
                controller.removeBattery(player, (BatteryComponent) ship.getComponent(x, y));
            } catch (IllegalStateException | IllegalArgumentException e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e1) {
                    manageDisconnection(client);
                }
            }
        } else try {
            client.receiveError("You must select a Battery Component!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void removeCargo(String nickname, String color, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if (ship.isCorrectComponent(CargoHold.class, new Point(x, y))) {
            try {
                Color c = stringToColor(color);
                controller.removeCargo(player, c, (CargoHold) ship.getComponent(x, y));
            } catch (IllegalStateException | IllegalArgumentException e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e1) {
                    manageDisconnection(client);
                }
            }
        } else try {
            client.receiveError("You must select a Cargo Hold!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void removeComponent(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.removeComponent(player, x, y);
        } catch (IllegalStateException | IllegalArgumentException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void shiftComponent(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.shiftClockWise90(player);
            try {
                client.receiveMessage("Component rotated successfully!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (NullPointerException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public synchronized void startGame(String nickname) {
        VirtualView client = clientMap.get(nickname);
        try {
            if (game.getCurrState() == null || !game.getCurrState().stateToString().equals("No Action")) {
                try {
                    client.receiveMessage("Game already started!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                } return;
            }

            if (clients.size() != game.getNumPlayers()) {
                try {
                    client.receiveMessage("Waiting for " + (game.getNumPlayers() - clients.size()) + " players before the game can start.");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
                return;
            }

            if (playerMap.size() != game.getNumPlayers()) {
                try {
                    client.receiveMessage("Waiting for all players to choose their color before the game can start.");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
                return;
            }

            for (String playerName : nicknames) {
                if (playerMap.get(playerName) == null || playerMap.get(playerName).getColor() == null) {
                    try {
                        client.receiveMessage("Waiting for player " + playerName + " to choose a color before the game can start.");
                    } catch (RemoteException e) {
                        manageDisconnection(client);
                    }
                    return;
                }
            }

            game.start();
            for (VirtualView c : clients)
                c.receiveMessage(nicknames.getFirst() + " started the Game!");
        } catch (IllegalStateException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        } catch (IOException | ParseException e) {
            throw new RuntimeException(e);
        }
    }

    public void takeComponent(String nickname) throws RemoteException {
        try {
            Player player = playerMap.get(nickname);
            VirtualView client = clientMap.get(nickname);
            if (player == null) {
                throw new IllegalStateException("Player not found: " + nickname);
            }

            if (client == null) {
                throw new IllegalStateException("Client not found: " + nickname);
            }

            controller.takeComponent(player);

            game.notifyShipUpdated(nickname);

        } catch (Exception e) {
            VirtualView client = clientMap.get(nickname);
            if (client != null) {
                client.receiveError(e.getMessage());
            }
        }
    }

    public void takeBookedComponent(String nickname, int index) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.takeBookedComponent(player, index);
        } catch (IndexOutOfBoundsException | NullPointerException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void throwComponent(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.throwComponent(player);

        } catch (IllegalArgumentException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void throwDices(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.throwDices(player);
            for (VirtualView c : clients) {
                try {
                    c.receiveMessage(nickname + " is throwing dices...");
                } catch (RemoteException e) {
                    manageDisconnection(c);
                }
            }
        } catch (IllegalArgumentException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void takeUncoveredComponent(String nickname, int index) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try {
            String result = controller.takeUncoveredComponent(player, index);
            try {
                client.receiveMessage(result);
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (IllegalArgumentException | IllegalStateException e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }
}
