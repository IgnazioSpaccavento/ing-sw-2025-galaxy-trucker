package org.example.Network.Server;


import java.awt.Color;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.UnknownHostException;
import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.VitalSupport;
import org.example.Game;
import org.example.Main.ServerManager;
import org.example.Network.Client.VirtualView;
import org.example.Network.DTO.ComponentData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Network.Lobby.Lobby;
import org.example.Network.RequestHandlers.ClientRequest;
import org.example.Player;

public class RMIServer implements VirtualServer {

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

    public void startServer(int PORT) throws AlreadyBoundException, UnknownHostException, java.net.UnknownHostException {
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

    @Override
    public void connect(VirtualView client) throws RemoteException, IllegalAccessException {
        int choice = client.chooseMode();
        String gameName;

        Set<String> activeGames = Lobby.getActiveGames();
        System.out.println("DEBUG: Active games before connection: " + activeGames);
        
        if (choice == 1) { // Join existing game
            if (activeGames.isEmpty()) {
                client.receiveError("No active games available, create a new one.");
                do {
                    gameName = client.selectGameName();
                    if (activeGames.contains(gameName)) {
                        client.receiveError("This game name is already taken!");
                    }
                } while (activeGames.contains(gameName));
                Lobby.createNew(gameName);
                System.out.println("DEBUG: Created new game: " + gameName);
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
        } else { // Create new game
            do {
                gameName = client.selectGameName();
                if (activeGames.contains(gameName)) {
                    client.receiveError("This game name is already taken!");
                }
            } while (activeGames.contains(gameName));
            Lobby.createNew(gameName);
            System.out.println("DEBUG: Created new game: " + gameName);
            client.setGameName(gameName);
        }

        System.out.println("DEBUG: Active games after connection: " + Lobby.getActiveGames());
        ServerManager manager = Lobby.getExisting(gameName);
        manager.connect(client);
    }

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
            } catch (IllegalStateException e) {
                try {
                    player = game.getPlayerFromNickname2(playerNickname);
                } catch (IllegalStateException e2) {
                    for (Player connectedPlayer : game.getConnectedPlayersList()) {
                        if (connectedPlayer.getNickname().equals(playerNickname)) {
                            player = connectedPlayer;
                            break;
                        }
                    }
                    if (player == null) {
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

            try {
                addStateSpecificData(snapshot, game, player);
            } catch (Exception e) {
                System.err.println("Error adding state-specific data: " + e.getMessage());
            }

        } catch (Exception e) {
            System.err.println("Error creating snapshot: " + e.getMessage());
            e.printStackTrace();
        }

        return snapshot;
    }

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
                        System.out.println("SERVER: Set took component for player " + player.getNickname() +
                                ": " + tookComponent.getId());
                    } else {
                        snapshot.setTookComponent(null);
                        System.out.println("SERVER: No took component for player " + player.getNickname());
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

        } catch (Exception e) {
            System.err.println("Error in addStateSpecificData: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private PlayerShipData convertPlayerToShipData(Player player) {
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
                    System.err.println("Error converting cargo: " + e.getMessage());
                }

                try {
                    ComponentData[][] grid = convertShipGrid(player.getShip().getShipMatrix());
                    shipData.setShipGrid(grid);
                } catch (Exception e) {
                    System.err.println("Error converting ship grid: " + e.getMessage());
                    e.printStackTrace();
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
                    System.err.println("Error converting lost components: " + e.getMessage());
                }

                try {
                    Component tookComponent = player.getShip().getTookComponent();
                    if (tookComponent != null) {
                        ComponentData tookComponentData = convertComponentToData(tookComponent);
                        shipData.setTookComponent(tookComponentData);
                        System.out.println("SERVER: Player " + player.getNickname() +
                                " has took component: " + tookComponent.getId());
                    } else {
                        shipData.setTookComponent(null);
                    }
                } catch (Exception e) {
                    System.err.println("Error setting took component: " + e.getMessage());
                    e.printStackTrace();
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
                    System.err.println("Error setting booked components: " + e.getMessage());
                    e.printStackTrace();
                }
            }

        } catch (Exception e) {
            System.err.println("Error converting player to ship data: " + e.getMessage());
            e.printStackTrace();
        }

