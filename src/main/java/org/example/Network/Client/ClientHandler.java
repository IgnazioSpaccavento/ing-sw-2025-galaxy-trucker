package org.example.Network.Client;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.GameState;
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
import java.util.List;

import static java.awt.Color.*;
import static java.awt.Color.yellow;

import static java.awt.Color.*;
import static java.awt.Color.yellow;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final TCPServer server;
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
            isFirstClient = server.isFirstClient();

            if (isFirstClient) {
                out.println("Inserisci il numero massimo di giocatori:");
                int maxPlayers = Integer.parseInt(in.readLine());
                server.setMaxPlayers(maxPlayers);

                out.println("Inserisci il livello di gioco:");
                int level = Integer.parseInt(in.readLine());
                server.setLevel(level);
            }

            out.println("Inserisci il tuo nickname:");
            String nickname = in.readLine();
            Player player = server.getGame().getPlayerFromNickname(nickname);
            Ship ship = player.getShip();
            server.addPlayer(nickname);

            server.broadcast("Giocatore connesso: " + nickname);

            if (server.allPlayersConnected()) {
                server.broadcast("Tutti i giocatori sono connessi! Inizio del gioco!");
                String line;
                while ((line = in.readLine()) != null) {
                    switch (line){
                        case "activate":{
                            out.println("Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());

                            if (ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))) {
                                try {
                                    server.getController().activate(player, (BatteryComponent) ship.getComponent(x, y));
                                    out.println("SUCCESS: Battery activated in [" + x + ", " + y + "]");
                                } catch (IllegalStateException | IllegalArgumentException e) {
                                    out.println("ERROR: " + e.getMessage());
                                }
                            } else {
                                out.println("ERROR: Component not valid or there isn't a battery in that position.");
                            }
                            break;
                        }
                        case "add cargo":{
                            out.println("Choose a cargo to add to your Ship!");
                            out.println("Type:\nr --> red\ny --> yellow\ng --> green\n b --> blue");
                            String color = in.readLine();
                            out.println("Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            Color c = stringToColor(color);
                            if(ship.isCorrectComponent(CargoHold.class, new Point(x, y))){
                                try{
                                    server.getController().addCargo(player, c, (CargoHold) ship.getComponent(x, y));
                                    out.println("SUCCESS: Cargo" + color + "added in [" + x + ", " + y + "]");
                                } catch(IllegalStateException | IllegalArgumentException e){
                                    out.println("ERROR: " + e.getMessage());
                                }
                            }
                            else
                                out.println("ERROR: Component not valid or there isn't a cargo hold in that position.");
                        }
                        case "add battery":{
                            out.print("Select a Battery Component!");
                            out.println("Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            if(ship.isCorrectComponent(BatteryComponent.class, new Point(x, y))){
                                try{
                                    server.getController().addBattery(player, (BatteryComponent) ship.getComponent(x, y));
                                    out.println("You correctly added a battery|");
                                }catch(IllegalStateException | IllegalArgumentException e){
                                    out.println("ERROR: " + e.getMessage());
                                }
                            }
                            else out.println("You must select a battery component!");

                        }
                        case "book component":{
                            try{
                                server.getController().bookComponent(player);
                                Component booked = player.getShip().getBookedComponents().getLast();
                                out.println("Successfully booked " + booked.showComponent());
                            } catch(IllegalCallerException | NullPointerException e){
                                out.println("ERROR: " + e.getMessage());
                            }

                        }
                        case "choose cabin":{
                            out.println("Choose a Cabin from your ship!");
                            out.println("Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            if(ship.isCorrectComponent(Cabine.class, new Point(x, y))){
                                try{
                                    server.getController().chooseCabine(player, (Cabine) ship.getComponent(x, y));
                                }catch (IllegalStateException | IllegalArgumentException e){
                                    out.println("ERROR: " + e.getMessage());
                                }
                            }
                            else out.println("You must select a cabin!");

                        }
                        case "choose double engine + battery":{
                            out.println("Choose a double engine!");
                            out.println("elect row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            out.println("Choose a Battery Component!");
                            out.println("Select row: ");
                            int r = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int c = Integer.parseInt(in.readLine());
                            if(ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))){
                                if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                                    try{
                                        server.getController().chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                                        out.println("Correctly selected!");
                                    }catch (IllegalStateException | IllegalArgumentException e){
                                        out.println("ERROR: " + e.getMessage());
                                    }
                                } else out.println("You must select a Battery Component!");
                            } else out.println("You must select a Double Engine!");
                        }
                        case "choose planet":{
                            out.println("Select index of planet: ");
                            int indexOfPlanet = Integer.parseInt(in.readLine());
                            try{
                                server.getController().choosePlanet(player, indexOfPlanet);
                                out.println("Landing on planet " + indexOfPlanet);
                            } catch (IllegalArgumentException e){
                                out.println("ERROR: " + e.getMessage());
                            }

                        }
                        case "declare double cannon":{
                            out.println("Choose a Double Cannon!");
                            out.println("Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            System.out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
                                try{
                                    server.getController().declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y));
                                } catch(IllegalCallerException e){
                                    out.println("ERROR: " + e.getMessage());
                                }
                            }
                            else out.println("You must select a Double Cannon!");
                        }
                        case "declare double cannon + battery":{
                            out.println("Choose a Double Cannon!");
                            out.println("Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            out.println("Choose a Battery Component!");
                            out.println("Select row: ");
                            int r = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int c = Integer.parseInt(in.readLine());
                            if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
                                if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                                    try{
                                        server.getController().declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                                        out.println("Correctly declared!");
                                    }catch (IllegalStateException | IllegalArgumentException e){
                                        out.println("ERROR: " + e.getMessage());
                                    }
                                } else out.println("You must select a Battery Component!");
                            } else out.println("You must select a Double Cannon!");
                        }
                        case "deselect double cannon + battery":{
                            out.println("Deselect a Double Cannon!");
                            out.println("> Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("> Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            out.println("Choose a Battery Component!");
                            out.println("> Select row: ");
                            int r = Integer.parseInt(in.readLine());
                            out.println("> Select column: ");
                            int c = Integer.parseInt(in.readLine());
                            if(ship.isCorrectComponent(DoubleCannon.class, new Point(x, y))){
                                if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                                    try{
                                        server.getController().declareDoubleCannon(player, (DoubleCannon) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                                        out.println("Correctly deselected!");
                                    }catch (IllegalStateException | IllegalArgumentException e){
                                        out.println("ERROR: " + e.getMessage());
                                    }
                                } else out.println("You must select a Battery Component!");
                            } else out.println("You must select a Double Cannon!");

                        }
                        case "deselect double engine + battery":{
                            out.println("Deselect a double engine!");
                            out.println("Select row: ");
                            int x = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int y = Integer.parseInt(in.readLine());
                            out.println("Choose a Battery Component!");
                            out.println("Select row: ");
                            int r = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int c = Integer.parseInt(in.readLine());
                            if(ship.isCorrectComponent(DoubleEngine.class, new Point(x, y))){
                                if(ship.isCorrectComponent(BatteryComponent.class, new Point(r, c))){
                                    try{
                                        server.getController().chooseDoubleEngine(player, (DoubleEngine) ship.getComponent(x, y), (BatteryComponent) ship.getComponent(r, c));
                                        out.println("Correctly deselected!");
                                    }catch (IllegalStateException | IllegalArgumentException e){
                                        out.println("ERROR: " + e.getMessage());
                                    }
                                } else out.println("You must select a Battery Component!");
                            } else out.println("You must select a Double Engine!");

                        }
                        case "draw card":{
                            out.print("> ");
                            try{
                                AdventureCard card = server.getController().drawCard(player);
                                server.broadcast(nickname + " has drawn " + card.showCard());
                            } catch (IllegalStateException | NullPointerException e){
                                out.println("ERROR: " + e.getMessage());
                            }
                        }
                        case "state":{
                            out.println("> ");
                            GameState state = server.getGame().getCurrState();
                            out.println("Current state: " + state.stateToString());
                        }
                        case "leave component":{
                            try{
                                server.getController().leaveComponent(player);
                                out.println("You left the component!");
                            } catch(IllegalStateException | NullPointerException e){
                                out.println("ERROR: " + e.getMessage());
                            }

                        }
                        case "pass":{
                            out.println("> ");
                            try{
                                server.getController().pass(player);
                            } catch (IllegalStateException | IllegalArgumentException e){
                                out.println("ERROR: " + e.getMessage());
                            }
                        }
                        case "pick deck":{
                            out.println("> Select small deck index (0 - 3)");
                            int index = Integer.parseInt(in.readLine());
                            try{
                                List<AdventureCard> smallDeck = server.getController().pickDeck(player, index);
                                for(AdventureCard ac : smallDeck){
                                    out.println(ac.showCard());
                                }
                            } catch (IllegalArgumentException | IllegalStateException e){
                                out.println("ERROR: " + e.getMessage());
                            }

                        }
                        case "put component":{
                            ship.printShip();
                            out.println("Select row: ");
                            int row = Integer.parseInt(in.readLine());
                            out.println("Select column: ");
                            int col = Integer.parseInt(in.readLine());
                            try{
                                server.getController().putComponent(player, row, col);
                                out.println("Successfully added!");
                            } catch(NullPointerException | IllegalArgumentException | IllegalStateException e){
                                out.println("ERROR: " + e.getMessage());
                            }

                        }
                        case "ready":{
                            out.print("> ");
                            try{
                                server.getController().ready(player);
                            } catch (IllegalStateException | IllegalArgumentException e){
                                out.println("ERROR: " + e.getMessage());
                            }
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
                            out.println("Type a message:");
                            String message =  in.readLine();
                            server.broadcast(nickname + "said" + message);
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
