package org.example.Main;

import org.example.Game;
import org.example.GameController;
import org.example.Network.Lobby.Lobby;
import org.example.Network.Server.RMIServer;
import org.example.Network.Server.TCPServer;
import org.example.Network.Server.VirtualServer;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.util.Enumeration;

import java.io.IO;
import java.io.IOException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class ServerMain {
    public static void main(String[] args) throws Exception {
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface iface = interfaces.nextElement();
                if (iface.isLoopback() || !iface.isUp())
                    continue;

                Enumeration<InetAddress> addresses = iface.getInetAddresses();
                while (addresses.hasMoreElements()) {
                    InetAddress addr = addresses.nextElement();
                    if (addr.getHostAddress().contains(".")) {
                        System.out.println("Server LAN IP: " + addr.getHostAddress());
                    }
                }
            }
        } catch (Exception e) {
            System.err.println("Errore nel recupero dell'indirizzo IP locale: " + e.getMessage());
        }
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
