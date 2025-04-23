package org.example.Network.Server;

import org.example.Controller.Client.ClientController;
import org.example.Controller.Client.RemoteController;
import org.example.Game;
import org.example.GameController;
import org.example.Network.Client.RMIClient;
import org.example.Network.Client.VirtualView;
import org.example.Player;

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

import static java.awt.Color.*;

public class RMIServer implements VirtualServer {
    static int PORT = 1352;
    private List<VirtualView> clients;
    private GameController controller;
    private Game game;
    private List<String> nicknames;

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
    }

    @Override
    public void startGame() throws RemoteException {
        System.out.println("New instance of Game created!");
        game = new Game();
        this.controller = new GameController(game);
    }

    @Override
    public void connect(VirtualView client) throws RemoteException, IllegalAccessException {
        client.receiveMessage("Welcome to Galaxy Trucker");
        client.receiveMessage("Select a nickname: ");
        String nickname = client.selectNickname();

        int lvl;
        synchronized (clients){
            if(clients.size() < 4){
                clients.add(client);
                if(clients.size() == 1){
                    startGame();
                    client.receiveMessage("Connected!");
                    lvl = client.selectLevel();
                    game.setLevel(lvl);
                }
            }
            else throw new IllegalAccessException("Server full");
        }

        client.associatePlayer(nickname, clients.size()-1, game.getLevel());
        nicknames.add(nickname);
        for(var c : clients){
            c.receiveMessage("Current clients connected: ");
            for(String s : nicknames)
                c.receiveMessage(s);
        }
    }

    @Override
    public void drawCard(String nickname) throws RemoteException {
        try{
            synchronized (clients){
                for(var c : clients){
                    c.receiveMessage("Card drawn!" + " " + nickname);
                }
            }
//            Player player = game.getPlayerFromNickname(nickname);
//            controller.drawCard(player);
        } catch (IllegalStateException e){
            e.printStackTrace();
        }
    }
}
