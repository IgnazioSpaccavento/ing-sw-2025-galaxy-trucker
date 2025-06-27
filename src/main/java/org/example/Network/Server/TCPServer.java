package org.example.Network.Server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import org.example.Network.Client.ClientHandler;

/**
 * TCPServer is responsible for accepting and managing TCP client connections for the Galaxy Trucker server.
 *
 * This class listens for incoming TCP connections on a specified port, creates a new ClientHandler for each client,
 * and manages the server socket lifecycle. It uses a thread pool to handle multiple clients concurrently.
 *
 * @author Galaxy Trucker Development Team
 * @version 1.0
 */
public class TCPServer {
    /** The server socket listening for incoming connections */
    ServerSocket serverSocket;
    /** The port number on which the server is running */
    int PORT;

    /**
     * Starts the TCP server on the specified port and listens for client connections.
     *
     * This method creates a thread pool to handle multiple clients concurrently and continuously
     * accepts new connections until the server is shut down.
     *
     * @param PORT the port number to listen on
     * @throws IOException if an I/O error occurs when opening the socket
     */
    public void startServer(int PORT) throws IOException{
        this.PORT = PORT;
        ExecutorService pool = Executors.newCachedThreadPool();

        try {
            serverSocket = new ServerSocket(PORT);
            while (!serverSocket.isClosed()) {
                Socket clientSocket = serverSocket.accept();
                pool.execute(new ClientHandler(clientSocket));
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            shutdownServer();
        }
    }

    /**
     * Shuts down the TCP server and closes the server socket.
     *
     * This method is thread-safe and can be called multiple times without error.
     * It ensures that the server socket is properly closed to free up system resources.
     */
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
