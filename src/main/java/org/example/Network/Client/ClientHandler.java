package org.example.Network.Client;

import org.example.Components.BatteryComponent;
import org.example.Network.Server.TCPServer;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final TCPServer server;
    private String nickname;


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
            nickname = in.readLine();
            server.addPlayer(nickname);

            server.broadcast("Giocatore connesso: " + nickname);

            if (server.allPlayersConnected()) {
                server.broadcast("Tutti i giocatori sono connessi! Inizio del gioco!");
                String line;
                while ((line = in.readLine()) != null) {
                    switch (line){
                        case "activate":{
                            out.println("Inserisci la riga della battery:");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Inserisci la colonna della battery:");
                            int y = Integer.parseInt(in.readLine());
                            Player player = server.getGame().getPlayerFromNickname(nickname);
                            if (player == null) {
                                out.println("ERRORE: giocatore non trovato.");
                                break;
                            }
                            Ship ship = player.getShip();
                            if (ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))) {
                                try {
                                    server.getController().activate(player, (BatteryComponent) ship.getComponent(x, y));
                                    out.println("SUCCESSO: Batteria attivata in [" + x + ", " + y + "]");
                                } catch (IllegalStateException | IllegalArgumentException e) {
                                    out.println("ERRORE: " + e.getMessage());
                                }
                            } else {
                                out.println("ERRORE: Componente non valida o non è una batteria in quella posizione.");
                            }
                            break;
                        }
                        case "add cargo":{

                        }
                        case "add battery":{

                        }
                        case "book component":{

                        }
                        case "choose cabin":{

                        }
                        case "choose double engine + battery":{

                        }
                        case "choose planet":{

                        }
                        case "declare double cannon":{

                        }
                        case "declare double cannon + battery":{

                        }
                        case "deselect double cannon + battery":{

                        }
                        case "deselect double engine + battery":{

                        }
                        case "draw card":{

                        }
                        case "state":{

                        }
                        case "leave component":{

                        }
                        case "pass":{

                        }
                        case "pick deck":{

                        }
                        case "put component":{

                        }
                        case "ready":{

                        }
                        case "remove battery":{

                        }
                        case "remove cargo":{

                        }
                        case "shift component":{

                        }
                        case "start game":{

                        }
                        case "take component":{

                        }
                        case "take booked component":{

                        }
                        case "throw dices":{

                        }
                        case "chat":{

                        }
                        case "quit":{
                            server.broadcast(nickname + " è uscito dalla partita.");
                            break;
                        }
                        default: {
                            System.out.println(line + " command does not exist!");
                        }
                    }

                }
            }

        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }
}
