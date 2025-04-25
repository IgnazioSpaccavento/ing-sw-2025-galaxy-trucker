package org.example.Network.Client;

import org.example.Network.RequestHandlers.*;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import java.awt.*;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

import static java.awt.Color.*;

public class RMIClient extends UnicastRemoteObject implements VirtualView {
    static int PORT = 1352;
    final VirtualServer stub;
    Player associatedPlayer;

    public static void main(String[] args){
        try{
            startClient();
        } catch (Exception e){
            e.printStackTrace();
        }
    }

    public RMIClient(VirtualServer stub) throws RemoteException {
        this.stub = stub;
    }

    public void run() throws RemoteException {
        try{
            stub.connect(this);
        } catch (IllegalAccessException e){
            e.printStackTrace();
        }

        Scanner in = new Scanner(System.in);
        String input;
        String nickname = associatedPlayer.getNickname();
        do {
            input = in.nextLine();
            switch (input){
                case "ready":
                    System.out.print("> ");
                    stub.createNewRequest(new ReadyRequest(associatedPlayer.getNickname()));
                    break;
                case "pick deck":
                    System.out.println("> Select small deck index (0 - 3)");
                    stub.createNewRequest(new PickSmallDeckRequest(associatedPlayer.getNickname(), in.nextInt()));
                    break;
                case "put component":
                    System.out.println("> Select row: ");
                    int row = in.nextInt();
                    System.out.println("> Select column: ");
                    int col = in.nextInt();
                    stub.createNewRequest(new PutComponentRequest(nickname, row, col));
                    break;
                case "book component":
                    stub.createNewRequest(new BookComponentRequest(nickname));
                    break;
                case "shift component":
                    stub.createNewRequest(new ShiftComponentRequest(nickname));
                    break;
                case "take component":
                    stub.createNewRequest(new TakeComponentRequest(nickname));
                    break;
                case "leave component":
                    stub.createNewRequest(new LeaveComponentRequest(nickname));
                    break;
                case "take booked component":
                    System.out.println("Choose index {0, 1}");
                    stub.createNewRequest(new TakeBookedComponentRequest(nickname, in.nextInt()));
                    break;
                case "activate":
                    System.out.print("> ");
                    stub.createNewRequest(new ActivateRequest(associatedPlayer.getNickname(), in.nextInt()));
                    break;
                case "state":
                    System.out.print("> ");
                    stub.createNewRequest(new GetCurrentStateRequest(associatedPlayer.getNickname()));
                    break;
                case "start game":
                    System.out.print("> ");
                    stub.createNewRequest(new StartGameRequest(associatedPlayer.getNickname()));
                    break;
                case "draw card":
                    System.out.print("> ");
                    stub.createNewRequest(new DrawCardRequest(associatedPlayer.getNickname()));
                    break;
                default:
                    stub.chat(associatedPlayer.getNickname(), input);
                    break;
            }

        } while (!input.equals("quit"));

        System.out.println("> " + this.associatedPlayer + " si è disconnesso.");
    }

    public static void startClient() throws RemoteException {
        try{
            System.setProperty("java.rmi.server.hostname", "localhost");
            Registry registry = LocateRegistry.getRegistry("localhost", PORT);

            //STUB:
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");
            new RMIClient(stub).run();
        } catch (Exception e){
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
        }
    }

    @Override
    public void associatePlayer(String nick, String color, int level){
        Color pColor;
        if(color.equals("red"))
            pColor = red;
        else if(color.equals("green"))
            pColor = green;
        else if(color.equals("blue"))
            pColor = blue;
        else if(color.equals("yellow"))
            pColor = yellow;
        else pColor = black;

        this.associatedPlayer = new Player(nick, pColor, level);
    }

    @Override
    public String selectNickname(){
        Scanner scanner = new Scanner(System.in);
        String nickname = scanner.nextLine();
        return nickname;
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
        return scanner.nextInt();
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
