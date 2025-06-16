package org.example.Network.Client;

import org.example.Main.ServerManager;
import org.example.Network.Lobby.Lobby;
import org.example.Network.RequestHandlers.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Set;

public class ClientHandler implements Runnable, VirtualView {
    private final Socket socket;
    ServerManager manager;
    String nickname;
    BufferedReader in;
    PrintWriter out;

    private static final String errS = "\u001B[31m";
    private static final String errF = "\u001B[0m";

    public ClientHandler(Socket socket) {
        this.socket = socket;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        try {
            boolean joined = false;
            do{
                int choice = chooseMode();
                String gameName;
                if (choice == 1)
                    gameName = selectGame();
                else
                    gameName = selectGameName();

                manager = Lobby.getExisting(gameName);

                try{
                    manager.connect(this);
                    joined = true;
                } catch (IllegalAccessException e) {
                    out.println(errS + e.getMessage() + errF);
                }
            }while(!joined);

            String input;
            do{
                try{
                    input = in.readLine();
                } catch (IOException e) {
                    break;
                }
                if(input == null)
                    break;

                String[] phrase = input.split("\\s+");
                if(input.isEmpty())
                    continue;

                String actionToBePerformed = phrase[0];

                switch(actionToBePerformed){
                    case "-help":{
                        manager.createNewRequest(new GetHelpRequest(nickname));
                        break;
                    }
                    case "print":{
                        if(phrase.length == 3 && phrase[1].equals("ship") && phrase[2].equals("legend"))
                            manager.createNewRequest(new GetShipLegend(nickname));
                        else if(phrase.length == 2 && phrase[1].equals("ship"))
                            manager.createNewRequest(new PrintShipRequest(nickname));
                        else out.println(errS + "Correct input: " + errF + "'print ship legend'" + errS + " OR " + errF + "'print ship'" );
                        break;
                    }
                    case "activate":{
                        if(phrase.length == 3 && isInteger(phrase[1]) && isInteger(phrase[2]))
                            manager.createNewRequest(new ActivateRequest(nickname, Integer.parseInt(phrase[1]), Integer.parseInt(phrase[2])));
                        else
                            out.println(errS + "Correct input: " + errF + "'activate <row> <col>'");
                        break;
                    }
                    case "add":{
                        if (phrase.length == 5 && phrase[1].equals("cargo") && isColor(phrase[2]) && isInteger(phrase[3]) && isInteger(phrase[4]))
                            manager.createNewRequest(new AddCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else if (phrase.length == 4 && phrase[1].equals("battery") && isInteger(phrase[2]) && isInteger(phrase[3]) )
                            manager.createNewRequest(new AddBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else
                            out.println(errS + "Correct input: " + errF + "'add battery <row> <col>'" + errS + " OR " + errF + "'add cargo <color> <row> <col>'");
                        break;
                    }
                    case "book":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new BookComponentRequest(nickname));
                        else out.println(errS + "Correct input: " + errF + "'book component'");
                        break;
                    }
                    case "choose":{
                        if (phrase.length == 4 && phrase[1].equals("cabin") && isInteger(phrase[2]) && isInteger(phrase[3]))
                            manager.createNewRequest(new ChooseCabineRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && isInteger(phrase[3]) && isInteger(phrase[4]) && phrase[5].equals("+") && phrase[6].equals("battery") && isInteger(phrase[7]) && isInteger(phrase[8]))
                            manager.createNewRequest(new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        else if (phrase.length == 3 && phrase[1].equals("planet") && isInteger(phrase[2]))
                            manager.createNewRequest(new ChoosePlanetRequest(nickname, Integer.parseInt(phrase[2])));
                        else
                            out.println(errS + "Correct input: " + errF + "'choose cabin <row> <col>'" + errS + " OR " + errF + "'choose double engine <row> <col> + battery <row> <col>'" + errS + " OR " + errF + "'choose planet <integer>'");
                        break;
                    }
                    case "declare":{
                        if (phrase.length == 5 && phrase[1].equals("double") && phrase[2].equals("cannon") && isInteger(phrase[3]) && isInteger(phrase[4]))
                            manager.createNewRequest(new DeclareDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("cannon") && isInteger(phrase[3]) && isInteger(phrase[4]) && phrase[5].equals("+") && phrase[6].equals("battery") && isInteger(phrase[7]) && isInteger(phrase[8]))
                            manager.createNewRequest(new DeclareDoubleCannon2Request(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        else
                            out.println(errS + "Correct input: " + errF + "'declare double cannon <row> <col>'" + errS + " OR " + errF + "'declare double cannon <row> <col> + battery <row> <col>'");
                        break;
                    }
                    case "deselect":{
                        if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("cannon") && isInteger(phrase[3]) && isInteger(phrase[4]) && phrase[5].equals("+") && phrase[6].equals("battery") && isInteger(phrase[7]) && isInteger(phrase[8]))
                            manager.createNewRequest(new DeselectDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && isInteger(phrase[3]) && isInteger(phrase[4]) && phrase[5].equals("+") && phrase[6].equals("battery") && isInteger(phrase[7]) && isInteger(phrase[8]))
                            manager.createNewRequest(new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        else
                            out.println(errS + "Correct input: " + errF + "'deselect double cannon <row> <col> + battery <row> <col>'" + errS + " OR " + errF + "'deselect double engine <row> <col> + battery <row> <col>'");
                        break;
                    }
                    case "draw":{
                        if (phrase.length == 2 && phrase[1].equals("card"))
                            manager.createNewRequest(new DrawCardRequest(nickname));
                        else out.println(errS + "Correct input: " + errF + "'draw card'");
                        break;
                    }
                    case "state":{
                        manager.createNewRequest(new GetCurrentStateRequest(nickname));
                        break;
                    }
                    case "leave":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new LeaveComponentRequest(nickname));
                        else out.println(errS + "Correct input: " + errF + "'leave component'");
                        break;
                    }
                    case "pass":{
                        manager.createNewRequest(new PassRequest(nickname));
                        break;
                    }
                    case "pick":{
                        if(phrase.length == 3 && phrase[1].equals("deck") && isInteger(phrase[2]))
                            manager.createNewRequest(new PickSmallDeckRequest(nickname, Integer.parseInt(phrase[2])));
                        else
                            out.println(errS + "Correct input: " + errF + "'pick deck <integer>'");
                        break;
                    }
                    case "put":{
                        if(phrase.length == 4 && phrase[1].equals("component") && isInteger(phrase[2]) && isInteger(phrase[3])){
                            manager.createNewRequest(new PrintShipRequest(nickname));
                            manager.createNewRequest(new PutComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        }
                        else out.println(errS + "Correct input: " + errF + "'put component <row> <col>'");
                        break;
                    }
                    case "ready":{
                        manager.createNewRequest(new ReadyRequest(nickname));
                        break;
                    }
                    case "remove":{
                        if (phrase.length == 4 && phrase[1].equals("battery") && isInteger(phrase[2]) && isInteger(phrase[3]))
                            manager.createNewRequest(new RemoveBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else if (phrase.length == 5 && phrase[1].equals("cargo") && isColor(phrase[2]) && isInteger(phrase[3]) && isInteger(phrase[4]))
                            manager.createNewRequest(new RemoveCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else
                            out.println(errS + "Correct input: " + errF + "'remove battery <row> <col>'" + errS + " OR " + errF + "'remove cargo <color> <row> <col>'");
                        break;
                    }
                    case "shift":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new ShiftComponentRequest(nickname));
                        else out.println(errS + "Correct input: " + errF + "'shift component'");
                        break;
                    }
                    case "show":{
                        if(phrase.length == 3 && phrase[1].equals("uncovered") && phrase[2].equals("component"))
                            manager.createNewRequest(new ShowUncoveredComponent(nickname));
                        else if(phrase.length == 3 && phrase[1].equals("booked") && phrase[2].equals("components"))
                            manager.createNewRequest(new PrintBookedComponent(nickname));
                        else out.println(errS + "Correct input: " + errF + "'show uncovered component'" + errS + " OR " + errF + "'show booked components'");
                        break;
                    }
                    case "start":{
                        if(phrase.length == 2 && phrase[1].equals("game"))
                            manager.createNewRequest(new StartGameRequest(nickname));
                        else out.println(errS + "Correct input: " + errF + "'start game'");
                        break;
                    }
                    case "take":{
                        if(phrase.length == 4 && phrase[1].equals("uncovered") && phrase[2].equals("component") && isInteger(phrase[3]))
                            manager.createNewRequest(new TakeUncoveredComponent(nickname, Integer.parseInt(phrase[3])));
                        else if(phrase.length == 2 && phrase[1].equals("component")){
                            out.println("Taking component...");
                            manager.createNewRequest(new TakeComponentRequest(nickname));
                            manager.createNewRequest(new PrintShipRequest(nickname));
                        }
                        else if(phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component") && isInteger(phrase[3]))
                            manager.createNewRequest(new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
                        else out.println(errS + "Correct input: " + errF + "'take uncovered component <integer>'" + errS + " OR " + errF + "'take component'" + errS + " OR " + errF + "'take booked component <integer>'");
                        break;
                    }
                    case "throw":{
                        if(phrase.length == 2 && phrase[1].equals("dices"))
                            manager.createNewRequest(new ThrowDicesRequest(nickname));
                        else out.println(errS + "Correct input: " + errF + "'throw dices'");
                        break;
                    }
                    case "-chat":{
                        if (phrase.length >= 2){
                            String message = input.substring(input.indexOf(" ") + 1);
                            manager.chat(nickname, message);
                        }
                        else
                            out.println(errS + "Correct input: " + errF + "'-chat <message>'");
                        break;
                    }
                    default: {
                        out.println(errS + input + " command does not exist! Type '-help' to see all available commands." + errF);
                        break;
                    }
                }
            } while(!input.equals("quit"));
        } finally {
            try {
                socket.close();
            }
            catch (IOException e) {
                throw new RuntimeException(e);
            }
            manager.manageDisconnection(this);
        }
    }

    public boolean isColor(String s){
        return s.equals("r") || s.equals("b") || s.equals("y") || s.equals("g");
    }

    public boolean isInteger(String s) {
        try {
            Integer.parseInt(s);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public void associatePlayer(String nick, String color, int level) {
        this.nickname = nick;
    }

    @Override
    public int chooseMode() {
        int choice = -1;
        do {
            out.println("1 -> Join existing game\n2 -> Create new game");
            try {
                String line = in.readLine();
                choice = Integer.parseInt(line.trim());
                if(choice != 1 && choice != 2)
                    out.println(errS + "Invalid input" + errF);
            } catch (NumberFormatException e) {
                out.println(errS + "Invalid input" + errF);
            } catch (IOException e) {
                out.println("Connection error.");
            }
        } while (choice != 1 && choice != 2);

        return choice;
    }

    @Override
    public void ping() {
        // Empty implementation for TCP - ping is handled differently
    }

    @Override
    public String selectNickname() {
        try{
            return in.readLine();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int selectLevel() {
        int level = -1;
        do{
            out.println("Select level (1 or 2):");
            try{
                String line = in.readLine().trim();
                level = Integer.parseInt(line);
                if(level != 1 && level != 2) {
                    out.println(errS + "Invalid level. Please select 1 or 2." + errF);
                }
            } catch (NumberFormatException e) {
                out.println(errS + "Invalid input. Please enter a number." + errF);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }while(level != 1 && level != 2);

        return level;
    }

    @Override
    public int selectPlayersNumber() {
        int playersNumber = -1;
        do {
            out.println("Select the number of players (2-4): ");
            try{
                String line = in.readLine().trim();
                playersNumber = Integer.parseInt(line);
                if(playersNumber < 2 || playersNumber > 4) {
                    out.println(errS + "Invalid number. Please select between 2 and 4." + errF);
                }
            } catch (NumberFormatException e) {
                out.println(errS + "Invalid input. Please enter a number." + errF);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        } while (playersNumber < 2 || playersNumber > 4);

        return playersNumber;
    }

    @Override
    public String selectColor(List<String> availableColors) {
        out.println("Select player color from available colors:");
        for (String c : availableColors) {
            switch (c) {
                case "r":
                    out.println("r -> red");
                    break;
                case "g":
                    out.println("g -> green");
                    break;
                case "b":
                    out.println("b -> blue");
                    break;
                case "y":
                    out.println("y -> yellow");
                    break;
            }
        }

        String color = null;
        try {
            while (true) {
                String line = in.readLine();
                if (line == null) {
                    return availableColors.getFirst();
                }
                line = line.trim().toLowerCase();
                if (availableColors.contains(line)) {
                    color = line;
                    break;
                } else {
                    out.println(errS + "Color not available. Please choose a valid color." + errF);
                }
            }
        } catch (IOException e) {
            return availableColors.getFirst();
        }

        return color;
    }

    @Override
    public String selectGame(){
        Set<String> activeGames = Lobby.getActiveGames();
        if (activeGames.isEmpty()) {
            out.println(errS + "No active games available, create a new one." + errF);
            return selectGameName();
        }
        String gameName;
        do {
            out.println("Insert the name of the game you want to join in among these:");
            for (String activeGame : activeGames)
                out.println("Room: " + activeGame);

            try {
                gameName = in.readLine();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
            if (!activeGames.contains(gameName)) {
                out.println(errS + "This game does not exist! Try again." + errF);
            }
        } while (!activeGames.contains(gameName));

        return gameName;
    }

    @Override
    public String selectGameName(){
        out.println("Insert your game's name:");
        String gameName;
        try {
            gameName = in.readLine();
            Lobby.createNew(gameName);
            return gameName;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void setGameName(String gameName){
        // Empty implementation - TCP clients don't need to store game name separately
    }

    @Override
    public void onGameStateChanged(String newStateName) throws RemoteException {
        out.println("GAME_STATE:" + newStateName);
    }

    @Override
    public void onPlayerAction(String playerNick, String action, String details) throws RemoteException {
        out.println("PLAYER_ACTION:" + playerNick + "|" + action + "|" + (details != null ? details : ""));
    }

    @Override
    public void onShipUpdated(String playerNick) throws RemoteException {
        out.println("SHIP_UPDATE:" + playerNick);
    }

    @Override
    public void onComponentsUpdated() throws RemoteException {
        out.println("COMPONENTS_UPDATE");
    }

    @Override
    public void refreshView() throws RemoteException {
        out.println("REFRESH_VIEW");
    }

    @Override
    public void receiveMessage(String message) {
        out.println("NOTIFICATION:" + message);
    }

    @Override
    public void receiveError(String err) {
        out.println("ERROR:" + err);
    }
}