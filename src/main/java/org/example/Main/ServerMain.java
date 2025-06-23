package org.example.Main;

import java.io.IOException;

import org.example.Network.Server.RMIServer;
import org.example.Network.Server.TCPServer;
.
public class ServerMain {
    public static void main(String[] args) throws Exception {
        int RMIPort = 1099;
        int TCPPort = 1352;

        // RMI:
        RMIServer serverRMI = new RMIServer();
        serverRMI.startServer(RMIPort);

        // TCP:
        TCPServer serverTCP = new TCPServer();
        new Thread(() -> {
            try{
                serverTCP.startServer(TCPPort);
            }catch (IOException e){
                e.printStackTrace();
            }
        }).start();

        System.out.println("Server activated");
    }

}
