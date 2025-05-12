package org.example.Network.Client;

import java.awt.Color;
import static java.awt.Color.black;
import static java.awt.Color.blue;
import static java.awt.Color.green;
import static java.awt.Color.red;
import static java.awt.Color.yellow;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;
import java.util.Scanner;

import org.example.Network.RequestHandlers.ActivateRequest;
import org.example.Network.RequestHandlers.AddBatteryRequest;
import org.example.Network.RequestHandlers.AddCargoRequest;
import org.example.Network.RequestHandlers.BookComponentRequest;
import org.example.Network.RequestHandlers.ChooseCabineRequest;
import org.example.Network.RequestHandlers.ChooseDoubleEngineRequest;
import org.example.Network.RequestHandlers.DeclareDoubleCannon2Request;
import org.example.Network.RequestHandlers.DeclareDoubleCannonRequest;
import org.example.Network.RequestHandlers.DeselectDoubleCannonRequest;
import org.example.Network.RequestHandlers.DrawCardRequest;
import org.example.Network.RequestHandlers.GetCurrentStateRequest;
import org.example.Network.RequestHandlers.LeaveComponentRequest;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.PickSmallDeckRequest;
import org.example.Network.RequestHandlers.PutComponentRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.RequestHandlers.RemoveBatteryRequest;
import org.example.Network.RequestHandlers.RemoveCargoRequest;
import org.example.Network.RequestHandlers.ShiftComponentRequest;
import org.example.Network.RequestHandlers.StartGameRequest;
import org.example.Network.RequestHandlers.TakeBookedComponentRequest;
import org.example.Network.RequestHandlers.TakeComponentRequest;
import org.example.Network.RequestHandlers.ThrowDicesRequest;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

public class RMIClient extends UnicastRemoteObject implements VirtualView {
    static int PORT = 1352;
    final VirtualServer stub;
    Player associatedPlayer;

    public static void main(String[] args){
        try{
            startClient();
        } catch (Exception e){
            System.out.println(e.getMessage());
        }
    }

    public RMIClient(VirtualServer stub) throws RemoteException {
        this.stub = stub;
    }

