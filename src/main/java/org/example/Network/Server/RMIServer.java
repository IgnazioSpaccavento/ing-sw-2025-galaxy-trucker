package org.example.Network.Server;

import java.awt.Color;
import static java.awt.Color.blue;
import static java.awt.Color.green;
import static java.awt.Color.red;
import static java.awt.Color.yellow;
import java.awt.Point;
import java.io.IOException;
import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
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
import org.json.simple.parser.ParseException;

public class RMIServer implements VirtualServer {
    int serverCapacity = 1;
    int currentlyConnected = 0;
    //Model & Controller:
    private Game game;
    private GameController controller;

    // Data Structures:
    Map<String, Player> playerMap;
    Map<String, VirtualView> clientMap;
    private List<VirtualView> clients;
    private List<String> disconnectedClientsNickname;
    private Map<String, Player> disconnectedPlayers;
    private Map<String, String> disconnectedPlayerColor;
    private List<String> nicknames;
    private LinkedList<String> chat;
    private Queue<ClientRequest> requestQueue;
    private Map<String, Boolean> monitoringUncoveredComponents;

    public static void main(String[] args){
        try{
            startServer();
        } catch (AlreadyBoundException | IOException e){
            e.printStackTrace();
        }
    }

    public static void startServer() throws IOException, AlreadyBoundException {
        String myIP = "172.24.246.82"; // <--- IP ZeroTier del server
        int PORT = 1099;

        // Imposta la proprietà di sistema per l'hostname RMI
        System.setProperty("java.rmi.server.hostname", myIP);
        System.out.println("Server IP impostato a: " + myIP);
        
        // Disabilita l'uso esclusivo del codebase locale
        System.setProperty("java.rmi.server.useCodebaseOnly", "false");
        
        VirtualServer stub = null;
        RMIServer obj = new RMIServer();

        obj.createLists();

        try {
            // Esporta l'oggetto remoto con una porta specifica
            stub = (VirtualServer) UnicastRemoteObject.exportObject(obj, PORT);
            System.out.println("Oggetto server esportato sulla porta: " + PORT);
        } catch (RemoteException e){
            System.err.println("Errore durante l'esportazione dell'oggetto remoto:");
            e.printStackTrace();
        }

        Registry registry = null;
        try {
            registry = LocateRegistry.createRegistry(PORT);
            System.out.println("Registry RMI creato sulla porta: " + PORT);
        } catch (RemoteException e){
            System.err.println("Errore durante la creazione del registry:");
            e.printStackTrace();
        }

        try {
            registry.bind("GameServer", stub);
            System.out.println("✅ Server RMI ready on " + myIP + ":" + PORT);
        } catch (RemoteException e){
            System.err.println("Errore durante il binding dell'oggetto remoto:");
            e.printStackTrace();
        }
    }


