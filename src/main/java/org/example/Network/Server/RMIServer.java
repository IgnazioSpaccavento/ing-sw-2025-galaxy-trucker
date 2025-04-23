package org.example.Network.Server;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.GameState;
import org.example.Network.Client.VirtualView;
//import org.example.Network.Lobby.Lobby;
//import org.example.Network.Lobby.RemoteLobby;
import org.example.Player;

import java.awt.*;
import java.rmi.AlreadyBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.List;

public class RMIServer implements VirtualServer {
    static int PORT = 1352;

    //Model + Controller:
    private Game game;
    private GameController controller;

    // Data Structures:
    private Map<String, Player> playerMap;
    private Map<String, VirtualView> clientMap;
    private List<VirtualView> clients;
    private List<String> nicknames;
    private LinkedList<String> chat;
    private Queue<ClientRequest> requestQueue;

    public static void main(String[] args){
        try{
            startServer();
        } catch (RemoteException | AlreadyBoundException e){
            e.printStackTrace();
        }
    }

    public static void startServer() throws RemoteException, AlreadyBoundException {
        VirtualServer stub = null;
        RMIServer obj = new RMIServer();
        obj.createLists();
        try {
            stub = (VirtualServer) UnicastRemoteObject.exportObject(obj, PORT);
        } catch (RemoteException e){
            e.printStackTrace();
        }

        Registry registry = null;
        try {
            registry = LocateRegistry.createRegistry(PORT);
        } catch (RemoteException e){
            e.printStackTrace();
        }
        try{
            System.setProperty("java.rmi.server.hostname", "localhost");
            registry.bind("GameServer", stub);
        } catch (RemoteException e){
            e.printStackTrace();
        }

        System.out.println("Server ready!");
    }

    private void createLists(){
        clients = new ArrayList<>();
        nicknames = new ArrayList<>();
        playerMap = new HashMap<>();
        chat = new LinkedList<>();
        clientMap = new HashMap();
        requestQueue = new LinkedList<>();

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
    }

    public void manageRequest(ClientRequest request) throws RemoteException {
        String req = request.getRequest();
        String cli = request.getApplicant();

        switch (req){
            case "state":
                getGameState(cli);
                break;
            case "start game":
                startGame(cli);
                break;
            case "draw card":
                drawCard(cli);
                break;
            case "ready":
                ready(cli);
                break;
        }
    }

    private String colorToString(Color color){
        if (color.equals(Color.red)) return "red";
        else if (color.equals(Color.green)) return "green";
        else if (color.equals(Color.blue)) return "blue";
        else if (color.equals(Color.yellow)) return "yellow";

        return "Error";
    }

    @Override
    public Game getGame(){return game;}

    @Override
    public void createNewRequest(ClientRequest request) throws RemoteException{
        synchronized (requestQueue){
            requestQueue.add(request);
            requestQueue.notifyAll();
        }
    }

    @Override
    public void ready(String nickname) throws RemoteException{
        try{
            Player player = playerMap.get(nickname);
            controller.ready(player);
        } catch (IllegalStateException e){
            clientMap.get(nickname).receiveError("Non puoi dichiararti pronto in questo stato!");
        }
    }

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
    public void getGameState(String nickname) throws RemoteException {
        GameState state = game.getCurrState();
        clientMap.get(nickname).receiveMessage("> Current state: " + state.stateToString());
    }

    @Override
    public synchronized void startGame(String nickname) throws RemoteException {
        if(nickname.equals(nicknames.getFirst())){
            try{
                game.start();
                for(VirtualView c : clients)
                    c.receiveMessage(nicknames.getFirst() + " started the Game!");
            } catch (IllegalStateException e){
                clientMap.get(nickname).receiveError(e.getMessage());
            }
        }
        else clientMap.get(nickname).receiveError("Only " + nicknames.getFirst() + " can start the game!");
    }

    @Override
    public void initGame() throws RemoteException {
        System.out.println("New instance of Game created!");
        game = new Game();
        controller = new GameController(game);
    }

    @Override
    public void connect(VirtualView client) throws RemoteException, IllegalAccessException {
        client.receiveMessage("Welcome to Galaxy Trucker!");
        String nickname;
        do {
            client.receiveMessage("> Select a nickname: ");
            nickname = client.selectNickname();
            synchronized (nicknames){
                if (nicknames.contains(nickname)) {
                    client.receiveMessage("> Nickname already taken. Please choose another.");
                    nickname = null;
                }
                else{
                    nicknames.add(nickname);
                }
            }
        } while (nickname == null);


        synchronized (clients){
            if(clients.size() < 4){
                clients.add(client);
                if(clients.size() == 1) {
                    initGame();
                    client.receiveMessage("> Select level: (1 or 2)");
                    game.setLevel(client.selectLevel());
                }
            } else throw new IllegalAccessException("Server full");

            synchronized (clientMap) {
                clientMap.put(nickname, client);
            }

            client.receiveMessage("> Connected!");
        }

        synchronized (clients){
            for(var c : clients)
                c.receiveMessage(nickname + " joined the Game!");
        }

        // Add new Player in the Server:
        Color pColor = game.getFirstAvailableColor();
        Player associatedPlayer = new Player(nickname, pColor, game.getLevel());
        synchronized (playerMap){
            playerMap.put(nickname, associatedPlayer);
        }
        game.setNewPlayer(associatedPlayer);

        // Passing the parameters to the client:
        String color = colorToString(pColor);
        client.associatePlayer(nickname, color, game.getLevel());
    }

    @Override
    public void drawCard(String nickname) throws RemoteException {
        try{
            Player player = playerMap.get(nickname);
            controller.drawCard(player);
        } catch (IllegalStateException e){
            clientMap.get(nickname).receiveError(e.getMessage());
        }

        synchronized (clients){
            for(var c : clients)
                c.receiveMessage("> " + nickname + " has drawn a card!");
        }
    }

}