    public void run() throws RemoteException {
        try{
            stub.connect(this);
        } catch (IllegalAccessException e){
            System.err.println(e.getMessage());
        }

        Scanner in = new Scanner(System.in);
        String input;
        String nickname = associatedPlayer.getNickname();
        do {
            input = in.nextLine();
            switch (input){
                case "-help":{
                    stub.getHelp(nickname);
                    break;
                }
                case "print ship":{
                    stub.printShip(nickname);
                    break;
                }
                case "activate":{
                    System.out.print("> Choose a Battery Component!\n");
                    System.out.println("> Choose row: ");
                    int x = in.nextInt();
                    System.out.println("> Choose column: ");
                    int y = in.nextInt();
                    stub.createNewRequest(new ActivateRequest(associatedPlayer.getNickname(), x, y));
                    break;
                }
                case "add cargo":{
                    System.out.println("Choose a cargo to add to your Ship!");
                    System.out.println("Type:\nr --> red\ny --> yellow\ng --> green\n b --> blue");
                    String color = in.nextLine();
                    System.out.println("Select row: ");
                    int x = in.nextInt();
                    System.out.println("Select column: ");
                    int y = in.nextInt();

                    stub.createNewRequest(new AddCargoRequest(associatedPlayer.getNickname(), color, x, y));
                    break;
                }
                case "add battery":{
                    System.out.print("> Choose a Battery Component!");
                    System.out.println("> Choose row: ");
                    int x = in.nextInt();
                    System.out.println("> Choose column: ");
                    int y = in.nextInt();
                    stub.createNewRequest(new AddBatteryRequest(associatedPlayer.getNickname(), x, y));
                    break;
                }
                case "book component":{
                    stub.createNewRequest(new BookComponentRequest(nickname));
                    break;
                }
                case "choose cabin":{
                    System.out.println("Choose a Cabin from your ship!");
                    System.out.println("> Select row: ");
                    int x = in.nextInt();
                    System.out.println("> Select column: ");
                    int y = in.nextInt();

                    stub.createNewRequest(new ChooseCabineRequest(associatedPlayer.getNickname(), x, y));
                    break;
                }
                case "choose double engine + battery":{
                    System.out.println("Choose a double engine!");
                    System.out.println("> Select row: ");
                    int x = in.nextInt();
                    System.out.println("> Select column: ");
                    int y = in.nextInt();
                    System.out.println("Choose a Battery Component!");
                    System.out.println("> Select row: ");
                    int r = in.nextInt();
                    System.out.println("> Select column: ");
                    int c = in.nextInt();

                    stub.createNewRequest(new ChooseDoubleEngineRequest(associatedPlayer.getNickname(), x, y, r, c));
                    break;
                }
                case "choose planet":{

                }
                case "declare double cannon":{
                    System.out.println("Choose a Double Cannon!");
                    System.out.println("> Select row: ");
                    int x = in.nextInt();
                    System.out.println("> Select column: ");
                    int y = in.nextInt();

                    stub.createNewRequest(new DeclareDoubleCannonRequest(associatedPlayer.getNickname(), x, y));
                    break;
                }
                case "declare double cannon + battery":{
                    System.out.println("Choose a Double Cannon!");
                    System.out.println("> Select row: ");
                    int x = in.nextInt();
                    System.out.println("> Select column: ");
                    int y = in.nextInt();
                    System.out.println("Choose a Battery Component!");
                    System.out.println("> Select row: ");
                    int r = in.nextInt();
                    System.out.println("> Select column: ");
                    int c = in.nextInt();

                    stub.createNewRequest(new DeclareDoubleCannon2Request(associatedPlayer.getNickname(), x, y, r, c));
                    break;
                }
                case "deselect double cannon + battery":{
                    System.out.println("Deselect a Double Cannon!");
                    System.out.println("> Select row: ");
                    int x = in.nextInt();
                    System.out.println("> Select column: ");
                    int y = in.nextInt();
                    System.out.println("Choose a Battery Component!");
                    System.out.println("> Select row: ");
                    int r = in.nextInt();
                    System.out.println("> Select column: ");
                    int c = in.nextInt();

                    stub.createNewRequest(new DeselectDoubleCannonRequest(associatedPlayer.getNickname(), x, y, r, c));
                    break;
                }
                case "deselect double engine + battery":{
                    System.out.println("Deselect a double engine!");
                    System.out.println("> Select row: ");
                    int x = in.nextInt();
                    System.out.println("> Select column: ");
                    int y = in.nextInt();
                    System.out.println("Choose a Battery Component!");
                    System.out.println("> Select row: ");
                    int r = in.nextInt();
                    System.out.println("> Select column: ");
                    int c = in.nextInt();

                    stub.createNewRequest(new ChooseDoubleEngineRequest(associatedPlayer.getNickname(), x, y, r, c));
                    break;
                }
                case "draw card":{
                    System.out.print("> ");
                    stub.createNewRequest(new DrawCardRequest(associatedPlayer.getNickname()));
                    break;
                }
                case "state":{
                    System.out.print("> ");
                    stub.createNewRequest(new GetCurrentStateRequest(associatedPlayer.getNickname()));
                    break;
                }
                case "leave component":{
                    stub.createNewRequest(new LeaveComponentRequest(nickname));
                    break;
                }
                case "pass":{
                    System.out.println("> ");
                    stub.createNewRequest(new PassRequest(associatedPlayer.getNickname()));
                    break;
                }
                case "pick deck":{
                    System.out.println("> Select small deck index (0 - 3)");
                    int index = in.nextInt();
                    stub.createNewRequest(new PickSmallDeckRequest(associatedPlayer.getNickname(), index));
                    break;
                }
                case "put component":{
                    stub.printShip(nickname);
                    System.out.println("> Select row: ");
                    int row = in.nextInt();
                    System.out.println("> Select column: ");
                    int col = in.nextInt();
                    stub.createNewRequest(new PutComponentRequest(nickname, row, col));
                    stub.printShip(nickname);
                    break;
                }
                case "ready":{
                    System.out.print("> ");
                    stub.createNewRequest(new ReadyRequest(associatedPlayer.getNickname()));
                    break;
                }
                case "remove battery":{
                    System.out.println("Choose a Battery Component from your ship!");
                    System.out.println("> Select row: ");
                    int x = in.nextInt();
                    System.out.println("> Select column: ");
                    int y = in.nextInt();

                    stub.createNewRequest(new RemoveBatteryRequest(associatedPlayer.getNickname(), x, y));
                    break;
                }
                case "remove cargo":{
                    System.out.println("Choose the cargo hold from which you want to remove a cargo!");
                    System.out.println("Choose row: ");
                    int x = in.nextInt();
                    System.out.println("Choose column: ");
                    int y = in.nextInt();
                    System.out.println("Choose the cargo color: ");
                    String color = in.nextLine();
                    stub.createNewRequest(new RemoveCargoRequest(associatedPlayer.getNickname(), color, x, y));
                    break;
                }
                case "shift component":{
                    stub.createNewRequest(new ShiftComponentRequest(nickname));
                    break;
                }
                case "start game":{
                    System.out.print("> ");
                    stub.createNewRequest(new StartGameRequest(associatedPlayer.getNickname()));
                    break;
                }
                case "take component":{
                    stub.createNewRequest(new TakeComponentRequest(nickname));
                    break;
                }
                case "take booked component":{
                    System.out.println("Choose index {0, 1}");
                    int index = in.nextInt();
                    stub.createNewRequest(new TakeBookedComponentRequest(nickname, index));
                    break;
                }
                case "throw dices":{
                    stub.createNewRequest(new ThrowDicesRequest(associatedPlayer.getNickname()));
                    break;
                }
                case "chat":{
                    System.out.println("Type a message:");
                    String message = in.nextLine();
                    stub.chat(associatedPlayer.getNickname(), message);
                    break;
                }
                default: {
                    System.out.println(input + " command does not exist! Type '-help' to see all available commands.");
                }
            }

        } while (!input.equals("quit"));

        System.out.println("> " + this.associatedPlayer + " disconnected.");
    }

    public static void startClient() throws RemoteException {
        try{
            System.setProperty("java.rmi.server.hostname", "localhost");
            Registry registry = LocateRegistry.getRegistry("localhost", PORT);

            //STUB:
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");
            new RMIClient(stub).run();
        } catch (Exception e){
            System.err.println("Client exception: " + e.getMessage());
        }
    }

    @Override
    public void associatePlayer(String nick, String color, int level){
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
    public String selectNickname(){
        Scanner scanner = new Scanner(System.in);
        return scanner.nextLine();
    }

    @Override
    public int selectGame(){
        Scanner scanner = new Scanner(System.in);
        int selected = scanner.nextInt();
        return selected-1;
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

    @Override
    public void receiveMessage(String message) throws RemoteException{
        System.out.println(message);
    }

    @Override
    public void receiveError(String err) throws RemoteException{
        System.err.println("Error: " + err);
    }

}
