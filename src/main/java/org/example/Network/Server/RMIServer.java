package org.example.Network.Server;

import org.example.Controller.Client.ClientController;
import org.example.Controller.Client.RemoteController;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.GameState;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.VirtualView;
import org.example.Player;
import org.example.States.ShipBuildingState;

import java.awt.*;
import java.net.http.WebSocket;
import java.rmi.AlreadyBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.*;
import java.util.List;
import java.util.Scanner;
import java.util.concurrent.*;

import static java.awt.Color.*;

public class RMIServer implements VirtualServer {
    static int PORT = 1352;
    private List<VirtualView> clients;
    private GameController controller;
    private Game game;
    private List<String> nicknames;
    private List<Player> connectedPlayers;
    private LinkedList<String> chat;
    private Queue<ClientRequest> requestQueue;

    public static void main(String[] args){
        try{
            startServer();
        } catch (Exception e){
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
            System.out.println("Server bound correctly");
        } catch (RemoteException e){
            e.printStackTrace();
        }

        System.out.println("Server ready!");
    }

    private void createLists(){
        clients = new ArrayList<>();
        nicknames = new ArrayList<>();
        connectedPlayers = new ArrayList<>();
        chat = new LinkedList<>();
        requestQueue = new LinkedList<>();

        new Thread(() -> {
            while (true) {
                ClientRequest request;
                synchronized (requestQueue) {
                    while (requestQueue.isEmpty()) {
                        try {
                            // wait for new requests from clients:
                            requestQueue.wait();
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                    }
                    // handle the next client request:
                    request = requestQueue.poll();
                }

                if (request != null) {
                    try {
                        // manages to handle the request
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
                getGameState();
                break;
            case "start game":
                startGame(cli);
                break;
            case "draw card":
                drawCard(cli);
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

    private void setNewPlayer(Player player){
        connectedPlayers.add(player);
    }

    @Override
    public void createNewRequest(ClientRequest request) throws RemoteException{
        synchronized (requestQueue){
            requestQueue.add(request);
            requestQueue.notifyAll();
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
    public void getGameState() throws RemoteException {
        GameState state = game.getCurrState();

        /*
        PER EVITARE GLI INSTANCEOF SI PUO METTERE UN METODO
        ASTRATTO IN GAMESTATE CHE POI VIENE IMPLEMENTATO
        DA TUTTI GLI STATI

        In GameState:
        public abstract String stateToString();

        la chiamata poi sarebbe:
        c.receiveMessage(game.getCurrState.stateToString());
         */

        if(state instanceof ShipBuildingState)
            for(VirtualView c : clients)
                c.receiveMessage("ship building state");
        else
            for(VirtualView c : clients)
                c.receiveMessage("Current state: null");
    }

    @Override
    public void startGame(String nickname){
        synchronized (clients){
            synchronized (nicknames){
                if(nickname.equals(nicknames.getFirst())){
                    game.start();
                }
            }
        }
    }

    @Override
    public void initGame() throws RemoteException {
        System.out.println("New instance of Game created!");
        game = new Game();
        controller = new GameController(game);
    }

    @Override
    public void connect(VirtualView client) throws RemoteException, IllegalAccessException {
        client.receiveMessage("Welcome to Galaxy Trucker");
        client.receiveMessage("Select a nickname: ");
        String nickname = client.selectNickname();

        synchronized (clients){
            if(clients.size() < 4){
                clients.add(client);
                if(clients.size() == 1){
                    initGame();
                    client.receiveMessage("Connected!");
                    client.receiveMessage("Select level: (1 or 2)");
                    game.setLevel(client.selectLevel());
                }
            }
            else throw new IllegalAccessException("Server full");
        }

        // Add new Player in the Server:
        Color pColor = game.getFirstAvailableColor();
        Player associatedPlayer = new Player(nickname, pColor, game.getLevel());
        setNewPlayer(associatedPlayer);

        // Passing the parameters to the client:
        String color = colorToString(pColor);
        client.associatePlayer(nickname, color, game.getLevel());

        synchronized (nicknames){
            nicknames.add(nickname);
            for(var c : clients){
                c.receiveMessage("Current clients connected: ");
                for(String s : nicknames)
                    c.receiveMessage(s);
            }
        }
    }

    @Override
    public void drawCard(String nickname) throws RemoteException {
        try{
            Player player = game.getPlayerFromNickname(nickname);
            controller.drawCard(player);
        } catch (IllegalStateException e){
            e.printStackTrace();
        }

        synchronized (clients){
            for(var c : clients){
                c.receiveMessage(nickname + " has drawn a card!");
            }
        }
    }
}
