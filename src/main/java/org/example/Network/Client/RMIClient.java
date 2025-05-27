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
import org.example.Network.RequestHandlers.GetHelpRequest;
import org.example.Network.RequestHandlers.GetShipLegend;
import org.example.Network.RequestHandlers.LeaveComponentRequest;
import org.example.Network.RequestHandlers.PassRequest;
import org.example.Network.RequestHandlers.PickSmallDeckRequest;
import org.example.Network.RequestHandlers.PrintBookedComponent;
import org.example.Network.RequestHandlers.PrintShipRequest;
import org.example.Network.RequestHandlers.PutComponentRequest;
import org.example.Network.RequestHandlers.ReadyRequest;
import org.example.Network.RequestHandlers.RemoveBatteryRequest;
import org.example.Network.RequestHandlers.RemoveCargoRequest;
import org.example.Network.RequestHandlers.ShiftComponentRequest;
import org.example.Network.RequestHandlers.ShowUncoveredComponent;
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
            e.printStackTrace();
        }
    }

    public RMIClient(VirtualServer stub) throws RemoteException {
        super();
        this.stub = stub;
    }

    public static void startClient() throws RemoteException {
        try{
            // Indirizzo del server ZeroTier
            String serverAddress = "172.24.246.82";
            int serverPort = 1099;

            System.out.println("Tentativo di connessione al server: " + serverAddress + ":" + serverPort);

            // Imposta l'hostname del client per le callback
            // Usa l'indirizzo ZeroTier del client invece dell'indirizzo locale
            // String clientIP = InetAddress.getLocalHost().getHostAddress();
            String clientIP = "172.24.246.82"; // Inserisci qui l'indirizzo IP ZeroTier del client
            System.setProperty("java.rmi.server.hostname", clientIP);
            System.out.println("Indirizzo IP del client impostato a: " + clientIP);

            // Disabilita l'uso esclusivo del codebase locale
            System.setProperty("java.rmi.server.useCodebaseOnly", "false");

            // Usa createRegistry invece di getRegistry per assicurarsi che il registry sia creato
            Registry registry = LocateRegistry.getRegistry(serverAddress, serverPort);
            System.out.println("Registry RMI ottenuto.");

            //STUB:
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");
            System.out.println("Connessione al server riuscita!");

            // Crea il client e avvialo
            RMIClient client = new RMIClient(stub);
            System.out.println("Client RMI creato.");
            client.run();
        } catch (Exception e){
            System.err.println("Client exception: " + e.getMessage());
            e.printStackTrace();
        }
    }


    public void run() throws RemoteException {
        try{
            stub.connect(this);
        } catch (IllegalAccessException e){
            System.err.println(e.getMessage());
            System.exit(1);
        }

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
                case "take uncovered component":{
                    //stub.createNewRequest(new TakeUncoveredComponent(associatedPlayer.getNickname()));
                }
                case "show uncovered components":{
                    stub.createNewRequest(new ShowUncoveredComponent(associatedPlayer.getNickname()));
                    break;
                }
                case "show booked components":{
                    stub.createNewRequest(new PrintBookedComponent(associatedPlayer.getNickname()));
                    break;
                }
                case "print ship legend":{
                    stub.createNewRequest(new GetShipLegend(associatedPlayer.getNickname()));
                    break;
                }
                case "-help":{
                    stub.createNewRequest(new GetHelpRequest(nickname));
                    break;
                }
                case "print":{
                    if(phrase.length == 2 && phrase[1].equals("ship"))
                        stub.createNewRequest(new PrintShipRequest(nickname));
                    break;
                }
                case "activate":{
                    if(phrase.length == 3){
                        int x = Integer.parseInt(phrase[1]);
                        int y = Integer.parseInt(phrase[2]);
                        stub.createNewRequest(new ActivateRequest(nickname, x, y));
                    } else{
                        System.err.println("Correct input: activate <row> <col>");
                    }
                    break;
                }
                case "add":{
                    if (phrase.length >= 2 && phrase[1].equals("cargo")) {
                        if (phrase.length == 5)
                            stub.createNewRequest(new AddCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        else
                            System.err.println("Correct input: add cargo <color> <row> <col>");
                    } else if (phrase.length == 4 && phrase[1].equals("battery"))
                        stub.createNewRequest(new AddBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                    else
                        System.err.println("Correct input: add battery <row> <col>");
                    break;
                }
                case "book":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(new BookComponentRequest(nickname));
                    break;
                }
                case "choose":{
                    if (phrase.length >= 2 && phrase[1].equals("cabin") && phrase.length == 4){
                        stub.createNewRequest(new ChooseCabineRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                    }
                    else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && phrase[5].equals("+") && phrase[6].equals("battery")){
                        stub.createNewRequest(new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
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
                            stub.createNewRequest(new DeclareDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                        }
                        else if (phrase.length == 7){
                            stub.createNewRequest(new DeclareDoubleCannon2Request(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                        }
                        else{
                            System.err.println("Correct input: declare double cannon <row> <col> ([+ battery <row> <col>])");
                        }
                    }
                    break;
                }
                case "deselect":{
                    if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("cannon") && phrase[5].equals("+") && phrase[6].equals("battery"))
                        stub.createNewRequest(new DeselectDoubleCannonRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                    else if (phrase.length == 9 && phrase[1].equals("double") && phrase[2].equals("engine") && phrase[5].equals("+") && phrase[6].equals("battery"))
                        stub.createNewRequest(new ChooseDoubleEngineRequest(nickname, Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4]), Integer.parseInt(phrase[7]), Integer.parseInt(phrase[8])));
                    else
                        System.err.println("> Invalid 'deselect' command usage.");
                    break;

                }
                case "draw":{
                    if (phrase.length == 2 && phrase[1].equals("card"))
                        stub.createNewRequest(new DrawCardRequest(nickname));
                    break;
                }
                case "state":{
                    stub.createNewRequest(new GetCurrentStateRequest(nickname));
                    break;
                }
                case "leave":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(new LeaveComponentRequest(nickname));
                    break;
                }
                case "pass":{
                    stub.createNewRequest(new PassRequest(nickname));
                    break;
                }
                case "pick":{
                    if(phrase.length == 3 && phrase[1].equals("deck")){
                        stub.createNewRequest(new PickSmallDeckRequest(nickname, Integer.parseInt(phrase[2])));
                    }
                    else
                        System.err.println("Correct input: pick deck <integer>");
                    break;
                }
                case "put":{
                    if(phrase.length == 4 && phrase[1].equals("component")){
                        stub.printShip(nickname);
                        stub.createNewRequest(new PutComponentRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                    }
                    stub.printShip(nickname);
                    break;
                }
                case "ready":{
                    stub.createNewRequest(new ReadyRequest(nickname));
                    break;
                }
                case "remove":{
                    if (phrase.length >= 2 && phrase[1].equals("battery") && phrase.length == 4)
                        stub.createNewRequest(new RemoveBatteryRequest(nickname, Integer.parseInt(phrase[2]), Integer.parseInt(phrase[3])));
                    else if (phrase[1].equals("cargo") && phrase.length == 5)
                        stub.createNewRequest(new RemoveCargoRequest(nickname, phrase[2], Integer.parseInt(phrase[3]), Integer.parseInt(phrase[4])));
                    else
                        System.err.println("Correct input: > Usage: remove battery <row> <col> OR remove cargo <color> <row> <col>");
                    break;
                }
                case "shift":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(new ShiftComponentRequest(nickname));
                    break;
                }
                case "start":{
                    if(phrase.length == 2 && phrase[1].equals("game"))
                        stub.createNewRequest(new StartGameRequest(nickname));
                    break;
                }
                case "take":{
                    if(phrase.length == 2 && phrase[1].equals("component"))
                        stub.createNewRequest(new TakeComponentRequest(nickname));
                    else if(phrase.length == 4 && phrase[1].equals("booked") && phrase[2].equals("component")){
                        stub.createNewRequest(new TakeBookedComponentRequest(nickname, Integer.parseInt(phrase[3])));
                    }
                    break;
                }
                case "throw":{
                    if(phrase.length == 2 && phrase[1].equals("dices"))
                        stub.createNewRequest(new ThrowDicesRequest(nickname));
                    break;
                }
                case "-chat":{
                    if (phrase.length >= 2) {
                        String message = input.substring(input.indexOf(" ") + 1);
                        stub.chat(nickname, message);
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
    public void ping() throws RemoteException {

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
    public void receiveError(String err) throws RemoteException {
        System.err.println("Error: " + err);
    }
}