package org.example.Network.Client;

import static java.awt.Color.*;
import java.rmi.server.*;
import java.awt.Color;
import java.util.*;
import java.rmi.*;

import org.example.Network.RequestHandlers.*;
import org.example.Network.Server.*;
import org.example.*;
import org.example.View.ViewController;

public class RMIClient extends UnicastRemoteObject implements VirtualView {
    final VirtualServer stub;
    final ViewController ui;
    Player associatedPlayer;
    private String gameName;

    public RMIClient(VirtualServer stub, ViewController ui) throws RemoteException {
        this.stub = stub;
        this.ui = ui;
    }

    @Override
    public void run() throws RemoteException {
        boolean joined = false;
        do{
            try{
                stub.connect(this);
                joined = true;
            } catch (IllegalAccessException e){
                receiveError(e.getMessage());
            }
        }while(!joined);

        String nickname = associatedPlayer.getNickname();
        String input;
        do {
            input = ui.getUserInput("> ");
            String[] phrase = input.split("\\s+");
            if(input.isEmpty())
                continue;

            String actionToBePerformed = phrase[0];

            switch (actionToBePerformed){
                case "-help":{
                    stub.createNewRequest(gameName, new GetHelpRequest(nickname));
                    break;
                }
                case "print":{
                    if(phrase.length == 3 && phrase[1].equals("ship") && phrase[2].equals("legend"))
                        stub.createNewRequest(gameName, new GetShipLegend(nickname));
                    else if(phrase.length == 2 && phrase[1].equals("ship"))
                        stub.createNewRequest(gameName, new PrintShipRequest(nickname));
                    else
                        ui.displayError("Correct input: 'print ship legend' OR 'print ship'");
                    break;
                }
                case "activate":{
                    if(phrase.length == 3){
                        try {
                            int x = Integer.parseInt(phrase[1]);
                            int y = Integer.parseInt(phrase[2]);
                            stub.createNewRequest(gameName, new ActivateRequest(nickname, x, y));
                        } catch (NumberFormatException e) {
                            ui.displayError("Correct input: activate <row> <col>");
                        }
                    } else{
                        ui.displayError("Correct input: activate <row> <col>");
                    }
                    break;
                }
                case "add":{
                    if (phrase.length >= 2 && phrase[1].equals("cargo")) {
                        if (phrase.length == 5) {
                            try {
                                stub.createNewRequest(gameName, new AddCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                            } catch (NumberFormatException e) {
                                ui.displayError("Correct input: add cargo <color> <row> <col>");
                            }
                        } else
                            ui.displayError("Correct input: add cargo <color> <row> <col>");
                    } else if (phrase.length == 4 && phrase[1].equals("battery")) {
                        try {
                            stub.createNewRequest(gameName, new AddBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Correct input: add battery <row> <col>");
                        }
                    } else
                        ui.displayError("Correct input: add battery <row> <col> OR add cargo <color> <row> <col>");
                    break;
                }
                case "book":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(gameName, new BookComponentRequest(nickname));
                    else
                        ui.displayError("Correct input: book component");
                    break;
                }
                case "choose":{
                    if (phrase.length >= 2 && phrase[1].equals("cabin") && phrase.length == 4){
                        try {
                            stub.createNewRequest(gameName, new ChooseCabineRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid coordinates");
                        }
                    }
                    else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && phrase[5].equals("+") && phrase[6].equals("battery")){
                        try {
                            stub.createNewRequest(gameName, new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid coordinates");
                        }
                    }
                    else if (phrase.length == 3 && phrase[1].equals("planet")){
                        try {
                            stub.createNewRequest(gameName, new ChoosePlanetRequest(nickname, Integer.parseInt(phrase[2])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid planet index");
                        }
                    }
                    else
                        ui.displayError("Invalid 'choose' command.");
                    break;
                }
                case "declare":{
                    if (phrase.length >= 3 && phrase[1].equals("double") && phrase[2].equals("cannon")) {
                        if (phrase.length == 5){
                            try {
                                stub.createNewRequest(gameName, new DeclareDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                            } catch (NumberFormatException e) {
                                ui.displayError("Invalid coordinates");
                            }
                        }
                        else if (phrase.length == 9 && phrase[5].equals("+") && phrase[6].equals("battery")){
                            try {
                                stub.createNewRequest(gameName, new DeclareDoubleCannon2Request(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                            } catch (NumberFormatException e) {
                                ui.displayError("Invalid coordinates");
                            }
                        }
                        else{
                            ui.displayError("Correct input: declare double cannon <row> <col> ([+ battery <row> <col>])");
                        }
                    } else {
                        ui.displayError("Correct input: declare double cannon <row> <col> ([+ battery <row> <col>])");
                    }
                    break;
                }
                case "deselect":{
                    if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("cannon") && phrase[5].equals("+") && phrase[6].equals("battery")) {
                        try {
                            stub.createNewRequest(gameName, new DeselectDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid coordinates");
                        }
                    } else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && phrase[5].equals("+") && phrase[6].equals("battery")) {
                        try {
                            stub.createNewRequest(gameName, new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid coordinates");
                        }
                    } else
                        ui.displayError("Invalid 'deselect' command usage.");
                    break;
                }
                case "draw":{
                    if (phrase.length == 2 && phrase[1].equals("card"))
                        stub.createNewRequest(gameName, new DrawCardRequest(nickname));
                    else
                        ui.displayError("Correct input: draw card");
                    break;
                }
                case "state":{
                    stub.createNewRequest(gameName, new GetCurrentStateRequest(nickname));
                    break;
                }
                case "leave":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(gameName, new LeaveComponentRequest(nickname));
                    else
                        ui.displayError("Correct input: leave component");
                    break;
                }
                case "pass":{
                    stub.createNewRequest(gameName, new PassRequest(nickname));
                    break;
                }
                case "pick":{
                    if(phrase.length == 3 && phrase[1].equals("deck")){
                        try {
                            stub.createNewRequest(gameName, new PickSmallDeckRequest(nickname, Integer.parseInt(phrase[2])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Correct input: pick deck <integer>");
                        }
                    }
                    else
                        ui.displayError("Correct input: pick deck <integer>");
                    break;
                }
                case "put":{
                    if(phrase.length == 4 && phrase[1].equals("component")){
                        try {
                            stub.printShip(gameName, nickname);
                            stub.createNewRequest(gameName, new PutComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Correct input: put component <row> <col>");
                        }
                    } else {
                        ui.displayError("Correct input: put component <row> <col>");
                    }
                    break;
                }
                case "ready":{
                    stub.createNewRequest(gameName, new ReadyRequest(nickname));
                    break;
                }
                case "remove":{
                    if (phrase.length >= 2 && phrase[1].equals("battery") && phrase.length == 4) {
                        try {
                            stub.createNewRequest(gameName, new RemoveBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid coordinates");
                        }
                    } else if (phrase.length >= 2 && phrase[1].equals("cargo") && phrase.length == 5) {
                        try {
                            stub.createNewRequest(gameName, new RemoveCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid coordinates");
                        }
                    } else
                        ui.displayError("Correct input: remove battery <row> <col> OR remove cargo <color> <row> <col>");
                    break;
                }
                case "shift":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(gameName, new ShiftComponentRequest(nickname));
                    else
                        ui.displayError("Correct input: shift component");
                    break;
                }
                case "show":{
                    if(phrase.length == 3 && phrase[1].equals("uncovered") && phrase[2].equals("component"))
                        stub.createNewRequest(gameName, new ShowUncoveredComponent(nickname));
                    else if(phrase.length == 3 && phrase[1].equals("booked") && phrase[2].equals("components"))
                        stub.createNewRequest(gameName, new PrintBookedComponent(nickname));
                    else
                        ui.displayError("Correct input: 'show uncovered component' OR 'show booked components'");
                    break;
                }
                case "start":{
                    if(phrase.length == 2 && phrase[1].equals("game"))
                        stub.createNewRequest(gameName, new StartGameRequest(nickname));
                    else
                        ui.displayError("Correct input: start game");
                    break;
                }
                case "take":{
                    if(phrase.length == 4 && phrase[1].equals("uncovered") && phrase[2].equals("component")) {
                        try {
                            stub.createNewRequest(gameName, new TakeUncoveredComponent(nickname, Integer.parseInt(phrase[3])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid component index");
                        }
                    } else if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(gameName, new TakeComponentRequest(nickname));
                    else if(phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")){
                        try {
                            stub.createNewRequest(gameName, new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
                        } catch (NumberFormatException e) {
                            ui.displayError("Invalid component index");
                        }
                    } else
                        ui.displayError("Correct input: 'take uncovered component <integer>' OR 'take component' OR 'take booked component <integer>'");
                    break;
                }
                case "throw":{
                    if(phrase.length == 2 && phrase[1].equals("dices"))
                        stub.createNewRequest(gameName, new ThrowDicesRequest(nickname));
                    else
                        ui.displayError("Correct input: throw dices");
                    break;
                }
                case "-chat":{
                    if (phrase.length >= 2) {
                        String message = input.substring(input.indexOf(" ") + 1);
                        stub.chat(gameName, nickname, message);
                    } else {
                        ui.displayError("Correct input: -chat <message>");
                    }
                    break;
                }
                default: {
                    ui.displayMessage(input + " command does not exist! Type '-help' to see all available commands.");
                    break;
                }
            }
        } while (!input.equals("quit"));

        System.exit(1);
    }

    @Override
    public void setGameName(String gameName) throws RemoteException{
        this.gameName = gameName;
    }

    @Override
    public void associatePlayer(String nick, String color, int level) throws RemoteException{
        Color pColor = switch (color) {
            case "red" -> red;
            case "green" -> green;
            case "blue" -> blue;
            case "yellow" -> yellow;
            default -> black;
        };

        this.associatedPlayer = new Player(nick, pColor, level);
    }

    @Override
    public int chooseMode() throws RemoteException {
        List<String> options = Arrays.asList("Join existing game", "Create new game");
        return ui.selectFromOptions("Choose mode:", options) + 1;
    }

    @Override
    public void ping() throws RemoteException {

    }

    @Override
    public void receiveMessage(String message) throws RemoteException{
        ui.displayMessage(message);
    }

    @Override
    public void receiveError(String err) throws RemoteException {
        ui.displayError(err);
    }

    @Override
    public String selectNickname() throws RemoteException{
        return ui.getUserInput("Select a nickname: ");
    }

    @Override
    public String selectGame() throws RemoteException{
        return ui.getUserInput("Insert the name of the game you want to join: ");
    }

    @Override
    public String selectGameName() throws RemoteException {
        this.gameName = ui.getUserInput("Insert your game's name: ");
        return gameName;
    }

    @Override
    public int selectLevel() throws RemoteException {
        int level;
        do {
            level = ui.getIntInput("Select level (1 or 2): ");
            if (level == 1 || level == 2) {
                return level;
            }
            ui.displayError("Invalid level. Please select 1 or 2.");
        } while (true);
    }

    @Override
    public int selectPlayersNumber() throws RemoteException {
        int playersNumber;
        do {
            playersNumber = ui.getIntInput("Select the number of players (2-4): ");
            if (playersNumber >= 2 && playersNumber <= 4) {
                return playersNumber;
            }
            ui.displayError("Invalid number. Please select between 2 and 4.");
        } while (true);
    }

    @Override
    public String selectColor(List<String> availableColors) throws RemoteException {
        List<String> colorOptions = new ArrayList<>();
        for (String color : availableColors) {
            switch (color) {
                case "r":
                    colorOptions.add("red");
                    break;
                case "g":
                    colorOptions.add("green");
                    break;
                case "b":
                    colorOptions.add("blue");
                    break;
                case "y":
                    colorOptions.add("yellow");
                    break;
            }
        }

        int choice = ui.selectFromOptions("Select player color:", colorOptions);
        return availableColors.get(choice);
    }
}