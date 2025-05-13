package org.example.Network.Server;

import org.example.Game;
import org.example.GameController;
import org.example.Network.Client.ClientHandler;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class TCPServer {
    private static final int PORT = 1352;
    private final List<PrintWriter> clientWriters = new ArrayList<>();
    private final List<String> nicknames = new ArrayList<>();
    private int maxPlayers = -1;
    private int level = 1;
    private ServerSocket serverSocket;
    private Game game = new Game();
    private GameController controller = new GameController(game);

    public static void main(String[] args) {
        new TCPServer().start();
    }

    public void start() {
        ExecutorService pool = Executors.newCachedThreadPool();
        try {
            serverSocket = new ServerSocket(PORT);
            game = new Game();
            System.out.println("Server TCP avviato sulla porta " + PORT);
            while (!serverSocket.isClosed()) {
                Socket clientSocket = serverSocket.accept();
                pool.execute(new ClientHandler(clientSocket, this));
                game.setLevel(level);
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

    public synchronized boolean isFirstClient() {
        return nicknames.isEmpty();
    }

    public synchronized void setMaxPlayers(int maxPlayers) {
        this.maxPlayers = maxPlayers;
    }
    public synchronized void setLevel(int level) {
        this.level = level;
        game.setLevel(level);
    }
    public synchronized int getLevel() {return level;}

    public synchronized int getNumPlayers() {return maxPlayers;}
    public synchronized List<String> getNicknames() {return nicknames;}

    public synchronized GameController getController() {return controller;}
    public synchronized Game getGame() {return game;}


    public synchronized void addPlayer(String nickname) {
        nicknames.add(nickname);
    }
    public synchronized void addWriter(PrintWriter writer) {
        clientWriters.add(writer);
    }

    public synchronized boolean allPlayersConnected() {
        return nicknames.size() == maxPlayers;
    }

    public synchronized void broadcast(String message) {
        for (PrintWriter writer : clientWriters) {
            writer.println(message);
        }
    }



}