        return shipData;
    }

    private ComponentData[][] convertShipGrid(org.example.Components.Component[][] shipMatrix) {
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
                                grid[i][j] = convertedComponent;
                            }
                        }
                    } catch (Exception e) {
                        System.err.println("Error converting component at [" + i + "," + j + "]: " + e.getMessage());
                    }
                }
            }
        }

        return grid;
    }

    private ComponentData convertComponentToData(org.example.Components.Component component) {
        if (component == null) {
            return null;
        }

        try {
            ComponentData data = new ComponentData();
            data.setId(component.getId());
            data.setDiscovered(!component.getCovered());

            String type = component.getClass().getSimpleName();
            data.setType(type);
            data.setName(type);

            data.setFrontConnection(component.getFront() != null ? component.getFront().toString() : "SMOOTH");
            data.setRightConnection(component.getRight() != null ? component.getRight().toString() : "SMOOTH");
            data.setBackConnection(component.getBack() != null ? component.getBack().toString() : "SMOOTH");
            data.setLeftConnection(component.getLeft() != null ? component.getLeft().toString() : "SMOOTH");

            switch (component) {
                case VitalSupport vitalSupport -> {
                    try {
                        data.setAlienColor(getColorString(vitalSupport.getAlienColor()));
                    } catch (Exception e) {
                        System.err.println("Error getting alien color: " + e.getMessage());
                        data.setAlienColor("unknown");
                    }
                }
                case CargoHold cargoHold -> {
                    try {
                        data.setSpecialCargo(cargoHold.getSpecial());
                        data.setCargoSize(cargoHold.getSize());

                        List<String> cargoColors = new ArrayList<>();
                        for (Color color : cargoHold.getCargo()) {
                            cargoColors.add(getColorString(color));
                        }
                        data.setCargoColors(cargoColors);
                    } catch (Exception e) {
                        System.err.println("Error getting cargo data: " + e.getMessage());
                    }
                }
                case Cabine cabine -> {
                    try {
                        data.setCentral(cabine.getIsCentral());
                        data.setNumAstronauts(cabine.getNumAstronauts());
                        data.setHasPurpleAlien(cabine.hasPurpleAlien());
                        data.setHasBrownAlien(cabine.hasBrownAlien());
                    } catch (Exception e) {
                        System.err.println("Error getting cabin data: " + e.getMessage());
                    }
                }
                case BatteryComponent battery -> {
                    try {
                        data.setBatteryCapacity(battery.getCapacity());
                        data.setBatteryAvailable(battery.getAvailability());
                    } catch (Exception e) {
                        System.err.println("Error getting battery data: " + e.getMessage());
                    }
                }
                default -> {

                }
            }

            return data;

        } catch (Exception e) {
            System.err.println("Error converting component to data (ID: " +
                    (component != null ? component.getId() : "null") + "): " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    private String getColorString(Color color) {
        if (color == null) return "unknown";

        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        if (color.equals(Color.BLACK)) return "black";
        if (color.equals(Color.WHITE)) return "white";

        return "unknown";
    }

    @Override
    public void createNewRequest(String gameName, ClientRequest request) throws RemoteException{
        Lobby.getExisting(gameName).createNewRequest(request);
    }

    @Override
    public void activate(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).activate(nickname, x, y);
    }

    @Override
    public void addCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).addCargo(nickname, color, x, y);
    }

    @Override
    public void addBattery(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).addBattery(nickname, x, y);
    }

    @Override
    public void bookComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).bookComponent(nickname);
    }

    @Override
    public void chooseCabine(String gameName, String nickname, int x, int y) throws RemoteException {
        Lobby.getExisting(gameName).chooseCabine(nickname, x, y);
    }

    @Override
    public void chooseDoubleEngine(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException {
        Lobby.getExisting(gameName).chooseDoubleEngine(nickname, x, y, r, c);
    }

    @Override
    public void choosePlanet(String gameName, String nickname, int indexOfPlanet) throws RemoteException{
        Lobby.getExisting(gameName).choosePlanet(nickname, indexOfPlanet);
    }

    @Override
    public void declareDoubleCannon(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).declareDoubleCannon(nickname, x, y);
    }

    @Override
    public void declareDoubleCannon2(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException {
        Lobby.getExisting(gameName).declareDoubleCannon2(nickname, x, y, r, c);
    }

    @Override
    public void deselectDoubleCannon(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException {
        Lobby.getExisting(gameName).deselectDoubleCannon(nickname, x, y, r, c);
    }

    @Override
    public void deselectDoubleEngine(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException {
        Lobby.getExisting(gameName).deselectDoubleEngine(nickname, x, y, r, c);
    }

    @Override
    public void drawCard(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).drawCard(nickname);
    }

    @Override
    public void leaveComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).leaveComponent(nickname);
    }

    @Override
    public void pass(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).pass(nickname);
    }

    @Override
    public void pickDeck(String gameName, String nickname, int deckIndex) throws RemoteException{
        Lobby.getExisting(gameName).pickDeck(nickname, deckIndex);
    }

    @Override
    public void putComponent(String gameName, String nickname, int row, int col) throws RemoteException {
        Lobby.getExisting(gameName).putComponent(nickname, row, col);
    }

    @Override
    public void ready(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).ready(nickname);
    }

    @Override
    public void removeBattery(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).removeBattery(nickname, x, y);
    }

    @Override
    public void removeCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).removeCargo(nickname, color, x, y);
    }

    @Override
    public void shiftComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).shiftComponent(nickname);
    }

    @Override
    public synchronized void startGame(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).startGame(nickname);
    }

    @Override
    public void takeComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).takeComponent(nickname);
    }

    @Override
    public void takeBookedComponent(String gameName, String nickname, int index) throws RemoteException{
        Lobby.getExisting(gameName).takeBookedComponent(nickname, index);
    }

    @Override
    public void throwDices(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).throwDices(nickname);
    }

    @Override
    public void takeUncoveredComponent(String gameName, String nickname, int index) throws RemoteException {
        Lobby.getExisting(gameName).takeUncoveredComponent(nickname, index);
    }

    @Override
    public void registerForUpdates(String gameName, VirtualView view) throws RemoteException {
        try {
            ServerManager manager = Lobby.getExisting(gameName);
            if (manager != null) {
                Game game = manager.getGame();
                if (game != null) {
                    game.addConnectedView(view);
                    System.out.println("View registered for updates in game: " + gameName +
                            " (Total views: " + game.getConnectedPlayersList().size() + ")");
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

    @Override
    public void unregisterFromUpdates(String gameName, VirtualView view) throws RemoteException {
        try {
            ServerManager manager = Lobby.getExisting(gameName);
            if (manager != null) {
                Game game = manager.getGame();
                if (game != null) {
                    game.removeConnectedView(view);
                    System.out.println("View unregistered from updates in game: " + gameName);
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

    @Override
    public void finishShip(String gameName, String nickname, int position) throws RemoteException {
        Lobby.getExisting(gameName).takeBookedComponent(nickname, position);
    }

    public java.util.Set<String> getActiveGames() throws RemoteException {
        Set<String> games = Lobby.getActiveGames();
        System.out.println("DEBUG: getActiveGames called, returning: " + games);
        return games;
    }

    @Override
    public java.util.Set<String> getAvailableColors(String gameName) throws RemoteException {
        try {
            ServerManager manager = Lobby.getExisting(gameName);
            if (manager == null) {
                // Se il gioco non esiste, restituisci tutti i colori
                return java.util.Set.of("r", "g", "b", "y");
            }

            Game game = manager.getGame();
            if (game == null) {
                return java.util.Set.of("r", "g", "b", "y");
            }

            // Ottieni i colori già utilizzati
            java.util.Set<String> usedColors = new java.util.HashSet<>();
            for (Player player : game.getPlayers()) {
                if (player.getColor() != null) {
                    String colorCode = getColorCode(player.getColor());
                    if (colorCode != null) {
                        usedColors.add(colorCode);
                    }
                }
            }

            // Restituisci i colori disponibili (non utilizzati)
            java.util.Set<String> availableColors = new java.util.HashSet<>();
            java.util.Set<String> allColors = java.util.Set.of("r", "g", "b", "y");

            for (String color : allColors) {
                if (!usedColors.contains(color)) {
                    availableColors.add(color);
                }
            }

            System.out.println("DEBUG: Game " + gameName + " - Used colors: " + usedColors + ", Available: " + availableColors);
            return availableColors;

        } catch (Exception e) {
            System.err.println("Error getting available colors for game " + gameName + ": " + e.getMessage());
            // In caso di errore, restituisci tutti i colori
            return java.util.Set.of("r", "g", "b", "y");
        }
    }
    private String getColorCode(java.awt.Color color) {
        if (color == null) return null;

        if (color.equals(java.awt.Color.RED)) return "r";
        if (color.equals(java.awt.Color.BLUE)) return "b";
        if (color.equals(java.awt.Color.GREEN)) return "g";
        if (color.equals(java.awt.Color.YELLOW)) return "y";

        return null;
    }
}