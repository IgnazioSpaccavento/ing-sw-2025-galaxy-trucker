package org.example.Network.Client;

import org.example.AdventureCard.AdventureCard;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import java.awt.*;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Arrays;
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
        // Fornisco lo stub al Client:
        this.stub = stub;
    }

    public void run() throws RemoteException {
        try{
            stub.connect(this);
        } catch (IllegalAccessException e){
            e.printStackTrace();
        }

        System.out.println("Ale è super gay");

        Scanner in = new Scanner(System.in);
        String input;

        do {
            System.out.print("> "); // prompt carino
            input = in.nextLine();

            if (input.equals("drawcard")) {
                System.out.println("Ale è super mega gay");
                stub.drawCard(this.associatedPlayer.getNickname());

            }
            else if (!input.equals("quit")) {
                System.out.println("Comando non riconosciuto");
            }

        } while (!input.equals("quit"));

        System.out.println("Uscita dal programma.");
    }

    public static void startClient() throws RemoteException {
        try{
            System.setProperty("java.rmi.server.hostname", "localhost");
            Registry registry = LocateRegistry.getRegistry("localhost", PORT);

            //STUB:
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");
            System.out.println(registry.list()[0]);
            new RMIClient(stub).run();
        } catch (Exception e){
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
        }
    }

    @Override
    public void associatePlayer(String nick, int color, int level){
        Color pColor;
        switch (color){
            case 0:
                pColor = red;
                break;
            case 1:
                pColor = green;
                break;
            case 2:
                pColor = blue;
                break;
            case 3:
                pColor = yellow;
                break;
            default: pColor = black;
        }

        this.associatedPlayer = new Player(nick, pColor, level);
    }

    @Override
    public String selectNickname(){
        Scanner scanner = new Scanner(System.in);
        String nick = scanner.nextLine();
        return nick;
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
        System.out.println("Select level: (1 or 2)");
        int level = scanner.nextInt();
        return level;
    }


    @Override
    public void receiveMessage(String message) throws RemoteException{
        System.out.println(message);
    }

    @Override
    public void showCard(AdventureCard card) throws RemoteException {

    }
}
