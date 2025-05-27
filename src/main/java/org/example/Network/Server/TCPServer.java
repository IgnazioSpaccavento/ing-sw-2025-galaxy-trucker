package org.example.Network.Server;

import org.example.Main.ServerManager;
import org.example.Network.Client.ClientHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TCPServer {
    ServerManager manager;
    ServerSocket serverSocket;
    int PORT;

    public TCPServer(ServerManager manager, int PORT){
        this.manager = manager;
        this.PORT = PORT;
    }

    public void start() throws IOException{
        ExecutorService pool = Executors.newCachedThreadPool();

        try {
            serverSocket = new ServerSocket(PORT);
            System.out.println("TCP activated on port: " + PORT);

            while (!serverSocket.isClosed()) {
                Socket clientSocket = serverSocket.accept();
                pool.execute(new ClientHandler(clientSocket, manager));
            }


        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            shutdownServer();
        }
    }

    public synchronized void shutdownServer() {
        try {
            if (serverSocket != null && !serverSocket.isClosed()) {
                serverSocket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
