package org.example.Network.Client;

import java.io.IOException;
import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

import org.example.Network.Server.VirtualServer;
import org.example.View.GUI.GUIView;
import org.example.View.TUI.TUIController;
import org.example.View.ViewController;

public class ClientFactory {
    public static void createRMIClient(boolean useGUI) throws Exception {
        ViewController ui = useGUI ? GUIView.getController() : new TUIController();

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

    public static void createTCPClient(boolean useGUI) throws Exception {
        ViewController ui = useGUI ? GUIView.getController() : new TUIController();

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