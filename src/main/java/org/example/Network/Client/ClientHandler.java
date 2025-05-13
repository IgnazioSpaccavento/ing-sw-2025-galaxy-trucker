package org.example.Network.Client;

import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Network.Server.TCPServer;
import org.example.Player;
import org.example.Ship.Ship;
import org.json.simple.parser.ParseException;

import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

import static java.awt.Color.*;
import static java.awt.Color.yellow;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final TCPServer server;
    private String nickname;
    private boolean isFirstClient;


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
            Player player = server.getGame().getPlayerFromNickname(nickname);
            Ship ship = player.getShip();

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
                            out.println("Choose a Battery Component from your ship!");
                            out.println("Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            if(ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))){
                                try{
                                    server.getController().removeBattery(player, (BatteryComponent) ship.getComponent(x, y));
                                }catch (IllegalStateException | IllegalArgumentException e){
                                    out.println("ERROR: " + e.getMessage());
                                }
                            }
                            else out.println("You must select a Battery Component!");
                        }
                        case "remove cargo":{
                            out.println("Select row cargo to remove: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select row cargo to remove:");
                            int y = Integer.parseInt(in.readLine());
                            out.println("Choose the cargo color: ");
                            String color = in.readLine();

                            if(ship.isCorrectComponent(CargoHold.class, new Point(x, y))) {
                                try {
                                    Color c = stringToColor(color);
                                    server.getController().removeCargo(player, c, (CargoHold) ship.getComponent(x, y));
                                } catch (IllegalStateException | IllegalArgumentException e) {
                                    out.println("ERROR: " + e.getMessage());
                                }
                            }
                            else out.println("You must select a Cargo Hold!");
                        }
                        case "shift component":{
                            try{
                                server.getController().shiftClockWise90(player);
                                out.println("SUCCES: Component shifted!");
                            }catch(NullPointerException e){
                                out.println("ERROR: " + e.getMessage());
                            }
                        }
                        case "start game":{
                            out.println("> ");
                            if(isFirstClient){
                                try{
                                    if (!server.allPlayersConnected()) {
                                        out.println("Waiting for " + (server.getNumPlayers() - server.getNicknames().size()) + " players before the game can start.");
                                        return;
                                    }

                                    for (String playerName : server.getNicknames()) {
                                        if (playerName == null) {
                                            out.println("Waiting for player " + playerName + " to choose a color before the game can start.");
                                            return;
                                        }
                                    }

                                    server.start();
                                    server.broadcast(server.getNicknames().getFirst() + " started the Game!");
                                } catch (IllegalStateException e){
                                    out.println("ERROR: " + e.getMessage());
                                }
                            }
                        }

                        case "take component":{
                            try{
                                server.getController().takeComponent(player);
                                out.println("SUCCESS: You picked a: " + player.getShip().getTookComponent().showComponent());
                            }catch(IllegalStateException | NullPointerException e){
                                out.println("ERROR: " + e.getMessage());
                                break;
                            }
                        }
                        case "take booked component": {
                            out.println("Choose index of component (0 or 1):");
                            int index;
                            try {
                                index = Integer.parseInt(in.readLine());
                            } catch (NumberFormatException e) {
                                out.println("ERROR: " + e.getMessage());
                                break;
                            }
                            try {
                                server.getController().takeBookedComponent(player, index);
                                out.println("SUCCESS: You took a component" +
                                        player.getShip().getTookComponent().showComponent() +
                                        " from booked components!");
                            } catch (IndexOutOfBoundsException | NullPointerException e) {
                                out.println("ERROR: " + e.getMessage());
                            }
                            break;
                        }

                        case "throw dices": {
                            try {
                                server.getController().throwDices(player);
                                server.broadcast(nickname + " is throwing dices...");
                            } catch (IllegalArgumentException e) {
                                out.println("ERROR: " + e.getMessage());
                            }
                            break;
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

    private Color stringToColor(String color){
        if(color.equals("r")) return red;
        if(color.equals("g")) return green;
        if(color.equals("b")) return blue;
        if(color.equals("y")) return yellow;
        throw new IllegalArgumentException("Not an available color");
    }
}
