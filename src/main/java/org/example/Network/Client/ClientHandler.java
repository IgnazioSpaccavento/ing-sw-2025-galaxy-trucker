package org.example.Network.Client;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.GameState;
import org.example.Components.BatteryComponent;
import org.example.Components.CargoHold;
import org.example.Main.ServerManager;
import org.example.Network.RequestHandlers.*;
import org.example.Network.Server.TCPServer;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

import static java.awt.Color.*;
import static java.awt.Color.yellow;

public class ClientHandler implements Runnable, VirtualView {
    private final Socket socket;
    ServerManager manager;
    String nickname;
    Player associatedPlayer;
    BufferedReader in;
    PrintWriter out;

    public ClientHandler(Socket socket, ServerManager manager) {
        this.socket = socket;
        this.manager = manager;
    }

    @Override
    public void run() {
        try {
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            out = new PrintWriter(socket.getOutputStream(), true);

            try{
                manager.connect(this);
            } catch (IllegalAccessException e) {
                out.println(e.getMessage());
                try {
                    socket.close();
                } catch (IOException e1) {
                    System.err.println("Error closing socket: " + e.getMessage());
                }
                return;
            }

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
                        if(phrase.length == 2 && phrase[1].equals("ship"))
                            manager.createNewRequest(new PrintShipRequest(nickname));
                        break;
                    }
                    case "activate":{
                        if(phrase.length == 3){
                            int x = Integer.parseInt(phrase[1]);
                            int y = Integer.parseInt(phrase[2]);
                            manager.createNewRequest(new ActivateRequest(nickname, x, y));
                        } else{
                            System.err.println("Correct input: activate <row> <col>");
                        }
                        break;
                    }
                    case "add":{
                        if (phrase.length >= 2 && phrase[1].equals("cargo")) {
                            if (phrase.length == 5)
                                manager.createNewRequest(new AddCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                            else
                                System.err.println("Correct input: add cargo <color> <row> <col>");
                        } else if (phrase.length == 4 && phrase[1].equals("battery"))
                            manager.createNewRequest(new AddBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else
                            System.err.println("Correct input: add battery <row> <col>");
                        break;
                    }
                    case "book":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new BookComponentRequest(nickname));
                        break;
                    }
                    case "choose":{
                        if (phrase.length == 3 && phrase[1].equals("planet")){
                            manager.createNewRequest(new ChoosePlanetRequest(nickname, Integer.parseInt(phrase[2])));
                        }
                        if (phrase.length >= 2 && phrase[1].equals("cabin") && phrase.length == 4){
                            manager.createNewRequest(new ChooseCabineRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        }
                        else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && phrase[5].equals("+") && phrase[6].equals("battery")){
                            manager.createNewRequest(new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        }
                        else if (phrase.length == 4 && phrase[1].equals("planet")){
                            /// ////////////
                            // DA IMPLEMENTARE
                            /// ////////////
                        }
                        else
                            System.err.println("Invalid 'choose' command.");
                        break;
                    }
                    case "declare":{
                        if (phrase.length >= 3 && phrase[1].equals("double") && phrase[2].equals("cannon")) {
                            if (phrase.length == 5){
                                manager.createNewRequest(new DeclareDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                            }
                            else if (phrase.length == 7){
                                manager.createNewRequest(new DeclareDoubleCannon2Request(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                            }
                            else{
                                System.err.println("Correct input: declare double cannon <row> <col> ([+ battery <row> <col>])");
                            }
                        }
                        break;
                    }
                    case "deselect":{
                        if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("cannon") && phrase[5].equals("+") && phrase[6].equals("battery"))
                            manager.createNewRequest(new DeselectDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && phrase[5].equals("+") && phrase[6].equals("battery"))
                            manager.createNewRequest(new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        else
                            System.err.println("> Invalid 'deselect' command usage.");
                        break;

                    }
                    case "draw":{
                        if (phrase.length == 2 && phrase[1].equals("card"))
                            manager.createNewRequest(new DrawCardRequest(nickname));
                        break;
                    }
                    case "state":{
                        manager.createNewRequest(new GetCurrentStateRequest(nickname));
                        break;
                    }
                    case "leave":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new LeaveComponentRequest(nickname));
                        break;
                    }
                    case "pass":{
                        manager.createNewRequest(new PassRequest(nickname));
                        break;
                    }
                    case "pick":{
                        if(phrase.length == 3 && phrase[1].equals("deck")){
                            manager.createNewRequest(new PickSmallDeckRequest(nickname, Integer.parseInt(phrase[2])));
                        }
                        else
                            System.err.println("Correct input: pick deck <integer>");
                        break;
                    }
                    case "put":{
                        if(phrase.length == 4 && phrase[1].equals("component")){
                            manager.printShip(nickname);
                            manager.createNewRequest(new PutComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        }
                        manager.printShip(nickname);
                        break;
                    }
                    case "ready":{
                        manager.createNewRequest(new ReadyRequest(nickname));
                        break;
                    }
                    case "remove":{
                        if (phrase.length >= 2 && phrase[1].equals("battery") && phrase.length == 4)
                            manager.createNewRequest(new RemoveBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        else if (phrase[1].equals("cargo") && phrase.length == 5)
                            manager.createNewRequest(new RemoveCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else
                            System.err.println("Correct input: > Usage: remove battery <row> <col> OR remove cargo <color> <row> <col>");
                        break;
                    }
                    case "shift":{
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new ShiftComponentRequest(nickname));
                        break;
                    }
                    case "show":{
                        if(phrase.length == 3 && phrase[1].equals("uncovered") && phrase[2].equals("component"))
                            manager.createNewRequest(new ShowUncoveredComponent(nickname));
                        if(phrase.length == 3 && phrase[1].equals("booked") && phrase[2].equals("components"))
                            manager.createNewRequest(new PrintBookedComponent(nickname));
                        break;
                    }
                    case "start":{
                        if(phrase.length == 2 && phrase[1].equals("game"))
                            manager.createNewRequest(new StartGameRequest(nickname));
                        break;
                    }
                    case "take":{
                        if(phrase.length == 4 && phrase[1].equals("uncovered") && phrase[2].equals("component"))
                            manager.createNewRequest(new TakeUncoveredComponent(nickname, Integer.parseInt(phrase[3])));
                        if(phrase.length == 2 && phrase[1].equals("component"))
                            manager.createNewRequest(new TakeComponentRequest(nickname));
                        else if(phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")){
                            manager.createNewRequest(new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
                        }
                        break;
                    }
                    case "throw":{
                        if(phrase.length == 2 && phrase[1].equals("dices"))
                            manager.createNewRequest(new ThrowDicesRequest(nickname));
                        break;
                    }
                    case "-chat":{
                        if (phrase.length >= 2) {
                            String message = input.substring(input.indexOf(" ") + 1);
                            manager.chat(nickname, message);
                        } else {
                            System.err.println("Correct input: chat <message>");
                        }
                        break;
                    }
                    default: {
                        System.out.println(input + " command does not exist! Type '-help' to see all available commands.");
                        break;
                    }
                }
            } while(!input.equals("quit"));
        } catch (IOException e) {
            System.err.println("IO error with: " + nickname + ": " + e.getMessage());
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

    @Override
    public void associatePlayer(String nick, String color, int level) {
        this.nickname = nick;
    }

    @Override
    public void ping() {

    }

    @Override
    public void receiveMessage(String message) {
        out.println(message);
    }

    @Override
    public void receiveError(String err) {
        out.println("Error: " + err);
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
    public int selectGame() {
        try{
            return in.read()-1;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public int selectLevel() {
        int level;
        do{
            out.println("Select level (1 or 2):");
            try{
                String line = in.readLine().trim();
                level = Integer.parseInt(line);
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }while(level != 1 && level != 2);

        return level;
    }


    @Override
    public int selectPlayersNumber() {
        int playersNumber;
        do {
            out.println("Select the number of players (2-4): ");
            try{
                String line = in.readLine().trim();
                playersNumber = Integer.parseInt(line);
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
                    return availableColors.get(0);
                }
                line = line.trim().toLowerCase();
                if (availableColors.contains(line)) {
                    color = line;
                    break;
                } else {
                    out.println("Color not available. Please choose a valid color.");
                }
            }
        } catch (IOException e) {
            return availableColors.get(0);
        }

        return color;
    }

}
