package org.example.Network.Server;

import com.sun.jdi.ThreadReference;

import java.io.*;
import java.net.*;

public class SocketServer {
    final String serverName;
    static int port = 1200;

    public SocketServer(String serverName, int port){
        this.serverName = serverName;
    }

    public static void main(String[] args) {
        int numClient = 1;

        try{
            ServerSocket serverSocket = new ServerSocket(port);
            System.out.println("Server enabled on port: " + port);
            port++;

            while(true){
                Socket socket = serverSocket.accept();
                System.out.println("Client " + numClient + " connected!");
                new Thread(new ClientHandler(socket)).start();
            }
        }catch(IOException e){e.printStackTrace();}
    }
}
