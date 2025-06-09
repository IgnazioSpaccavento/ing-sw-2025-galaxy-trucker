package org.example.Network.Client;

import static java.awt.Color.*;
import java.rmi.server.*;
import java.awt.Color;
import java.util.*;
import java.rmi.*;

import org.example.Network.RequestHandlers.*;
import org.example.Network.Server.*;
import org.example.*;


public class RMIClient extends UnicastRemoteObject implements VirtualView {
    final VirtualServer stub;
    Player associatedPlayer;
    private String gameName;

    public RMIClient(VirtualServer stub) throws RemoteException {
        this.stub = stub;
    }

    @Override
    public void runGUI() throws RemoteException{
        System.out.println("GUI started");
    }

    @Override
    public void runTUI() throws RemoteException {
        boolean joined = false;
        do{
            try{
                stub.connectTUI(this);
                joined = true;
            } catch (IllegalAccessException e){
                receiveError(e.getMessage());
            }
        }while(!joined);

        String nickname = associatedPlayer.getNickname();
        Scanner in = new Scanner(System.in);
        String input;
        do {
            input = in.nextLine().trim();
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
                    if(phrase.length == 2 && phrase[1].equals("ship"))
                        stub.createNewRequest(gameName, new PrintShipRequest(nickname));
                    break;
                }
                case "activate":{
                    if(phrase.length == 3){
                        int x = Integer.parseInt(phrase[1]);
                        int y = Integer.parseInt(phrase[2]);
                        stub.createNewRequest(gameName, new ActivateRequest(nickname, x, y));
                    } else{
                        System.err.println("Correct input: activate <row> <col>");
                    }
                    break;
                }
                case "add":{
                    if (phrase.length >= 2 && phrase[1].equals("cargo")) {
                        if (phrase.length == 5)
                            stub.createNewRequest(gameName, new AddCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else
                            System.err.println("Correct input: add cargo <color> <row> <col>");
                    } else if (phrase.length == 4 && phrase[1].equals("battery"))
                        stub.createNewRequest(gameName, new AddBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                    else
                        System.err.println("Correct input: add battery <row> <col>");
                    break;
                }
                case "book":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(gameName, new BookComponentRequest(nickname));
                    break;
                }
                case "choose":{
                    if (phrase.length >= 2 && phrase[1].equals("cabin") && phrase.length == 4){
                        stub.createNewRequest(gameName, new ChooseCabineRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                    }
                    else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && phrase[5].equals("+") && phrase[6].equals("battery")){
                        stub.createNewRequest(gameName, new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                    }
                    else if (phrase.length == 3 && phrase[1].equals("planet")){
                        stub.createNewRequest(gameName, new ChoosePlanetRequest(nickname, Integer.parseInt(phrase[2])));
                    }
                    else
                        System.err.println("Invalid 'choose' command.");
                    break;
                }
                case "declare":{
                    if (phrase.length >= 3 && phrase[1].equals("double") && phrase[2].equals("cannon")) {
                        if (phrase.length == 5){
                            stub.createNewRequest(gameName, new DeclareDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        }
                        else if (phrase.length == 7){
                            stub.createNewRequest(gameName, new DeclareDoubleCannon2Request(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        }
                        else{
                            System.err.println("Correct input: declare double cannon <row> <col> ([+ battery <row> <col>])");
                        }
                    }
                    break;
                }
                case "deselect":{
                    if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("cannon") && phrase[5].equals("+") && phrase[6].equals("battery"))
                        stub.createNewRequest(gameName, new DeselectDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                    else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && phrase[5].equals("+") && phrase[6].equals("battery"))
                        stub.createNewRequest(gameName, new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                    else
                        System.err.println("> Invalid 'deselect' command usage.");
                    break;

                }
                case "draw":{
                    if (phrase.length == 2 && phrase[1].equals("card"))
                        stub.createNewRequest(gameName, new DrawCardRequest(nickname));
                    break;
                }
                case "state":{
                    stub.createNewRequest(gameName, new GetCurrentStateRequest(nickname));
                    break;
                }
                case "leave":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(gameName, new LeaveComponentRequest(nickname));
                    break;
                }
                case "pass":{
                    stub.createNewRequest(gameName, new PassRequest(nickname));
                    break;
                }
                case "pick":{
                    if(phrase.length == 3 && phrase[1].equals("deck")){
                        stub.createNewRequest(gameName, new PickSmallDeckRequest(nickname, Integer.parseInt(phrase[2])));
                    }
                    else
                        System.err.println("Correct input: pick deck <integer>");
                    break;
                }
                case "put":{
                    if(phrase.length == 4 && phrase[1].equals("component")){
                        stub.printShip(gameName, nickname);
                        stub.createNewRequest(gameName, new PutComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                    }
                    stub.printShip(gameName, nickname);
                    break;
                }
                case "ready":{
                    stub.createNewRequest(gameName, new ReadyRequest(nickname));
                    break;
                }
                case "remove":{
                    if (phrase.length >= 2 && phrase[1].equals("battery") && phrase.length == 4)
                        stub.createNewRequest(gameName, new RemoveBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                    else if (phrase[1].equals("cargo") && phrase.length == 5)
                        stub.createNewRequest(gameName, new RemoveCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                    else
                        System.err.println("Correct input: > Usage: remove battery <row> <col> OR remove cargo <color> <row> <col>");
                    break;
                }
                case "shift":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(gameName, new ShiftComponentRequest(nickname));
                    break;
                }
                case "show":{
                    if(phrase.length == 3 && phrase[1].equals("uncovered") && phrase[2].equals("component"))
                        stub.createNewRequest(gameName, new ShowUncoveredComponent(nickname));
                    if(phrase.length == 3 && phrase[1].equals("booked") && phrase[2].equals("components"))
                        stub.createNewRequest(gameName, new PrintBookedComponent(nickname));
                    break;
                }
                case "start":{
                    if(phrase.length == 2 && phrase[1].equals("game"))
                        stub.createNewRequest(gameName, new StartGameRequest(nickname));
                    break;
                }
                case "take":{
                    if(phrase.length == 4 && phrase[1].equals("uncovered") && phrase[2].equals("component"))
                        stub.createNewRequest(gameName, new TakeUncoveredComponent(nickname, Integer.parseInt(phrase[3])));
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(gameName, new TakeComponentRequest(nickname));
                    else if(phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")){
                        stub.createNewRequest(gameName, new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
                    }
                    break;
                }
                case "throw":{
                    if(phrase.length == 2 && phrase[1].equals("dices"))
                        stub.createNewRequest(gameName, new ThrowDicesRequest(nickname));
                    break;
                }
                case "-chat":{
                    if (phrase.length >= 2) {
                        String message = input.substring(input.indexOf(" ") + 1);
                        stub.chat(gameName, nickname, message);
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
        } while (!input.equals("quit"));

        // devo mettere un metodo che dica al server che il giocatore ha quittato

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
        Scanner in = new Scanner(System.in);
        int choice;

        do{
            System.out.println("1 -> Join existing game\n2 -> Create new game");
            choice = in.nextInt();
            if(choice != 1 && choice != 2){
                System.err.println("Invalid input");
            }
        }while(choice != 1 && choice != 2);

        return choice;
    }

    @Override
    public void ping() throws RemoteException {

    }

    @Override
    public void receiveMessage(String message) throws RemoteException{
        System.out.println(message);
    }

    @Override
    public void receiveError(String err) throws RemoteException {
        System.err.println("Error: " + err);
    }

    @Override
    public String selectNickname() throws RemoteException{
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }

    @Override
    public String selectGame() throws RemoteException{
        Scanner in = new Scanner(System.in);
        return in.nextLine();
    }

    @Override
    public String selectGameName() throws RemoteException {
        System.out.println("Insert your game's name:");
        Scanner in = new Scanner(System.in);
        this.gameName = in.nextLine();

        return gameName;
    }

    @Override
    public int selectLevel() throws RemoteException {
        Scanner scanner = new Scanner(System.in);
        int level;
        do {
            System.out.print("Select level (1 or 2): ");
            level = scanner.nextInt();
        } while (level != 1 && level != 2);

        return level;
    }

    @Override
    public int selectPlayersNumber() throws RemoteException {
        Scanner scanner = new Scanner(System.in);
        int playersNumber;
        do {
            System.out.print("Select the number of players (2-4): ");
            playersNumber = scanner.nextInt();
        } while (playersNumber < 2 || playersNumber > 4);

        return playersNumber;
    }

    @Override
    public String selectColor(List<String> availableColors) throws RemoteException {
        Scanner scanner = new Scanner(System.in);
        String color;
        System.out.println("Select player color from available colors: ");

        for (String availableColor : availableColors) {
            switch (availableColor) {
                case "r":
                    System.out.println("r -> red");
                    break;
                case "g":
                    System.out.println("g -> green");
                    break;
                case "b":
                    System.out.println("b -> blue");
                    break;
                case "y":
                    System.out.println("y -> yellow");
                    break;
            }
        }

        do {
            color = scanner.nextLine().trim().toLowerCase();
            if (!availableColors.contains(color)) {
                System.out.println("Color not avaiable. Please choose a valid color.");
            }
        } while (!availableColors.contains(color));

        return color;
    }


}