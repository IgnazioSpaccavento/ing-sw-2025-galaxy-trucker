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

/**
 * Central server manager that handles all client connections, game state management,
 * and communication between clients and the game logic.
 * 
 * This class serves as the main coordinator for the multiplayer game server,
 * managing client connections, player sessions, game state, and request processing.
 * It maintains separate collections for connected and disconnected players,
 * handles client disconnections gracefully, and processes client requests
 * through a thread-safe queue system.
 * 
 * The ServerManager runs multiple background threads:
 * <ul>
 *   <li>Request processing thread - handles client requests from the queue</li>
 *   <li>Client monitoring thread - pings clients to detect disconnections</li>
 * </ul>
 */
public class ServerManager {
    /** Maximum number of players that can connect to the server */
    private int serverCapacity = 1;

    /** The current game instance being managed */
    private Game game;
    /** The game controller that manages game logic */
    private GameController controller;

    /** Maps player nicknames to their Player objects */
    private final Map<String, Player> playerMap = new HashMap<>();
    /** Maps player nicknames to their VirtualView client interfaces */
    private final Map<String, VirtualView> clientMap = new HashMap<>();
    /** List of all connected client VirtualView interfaces */
    private final List<VirtualView> clients = new ArrayList<>();
    /** List of nicknames of clients that have disconnected */
    private final List<String> disconnectedClientsNickname = new ArrayList<>();
    /** Maps disconnected client nicknames to their Player objects */
    private final Map<String, Player> disconnectedPlayers = new HashMap<>();
    /** Maps disconnected client nicknames to their color strings */
    private final Map<String, String> disconnectedPlayerColor = new HashMap<>();
    /** List of all player nicknames */
    private final List<String> nicknames = new ArrayList<>();
    /** Queue for processing client requests in a thread-safe manner */
    private final Queue<ClientRequest> requestQueue = new LinkedList<>();

    /**
     * Constructs a new ServerManager and initializes background threads.
     * 
     * The constructor starts two background threads:
     * <ul>
     *   <li>A request processing thread that handles client requests</li>
     *   <li>A client monitoring thread that pings clients to detect disconnections</li>
     * </ul>
     */
    public ServerManager() {
        initThreads();
    }

    /**
     * Initializes background threads for request processing and client monitoring.
     * 
     * Creates two daemon threads:
     * <ol>
     *   <li>Request processing thread that continuously processes client requests from the queue</li>
     *   <li>Client monitoring thread that pings all connected clients every 2.5 seconds to detect disconnections</li>
     * </ol>
     */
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

    /**
     * Manages the disconnection of a client.
     * 
     * When a client disconnects, this method:
     * <ul>
     *   <li>Removes the client from the game's connected views</li>
     *   <li>Stores the client's information for potential reconnection</li>
     *   <li>Removes the client from all active collections</li>
     *   <li>Notifies other connected clients about the disconnection</li>
     * </ul>
     * 
     * @param client the VirtualView interface of the disconnected client
     */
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

    /**
     * Converts a Color object to its string representation.
     * 
     * @param color the Color object to convert
     * @return the string representation of the color ("red", "green", "blue", or "yellow")
     * @throws IllegalArgumentException if the color is not one of the available colors
     */
    private String colorToString(Color color) {
        if (color.equals(red)) return "red";
        if (color.equals(green)) return "green";
        if (color.equals(blue)) return "blue";
        if (color.equals(yellow)) return "yellow";

        throw new IllegalArgumentException("Not an available color!");
    }

    /**
     * Gets a list of available color codes that are not currently assigned to players.
     * 
     * @return a list of available color codes ("r", "g", "b", "y")
     */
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

    /**
     * Converts a string representation of a color to a Color object.
     * 
     * @param color the string representation of the color
     * @return the corresponding Color object
     * @throws IllegalArgumentException if the string doesn't represent an available color
     */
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

    /**
     * Initializes a new game instance and its controller.
     * 
     * Creates a new Game object and a GameController to manage the game logic.
     */
    private void initGame() {
        System.out.println("New instance of Game created!");
        game = new Game();
        controller = new GameController(game);
    }

    /**
     * Sets up the view controller context for a client.
     * 
     * Associates the client's view controller with the game and player objects.
     * This method handles both RMI and TCP clients differently due to their
     * different internal structures.
     * 
     * @param client the VirtualView interface of the client
     * @param nickname the nickname of the player
     */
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

