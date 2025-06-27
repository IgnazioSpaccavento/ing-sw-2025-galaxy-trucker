package org.example.Main;

import java.io.IOException;

import org.example.Network.Server.RMIServer;
import org.example.Network.Server.TCPServer;

/**
 * Main entry point for the server application.
 * 
 * This class initializes and starts both RMI and TCP servers simultaneously.
 * The RMI server runs on port 1099 and the TCP server runs on port 1352.
 * Both servers are started in separate threads to allow concurrent operation.
 */
public class ServerMain {
    /**
     * Main method that starts the server application.
     * 
     * The method performs the following steps:
     * <ol>
     *   <li>Defines the ports for RMI (1099) and TCP (1352) servers</li>
     *   <li>Creates and starts the RMI server on the main thread</li>
     *   <li>Creates and starts the TCP server in a separate thread</li>
     *   <li>Prints a confirmation message when both servers are activated</li>
     * </ol>
     * 
     * The TCP server is started in a separate thread to prevent blocking
     * the main thread, allowing both servers to run concurrently.
     * 
     * @param args command line arguments (not used in this implementation)
     * @throws Exception if there's an error starting either server
     */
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
