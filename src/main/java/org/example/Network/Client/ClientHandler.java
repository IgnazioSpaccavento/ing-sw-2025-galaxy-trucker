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

import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import static java.awt.Color.*;
import static java.awt.Color.yellow;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final TCPServer server;
    private boolean isFirstClient = false;
    private PrintWriter out;

    public ClientHandler(Socket socket, TCPServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try (
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true)
        ) {
            this.out = out;

            synchronized (server) {
                if (server.getNicknames().isEmpty()) {
                    out.println("Welcome to Galaxy Trucker!");
                    out.println("> Select the number of players (2-4):");
                    int maxPlayers = Integer.parseInt(in.readLine().trim());
                    server.setMaxPlayers(maxPlayers);

                    int level;
                    do {
                        out.println("Select level (1 or 2):");
                        level = Integer.parseInt(in.readLine().trim());
                    } while (level != 1 && level != 2);
                    server.setLevel(level);
                    out.println("> Game setup completed.");
                }
            }

            String nickname;
            do {
                out.println("> Select a nickname:");
                nickname = in.readLine();
                if (nickname == null) return;

                nickname = nickname.trim();

                synchronized (server.getNicknames()) {
                    if (server.getNicknames().contains(nickname)) {
                        out.println("> Nickname already taken. Please choose another.");
                        nickname = null;
                    } else {
                        server.getNicknames().add(nickname);
                    }
                }
            } while (nickname == null);
            out.println("> Nickname accepted: " + nickname);

            List<String> availableColors;
            Color chosenColor;
            do {
                availableColors = getAvailableColorCodes();
                out.println("Select player color from available colors:");
                for (String c : availableColors) {
                    switch (c) {
                        case "r" -> out.println("r -> red");
                        case "g" -> out.println("g -> green");
                        case "b" -> out.println("b -> blue");
                        case "y" -> out.println("y -> yellow");
                    }
                }

                out.flush();

                String colorCode = in.readLine().trim().toLowerCase();

                if (!availableColors.contains(colorCode)) {
                    out.println("Color not available. Please choose a valid color.");
                    continue;
                }

                chosenColor = stringToColor(colorCode);
                break;

            } while (true);

            server.addPlayer(nickname, chosenColor);
            Player player = server.getGame().getPlayerFromNickname2(nickname);
            Ship ship = player.getShip();

            out.println("> Connected!");
            server.broadcastExcept(nickname + " joined the Game!", out);

            String line;
            while ((line = in.readLine()) != null) {
                switch (line) {
                    case "-help": {
                        GameState currentState = server.getGame().getCurrState();
                        String helpText = currentState.getAvailableCommands();

                        out.println("Available Commands:");
                        out.println(helpText);
                        break;
                    }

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
                        break;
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
                        break;
                    }
                    case "book component":{
                        try{
                            server.getController().bookComponent(player);
                            Component booked = player.getShip().getBookedComponents().getLast();
                            out.println("Successfully booked " + booked.showComponent());
                        } catch(IllegalCallerException | NullPointerException e){
                            out.println("ERROR: " + e.getMessage());
                        }
                        break;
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
                        break;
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
                        break;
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
                        break;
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
                        break;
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
                        break;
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
                        break;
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
                        break;
                    }
                    case "draw card":{
                        out.print("> ");
                        try{
                            AdventureCard card = server.getController().drawCard(player);
                            server.broadcast(nickname + " has drawn " + card.showCard());
                        } catch (IllegalStateException | NullPointerException e){
                            out.println("ERROR: " + e.getMessage());
                        }
                        break;
                    }
                    case "state":{
                        GameState state = server.getGame().getCurrState();
                        out.println("Current state: " + state.stateToString());
                        break;
                    }
                    case "leave component":{
                        try{
                            server.getController().leaveComponent(player);
                            out.println("You left the component!");
                        } catch(IllegalStateException | NullPointerException e){
                            out.println("ERROR: " + e.getMessage());
                        }
                        break;
                    }
                    case "pass":{
                        out.println("> ");
                        try{
                            server.getController().pass(player);
                        } catch (IllegalStateException | IllegalArgumentException e){
                            out.println("ERROR: " + e.getMessage());
                        }
                        break;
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
                        break;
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
                        break;
                    }
                    case "ready":{
                        out.print("> ");
                        try{
                            server.getController().ready(player);
                        } catch (IllegalStateException | IllegalArgumentException e){
                            out.println("ERROR: " + e.getMessage());
                        }
                        break;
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
                        break;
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
                        break;
                    }
                    case "print ship": {
                        try {
                            String shipRepresentation = server.getController().printShip(player);
                            for (String linePart : shipRepresentation.split("\n")) {
                                out.println(linePart);
                            }
                        } catch (Exception e) {
                            out.println("ERROR: " + e.getMessage());
                        }
                        break;
                    }
                    case "shift component":{
                        try{
                            server.getController().shiftClockWise90(player);
                            out.println("SUCCES: Component shifted!");
                        }catch(NullPointerException e){
                            out.println("ERROR: " + e.getMessage());
                        }
                        break;
                    }
                    case "start game": {
                        if (!nickname.equals(server.getNicknames().get(0))) {
                            out.println("ERROR: Only " + server.getNicknames().get(0) + " can start the game!");
                            break;
                        }

                        if (server.getNicknames().size() < server.getNumPlayers()) {
                            out.println("Waiting for " + (server.getNumPlayers() - server.getNicknames().size()) + " players before starting.");
                            break;
                        }

                        try {
                            server.getGame().start();
                            server.broadcast(nickname + " started the Game!");
                        } catch (Exception e) {
                            out.println("ERROR: " + e.getMessage());
                        }
                        break;
                    }
                    case "take component":{
                        synchronized (server.getController()) {
                            try {
                                server.getController().takeComponent(player);
                                out.println("SUCCESS: You picked a: " + player.getShip().getTookComponent().showComponent());
                            } catch (IllegalStateException | NullPointerException e) {
                                out.println("ERROR: " + e.getMessage());
                                break;
                            }
                        }
                        break;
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
                        break;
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

    private List<String> getAvailableColorCodes() {
        List<String> availableColors = new ArrayList<>(List.of("r", "g", "b", "y"));

        for (String nickname : server.getNicknames()) {
            try {
                Player p = server.getGame().getPlayerFromNickname2(nickname);
                Color c = p.getColor();
                if (c.equals(Color.red))    availableColors.remove("r");
                if (c.equals(Color.green))  availableColors.remove("g");
                if (c.equals(Color.blue))   availableColors.remove("b");
                if (c.equals(Color.yellow)) availableColors.remove("y");
            } catch (IllegalStateException e) {
            }
        }

        return availableColors;
    }


}
