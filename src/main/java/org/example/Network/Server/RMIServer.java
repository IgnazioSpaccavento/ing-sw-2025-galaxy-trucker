package org.example.Network.Server;

import org.example.*;
import org.example.Network.Client.VirtualView;

import java.rmi.RemoteException;
import java.rmi.registry.*;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class RMIServer implements VirtualServer {
    final GameController controller;
    final List<VirtualView> clients = new ArrayList<>();
    static List<VirtualServer> availableServers = new ArrayList<>();
    static int serverCode = 1;
    static int serverPort = 0;
    GameState currentState;
    final Game game;

    public RMIServer(GameController controller, Game game) {
        this.controller = controller;
        this.game = game;
    }


    public static void main(String[] args) throws RemoteException {
        String serverName = "ServerGame";

        Game game = new Game();
        GameController controller = new GameController(game);
        VirtualServer server = new RMIServer(controller, game);
        VirtualServer stub = (VirtualServer) UnicastRemoteObject.exportObject(server, 0);

        Registry registry = LocateRegistry.createRegistry(1234);
        registry.rebind(serverName, stub);
        System.out.println(serverName + " created on port: " + 1234 + "!");
    }

    @Override
    public void startGame(Game game) throws RemoteException{
        new ServerMain().initializeGame(game);
    }

    @Override
    public void connect(VirtualView client) throws RemoteException {
        synchronized (clients){
            if(clients.isEmpty())
                startGame(game);

            clients.add(client);

            int i = 1;
            for(var c : clients){
                c.showUpdate();
                System.out.println("Player " + i + " joined!");
                i++;
            }
        }
    }


    @Override
    public void drawCard(Player player) throws RemoteException {

    }
}
