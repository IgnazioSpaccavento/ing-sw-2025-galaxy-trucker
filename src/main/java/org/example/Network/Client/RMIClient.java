package org.example.Network.Client;

import org.example.AdventureCard.AdventureCard;
import org.example.Network.Server.VirtualServer;
import org.example.Player;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Arrays;
import java.util.Scanner;

public class RMIClient extends UnicastRemoteObject implements VirtualView {
    static int PORT = 1352;
    final VirtualServer stub;
    Player player;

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
        this.stub.connect(this);
    }

    public static void startClient() throws RemoteException {
        try{
            System.setProperty("java.rmi.server.hostname", "localhost");
            Registry registry = LocateRegistry.getRegistry("localhost", PORT);
            if (registry == null)
                registry = LocateRegistry.createRegistry(PORT);

            //STUB:
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");
            new RMIClient(stub).run();
        } catch (Exception e){
            System.err.println("Client exception: " + e.toString());
            e.printStackTrace();
        }
    }

    @Override
    public int createNewGame() throws RemoteException {
        return 0;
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