    private void createLists(){
        requestQueue = new LinkedList<>();
        clients = new ArrayList<>();
        disconnectedClientsNickname = new ArrayList<>();
        disconnectedPlayers = new HashMap<>();
        disconnectedPlayerColor = new HashMap<>();
        nicknames = new ArrayList<>();
        playerMap = new HashMap<>();
        clientMap = new HashMap<>();
        chat = new LinkedList<>();
        monitoringUncoveredComponents = new HashMap<>();

        // thread for clients' requests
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
                        manageRequest(request);
                    } catch (RemoteException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }).start();

        // in order to check the presence of clients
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
                            iterator.remove();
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

    private synchronized void manageDisconnection(VirtualView client) {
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

    private void initGame() throws RemoteException {
        System.out.println("New instance of Game created!");
        game = new Game();
        controller = new GameController(game);
    }

    @Override
    public void connect(VirtualView client) throws RemoteException, IllegalAccessException {
        if(currentlyConnected >= serverCapacity)
            throw new IllegalAccessException("Server full");
        currentlyConnected++;

        client.receiveMessage("Welcome to Galaxy Trucker!");
        String nickname;
        do {
            client.receiveMessage("> Select a nickname: ");
            nickname = client.selectNickname();
            synchronized (nicknames){
                if (disconnectedClientsNickname.contains(nickname)) {
                    Player player = disconnectedPlayers.get(nickname);
                    String sColor = disconnectedPlayerColor.get(nickname);

                    client.receiveMessage("> We've missed you " + nickname + "!");
                    client.associatePlayer(nickname, sColor, game.getLevel());
                    game.reconnectPlayer(player);

                    clientMap.put(nickname, client);
                    playerMap.put(nickname, player);
                    nicknames.add(nickname);
                    clients.add(client);

                    disconnectedClientsNickname.remove(nickname);
                    disconnectedPlayers.remove(nickname);
                    disconnectedPlayerColor.remove(nickname);
                    return;
                }

                else if(nicknames.contains(nickname)) {
                    client.receiveMessage("> Nickname already taken and active.");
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
                game.setLevel(client.selectLevel());
                serverCapacity = client.selectPlayersNumber();
                game.setNumPlayers(serverCapacity);
                client.receiveMessage("> Set the number of players: " + serverCapacity);
            }
            clients.add(client);

            synchronized (clientMap) {
                clientMap.put(nickname, client);
            }

            client.receiveMessage("> Connected!");
        }

        synchronized (clients){
            for(var c : clients)
                c.receiveMessage(nickname + " joined the Game!");
        }

        String colorChoice;
        Color pColor;

        synchronized (playerMap) {
            List<String> availableColors = getAvailableColorCodes();

            colorChoice = client.selectColor(availableColors);
            pColor = stringToColor(colorChoice);

            Player associatedPlayer = new Player(nickname, pColor, game.getLevel());
            playerMap.put(nickname, associatedPlayer);
            game.setNewPlayer(associatedPlayer);
        }

        try{
            String color = colorToString(pColor);
            client.associatePlayer(nickname, color, game.getLevel());
        } catch(IllegalArgumentException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public Game getGame(){return game;}

    @Override
    public void chat(String nickname, String message) throws RemoteException {
        String toAdd = nickname + ": " + message;
        synchronized (chat){
            if(chat.size() >= 5){
                chat.removeFirst();
            }
            chat.addLast(toAdd);
            synchronized (clients){
                for(VirtualView c : clients){
                    c.receiveMessage("______________");
                    c.receiveMessage("Chat:");
                    for(int i = 0; i < chat.size(); i++)
                        c.receiveMessage(chat.get(i));
                    c.receiveMessage("______________");
                }
            }
        }
    }

    @Override
    public void createNewRequest(ClientRequest request) throws RemoteException{
        synchronized (requestQueue){
            requestQueue.add(request);
            requestQueue.notifyAll();
        }
    }

    @Override
    public void getHelp(String nickname) throws RemoteException {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        GameState currentState = game.getCurrState();

        String helpText = currentState.getAvailableCommands();

        client.receiveMessage("Avaiable Commands: ");
        client.receiveMessage(helpText);
    }


    // Card Actions:

    @Override
    public void activate(String nickname, int x, int y) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if(ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))){
            try{
                controller.activate(player, (BatteryComponent) ship.getComponent(x, y));
                client.receiveMessage("Activated battery component in [" + x + ", " + y + "]!");
            }catch (IllegalStateException | IllegalArgumentException e){
                client.receiveError(e.getMessage());
            }
        }
    }

    @Override
    public void addCargo(String nickname, String color, int x, int y) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        Color c = stringToColor(color);
        Point p = new Point(x, y);
        if(ship.isCorrectComponent(CargoHold.class, p)){
            try{
                controller.addCargo(player, c, (CargoHold) ship.getComponent(x, y));
                client.receiveMessage("Added " + colorToString(c) + " cargo!");
            } catch(IllegalStateException | IllegalArgumentException e){
                client.receiveError(e.getMessage());
            }
        }
        else client.receiveError("You have to choose a Cargo Hold!");
    }

    @Override
    public void addBattery(String nickname, int x, int y) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        Ship ship = player.getShip();
        if(ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))){
            try{
                controller.addBattery(player, (BatteryComponent) ship.getComponent(x, y));
                client.receiveMessage("You correctly added a battery|");
            }catch(IllegalStateException | IllegalArgumentException e){
                client.receiveError(e.getMessage());
            }
        }
        else client.receiveError("You must select a battery component!");
    }


    @Override
    public void bookComponent(String nickname) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.bookComponent(player);
            Component booked = player.getShip().getBookedComponents().getLast();
            client.receiveMessage("Successfully booked " + booked.showComponent());
        } catch(IllegalCallerException | NullPointerException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void chooseCabine(String nickname, int x, int y) throws RemoteException {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(Cabine.class, new Point(x, y))){
            try{
                controller.chooseCabine(player, (Cabine) ship.getComponent(x, y));
            }catch (IllegalStateException | IllegalArgumentException e){
                client.receiveError(e.getMessage());
            }
        }
        else client.receiveError("You must select a cabin!");
    }

    @Override
    public void chooseDoubleEngine(String nickname, int x, int y, int r, int c) throws RemoteException {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))){
            if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                try{
                    controller.chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    client.receiveMessage("Correctly selected!");
                }catch (IllegalStateException | IllegalArgumentException e){
                    client.receiveError(e.getMessage());
                }
            } else client.receiveError("You must select a Battery Component!");
        } else client.receiveError("You must select a Double Engine!");
    }

   @Override
   public void choosePlanet(String nickname, int indexOfPlanet) throws RemoteException{
       Player player = playerMap.get(nickname);
       Ship ship = player.getShip();
       VirtualView client = clientMap.get(nickname);
       try{
           controller.choosePlanet(player, indexOfPlanet);
           client.receiveMessage("Landing on planet " + indexOfPlanet);
       } catch (IllegalArgumentException e){
           client.receiveError(e.getMessage());
       }
   }

    @Override
    public void declareDoubleCannon(String nickname, int x, int y) throws RemoteException{
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
            try{controller.declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y));
            } catch(IllegalCallerException e){
                client.receiveError(e.getMessage());
            }
        }
        else client.receiveError("You must select a Double Cannon!");
    }

    @Override
    public void declareDoubleCannon2(String nickname, int x, int y, int r, int c) throws RemoteException {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
            if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                try{
                    controller.declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    client.receiveMessage("Correctly declared!");
                }catch (IllegalStateException | IllegalArgumentException e){
                    client.receiveError(e.getMessage());
                }
            } else client.receiveError("You must select a Battery Component!");
        } else client.receiveError("You must select a Double Cannon!");
    }

    @Override
    public void deselectDoubleCannon(String nickname, int x, int y, int r, int c) throws RemoteException {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
            if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                try{
                    controller.declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    client.receiveMessage("Correctly deselected!");
                }catch (IllegalStateException | IllegalArgumentException e){
                    client.receiveError(e.getMessage());
                }
            } else client.receiveError("You must select a Battery Component!");
        } else client.receiveError("You must select a Double Cannon!");
    }

    @Override
    public void deselectDoubleEngine(String nickname, int x, int y, int r, int c) throws RemoteException {
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        VirtualView client = clientMap.get(nickname);
        if(ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))){
            if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                try{
                    controller.chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                    client.receiveMessage("Correctly deselected!");
                }catch (IllegalStateException | IllegalArgumentException e){
                    client.receiveError(e.getMessage());
                }
            } else client.receiveError("You must select a Battery Component!");
        } else client.receiveError("You must select a Double Engine!");
    }

    @Override
    public void drawCard(String nickname) throws RemoteException {
        try{
            Player player = playerMap.get(nickname);
            AdventureCard card = controller.drawCard(player);
            synchronized (clients){
                for(var c : clients){
                    c.receiveMessage(nickname + " has drawn " + card.showCard());
                    c.receiveMessage(card.showInfo());
                }
            }
        } catch (IllegalStateException | NullPointerException e){
            clientMap.get(nickname).receiveError(e.getMessage());
        }
    }

    @Override
    public void getGameState(String nickname) throws RemoteException {
        GameState state = game.getCurrState();
        clientMap.get(nickname).receiveMessage("Current state: " + state.stateToString());
    }

    @Override
    public void leaveComponent(String nickname) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.leaveComponent(player);
            client.receiveMessage("You left the component!");
            
            String uncoveredComponentsInfo = controller.showUncoveredComponent(player);
            for(String clientNickname : monitoringUncoveredComponents.keySet()) {
                VirtualView monitoringClient = clientMap.get(clientNickname);
                monitoringClient.receiveMessage("Uncovered components updated:");
                monitoringClient.receiveMessage(uncoveredComponentsInfo);
            }
        } catch(IllegalStateException | NullPointerException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void pass(String nickname) throws RemoteException{
        try{
            Player player = playerMap.get(nickname);
            controller.pass(player);
        } catch (IllegalStateException | IllegalArgumentException e){
            clientMap.get(nickname).receiveError(e.getMessage());
        }
    }

    @Override
    public void pickDeck(String nickname, int deckIndex) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            List<AdventureCard> smallDeck = controller.pickDeck(player, deckIndex);
            for(AdventureCard ac : smallDeck){
                client.receiveMessage(ac.showCard());
            }
        } catch (IllegalArgumentException | IllegalStateException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void putComponent(String nickname, int row, int col) throws RemoteException {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.putComponent(player, row, col);
            client.receiveMessage("Successfully added!");
        } catch (NullPointerException | IllegalArgumentException | IllegalStateException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void ready(String nickname) throws RemoteException{
        try{
            Player player = playerMap.get(nickname);
            controller.ready(player);
        } catch (IllegalStateException | IllegalArgumentException e){
            clientMap.get(nickname).receiveError("You can't declare ready in this state!");
        }
    }

    @Override
    public void removeBattery(String nickname, int x, int y) throws RemoteException{
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        if(ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))){
            try{
                controller.removeBattery(player, (BatteryComponent) ship.getComponent(x, y));
            }catch (IllegalStateException | IllegalArgumentException e){
                clientMap.get(nickname).receiveError(e.getMessage());
            }
        }
        else clientMap.get(nickname).receiveError("You must select a Battery Component!");
    }

    @Override
    public void removeCargo(String nickname, String color, int x, int y) throws RemoteException{
        Player player = playerMap.get(nickname);
        Ship ship = player.getShip();
        if(ship.isCorrectComponent(CargoHold.class, new Point(x, y))){
            try{
                Color c = stringToColor(color);
                controller.removeCargo(player, c, (CargoHold) ship.getComponent(x, y));
            }catch (IllegalStateException | IllegalArgumentException e){
                clientMap.get(nickname).receiveError(e.getMessage());
            }
        }
        else clientMap.get(nickname).receiveError("You must select a Cargo Hold!");
    }

    @Override
    public void shiftComponent(String nickname) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.shiftClockWise90(player);
            client.receiveMessage("Successfully shifted!");
        } catch(NullPointerException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public synchronized void startGame(String nickname) throws RemoteException {
        if(nickname.equals(nicknames.getFirst())){
            try{
                if (clients.size() != game.getNumPlayers()) {
                    clientMap.get(nickname).receiveMessage("Waiting for " + (game.getNumPlayers() - clients.size()) + " players before the game can start.");
                    return;
                }

                if (playerMap.size() != game.getNumPlayers()) {
                    clientMap.get(nickname).receiveMessage("Waiting for all players to choose their color before the game can start.");
                    return;
                }
                
                for (String playerName : nicknames) {
                    if (playerMap.get(playerName) == null || playerMap.get(playerName).getColor() == null) {
                        clientMap.get(nickname).receiveMessage("Waiting for player " + playerName + " to choose a color before the game can start.");
                        return;
                    }
                }

                game.start();
                for(VirtualView c : clients)
                    c.receiveMessage(nicknames.getFirst() + " started the Game!");
            } catch (IllegalStateException e){
                clientMap.get(nickname).receiveError(e.getMessage());
            } catch (IOException | ParseException e) {
                throw new RuntimeException(e);
            }
        }
        else clientMap.get(nickname).receiveError("Only " + nicknames.getFirst() + " can start the game!");
    }

    @Override
    public void takeComponent(String nickname) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.takeComponent(player);
            client.receiveMessage("Your hand:\n" + player.getShip().getTookComponent().showComponent());
        } catch(IllegalStateException | NullPointerException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void takeBookedComponent(String nickname, int index) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.takeBookedComponent(player, index);
            client.receiveMessage("You took a " + player.getShip().getTookComponent().showComponent() + " from your booked components!");
        } catch(IndexOutOfBoundsException | NullPointerException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void throwDices(String nickname) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);
        try{
            controller.throwDices(player);
            for(VirtualView c : clients)
                c.receiveMessage(nickname + " is throwing dices...");
        }catch(IllegalArgumentException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void printShip(String nickname) throws RemoteException {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try {
            // Ottieni nave+recap come righe
            String[] mainBlock = player.printShipWithRecap().split("\n");

            // Ottieni le navi degli altri giocatori come blocchi di righe
            List<String[]> enemyShips = new ArrayList<>();
            List<String> enemyNames = new ArrayList<>();
            int maxEnemyRows = 0;
            int maxEnemyWidth = 0;
            for (Map.Entry<String, Player> entry : playerMap.entrySet()) {
                if (!entry.getKey().equals(nickname)) {
                    String enemyName = entry.getKey() + "'s ship";
                    String[] enemyRowsRaw = entry.getValue().getShip().printEnemyShip().split("\n");
                    int enemyWidth = enemyName.length();
                    for (String s : enemyRowsRaw) enemyWidth = Math.max(enemyWidth, s.length());
                    for (int i = 0; i < enemyRowsRaw.length; i++) {
                        if (enemyRowsRaw[i].length() < enemyWidth) {
                            enemyRowsRaw[i] = enemyRowsRaw[i] + " ".repeat(enemyWidth - enemyRowsRaw[i].length());
                        }
                    }
                    int totalPad = Math.max(0, enemyWidth - enemyName.length());
                    int leftPad = totalPad / 2;
                    int rightPad = totalPad - leftPad;
                    String nameRow = " ".repeat(leftPad) + enemyName + " ".repeat(rightPad);
                    String[] enemyBlock = new String[enemyRowsRaw.length + 1];
                    enemyBlock[0] = nameRow;
                    for (int i = 0; i < enemyRowsRaw.length; i++) {
                        enemyBlock[i + 1] = enemyRowsRaw[i];
                    }
                    enemyShips.add(enemyBlock);
                    enemyNames.add(enemyName);
                    maxEnemyRows = Math.max(maxEnemyRows, enemyBlock.length);
                    maxEnemyWidth = Math.max(maxEnemyWidth, enemyWidth);
                }
            }

            int maxRows = Math.max(mainBlock.length, maxEnemyRows);
            int spaceBetween = 6;

            // Stampa tutto allineato orizzontalmente
            StringBuilder result = new StringBuilder();
            for (int row = 0; row < maxRows; row++) {
                String mainLine = (row < mainBlock.length) ? mainBlock[row] : "";
                result.append(mainLine);
                if (!enemyShips.isEmpty()) result.append(" ".repeat(spaceBetween));
                for (int e = 0; e < enemyShips.size(); e++) {
                    String[] enemyBlock = enemyShips.get(e);
                    String enemyLine = (row < enemyBlock.length) ? enemyBlock[row] : " ".repeat(maxEnemyWidth);
                    result.append(enemyLine);
                    if (e < enemyShips.size() - 1) result.append(" ".repeat(spaceBetween));
                }
                result.append("\n");
            }

            // Calcola la posizione orizzontale della legenda (a destra della nave)
            int maxLenShip = 0;
            for (String l : mainBlock) {
                if (l.length() > maxLenShip) maxLenShip = l.length();
            }
            int padding = 6;
            int recapPosition = maxLenShip + padding;

            // Trova la larghezza massima della recap per l'allineamento
            String[] recapLines = player.recap().split("\n");
            int recapWidth = 0;
            for (String l : recapLines) {
                if (l.length() > recapWidth) recapWidth = l.length();
            }

            // Aggiungi il TookComponent sotto la recap, allineato a destra
            result.append(" ".repeat(recapPosition));
            result.append("Took Component:\n");
            String tookComponent = controller.printTookComponent(player);
            for (String line : tookComponent.split("\n")) {
                result.append(" ".repeat(recapPosition));
                result.append(line);
                result.append("\n");
            }

            // Stampa gli uncovered component sotto la nave principale
            String uncovered = controller.showUncoveredComponent(player);
            if (uncovered != null && !uncovered.isBlank()) {
                result.append("\nUncovered Components:\n");
                result.append(uncovered);
            }

            client.receiveMessage(result.toString());
        } catch (IllegalArgumentException e) {
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void getShipLegend(String nickname) throws RemoteException{
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            client.receiveMessage(controller.printShipLegend(player));
        }catch(IllegalArgumentException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void printBookedComponent(String nickname) throws RemoteException {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            client.receiveMessage(controller.printBookedComponent(player));
        }catch(IllegalArgumentException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void printTookComponent(String nickname) throws RemoteException {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            client.receiveMessage(controller.printTookComponent(player));
        }catch(IllegalArgumentException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void showUncoveredComponent(String nickname) throws RemoteException {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            monitoringUncoveredComponents.put(nickname, true);
            
            String uncoveredComponentsInfo = controller.showUncoveredComponent(player);
            client.receiveMessage("Uncovered Components:");
            client.receiveMessage(uncoveredComponentsInfo);
            client.receiveMessage("Monitoring is active. You will receive automatic updates until the next command.");
        }catch(IllegalArgumentException e){
            client.receiveError(e.getMessage());
        }
    }

    @Override
    public void takeUncoveredComponent(String nickname, int index) throws RemoteException {
        Player player = playerMap.get(nickname);
        VirtualView client = clientMap.get(nickname);

        try{
            client.receiveMessage(controller.takeUncoveredComponent(player, index));
        }catch(IllegalArgumentException e){
            client.receiveError(e.getMessage());
        }
    }
}
