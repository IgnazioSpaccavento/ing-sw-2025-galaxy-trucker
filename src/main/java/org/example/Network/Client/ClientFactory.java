package org.example.Network.Client;

import java.io.IOException;
import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import org.example.Network.Server.VirtualServer;
import org.example.View.GUI.GUIView;
import org.example.View.GUI.GUIVirtualView;
import org.example.View.TUI.TUIController;
import org.example.View.ViewController;

public class ClientFactory {
    public static void createRMIClient(boolean useGUI) throws Exception {
        if (useGUI) {
            // Per la GUI, avvia l'interfaccia in un thread separato
            Thread guiThread = new Thread(() -> {
                try {
                    GUIView.launchGUI(new String[0]);
                } catch (Exception e) {
                    System.err.println("Failed to launch GUI: " + e.getMessage());
                }
            });
            guiThread.setDaemon(true);
            guiThread.start();
            
            // Aspetta che la GUI sia inizializzata
            while (GUIView.getController() == null) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            
            // Aspetta un po' di più per assicurarsi che la GUI sia completamente pronta
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            
            // Crea la VirtualView per la GUI
            GUIVirtualView virtualView = new GUIVirtualView(GUIView.getController());
            
            String serverHost = "localhost"; // Default per la GUI
            
            Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");

            RMIClient client = new RMIClient(stub, GUIView.getController());
            client.run();
        } else {
            // Per la TUI, usa il comportamento originale
            ViewController ui = new TUIController();

            String serverHost = ui.getUserInput("Enter server IP (localhost): ");
            if (serverHost.isEmpty()) {
                serverHost = "localhost";
            }

            Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");

            RMIClient client = new RMIClient(stub, ui);
            client.run();
        }
    }

    public static void createTCPClient(boolean useGUI) throws Exception {
        if (useGUI) {
            // Per la GUI, avvia l'interfaccia in un thread separato
            Thread guiThread = new Thread(() -> {
                try {
                    GUIView.launchGUI(new String[0]);
                } catch (Exception e) {
                    System.err.println("Failed to launch GUI: " + e.getMessage());
                }
            });
            guiThread.setDaemon(true);
            guiThread.start();
            
            // Aspetta che la GUI sia inizializzata
            while (GUIView.getController() == null) {
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    return;
                }
            }
            
            // Aspetta un po' di più per assicurarsi che la GUI sia completamente pronta
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
            
            // Crea la VirtualView per la GUI
            GUIVirtualView virtualView = new GUIVirtualView(GUIView.getController());
            
            String serverHost = "localhost"; // Default per la GUI
            
            try (Socket socket = new Socket(serverHost, 1352)) {
                TCPClient client = new TCPClient(socket, GUIView.getController());
                client.run();
            } catch (IOException e) {
                virtualView.receiveError("Client exception: " + e.getMessage());
            }
        } else {
            // Per la TUI, usa il comportamento originale
            ViewController ui = new TUIController();

            String serverHost = ui.getUserInput("Enter server IP (localhost): ");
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