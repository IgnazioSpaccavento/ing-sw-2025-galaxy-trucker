package org.example.Main;

import org.example.Network.Server.RMIServer;
import org.example.Network.Server.TCPServer;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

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