    /**
     * Connects a new client to the server and initializes their player session.
     * 
     * This method handles the complete client connection process:
     * <ol>
     *   <li>Prompts the client for a nickname and validates it</li>
     *   <li>If this is the first client, initializes the game and prompts for level and player count</li>
     *   <li>Allows the client to select a color from available options</li>
     *   <li>Creates a new Player object and associates it with the client</li>
     *   <li>Notifies all other clients about the new player</li>
     *   <li>Sets up the view controller context for the client</li>
     * </ol>
     * 
     * @param client the VirtualView interface of the connecting client
     * @throws IllegalAccessException if there's an error accessing client fields
     */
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
                    if (player == null) player = disconnectedPlayers.get(nickname);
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
                        if (c.getClass().equals("ClientHandler")) {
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

    /**
     * Returns the current game instance being managed by this server.
     * 
     * @return the Game object, or null if no game has been initialized
     */
    public Game getGame() {
        return game;
    }

    /**
     * Adds a new client request to the processing queue.
     * 
     * This method is thread-safe and notifies waiting threads that a new request
     * is available for processing.
     * 
     * @param req the ClientRequest to be processed
     */
    public void createNewRequest(ClientRequest req) {
        synchronized (requestQueue) {
            requestQueue.add(req);
            requestQueue.notifyAll();
        }
    }

    /**
     * Notifies all connected TCP clients with a specific message.
     * 
     * This method sends a message to all TCP clients (excluding RMI clients)
     * and handles any communication errors by disconnecting problematic clients.
     * 
     * @param message the message to send to all TCP clients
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
     * Sends a game snapshot to all connected TCP clients.
     * 
     * This method sends the current game state to all TCP clients that have
     * valid nickname and game name information. If a client cannot receive
     * the snapshot, it is disconnected.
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

    /**
     * Activates a battery component at the specified coordinates for a player.
     * 
     * Validates that the component at the given coordinates is a BatteryComponent
     * and then activates it through the game controller. Notifies the player of
     * success and all TCP clients of the action.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the battery component
     * @param y the y-coordinate of the battery component
     */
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

    /**
     * Adds an astronaut to a cabin component at the specified coordinates.
     * 
     * Validates that the component at the given coordinates is a Cabine and then
     * adds an astronaut through the game controller. Notifies the player of success
     * or sends an error message if the component is not a cabin.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the cabin component
     * @param y the y-coordinate of the cabin component
     */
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

    /**
     * Adds cargo of the specified color to a cargo hold component at the given coordinates.
     * 
     * Validates that the component at the given coordinates is a CargoHold and then
     * adds cargo of the specified color through the game controller. Notifies the player
     * of success and all TCP clients of the action.
     * 
     * @param nickname the nickname of the player performing the action
     * @param color the color of the cargo to add ("r", "g", "b", "y", "red", "green", "blue", "yellow")
     * @param x the x-coordinate of the cargo hold component
     * @param y the y-coordinate of the cargo hold component
     */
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

    /**
     * Chooses a battery component at the specified coordinates for the player.
     * 
     * Validates that the component at the given coordinates is a BatteryComponent
     * and then selects it through the game controller. Notifies the player of success
     * or sends an error message if the component is not a battery.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the battery component
     * @param y the y-coordinate of the battery component
     */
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

    /**
     * Books a component for the player from the available component pool.
     * 
     * Reserves a component for the player through the game controller and notifies
     * all clients about the ship update and component availability changes.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Chooses a cabin component at the specified coordinates for the player.
     * 
     * Validates that the component at the given coordinates is a Cabine and then
     * selects it through the game controller. Notifies the player of success
     * or sends an error message if the component is not a cabin.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the cabin component
     * @param y the y-coordinate of the cabin component
     */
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

    /**
     * Chooses a double engine component at the specified coordinates for the player.
     * 
     * Validates that the component at the given coordinates is a DoubleEngine and then
     * selects it through the game controller. Notifies the player of success
     * or sends an error message if the component is not a double engine.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the double engine component
     * @param y the y-coordinate of the double engine component
     */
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

    /**
     * Chooses a planet to land on by its index.
     * 
     * Selects a planet for landing through the game controller and notifies
     * the player of the landing action.
     * 
     * @param nickname the nickname of the player performing the action
     * @param indexOfPlanet the index of the planet to land on
     */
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

    /**
     * Chooses a part of the ship for a specific action.
     * 
     * Selects a ship part through the game controller and notifies
     * the player of the selection.
     * 
     * @param nickname the nickname of the player performing the action
     * @param choice the index of the ship part to choose
     */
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

    /**
     * Declares a double cannon component at the specified coordinates.
     * 
     * Validates that the component at the given coordinates is a DoubleCannon and then
     * declares it through the game controller. Notifies the player of success
     * or sends an error message if the component is not a double cannon.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the double cannon component
     * @param y the y-coordinate of the double cannon component
     */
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

    /**
     * Draws a card from the adventure deck for the player.
     * 
     * Draws an adventure card through the game controller. If no more cards are available,
     * the game transitions to the end game state. Otherwise, notifies all players
     * about the drawn card.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Finishes the ship construction for the player at the specified position.
     * 
     * Completes the ship building phase for the player and places them at the
     * specified position in the race. Notifies the player of their readiness.
     * 
     * @param nickname the nickname of the player performing the action
     * @param position the position in the race where the player finishes
     */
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
            VirtualView client = clientMap.get(nickname);
            try {
                client.receiveError(e.getMessage());
            } catch (RemoteException e1) {
                manageDisconnection(client);
            }
        }
    }

    /**
     * Leaves the current component selection for the player.
     * 
     * Cancels the current component selection through the game controller
     * and notifies the player of the successful action.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Passes the current turn for the player.
     * 
     * Skips the current action for the player through the game controller
     * and notifies the player of the successful pass.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Picks a deck of cards for the player to view.
     * 
     * Retrieves a deck of adventure cards through the game controller and
     * displays each card to the player.
     * 
     * @param nickname the nickname of the player performing the action
     * @param deckIndex the index of the deck to pick
     */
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

    /**
     * Leaves the deck view for the player.
     * 
     * Exits the deck viewing mode through the game controller and
     * notifies the player of the successful action.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Views another player's ship in detail.
     * 
     * Displays the specified player's ship to the requesting player through
     * the game controller. Validates that the target player name is provided.
     * 
     * @param nickname the nickname of the player requesting to view the ship
     * @param targetPlayerName the name of the player whose ship to view
     */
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

    /**
     * Hides the enemy ship view for the player.
     * 
     * Returns the player to the normal view mode through the game controller
     * and notifies them of the successful action.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Places a component on the ship at the specified coordinates.
     * 
     * Places the currently selected component on the ship at the given row and column
     * through the game controller. Notifies the player of success and all TCP clients
     * of the action and ship update.
     * 
     * @param nickname the nickname of the player performing the action
     * @param row the row coordinate where to place the component
     * @param col the column coordinate where to place the component
     */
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

    /**
     * Marks the player as ready for the current phase.
     * 
     * Sets the player's ready status through the game controller and notifies
     * the player of their readiness. Also notifies all TCP clients of the action.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Removes a battery component from the specified coordinates.
     * 
     * Validates that the component at the given coordinates is a BatteryComponent
     * and then removes it through the game controller. Notifies the player of success
     * or sends an error message if the component is not a battery.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the battery component
     * @param y the y-coordinate of the battery component
     */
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

    /**
     * Removes an astronaut from a cabin component at the specified coordinates.
     * 
     * Validates that the component at the given coordinates is a Cabine and then
     * removes an astronaut through the game controller. Notifies the player of success
     * or sends an error message if the component is not a cabin.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the cabin component
     * @param y the y-coordinate of the cabin component
     */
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

    /**
     * Removes cargo of the specified color from a cargo hold component at the given coordinates.
     * 
     * Validates that the component at the given coordinates is a CargoHold and then
     * removes cargo of the specified color through the game controller. Notifies the player
     * of success or sends an error message if the component is not a cargo hold.
     * 
     * @param nickname the nickname of the player performing the action
     * @param color the color of the cargo to remove ("r", "g", "b", "y", "red", "green", "blue", "yellow")
     * @param x the x-coordinate of the cargo hold component
     * @param y the y-coordinate of the cargo hold component
     */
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

    /**
     * Removes a component from the ship at the specified coordinates.
     * 
     * Removes the component at the given coordinates through the game controller.
     * Notifies the player of success and all TCP clients of the action and ship update.
     * 
     * @param nickname the nickname of the player performing the action
     * @param x the x-coordinate of the component to remove
     * @param y the y-coordinate of the component to remove
     */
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

    /**
     * Rotates the currently selected component clockwise by 90 degrees.
     * 
     * Rotates the component through the game controller and notifies the player
     * of success. Also notifies all TCP clients of the action and ship update.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Starts the game if all conditions are met.
     * 
     * This method validates that:
     * <ul>
     *   <li>The game is not already started</li>
     *   <li>The correct number of players have connected</li>
     *   <li>All players have chosen their colors</li>
     * </ul>
     * 
     * If all conditions are met, the game is started and all clients are notified.
     * If any condition is not met, the requesting player receives an appropriate
     * error message.
     * 
     * @param nickname the nickname of the player requesting to start the game
     */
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

    /**
     * Takes a component from the available component pool.
     * 
     * Selects a component from the pool through the game controller and notifies
     * all clients about the ship update. This method may throw a RemoteException
     * if there are communication issues.
     * 
     * @param nickname the nickname of the player performing the action
     * @throws RemoteException if there are communication issues with the client
     */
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

    /**
     * Takes a previously booked component by its index.
     * 
     * Retrieves a booked component at the specified index through the game controller
     * and notifies all TCP clients of the action and ship update.
     * 
     * @param nickname the nickname of the player performing the action
     * @param index the index of the booked component to take
     */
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

    /**
     * Throws away the currently selected component.
     * 
     * Discards the selected component through the game controller and notifies
     * all TCP clients of the action and ship update.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Throws dice for the player to determine an outcome.
     * 
     * Rolls dice through the game controller and notifies all players
     * about the dice throwing action.
     * 
     * @param nickname the nickname of the player performing the action
     */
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

    /**
     * Takes an uncovered component by its index.
     * 
     * Selects an uncovered component at the specified index through the game controller
     * and displays the result to the player.
     * 
     * @param nickname the nickname of the player performing the action
     * @param index the index of the uncovered component to take
     */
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
