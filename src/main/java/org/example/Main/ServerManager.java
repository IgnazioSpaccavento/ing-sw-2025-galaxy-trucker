package org.example.Main;

import java.awt.Color;
import static java.awt.Color.blue;
import static java.awt.Color.green;
import static java.awt.Color.red;
import static java.awt.Color.yellow;
import java.awt.Point;
import java.lang.reflect.Field;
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
import org.example.Network.Client.ClientHandler;
import org.example.Network.Client.VirtualView;
import org.example.Network.RequestHandlers.ClientRequest;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.States.EndGameState;
import org.example.View.ViewController;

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
                    for (VirtualView client : new ArrayList<>(clients)) {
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
        color = color.trim().toLowerCase();
        return switch (color) {
            case "r" -> red;
            case "g" -> green;
            case "b" -> blue;
            case "y" -> yellow;
            case "red" -> red;
            case "green" -> green;
            case "blue" -> blue;
            case "yellow" -> yellow;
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
                    Field uiField = client.getClass().getDeclaredField("ui");
                    uiField.setAccessible(true);
                    ViewController controller = (ViewController) uiField.get(client);
                    controller.setGameContext(game, player);
                } else if (client instanceof ClientHandler) {
                    ClientHandler tcpClient = (ClientHandler) client;

                    tcpClient.out.println("GAME_NAME:" + tcpClient.getGameName());

                    String colorStr = colorToString(player.getColor());
                    tcpClient.out.println("PLAYER_ASSOCIATED:" + player.getNickname() + "," + colorStr + "," + game.getLevel());

                    String currentState = game.getCurrState() != null ? game.getCurrState().stateToString() : "No Action";
                    tcpClient.out.println("GAME_STATE:" + currentState);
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
                if (game != null && game.isGameInitialized()) {
                    if (!disconnectedClientsNickname.contains(nickname)) {
                        try {
                            client.receiveError("> Room full or game already started. You can only reconnect with a previously disconnected nickname.");
                        } catch (RemoteException e) {
                            manageDisconnection(client);
                        }
                        return;
                    }
                } else if (disconnectedClientsNickname.contains(nickname)) {
                    Player player = game.getDisconnectedPlayerByNickname(nickname);
                    if (player == null) player = disconnectedPlayers.get(nickname); // fallback
                    System.out.println("SERVERMANAGER RECONNECT: " + player.getNickname() + " player hash: " + System.identityHashCode(player) + " ship hash: " + System.identityHashCode(player.getShip()));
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
                    synchronized (clients) {
                        for (VirtualView c : clients) {
                            try {
                                if (c instanceof ClientHandler) {
                                    ClientHandler tcpClient = (ClientHandler) c;
                                    String clientNickname = tcpClient.getNickname();
                                    String clientGameName = tcpClient.getGameName();
                                    if (clientNickname != null && clientGameName != null && !clientNickname.equals(nickname)) {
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
            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|playerJoined|");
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

            synchronized (clients) {
                for (VirtualView c : clients) {
                    try {
                        if (c instanceof ClientHandler) {
                            ClientHandler tcpClient = (ClientHandler) c;
                            String clientNickname = tcpClient.getNickname();
                            String clientGameName = tcpClient.getGameName();
                            if (clientNickname != null && clientGameName != null && !clientNickname.equals(nickname)) {
                                tcpClient.sendGameSnapshot(clientGameName, clientNickname);
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error sending snapshot to existing client: " + e.getMessage());
                    }
                }
            }

        } catch (Exception e) {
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

    /**
     * Notifica tutti i client TCP connessi con un messaggio specifico
     * @param message Il messaggio da inviare a tutti i client TCP
     */
    public void notifyAllTCPClients(String message) {
        synchronized (clients) {
            for (VirtualView client : new ArrayList<>(clients)) {
                if (client instanceof ClientHandler) {
                    try {
                        ClientHandler tcpClient = (ClientHandler) client;
                        tcpClient.out.println(message);
                        tcpClient.out.flush();
                        System.out.println("ServerManager: Sent notification to TCP client: " + message);
                    } catch (Exception e) {
                        System.out.println("ServerManager: Error sending notification to TCP client: " + e.getMessage());
                        manageDisconnection(client);
                    }
                }
            }
        }
    }

    /**
     * Invia una snapshot del gioco a tutti i client TCP
     */
    public void sendGameSnapshotToAllTCPClients() {
        synchronized (clients) {
            for (VirtualView client : new ArrayList<>(clients)) {
                if (client instanceof ClientHandler) {
                    try {
                        ClientHandler tcpClient = (ClientHandler) client;
                        if (tcpClient.getNickname() != null && game != null) {
                            tcpClient.sendGameSnapshot(tcpClient.getGameName(), tcpClient.getNickname());
                        }
                    } catch (Exception e) {
                        System.out.println("ServerManager: Error sending snapshot to TCP client: " + e.getMessage());
                        manageDisconnection(client);
                    }
                }
            }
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
                notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|activate|" + x + "," + y);
            } catch (Exception e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e2) {
                    manageDisconnection(client);
                }
            }
        }
    }

    public void addAstronaut(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if (ship.isCorrectComponent(Cabine.class, new Point(x, y))) {
            try {
                controller.addAstronaut(player, (Cabine) ship.getComponent(x, y));
                try {
                    client.receiveMessage("You correctly added an astronaut!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (Exception e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e1) {
                    manageDisconnection(client);
                }
            }
        } else try {
            client.receiveError("You must select a Cabine!");
        } catch (RemoteException e) {
            manageDisconnection(client);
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
                // Notifica automatica a tutti i client TCP
                notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|addCargo|" + color + "," + x + "," + y);
            } catch (Exception e) {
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
        System.out.println("[SERVER] chooseBattery: " + nickname + " at (" + x + "," + y + ")");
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
            } catch (Exception e) {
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
            try {
                client.receiveMessage("You correctly bokked a component!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|bookComponent|");
            notifyAllTCPClients("SHIP_UPDATE:" + nickname);
            notifyAllTCPClients("COMPONENTS_UPDATE");
        } catch (Exception e) {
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
                try {
                    client.receiveMessage("You correctly choosed a cabin!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (Exception e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e1) {
                    manageDisconnection(client);
                }
            }
        } else{
            try {
                client.receiveError("You must select a cabin!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        }
    }

    public void chooseDoubleEngine(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if (ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))) {
                try {
                    controller.chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y));
                    try {
                        client.receiveMessage("Correctly selected!");
                    } catch (RemoteException e1) {
                        manageDisconnection(client);
                    }
                } catch (Exception e) {
                    try {
                        client.receiveError(e.getMessage());
                    } catch (RemoteException e1) {
                        manageDisconnection(client);
                    }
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
        } catch (Exception e) {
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
        } catch (Exception e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void declareDoubleCannon(String nickname, int x, int y) {
        System.out.println("[SERVER] declareDoubleCannon: " + nickname + " at (" + x + "," + y + ")");
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if (ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))) {
            try {
                controller.declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y));
                try {
                    client.receiveMessage("You correctly declared a double cannon!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (Exception e) {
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

    public void drawCard(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            AdventureCard card = controller.drawCard(player);
            if (card == null) {
                game.setNewGameState(new EndGameState(game));
            } else {
                synchronized (clients) {
                    for (var c : clients) {
                        try {
                            c.receiveMessage(nickname + " has drawn a card: " + card.getClass().getSimpleName());
                        } catch (RemoteException e) {
                            manageDisconnection(c);
                        }
                    }
                }
            }
        } catch (Exception e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void finishShip(String nickname, int position) {
        System.out.println("[SERVER] ServerManager.finishShip(" + nickname + ", " + position + ") called");
        try {
            Player player = playerMap.get(nickname);
            VirtualView client = clientMap.get(nickname);

            if (player == null) {
                System.out.println("[SERVER] Player not found: " + nickname);
                throw new IllegalStateException("Player not found: " + nickname);
            }

            if (client == null) {
                System.out.println("[SERVER] Client not found: " + nickname);
                throw new IllegalStateException("Client not found: " + nickname);
            }

            System.out.println("[SERVER] About to call controller.finishShip(" + player.getNickname() + ", " + position + ")");
            controller.finishShip(player, position);
            System.out.println("[SERVER] controller.finishShip() call completed");

            try {
                client.receiveMessage("You're ready, you're at " + position + " position");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (Exception e) {
            System.out.println("[SERVER] Error in ServerManager.finishShip: " + e.getMessage());
            e.printStackTrace();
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
        } catch (Exception e) {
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
            try {
                client.receiveMessage("You correctly passed!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
        } catch (Exception e) {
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
        } catch (Exception e) {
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

            controller.leaveDeck(player);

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

            controller.viewShip(player, targetPlayerName);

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

            controller.hideEnemyShip(player);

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
            try {
                client.receiveMessage("Component placed successfully!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|putComponent|" + row + "," + col);
            notifyAllTCPClients("SHIP_UPDATE:" + nickname);
        } catch (Exception e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    public void ready(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try {
            controller.ready(player);
            try {
                client.receiveMessage("You are ready!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|ready|");
        } catch (Exception e) {
            try {
                client.receiveError(e.getMessage());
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
                try {
                    client.receiveMessage("You correctly removed a battery!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (Exception e) {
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

    public void removeAstronaut(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if (ship.isCorrectComponent(Cabine.class, new Point(x, y))) {
            try {
                controller.removeAstronaut(player, (Cabine) ship.getComponent(x, y));
                try {
                    client.receiveMessage("You correctly removed an astronaut!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (Exception e) {
                try {
                    client.receiveError(e.getMessage());
                } catch (RemoteException e1) {
                    manageDisconnection(client);
                }
            }
        } else try {
            client.receiveError("You must select a Cabine!");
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
                try {
                    client.receiveMessage("You correctly removed a cargo!");
                } catch (RemoteException e) {
                    manageDisconnection(client);
                }
            } catch (Exception e) {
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
            try {
                client.receiveMessage("You correctly removed the component!");
            } catch (RemoteException e) {
                manageDisconnection(client);
            }
            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|removeComponent|" + x + "," + y);
            notifyAllTCPClients("SHIP_UPDATE:" + nickname);
        } catch (Exception e) {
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
            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|shiftComponent|");
            notifyAllTCPClients("SHIP_UPDATE:" + nickname);
        } catch (Exception e) {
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
                c.receiveMessage(nickname + " started the Game!");

            notifyAllTCPClients("GAME_STATE:" + game.getCurrState().stateToString());
            sendGameSnapshotToAllTCPClients();
        } catch (Exception e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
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

            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|takeComponent|");
            notifyAllTCPClients("SHIP_UPDATE:" + nickname);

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
            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|takeBookedComponent|" + index);
            notifyAllTCPClients("SHIP_UPDATE:" + nickname);
        } catch (Exception e) {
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
            notifyAllTCPClients("PLAYER_ACTION:" + nickname + "|throwComponent|");
            notifyAllTCPClients("SHIP_UPDATE:" + nickname);
        } catch (Exception e) {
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
        } catch (Exception e) {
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
        } catch (Exception e) {
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }
}
