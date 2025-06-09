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
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameController;
import org.example.GameState;
import org.example.Network.Client.VirtualView;
import org.example.Network.RequestHandlers.ClientRequest;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.GUI.GUIController;
import org.example.View.TUI.ShipTUIView;
import org.example.View.TUI.TUIController;
import org.json.simple.parser.ParseException;

public class ServerManager {
    // General fields:
    private int serverCapacity = 1;

    // Model + Controller:
    private Game game;
    private GameController controller;

    // Data Structures:
    private Map<String, Player> playerMap = new HashMap<>();
    private Map<String, VirtualView> clientMap = new HashMap<>();
    private List<VirtualView> clients = new ArrayList<>();
    private List<String> disconnectedClientsNickname = new ArrayList<>();
    private Map<String,Player> disconnectedPlayers = new HashMap<>();
    private Map<String, String> disconnectedPlayerColor = new HashMap<>();
    private List<String> nicknames = new ArrayList<>();
    private LinkedList<String> chat = new LinkedList<>();
    private Queue<ClientRequest> requestQueue = new LinkedList<>();
    private Map<String, Boolean> monitoringUncoveredComponents = new HashMap<>();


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


        // ping-check per VirtualView (RMI) e per TCP – da chiamare ping() su ogni view
        new Thread(() -> {
            while (true) {
                synchronized (clients) {
                    Iterator<VirtualView> iterator = clients.iterator();
                    while (iterator.hasNext()) {
                        VirtualView client = iterator.next();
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
            if(color.equals(red))
                sColor = "red";
            if(color.equals(green))
                sColor = "green";
            if(color.equals(blue))
                sColor = "blue";
            if(color.equals(yellow))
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

    private void manageRequest(ClientRequest request) throws RemoteException {
        if (request != null && request.getNickname() != null) {
            String nickname = request.getNickname();
            String requestClassName = request.getClass().getSimpleName();
            if (!requestClassName.equals("ShowUncoveredComponent")) {
                monitoringUncoveredComponents.put(nickname, false);
            }
        }
        request.handle(this);
    }

    private String colorToString(Color color){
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

    private Color stringToColor(String color){
        if(color.equals("r")) return red;
        if(color.equals("g")) return green;
        if(color.equals("b")) return blue;
        if(color.equals("y")) return yellow;
        throw new IllegalArgumentException("Not an available color");
    }

    private void initGame() {
        System.out.println("New instance of Game created!");
        game = new Game();
        controller = new GameController(game);
    }



    public void connectTUI(VirtualView client) throws IllegalAccessException {
        synchronized (clients) {
            if (clients.size() == serverCapacity) {
                throw new IllegalAccessException("This room is full.\nChoose another room or create a new Game!");
            }
        }

        try{
            client.receiveMessage("Welcome to Galaxy Trucker!");
        } catch(RemoteException e){
            manageDisconnection(client);
            return;
        }

        String nickname;
        do {
            try{
                client.receiveMessage("> Select a nickname: ");
            }catch (RemoteException e){
                manageDisconnection(client);
                return;
            }
            try{
                nickname = client.selectNickname();
            } catch(RemoteException e){
                manageDisconnection(client);
                return;
            }

            synchronized (nicknames){
                if (disconnectedClientsNickname.contains(nickname)) {
                    Player player = disconnectedPlayers.get(nickname);
                    String sColor = disconnectedPlayerColor.get(nickname);
                    TUIController TuiController = new TUIController(game, player);
                    try{
                        client.receiveMessage("> We've missed you " + nickname + "!");
                    } catch(RemoteException e){
                        manageDisconnection(client);
                    }
                    try{
                        client.associatePlayer(nickname, sColor, game.getLevel());
                    } catch(RemoteException e){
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

                    synchronized (clients){
                        for(VirtualView c : clients){
                            try{
                                c.receiveMessage(nickname + " rejoined the game!");
                            } catch (RemoteException e) {
                                manageDisconnection(c);
                            }
                        }
                    }
                    return;
                }

                else if(nicknames.contains(nickname)) {
                    try{
                        client.receiveMessage("> Nickname already taken and active.");
                    } catch(RemoteException e){
                        manageDisconnection(client);
                        return;
                    }
                    nickname = null;
                }
                else{
                    nicknames.add(nickname);
                }
            }
        } while (nickname == null);

        synchronized (clients){
            if(clients.isEmpty()) {
                initGame();
                try{
                    game.setLevel(client.selectLevel());
                } catch(RemoteException e){
                    manageDisconnection(client);
                }
                try{
                    serverCapacity = client.selectPlayersNumber();
                } catch(RemoteException e){
                    manageDisconnection(client);
                }
                game.setNumPlayers(serverCapacity);
                try{
                    client.receiveMessage("> Set the number of players: " + serverCapacity);
                } catch(RemoteException e){
                    manageDisconnection(client);
                }
            }
            clients.add(client);

            synchronized (clientMap) {
                clientMap.put(nickname, client);
            }

            try{
                client.receiveMessage("> Connected!");
            } catch(RemoteException e){
                manageDisconnection(client);
            }
        }

        synchronized (clients){
            for(var c : clients){
                try{
                    c.receiveMessage(nickname + " joined the Game!");
                } catch(RemoteException e){
                    manageDisconnection(c);
                }
            }
        }

        String colorChoice = null;
        Color pColor;

        synchronized (playerMap) {
            List<String> availableColors = getAvailableColorCodes();

            try{
                colorChoice = client.selectColor(availableColors);
            } catch(RemoteException e){
                manageDisconnection(client);
            }
            pColor = stringToColor(colorChoice);

            Player associatedPlayer = new Player(nickname, pColor, game.getLevel());
            playerMap.put(nickname, associatedPlayer);
            game.setNewPlayer(associatedPlayer);
        }

        try{
            String color = colorToString(pColor);
            try{
                client.associatePlayer(nickname, color, game.getLevel());
            } catch(RemoteException e){
                manageDisconnection(client);
            }
        } catch(IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            } catch(RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void connectGUI(VirtualView client) throws IllegalAccessException {
        synchronized (clients) {
            if (clients.size() == serverCapacity) {
                throw new IllegalAccessException("This room is full.\nChoose another room or create a new Game!");
            }
        }

        try{
            client.receiveMessage("Welcome to Galaxy Trucker!");
        } catch(RemoteException e){
            manageDisconnection(client);
            return;
        }

        String nickname;
        do {
            try{
                client.receiveMessage("> Select a nickname: ");
            }catch (RemoteException e){
                manageDisconnection(client);
                return;
            }
            try{
                nickname = client.selectNickname();
            } catch(RemoteException e){
                manageDisconnection(client);
                return;
            }

            synchronized (nicknames){
                if (disconnectedClientsNickname.contains(nickname)) {
                    Player player = disconnectedPlayers.get(nickname);
                    String sColor = disconnectedPlayerColor.get(nickname);
                    GUIController GuiController = new GUIController(game, player);
                    try{
                        client.receiveMessage("> We've missed you " + nickname + "!");
                    } catch(RemoteException e){
                        manageDisconnection(client);
                    }
                    try{
                        client.associatePlayer(nickname, sColor, game.getLevel());
                    } catch(RemoteException e){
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

                    synchronized (clients){
                        for(VirtualView c : clients){
                            try{
                                c.receiveMessage(nickname + " rejoined the game!");
                            } catch (RemoteException e) {
                                manageDisconnection(c);
                            }
                        }
                    }
                    return;
                }

                else if(nicknames.contains(nickname)) {
                    try{
                        client.receiveMessage("> Nickname already taken and active.");
                    } catch(RemoteException e){
                        manageDisconnection(client);
                        return;
                    }
                    nickname = null;
                }
                else{
                    nicknames.add(nickname);
                }
            }
        } while (nickname == null);

        synchronized (clients){
            if(clients.isEmpty()) {
                initGame();
                try{
                    game.setLevel(client.selectLevel());
                } catch(RemoteException e){
                    manageDisconnection(client);
                }
                try{
                    serverCapacity = client.selectPlayersNumber();
                } catch(RemoteException e){
                    manageDisconnection(client);
                }
                game.setNumPlayers(serverCapacity);
                try{
                    client.receiveMessage("> Set the number of players: " + serverCapacity);
                } catch(RemoteException e){
                    manageDisconnection(client);
                }
            }
            clients.add(client);

            synchronized (clientMap) {
                clientMap.put(nickname, client);
            }

            try{
                client.receiveMessage("> Connected!");
            } catch(RemoteException e){
                manageDisconnection(client);
            }
        }

        synchronized (clients){
            for(var c : clients){
                try{
                    c.receiveMessage(nickname + " joined the Game!");
                } catch(RemoteException e){
                    manageDisconnection(c);
                }
            }
        }

        String colorChoice = null;
        Color pColor;

        synchronized (playerMap) {
            List<String> availableColors = getAvailableColorCodes();

            try{
                colorChoice = client.selectColor(availableColors);
            } catch(RemoteException e){
                manageDisconnection(client);
            }
            pColor = stringToColor(colorChoice);

            Player associatedPlayer = new Player(nickname, pColor, game.getLevel());
            playerMap.put(nickname, associatedPlayer);
            game.setNewPlayer(associatedPlayer);
        }

        try{
            String color = colorToString(pColor);
            try{
                client.associatePlayer(nickname, color, game.getLevel());
            } catch(RemoteException e){
                manageDisconnection(client);
            }
        } catch(IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            } catch(RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public Game getGame(){return game;}

    public void chat(String nickname, String message) {
        String toAdd = nickname + ": " + message;
        synchronized (chat){
            if(chat.size() >= 5){
                chat.removeFirst();
            }
            chat.addLast(toAdd);

            synchronized (clients){
                for(VirtualView c : clients){
                    try{
                        c.receiveMessage("______________");
                        c.receiveMessage("Chat:");
                        for(int i = 0; i < chat.size(); i++)
                            c.receiveMessage(chat.get(i));
                        c.receiveMessage("______________");
                    } catch(RemoteException e){
                        manageDisconnection(c);
                    }
                }
            }
        }
    }

    public void createNewRequest(ClientRequest req) {
        synchronized(requestQueue) {
            requestQueue.add(req);
            requestQueue.notifyAll();
        }
    }

    public void getHelp(String nickname) {
        VirtualView client = clientMap.get(nickname);
        GameState currentState = game.getCurrState();

        String helpText = currentState.getAvailableCommands();

        try{
            client.receiveMessage("Avaiable Commands: ");
            client.receiveMessage(helpText);
        } catch(RemoteException e){
            manageDisconnection(client);
        }
    }

    public void activate(String nickname, int x, int y){
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if(ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))){
            try{
                controller.activate(player, (BatteryComponent) ship.getComponent(x, y));
                try{
                    client.receiveMessage("Activated battery component in [" + x + ", " + y + "]!");
                } catch (RemoteException e){
                    manageDisconnection(client);
                }
            }catch (IllegalStateException | IllegalArgumentException e){
                try{
                    client.receiveError(e.getMessage());
                } catch(RemoteException e2){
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
        if(ship.isCorrectComponent(CargoHold.class, p)){
            try{
                controller.addCargo(player, c, (CargoHold) ship.getComponent(x, y));
                try{
                    client.receiveMessage("Added " + colorToString(c) + " cargo!");
                } catch (RemoteException e){
                    manageDisconnection(client);
                }
            } catch(IllegalStateException | IllegalArgumentException e){
                try{
                    client.receiveError(e.getMessage());
                } catch(RemoteException e2){
                    manageDisconnection(client);
                }
            }
        }
        else try{
            client.receiveError("You have to choose a Cargo Hold!");
        } catch (RemoteException e){
            manageDisconnection(client);
        }
    }

    public void addBattery(String nickname, int x, int y){
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if(ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))){
            try{
                controller.addBattery(player, (BatteryComponent) ship.getComponent(x, y));
                try{
                    client.receiveMessage("You correctly added a battery|");
                }catch(RemoteException e){
                    manageDisconnection(client);
                }
            }catch(IllegalStateException | IllegalArgumentException e){
                try{
                    client.receiveError(e.getMessage());
                }catch(RemoteException e1){
                    manageDisconnection(client);
                }
            }
        }
        else try{
            client.receiveError("You must select a battery component!");
        }catch(RemoteException e){
            manageDisconnection(client);
        }
    }

    public void bookComponent(String nickname){
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.bookComponent(player);
            Component booked = player.getShip().getBookedComponents().getLast();
            try{
                client.receiveMessage("Successfully booked " + booked.showComponent());
            }catch(RemoteException e){
                manageDisconnection(client);
            }
        } catch(IllegalStateException | IllegalCallerException | NullPointerException e){
            try{
                client.receiveError(e.getMessage());
            }catch(RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void chooseCabine(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(Cabine.class, new Point(x, y))){
            try{
                controller.chooseCabine(player, (Cabine) ship.getComponent(x, y));
            }catch (IllegalStateException | IllegalArgumentException e){
                try{
                    client.receiveError(e.getMessage());
                }catch(RemoteException e1){
                    manageDisconnection(client);
                }
            }
        }
        else try{
            client.receiveError("You must select a cabin!");
        }catch(RemoteException e){
            manageDisconnection(client);
        }
    }

    public void chooseDoubleEngine(String nickname, int x, int y, int r, int c) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))){
            if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                try{
                    controller.chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    try{
                        client.receiveMessage("Correctly selected!");
                    }catch(RemoteException e1){
                        manageDisconnection(client);
                    }
                }catch (IllegalStateException | IllegalArgumentException e){
                    try{
                        client.receiveError(e.getMessage());
                    }catch(RemoteException e1){
                        manageDisconnection(client);
                    }
                }
            } else try{
                client.receiveError("You must select a Battery Component!");
            }catch(RemoteException e){
                manageDisconnection(client);
            }
        } else try{
            client.receiveError("You must select a Double Engine!");
        }catch(RemoteException e){
            manageDisconnection(client);
        }
    }

    public void choosePlanet(String nickname, int indexOfPlanet) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.choosePlanet(player, indexOfPlanet);
            try{
                client.receiveMessage("Landing on planet " + indexOfPlanet);
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        } catch (IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void declareDoubleCannon(String nickname, int x, int y){
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
            try{controller.declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y));
            } catch(IllegalCallerException e){
                try{
                    client.receiveError(e.getMessage());
                }catch (RemoteException e1){
                    manageDisconnection(client);
                }
            }
        }
        else try{
            client.receiveError("You must select a Double Cannon!");
        }catch (RemoteException e){
            manageDisconnection(client);
        }
    }

    public void declareDoubleCannon2(String nickname, int x, int y, int r, int c) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
            if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                try{
                    controller.declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    try{
                        client.receiveMessage("Correctly declared!");
                    } catch (RemoteException e) {
                        manageDisconnection(client);
                    }
                }catch (IllegalStateException | IllegalArgumentException e){
                    try{
                        client.receiveError(e.getMessage());
                    }catch (RemoteException e1){
                        manageDisconnection(client);
                    }
                }
            } else try{
                client.receiveError("You must select a Battery Component!");
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        } else try{
            client.receiveError("You must select a Double Cannon!");
        } catch (RemoteException e) {
            manageDisconnection(client);
        }
    }

    public void deselectDoubleCannon(String nickname, int x, int y, int r, int c){
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
            if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                try{
                    controller.declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    try{
                        client.receiveMessage("Correctly deselected!");
                    }catch (RemoteException e){
                        manageDisconnection(client);
                    }
                }catch (IllegalStateException | IllegalArgumentException e){
                    try{
                        client.receiveError(e.getMessage());
                    }catch (RemoteException e1){
                        manageDisconnection(client);
                    }
                }
            } else try{
                client.receiveError("You must select a Battery Component!");
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        } else try{
            client.receiveError("You must select a Double Cannon!");
        }catch (RemoteException e){
            manageDisconnection(client);
        }
    }

    public void deselectDoubleEngine(String nickname, int x, int y, int r, int c) {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))){
            if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                try{
                    controller.chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    try{
                        client.receiveMessage("Correctly deselected!");
                    }catch (RemoteException e){
                        manageDisconnection(client);
                    }
                }catch (IllegalStateException | IllegalArgumentException e){
                    try{
                        client.receiveError(e.getMessage());
                    }catch (RemoteException e1){
                        manageDisconnection(client);
                    }
                }
            } else try{
                client.receiveError("You must select a Battery Component!");
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        } else try{
            client.receiveError("You must select a Double Engine!");
        }catch (RemoteException e){
            manageDisconnection(client);
        }
    }

    public void drawCard(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            AdventureCard card = controller.drawCard(player);
            synchronized (clients){
                for(var c : clients){
                    try{
                        c.receiveMessage(nickname + " has drawn " + card.showCard());
                    }catch(RemoteException e){
                        manageDisconnection(c);
                    }
                    try{
                        c.receiveMessage(card.showInfo());
                    }catch(RemoteException e){
                        manageDisconnection(c);
                    }
                }
            }
        } catch (IllegalStateException | NullPointerException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void getGameState(String nickname) {
        VirtualView client = clientMap.get(nickname);
        GameState state = game.getCurrState();
        try{
            client.receiveMessage("Current state: " + state.stateToString());
        }catch(RemoteException e){
            manageDisconnection(client);
        }
    }

    public void leaveComponent(String nickname){
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.leaveComponent(player);
            try{
                client.receiveMessage("You left the component!");
            }catch (RemoteException e){
                manageDisconnection(client);
            }

            String uncoveredComponentsInfo = controller.showUncoveredComponent(player);
            for(String clientNickname : monitoringUncoveredComponents.keySet()) {
                VirtualView monitoringClient = clientMap.get(clientNickname);
                try{
                    monitoringClient.receiveMessage("Uncovered components updated:");
                }catch (RemoteException e){
                    manageDisconnection(monitoringClient);
                }
                try{
                    monitoringClient.receiveMessage(uncoveredComponentsInfo);
                }catch (RemoteException e){
                    manageDisconnection(monitoringClient);
                }
            }
        } catch(IllegalStateException | NullPointerException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void pass(String nickname) {
        VirtualView client = clientMap.get(nickname);
        try{
            Player player = playerMap.get(nickname);
            controller.pass(player);
        } catch (IllegalStateException | IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void pickDeck(String nickname, int deckIndex){
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            List<AdventureCard> smallDeck = controller.pickDeck(player, deckIndex);
            for(AdventureCard ac : smallDeck){
                try{
                    client.receiveMessage(ac.showCard());
                }catch (RemoteException e){
                    manageDisconnection(client);
                }
            }
        } catch (IllegalArgumentException | IllegalStateException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void putComponent(String nickname, int row, int col) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.putComponent(player, row, col);
            try{
                client.receiveMessage("Successfully added!");
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        } catch (NullPointerException | IllegalArgumentException | IllegalStateException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void ready(String nickname){
        VirtualView client = clientMap.get(nickname);
        try{
            Player player = playerMap.get(nickname);
            controller.ready(player);
        } catch (IllegalStateException | IllegalArgumentException e){
            try{
                client.receiveError("You can't declare ready in this state!");
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void removeBattery(String nickname, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if(ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))){
            try{
                controller.removeBattery(player, (BatteryComponent) ship.getComponent(x, y));
            }catch (IllegalStateException | IllegalArgumentException e){
                try{
                    client.receiveError(e.getMessage());
                }catch (RemoteException e1){
                    manageDisconnection(client);
                }
            }
        }
        else try{
            client.receiveError("You must select a Battery Component!");
        }catch (RemoteException e){
            manageDisconnection(client);
        }
    }

    public void removeCargo(String nickname, String color, int x, int y) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if(ship.isCorrectComponent(CargoHold.class, new Point(x, y))){
            try{
                Color c = stringToColor(color);
                controller.removeCargo(player, c, (CargoHold) ship.getComponent(x, y));
            }catch (IllegalStateException | IllegalArgumentException e){
                try{
                    client.receiveError(e.getMessage());
                }catch (RemoteException e1){
                    manageDisconnection(client);
                }
            }
        }
        else try{
            client.receiveError("You must select a Cargo Hold!");
        }catch (RemoteException e){
            manageDisconnection(client);
        }
    }

    public void shiftComponent(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.shiftClockWise90(player);
            try{
                client.receiveMessage("Successfully shifted!");
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        } catch(NullPointerException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public synchronized void startGame(String nickname) {
        VirtualView client = clientMap.get(nickname);
        if(nickname.equals(nicknames.getFirst())){
            try {
                if (clients.size() != game.getNumPlayers()) {
                    try{
                        client.receiveMessage("Waiting for " + (game.getNumPlayers() - clients.size()) + " players before the game can start.");
                    }catch (RemoteException e){
                        manageDisconnection(client);
                    }
                    return;
                }

                if (playerMap.size() != game.getNumPlayers()) {
                    try{
                        client.receiveMessage("Waiting for all players to choose their color before the game can start.");
                    }catch (RemoteException e){
                        manageDisconnection(client);
                    }
                    return;
                }

                for (String playerName : nicknames) {
                    if (playerMap.get(playerName) == null || playerMap.get(playerName).getColor() == null) {
                        try{
                            client.receiveMessage("Waiting for player " + playerName + " to choose a color before the game can start.");
                        }catch (RemoteException e){
                            manageDisconnection(client);
                        }
                        return;
                    }
                }

                game.start();
                for(VirtualView c : clients)
                    c.receiveMessage(nicknames.getFirst() + " started the Game!");
            } catch (IllegalStateException e){
                try{
                    client.receiveError(e.getMessage());
                }catch (RemoteException e1){
                    manageDisconnection(client);
                }
            } catch (IOException | ParseException e) {
                throw new RuntimeException(e);
            }
        }
        else try{
            client.receiveError("Only " + nicknames.getFirst() + " can start the game!");
        }catch(RemoteException e){
            manageDisconnection(client);
        }
    }

    public void takeComponent(String nickname){
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.takeComponent(player);
            try{
                client.receiveMessage("You picked a:\n" + player.getShip().getTookComponent().showComponent());
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        } catch(IllegalStateException | NullPointerException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void takeBookedComponent(String nickname, int index) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.takeBookedComponent(player, index);
            try{
                client.receiveMessage("You took a " + player.getShip().getTookComponent().showComponent() + " from your booked components!");
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        } catch(IndexOutOfBoundsException | NullPointerException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void throwDices(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.throwDices(player);
            for(VirtualView c : clients){
                try{
                    c.receiveMessage(nickname + " is throwing dices...");
                }catch (RemoteException e){
                    manageDisconnection(c);
                }
            }
        }catch(IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void printShip(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try {
            try {
                try {
                    // Usa la ShipTUIView per il player
                    ShipTUIView playerView = new ShipTUIView(player.getShip());
                    String shipStr = playerView.renderShip();
                    String recapStr = player.recap();

                    String uncoveredStr = controller.showUncoveredComponent(player);
                    boolean hasUncovered = uncoveredStr != null && !uncoveredStr.isBlank();

                    // Divido in linee
                    String[] shipLines = shipStr.split("\n");
                    String[] recapLines = recapStr.split("\n");
                    String[] uncoveredLines = hasUncovered ? uncoveredStr.split("\n") : new String[0];

                    // Calcolo misure
                    int maxLines = Math.max(shipLines.length, Math.max(recapLines.length, uncoveredLines.length));
                    int shipWidth = shipLines[0].length();
                    int recapWidth = recapLines[0].length();
                    int uncoveredWidth = hasUncovered && uncoveredLines.length > 0 ? uncoveredLines[0].length() : 0;

                    StringBuilder combined = new StringBuilder();

                    for (int i = 0; i < maxLines; i++) {
                        combined.append(i < shipLines.length ? shipLines[i] : " ".repeat(shipWidth)).append("    ");
                        combined.append(i < recapLines.length ? recapLines[i] : " ".repeat(recapWidth));
                        if (hasUncovered) {
                            combined.append("    ");
                            combined.append(i < uncoveredLines.length ? uncoveredLines[i] : " ".repeat(uncoveredWidth));
                        }
                        combined.append("\n");
                    }

                    combined.append("\n");

                    // Navi nemiche
                    List<String[]> enemyShips = new ArrayList<>();
                    List<String> enemyNames = new ArrayList<>();
                    int maxEnemyLines = 0;
                    int enemyWidth = 0;

                    for (String key : playerMap.keySet()) {
                        if (!key.equals(nickname)) {
                            Player enemyPlayer = playerMap.get(key);
                            ShipTUIView enemyView = new ShipTUIView(enemyPlayer.getShip());
                            String[] lines = enemyView.renderEnemyShip().split("\n");
                            enemyShips.add(lines);
                            enemyNames.add(key);
                            for (String l : lines) enemyWidth = Math.max(enemyWidth, l.length());
                            maxEnemyLines = Math.max(maxEnemyLines, lines.length);
                        }
                    }

                    if (!enemyShips.isEmpty()) {
                        // Nomi sopra le navi nemiche
                        for (String name : enemyNames) {
                            combined.append(name);
                            int padding = enemyWidth - name.length();
                            combined.append(" ".repeat(padding + 4));
                        }
                        combined.append("\n");

                        // Riga per riga
                        for (int line = 0; line < maxEnemyLines; line++) {
                            for (int s = 0; s < enemyShips.size(); s++) {
                                String[] ship = enemyShips.get(s);
                                combined.append(line < ship.length ? ship[line] : " ".repeat(enemyWidth));
                                if (s < enemyShips.size() - 1) combined.append("    ");
                            }
                            combined.append("\n");
                        }
                    }

                    client.receiveMessage(combined.toString());

                } catch (IllegalArgumentException e) {
                    client.receiveError(e.getMessage());
                }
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

    public void getShipLegend(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            try{
                client.receiveMessage(new ShipTUIView(player.getShip()).renderLegend());
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        }catch(IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void printBookedComponent(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            try{
                client.receiveMessage(controller.printBookedComponent(player));
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        }catch(IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void printTookComponent(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            try{
                client.receiveMessage(controller.printTookComponent(player));
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        }catch(IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void showUncoveredComponent(String nickname) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            monitoringUncoveredComponents.put(nickname, true);

            String uncoveredComponentsInfo = controller.showUncoveredComponent(player);
            try{
                client.receiveMessage("Uncovered Components:");
            }catch (RemoteException e){
                manageDisconnection(client);
            }
            try{
                client.receiveMessage(uncoveredComponentsInfo);
            }catch (RemoteException e){
                manageDisconnection(client);
            }
            try{
                client.receiveMessage("Monitoring is active. You will receive automatic updates until the next command.");
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        }catch(IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }

    public void takeUncoveredComponent(String nickname, int index) {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            try{
                client.receiveMessage(controller.takeUncoveredComponent(player, index));
            }catch (RemoteException e){
                manageDisconnection(client);
            }
        }catch(IllegalArgumentException e){
            try{
                client.receiveError(e.getMessage());
            }catch (RemoteException e1){
                manageDisconnection(client);
            }
        }
    }



}

