package org.example.Network.Client;

import org.example.Network.Server.TCPServer;
import org.example.Ship.Ship;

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
                    switch (line){
                        case "activate":{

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
                        default: {
                            System.out.println(line + " command does not exist!");
                        }
                        case "quit":{
                            System.out.println("uscitaaa");
                            break;
                        }
                    }
                }
            }

        } catch (IOException | NumberFormatException e) {
            e.printStackTrace();
        }
    }
}
