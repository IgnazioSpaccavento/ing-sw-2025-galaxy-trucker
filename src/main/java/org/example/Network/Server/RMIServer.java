package org.example.Network.Server;


import java.awt.Color;
import java.awt.Point;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.UnknownHostException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.example.Components.Component;
import org.example.Game;
import org.example.Main.ServerManager;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.Component.CabineData;
import org.example.Network.DTO.Component.ComponentData;
import org.example.Network.DTO.Component.ComponentDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.Lobby.Lobby;
import org.example.Network.RequestHandlers.ClientRequest;
import org.example.Player;

/**
 * RMIServer implements the VirtualServer interface using Java RMI for remote communication.
 *
 * This class manages RMI server startup, client connections, and delegates game logic to the ServerManager
 * via the Lobby. It provides methods for all game actions, state queries, and update registration as defined
 * by the VirtualServer interface. It also includes utility methods for IP detection and data conversion.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class RMIServer implements VirtualServer {

    /**
     * Attempts to determine the real (non-loopback) IP address of the server.
     *
     * @return the detected IP address as a string
     * @throws java.net.UnknownHostException if the local host name could not be resolved into an address
     */
    private String getRealIP() throws java.net.UnknownHostException {
        String fallbackIP = null;

        try {
            for (NetworkInterface ni : java.util.Collections.list(NetworkInterface.getNetworkInterfaces())) {
                for (InetAddress address : java.util.Collections.list(ni.getInetAddresses())) {
                    if (!address.isLoopbackAddress() && address instanceof Inet4Address) {
                        String ip = address.getHostAddress();
                        if (ip.startsWith("192.168.") || ip.startsWith("172.20.") || ip.startsWith("10."))
                            return ip;
                        if (!ip.startsWith("169.254.") && fallbackIP == null)
                            fallbackIP = ip;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return fallbackIP != null ? fallbackIP : InetAddress.getLocalHost().getHostAddress();
    }

    /**
     * Starts the RMI server on the specified port, binds the server object, and prints the server IP.
     *
     * @param PORT the port number to listen on
     * @throws AlreadyBoundException if the server is already bound
     * @throws java.net.UnknownHostException if the local host name could not be resolved
     */
    public void startServer(int PORT) throws AlreadyBoundException, java.net.UnknownHostException {
        String ip = getRealIP();
        System.setProperty("java.rmi.server.hostname", ip);
        System.out.println("Server IP: " + ip);

        System.setProperty("java.rmi.server.useCodebaseOnly", "false");
        try {
            UnicastRemoteObject.exportObject(this, PORT);
        } catch (RemoteException e){
            e.printStackTrace();
        }

        Registry registry = null;
        try {
            registry = LocateRegistry.createRegistry(PORT);
        } catch (RemoteException e){
            e.printStackTrace();
        }

        try {
            registry.bind("GameServer", this);
        } catch (RemoteException e){
            e.printStackTrace();
        }
    }

    /**
     * Connects a new client to the server, handling game room selection or creation.
     *
     * @param client the VirtualView representing the client
     * @throws RemoteException if there are communication issues
     * @throws IllegalAccessException if the client cannot be connected
     */
    @Override
    public void connect(VirtualView client) throws RemoteException, IllegalAccessException {
        int choice = client.chooseMode();
        String gameName;

        Set<String> activeGames = Lobby.getActiveGames();

        if (choice == 1) { 
            if (activeGames.isEmpty()) {
                client.receiveError("No active games available, create a new one.");
                do {
                    gameName = client.selectGameName();
                    if (activeGames.contains(gameName)) {
                        client.receiveError("This game name is already taken!");
                    }
                } while (activeGames.contains(gameName));
                Lobby.createNew(gameName);
            } else {
                do {
                    client.receiveMessage("Active rooms:");
                    for (String aG : activeGames) {
                        client.receiveMessage("Room: " + aG);
                    }

                    gameName = client.selectGame();
                    if (!activeGames.contains(gameName)) {
                        client.receiveError("This game does not exist! Try again.");
                    }
                } while (!activeGames.contains(gameName));
            }

            client.setGameName(gameName);
        } else { 
            do {
                gameName = client.selectGameName();
                if (activeGames.contains(gameName)) {
                    client.receiveError("This game name is already taken!");
                }
            } while (activeGames.contains(gameName));
            Lobby.createNew(gameName);
            client.setGameName(gameName);
        }

        ServerManager manager = Lobby.getExisting(gameName);
        manager.connect(client);
    }

    /**
     * Returns a snapshot of the current game state for the specified player.
     *
     * @param gameName the name of the game session
     * @param playerNickname the nickname of the player requesting the snapshot
     * @return a GameStateSnapshot representing the current state for the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public GameStateSnapshot getGameSnapshot(String gameName, String playerNickname) throws RemoteException {
        try {
            ServerManager manager = Lobby.getExisting(gameName);
            if (manager == null) {
                throw new RemoteException("Game not found: " + gameName);
            }

            Game game = manager.getGame();
            if (game == null) {
                throw new RemoteException("Game object is null for: " + gameName);
            }

            Player player = null;
            try {
                player = game.getPlayerFromNickname(playerNickname);
            } catch (Exception e1) {
                try {
                    player = game.getPlayerFromNickname2(playerNickname);
                } catch (Exception e2) {
                    player = game.getDisconnectedPlayerByNickname(playerNickname);
                    if (player == null) {
                        System.err.println("Player not found: " + playerNickname + ". Current players: " + game.getPlayers().stream().map(p -> p.getNickname()).collect(java.util.stream.Collectors.toList()));
                        throw new RemoteException("Player not found: " + playerNickname);
                    }
                }
            }

            return createGameSnapshot(game, player);

        } catch (Exception e) {
            System.err.println("Error creating game snapshot for " + playerNickname +
                    " in game " + gameName + ": " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Error creating game snapshot: " + e.getMessage());
        }
    }

    /**
     * Creates a snapshot of the game state for the specified player.
     *
     * @param game the Game object
     * @param player the Player object
     * @return a GameStateSnapshot representing the current state for the player
     */
    private GameStateSnapshot createGameSnapshot(Game game, Player player) {
        GameStateSnapshot snapshot = new GameStateSnapshot();

        try {
            snapshot.setLevel(game.getLevel());
            snapshot.setNumPlayers(game.getNumPlayers());
            snapshot.setStateName(game.getCurrState() != null ? game.getCurrState().stateToString() : "Unknown");

            PlayerShipData playerShipData = convertPlayerToShipData(player);
            snapshot.setPlayerShip(playerShipData);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            Map<String, PlayerShipData> otherPlayersShips = new HashMap<>();

            List<Player> allPlayers = game.getConnectedPlayersList();

            for (Player p : allPlayers) {
                PlayerShipData shipData = convertPlayerToShipData(p);
                allPlayersData.put(p.getNickname(), shipData);

                if (!p.getNickname().equals(player.getNickname())) {
                    otherPlayersShips.put(p.getNickname(), shipData);
                }
            }

            snapshot.setAllPlayersData(allPlayersData);
            snapshot.setOtherPlayersShips(otherPlayersShips);

            try {
                var ranking = game.getRanking();
                if (ranking != null && !ranking.isEmpty()) {
                    for (var rankEntry : ranking) {
                        Player rankedPlayer = rankEntry.getKey();
                        int position = rankEntry.getValue();

                        PlayerShipData existingData = allPlayersData.get(rankedPlayer.getNickname());
                        if (existingData != null) {
                            existingData.setPosition(position);
                        }
                    }
                }
            } catch (Exception e) {
                System.err.println("Error processing ranking: " + e.getMessage());
            }

            addStateSpecificData(snapshot, game, player);
            if (game.getCurrState() != null &&
                game.getCurrState().stateToString().equals("Ship Building")) {
                snapshot.setForceUpdate(true);
            }

        } catch (Exception e) {
            System.err.println("Error creating game snapshot: " + e.getMessage());
            e.printStackTrace();
        }

        return snapshot;
    }

    /**
     * Adds state-specific data to the game state snapshot.
     *
     * @param snapshot the GameStateSnapshot to populate
     * @param game the Game object
     * @param player the Player object
     */
    private void addStateSpecificData(GameStateSnapshot snapshot, Game game, Player player) {
        try {
            String stateName = game.getCurrState().stateToString();

            if ("Ship Building".equals(stateName)) {
                snapshot.setComponentsCount(game.getAllComponents().size());

                List<Integer> bookedComponentIds = new ArrayList<>();
                try {
                    List<Component> bookedComponents = player.getShip().getBookedComponents();
                    if (bookedComponents != null) {
                        for (Component component : bookedComponents) {
                            if (component != null) {
                                bookedComponentIds.add(component.getId());
                            }
                        }
                    }
                } catch (Exception e) {
                    System.err.println("Error getting booked components: " + e.getMessage());
                }
                snapshot.setBookedComponents(bookedComponentIds);

                try {
                    Component tookComponent = player.getShip().getTookComponent();
                    if (tookComponent != null) {
                        ComponentData tookComponentData = convertComponentToData(tookComponent);
                        snapshot.setTookComponent(tookComponentData);
                    } else {
                        snapshot.setTookComponent(null);
                    }
                } catch (Exception e) {
                    System.err.println("Error getting took component: " + e.getMessage());
                    snapshot.setTookComponent(null);
                }
            }

            try {
                var smallDecks = game.getSmallDecks();
                if (smallDecks != null) {
                    snapshot.setDecksCount(smallDecks.size());
                }
            } catch (Exception e) {
                System.err.println("Error getting decks info: " + e.getMessage());
            }

            try {
                if (game.getCurrState() != null) {
                    game.getCurrState().populateStateSnapshot(snapshot);
                }
            } catch (Exception e) {
                System.err.println("Error calling populateStateSnapshot for " + stateName + ": " + e.getMessage());
                e.printStackTrace();
            }

        } catch (Exception e) {
            System.err.println("Error in addStateSpecificData: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Converts a Player object to PlayerShipData for network transfer.
     *
     * @param player the Player object
     * @return the corresponding PlayerShipData
     */
    public static PlayerShipData convertPlayerToShipData(Player player) {
        PlayerShipData shipData = new PlayerShipData();
        try {
            shipData.setPlayerNickname(player.getNickname());
            shipData.setPlayerColor(getColorString(player.getColor()));
            shipData.setCredit(player.getCredit());
            if (player.getShip() != null) {
                shipData.setNumAstronaut(player.getShip().getNumAstronaut());
                shipData.setExposedConnectors(player.getShip().getExposedConnectors());
                try {
                    List<String> cargoStrings = new ArrayList<>();
                    List<Color> cargoColors = new ArrayList<>();
                    for (Color color : player.getShip().getCargo()) {
                        cargoStrings.add(getColorString(color));
                        cargoColors.add(color);
                    }
                    shipData.setCargoList(cargoStrings);
                    shipData.setCargo(cargoColors);
                } catch (Exception e) {
                    
                }
                try {
                    ComponentData[][] grid = convertShipGrid(player.getShip().getShipMatrix());
                    shipData.setShipGrid(grid);
                } catch (Exception e) {
                    
                }
                try {
                    List<ComponentData> lostComponents = new ArrayList<>();
                    for (var comp : player.getShip().getLostComponents()) {
                        ComponentData convertedComp = convertComponentToData(comp);
                        if (convertedComp != null) {
                            lostComponents.add(convertedComp);
                        }
                    }
                    shipData.setLostComponents(lostComponents);
                } catch (Exception e) {
                    
                }
                try {
                    Component tookComponent = player.getShip().getTookComponent();
                    if (tookComponent != null) {
                        ComponentData tookComponentData = convertComponentToData(tookComponent);
                        shipData.setTookComponent(tookComponentData);
                    } else {
                        shipData.setTookComponent(null);
                    }
                } catch (Exception e) {
                    
                }
                try {
                    List<Component> bookedComponents = player.getShip().getBookedComponents();
                    List<ComponentData> bookedComponentsData = new ArrayList<>();
                    if (bookedComponents != null) {
                        for (Component component : bookedComponents) {
                            if (component != null) {
                                ComponentData componentData = convertComponentToData(component);
                                if (componentData != null) {
                                    bookedComponentsData.add(componentData);
                                }
                            }
                        }
                    }
                    shipData.setBookedComponents(bookedComponentsData);
                    shipData.setBookableComponentsLeft(player.getShip().getBookableComponent());
                } catch (Exception e) {
                    
                }
                try {
                    List<Point> incorrectPositions = new ArrayList<>();
                    for (Component comp : player.getShip().getLostComponents()) {
                        Point pos = player.getShip().getComponentPosition(comp);
                        if (pos != null) {
                            incorrectPositions.add(pos);
                        }
                    }
                    shipData.setIncorrectComponentPositions(incorrectPositions);
                } catch (Exception e) {
                    
                }
            }
        } catch (Exception e) {
            
        }
        return shipData;
    }

    /**
     * Converts a ship matrix to a grid of ComponentData for network transfer.
     *
     * @param shipMatrix the ship's component matrix
     * @return a 12x12 grid of ComponentData
     */
    public static ComponentData[][] convertShipGrid(Component[][] shipMatrix) {
        if (shipMatrix == null) return new ComponentData[12][12];
        ComponentData[][] grid = new ComponentData[12][12];
        int maxRows = Math.min(12, shipMatrix.length);
        for (int i = 0; i < maxRows; i++) {
            if (shipMatrix[i] != null) {
                int maxCols = Math.min(12, shipMatrix[i].length);
                for (int j = 0; j < maxCols; j++) {
                    try {
                        if (shipMatrix[i][j] != null) {
                            ComponentData convertedComponent = convertComponentToData(shipMatrix[i][j]);
                            if (convertedComponent != null) {
                                
                                if (convertedComponent instanceof CabineData cabineData) {
                                    cabineData.setX(i);
                                    cabineData.setY(j);
                                }
                                grid[i][j] = convertedComponent;
                            }
                        }
                    } catch (Exception e) {
                        
                    }
                }
            }
        }
        return grid;
    }

    /**
     * Converts a Component to its corresponding ComponentData.
     *
     * @param component the Component to convert
     * @return the corresponding ComponentData, or null if conversion fails
     */
    public static ComponentData convertComponentToData(Component component) {
        if (component == null) {
            return null;
        }
        try {
            return ComponentDataFactory.createComponentData(component);
        } catch (Exception e) {
            
            return null;
        }
    }

    /**
     * Converts a Color object to its string representation.
     *
     * @param color the Color object
     * @return the string representation (e.g., "red", "blue")
     */
    public static String getColorString(Color color) {
        if (color == null) return "unknown";
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        if (color.equals(Color.BLACK)) return "black";
        if (color.equals(Color.WHITE)) return "white";
        return "unknown";
    }

    /**
     * Creates a new client request to be processed by the server.
     *
     * @param gameName the name of the game session
     * @param request the client request to process
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void createNewRequest(String gameName, ClientRequest request) throws RemoteException{
        Lobby.getExisting(gameName).createNewRequest(request);
    }

    /**
     * Activates a battery component at the specified coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param x the x-coordinate of the battery component
     * @param y the y-coordinate of the battery component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void activate(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).activate(nickname, x, y);
    }

    /**
     * Adds cargo of the specified color to a cargo hold at the given coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param color the color of the cargo to add
     * @param x the x-coordinate of the cargo hold component
     * @param y the y-coordinate of the cargo hold component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void addCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).addCargo(nickname, color, x, y);
    }

    /**
     * Chooses a battery component at the specified coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param x the x-coordinate of the battery component
     * @param y the y-coordinate of the battery component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void chooseBattery(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).chooseBattery(nickname, x, y);
    }

    /**
     * Books a component for the player.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void bookComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).bookComponent(nickname);
    }

    /**
     * Chooses a cabin component at the specified coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param x the x-coordinate of the cabin component
     * @param y the y-coordinate of the cabin component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void chooseCabine(String gameName, String nickname, int x, int y) throws RemoteException {
        Lobby.getExisting(gameName).chooseCabine(nickname, x, y);
    }

    /**
     * Chooses a double engine component at the specified coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param x the x-coordinate of the double engine component
     * @param y the y-coordinate of the double engine component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void chooseDoubleEngine(String gameName, String nickname, int x, int y) throws RemoteException {
        Lobby.getExisting(gameName).chooseDoubleEngine(nickname, x, y);
    }

    /**
     * Chooses a planet to land on by its index.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param indexOfPlanet the index of the planet to choose
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void choosePlanet(String gameName, String nickname, int indexOfPlanet) throws RemoteException{
        Lobby.getExisting(gameName).choosePlanet(nickname, indexOfPlanet);
    }

    /**
     * Declares a double cannon at the specified coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param x the x-coordinate of the double cannon component
     * @param y the y-coordinate of the double cannon component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void declareDoubleCannon(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).declareDoubleCannon(nickname, x, y);
    }

    /**
     * Draws a card from the adventure deck.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void drawCard(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).drawCard(nickname);
    }

    /**
     * Leaves the current component selection.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void leaveComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).leaveComponent(nickname);
    }

    /**
     * Passes the current turn or action.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void pass(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).pass(nickname);
    }

    /**
     * Picks a deck of cards by its index.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param deckIndex the index of the deck to pick
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void pickDeck(String gameName, String nickname, int deckIndex) throws RemoteException{
        Lobby.getExisting(gameName).pickDeck(nickname, deckIndex);
    }

    /**
     * Places a component on the ship at the specified coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param row the row coordinate where to place the component
     * @param col the column coordinate where to place the component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void putComponent(String gameName, String nickname, int row, int col) throws RemoteException {
        Lobby.getExisting(gameName).putComponent(nickname, row, col);
    }

    /**
     * Marks the player as ready for the current phase.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void ready(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).ready(nickname);
    }

    /**
     * Removes a battery component at the specified coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param x the x-coordinate of the battery component
     * @param y the y-coordinate of the battery component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void removeBattery(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).removeBattery(nickname, x, y);
    }

    /**
     * Removes cargo of the specified color from a cargo hold at the given coordinates.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param color the color of the cargo to remove
     * @param x the x-coordinate of the cargo hold component
     * @param y the y-coordinate of the cargo hold component
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void removeCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).removeCargo(nickname, color, x, y);
    }

    /**
     * Rotates the currently selected component clockwise by 90 degrees.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void shiftComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).shiftComponent(nickname);
    }

    /**
     * Starts the game session.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public synchronized void startGame(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).startGame(nickname);
    }

    /**
     * Takes a component from the available component pool.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void takeComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).takeComponent(nickname);
    }

    /**
     * Takes a previously booked component by its index.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param index the index of the booked component to take
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void takeBookedComponent(String gameName, String nickname, int index) throws RemoteException{
        Lobby.getExisting(gameName).takeBookedComponent(nickname, index);
    }

    /**
     * Rolls dice to determine an outcome.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void throwDices(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).throwDices(nickname);
    }

    /**
     * Takes an uncovered component by its index.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param index the index of the uncovered component to take
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void takeUncoveredComponent(String gameName, String nickname, int index) throws RemoteException {
        Lobby.getExisting(gameName).takeUncoveredComponent(nickname, index);
    }

    /**
     * Registers a client for game state updates.
     *
     * @param gameName the name of the game session
     * @param view the VirtualView representing the client
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void registerForUpdates(String gameName, VirtualView view) throws RemoteException {
        try {
            ServerManager manager = Lobby.getExisting(gameName);
            if (manager != null) {
                Game game = manager.getGame();
                if (game != null) {
                    game.addConnectedView(view);
                } else {
                    throw new RemoteException("Game object is null for: " + gameName);
                }
            } else {
                throw new RemoteException("Game not found: " + gameName);
            }
        } catch (Exception e) {
            System.err.println("Error registering view for updates: " + e.getMessage());
            throw new RemoteException("Failed to register for updates: " + e.getMessage());
        }
    }

    /**
     * Unregisters a client from game state updates.
     *
     * @param gameName the name of the game session
     * @param view the VirtualView representing the client
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void unregisterFromUpdates(String gameName, VirtualView view) throws RemoteException {
        try {
            ServerManager manager = Lobby.getExisting(gameName);
            if (manager != null) {
                Game game = manager.getGame();
                if (game != null) {
                    game.removeConnectedView(view);
                } else {
                    System.err.println("Game object is null for unregistration: " + gameName);
                }
            } else {
                System.err.println("Game not found for unregistration: " + gameName);
            }
        } catch (Exception e) {
            System.err.println("Error unregistering view: " + e.getMessage());
        }
    }

    /**
     * Finishes the ship construction for the player at the specified position.
     *
     * @param gameName the name of the game session
     * @param nickname the nickname of the player
     * @param position the position in the race where the player finishes
     * @throws RemoteException if there are communication issues
     */
    @Override
    public void finishShip(String gameName, String nickname, int position) throws RemoteException {
        Lobby.getExisting(gameName).takeBookedComponent(nickname, position);
    }

    /**
     * Returns the set of all active game names.
     *
     * @return a set of active game names
     * @throws RemoteException if there are communication issues
     */
    public java.util.Set<String> getActiveGames() throws RemoteException {
        Set<String> games = Lobby.getActiveGames();
        return games;
    }

    /**
     * Returns the set of available colors for a game.
     *
     * @param gameName the name of the game session
     * @return a set of available color codes
     * @throws RemoteException if there are communication issues
     */
    @Override
    public java.util.Set<String> getAvailableColors(String gameName) throws RemoteException {
        try {
            ServerManager manager = Lobby.getExisting(gameName);
            if (manager == null) {
                return java.util.Set.of("r", "g", "b", "y");
            }

            Game game = manager.getGame();
            if (game == null) {
                return java.util.Set.of("r", "g", "b", "y");
            }

            java.util.Set<String> usedColors = new java.util.HashSet<>();
            for (Player player : game.getPlayers()) {
                if (player.getColor() != null) {
                    String colorCode = getColorCode(player.getColor());
                    if (colorCode != null) {
                        usedColors.add(colorCode);
                    }
                }
            }
            java.util.Set<String> availableColors = new java.util.HashSet<>();
            java.util.Set<String> allColors = java.util.Set.of("r", "g", "b", "y");

            for (String color : allColors) {
                if (!usedColors.contains(color)) {
                    availableColors.add(color);
                }
            }
            return availableColors;

        } catch (Exception e) {
            System.err.println("Error getting available colors for game " + gameName + ": " + e.getMessage());
            return java.util.Set.of("r", "g", "b", "y");
        }
    }

    /**
     * Returns the color code string for a given Color object.
     *
     * @param color the Color object
     * @return the color code string (e.g., "r", "g", "b", "y")
     */
    private String getColorCode(java.awt.Color color) {
        if (color == null) return null;

        if (color.equals(java.awt.Color.RED)) return "r";
        if (color.equals(java.awt.Color.BLUE)) return "b";
        if (color.equals(java.awt.Color.GREEN)) return "g";
        if (color.equals(java.awt.Color.YELLOW)) return "y";

        return null;
    }

    /**
     * Returns the list of uncovered components for the specified game.
     *
     * @param gameName the name of the game session
     * @return a list of uncovered ComponentData
     * @throws RemoteException if there are communication issues
     */
    @Override
    public List<ComponentData> getUncoveredComponents(String gameName) throws RemoteException {
        try {
            ServerManager manager = Lobby.getExisting(gameName);
            if (manager == null) {
                throw new RemoteException("Game not found: " + gameName);
            }

            Game game = manager.getGame();
            if (game == null) {
                throw new RemoteException("Game object is null for: " + gameName);
            }

            List<Component> uncoveredComponents = game.getAllComponents();

            List<ComponentData> componentDataList = new ArrayList<>();

            if (uncoveredComponents != null) {
                for (Component component : uncoveredComponents) {
                    if (component != null) {
                        ComponentData componentData = convertComponentToData(component);
                        if (componentData != null) {
                            componentDataList.add(componentData);
                        }
                    }
                }
            }
            return componentDataList;

        } catch (Exception e) {
            System.err.println("Error getting uncovered components for game " + gameName + ": " + e.getMessage());
            e.printStackTrace();
            throw new RemoteException("Error getting uncovered components: " + e.getMessage());
        }
    }
}
