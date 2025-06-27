package org.example.Network.Client;

import java.io.IOException;
import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import org.example.Network.Server.VirtualServer;
import org.example.View.GUI.GUIController;
import org.example.View.GUI.GUIView;
import org.example.View.GUI.GUIVirtualView;
import org.example.View.TUI.TUIController;
import org.example.View.ViewController;

/**
 * The ClientFactory class provides methods to create either RMI or TCP clients for connecting
 * to a server. It supports two modes of operation: a GUI-based mode and a text-based mode.
 * These methods manage client initialization and server connection.
 */
public class ClientFactory {
    /**
     * Creates and initializes a Remote Method Invocation (RMI) client for interacting with a server.
     * The client can be launched with either a graphical user interface (GUI) or a text-based user interface (TUI).
     *
     * @param useGUI a boolean flag indicating whether to use a GUI. If true, the client is initialized with
     *               a graphical user interface; otherwise, a text-based interface is used.
     * @throws Exception if an error occurs during the initialization of the client or if the required server
     *                   components are not accessible.
     */
    public static void createRMIClient(boolean useGUI) throws Exception {
        if (useGUI) {
            Thread guiThread = new Thread(() -> {
                try {
                    GUIView.launchGUI(new String[0]);
                } catch (Exception e) {
                    System.err.println("Failed to launch GUI: " + e.getMessage());
                }
            });
            guiThread.setDaemon(true);
            guiThread.start();

            while (GUIView.getController() == null) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            GUIController guiController = GUIView.getController();
            String serverHost = guiController.getServerIp();
            if (serverHost == null || serverHost.trim().isEmpty()) {
                serverHost = "localhost";
            }

            Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");

            RMIClient client = new RMIClient(stub, guiController);
            guiController.setRMIClient(client);
            client.setInitialGameName(guiController.getCurrentGameName());
            client.setInitialNickname(guiController.getCurrentNickname());
            GUIVirtualView virtualView = new GUIVirtualView(guiController, client);
            guiController.setVirtualView(virtualView);
            guiController.setServerStub(stub);
            guiController.displayMessage("GUI ready. Please create or join a game.");
        } else {
            ViewController ui = new TUIController();
            ui.displayMessage("Enter server IP (localhost): ");
            String serverHost = ui.getUserInput("");
            if (serverHost.isEmpty()) {
                serverHost = "localhost";
            }
            Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");
            RMIClient client = new RMIClient(stub, ui);
            client.run();
        }
    }

    /**
     * Creates and initializes a TCP client for interacting with a server.
     * The client can be launched with either a graphical user interface (GUI)
     * or a text-based user interface (TUI).
     *
     * @param useGUI a boolean flag indicating whether to use a GUI.
     *               If true, the client is initialized with a graphical user interface;
     *               otherwise, a text-based interface is used.
     * @throws Exception if an error occurs during the initialization of the client
     *                   or if the required server components are not accessible.
     */
    public static void createTCPClient(boolean useGUI) throws Exception {
        if (useGUI) {
            Thread guiThread = new Thread(() -> {
                try {
                    GUIView.launchGUI(new String[0]);
                } catch (Exception e) {
                    System.err.println("Failed to launch GUI: " + e.getMessage());
                }
            });
            guiThread.setDaemon(true);
            guiThread.start();

            while (GUIView.getController() == null) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }

            GUIController guiController = GUIView.getController();
            GUIVirtualView virtualView = new GUIVirtualView(guiController, null);
            guiController.setVirtualView(virtualView);
            String serverHost = guiController.getServerIp();
            if (serverHost == null || serverHost.trim().isEmpty()) {
                serverHost = "localhost";
            }
            try {
                Socket socket = new Socket(serverHost, 1352);
                TCPClient client = new TCPClient(socket, guiController);
                guiController.setTCPClient(client);
                guiController.displayMessage("GUI ready. Please create or join a game.");
            } catch (IOException e) {
                virtualView.receiveError("Client exception: " + e.getMessage());
            }
        } else {
            ViewController ui = new TUIController();
            ui.displayMessage("Enter server IP (localhost): ");
            String serverHost = ui.getUserInput("");
            if (serverHost.isEmpty()) {
                serverHost = "localhost";
            }
            try (Socket socket = new Socket(serverHost, 1352)) {
                TCPClient client = new TCPClient(socket, ui);
                client.run();
            } catch (IOException e) {
                ui.displayError("Client exception: " + e.getMessage());
            }
        }
    }
}