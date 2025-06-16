package org.example.Network.Client;

import org.example.Network.Server.VirtualServer;
import org.example.View.GUI.GUIView;
import org.example.View.TUI.TUIController;
import org.example.View.ViewController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

public class ClientFactory {
    public static void createRMIClient(boolean useGUI) throws Exception {
        // CORREZIONE: Usa il controller dell'FXML invece di crearne uno nuovo
        ViewController ui = useGUI ? GUIView.getController() : new TUIController();

        String serverHost = ui.getUserInput("Enter server IP (localhost): ");
        if (serverHost.isEmpty()) {
            serverHost = "localhost";
        }

        Registry registry = LocateRegistry.getRegistry(serverHost, 1099);
        VirtualServer stub = (VirtualServer) registry.lookup("GameServer");

        RMIClient client = new RMIClient(stub, ui);
        client.run();
    }

    public static void createTCPClient(boolean useGUI) throws Exception {
        // CORREZIONE: Usa il controller dell'FXML invece di crearne uno nuovo
        ViewController ui = useGUI ? GUIView.getController() : new TUIController();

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