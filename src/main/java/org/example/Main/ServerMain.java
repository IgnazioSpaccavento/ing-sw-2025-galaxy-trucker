package org.example.Main;

import org.example.Game;
import org.example.GameController;
import org.example.Network.Lobby.Lobby;
import org.example.Network.Server.RMIServer;
import org.example.Network.Server.TCPServer;
import org.example.Network.Server.VirtualServer;

import java.io.IO;
import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        int RMIPort = 1099;
        int TCPPort = 1352;

        ServerManager manager = new ServerManager();

        // RMI:
        RMIServer serverRMI = new RMIServer(manager);
        serverRMI.startServer(RMIPort);

        // TCP:
        TCPServer serverTCP = new TCPServer(manager, TCPPort);
        new Thread(() -> {
        try{
            serverTCP.start();
        }catch (IOException e){
            e.printStackTrace();
        }
        }).start();

        System.out.println("Hybrid server activated!");
    }
}
