package org.example.Network.Server;

import org.example.Game;
import org.example.GameController;
import org.example.Player;
import org.example.Network.Client.VirtualView;

import java.rmi.RemoteException;
import java.rmi.registry.*;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.List;

public class RMIServer implements VirtualServer {
    final GameController controller;
    final List<VirtualView> clients = new ArrayList<>();
    Game game;

    public RMIServer(GameController controller) {
        this.controller = controller;
        game = new Game(1);
    }


    public static void main(String[] args) throws RemoteException {
        String serverName = "ServerGame";
        VirtualServer server = new RMIServer(new GameController(new Game(1)));
        VirtualServer stub = (VirtualServer) UnicastRemoteObject.exportObject(server, 0);
        Registry registry = LocateRegistry.createRegistry(1234);
        registry.rebind(serverName, stub);
        System.out.println("Server bound.");
    }

    @Override
    public void connect(VirtualView client) throws RemoteException {
        synchronized (this.clients){
//            if(this.clients.isEmpty()) {
//                int level = 1;
//                game.setLevel(level);
//
//            }
            this.clients.add(client);
        }
    }

    @Override
    public void startGame() throws RemoteException {

    }

    @Override
    public void drawCard(Player player) throws RemoteException {

    }
}
