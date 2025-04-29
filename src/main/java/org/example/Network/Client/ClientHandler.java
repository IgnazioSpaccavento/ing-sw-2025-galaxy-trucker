package org.example.Network.Client;

import org.example.Network.Server.TCPServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final TCPServer server;

    public ClientHandler(Socket socket, TCPServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try (
                var in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                var out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            server.addWriter(out);

            if (server.isFirstClient()) {
                out.println("Inserisci il numero massimo di giocatori:");
                int maxPlayers = Integer.parseInt(in.readLine());
                server.setMaxPlayers(maxPlayers);

                out.println("Inserisci il livello di gioco:");
                int level = Integer.parseInt(in.readLine());
                server.setLevel(level);
            }

            out.println("Inserisci il tuo nickname:");
            String nickname = in.readLine();
            server.addPlayer(nickname);

            server.broadcast("Giocatore connesso: " + nickname);

            if (server.allPlayersConnected()) {
                server.broadcast("Tutti i giocatori sono connessi! Inizio del gioco!");
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.equalsIgnoreCase("drawcard")) {
                        server.broadcast(nickname + " ha pescato una carta!");
                        // Puoi collegare qui anche il tuo GameController
                    } else if (line.equalsIgnoreCase("quit")) {
                        server.broadcast(nickname + " è uscito dalla partita.");
                        break;
                    } else {
                        out.println("Comando non riconosciuto.");
                    }
                }
            }

        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }
}
