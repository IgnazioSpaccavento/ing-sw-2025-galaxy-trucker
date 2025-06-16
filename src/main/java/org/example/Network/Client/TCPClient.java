package org.example.Network.Client;

import org.example.View.ViewController;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPClient {
    private final ViewController ui;
    private final BufferedReader in;
    private final PrintWriter out;
    private boolean isConnected = false;

    public TCPClient(Socket socket, ViewController ui) throws IOException {
        this.ui = ui;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    public void run() throws IOException {
        isConnected = true;

        Thread listener = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null && isConnected) {
                    handleServerMessage(line);
                }
            } catch (IOException e) {
                if (isConnected) {
                    ui.displayMessage("Connection lost");
                }
            }
        });

        listener.setDaemon(true);
        listener.start();

        ui.displayMessage("🎮 Connected! Type your commands or 'quit' to exit.");

        String input;
        do {
            input = ui.getUserInput("> ");
            if (input != null && !input.isEmpty()) {
                if (input.equals("quit")) {
                    break;
                }
                sendCommand(input);
            }
        } while (isConnected);

        cleanup();
    }

    private void handleServerMessage(String message) {
        if (message.startsWith("NOTIFICATION:")) {
            handleNotification(message.substring(13));
        } else if (message.startsWith("ERROR:")) {
            ui.displayError(message.substring(6));
        } else if (message.startsWith("GAME_STATE:")) {
            handleGameStateChange(message.substring(11));
        } else if (message.startsWith("SHIP_UPDATE:")) {
            handleShipUpdate(message.substring(12));
        } else if (message.startsWith("COMPONENTS_UPDATE")) {
            handleComponentsUpdate();
        } else if (message.startsWith("PLAYER_ACTION:")) {
            handlePlayerAction(message.substring(14));
        } else {
            ui.displayMessage(message);
        }
    }

    private void handleNotification(String notification) {
        ui.displayMessage("📢 " + notification);
    }

    private void handleGameStateChange(String newState) {
        ui.displayMessage("🎮 Game state changed to: " + newState);
        ui.updateGameView();
    }

    private void handleShipUpdate(String playerNick) {
        ui.displayMessage("🚀 " + playerNick + "'s ship has been updated!");
        ui.updateGameView();
    }

    private void handleComponentsUpdate() {
        ui.displayMessage("📦 Available components updated");
    }

    private void handlePlayerAction(String actionData) {
        String[] parts = actionData.split("\\|", 3);
        if (parts.length >= 2) {
            String playerNick = parts[0];
            String action = parts[1];
            String details = parts.length > 2 ? parts[2] : "";

            if ("SYSTEM".equals(playerNick)) {
                ui.displayMessage("📢 " + details);
            } else {
                ui.displayMessage("👤 " + playerNick + " " + action +
                        (details.isEmpty() ? "" : " - " + details));
            }
        }
    }

    private void sendCommand(String command) {
        out.println(command);
    }

    private void cleanup() {
        isConnected = false;
        try {
            if (in != null) in.close();
            if (out != null) out.close();
        } catch (IOException e) {
        }
        ui.displayMessage("👋 Disconnected from server. Goodbye!");
    }
}