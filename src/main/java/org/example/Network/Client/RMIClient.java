package org.example.Network.Client;

import org.example.AdventureCard.AdventureCard;
import org.example.Network.Server.VirtualServer;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Scanner;

public class RMIClient extends UnicastRemoteObject implements VirtualView {
    VirtualServer server;

    protected RMIClient(VirtualServer server) throws RemoteException {
        this.server = server;
    }

    private void run() throws RemoteException {
        this.server.connect(this);
        this.runCli();
    }
    private void runCli() throws RemoteException{
        Scanner scan = new Scanner(System.in);
        while(true){
            System.out.print("Bienvenue a Galaxy Trucker: ");
            int command = scan.nextInt();
            if(command == 0)
                server.startGame();
        }
    }

    public static void main(String[] args) throws RemoteException, NotBoundException {
        final String serverName = "ServerGame";
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 1234);

        //STUB:
        VirtualServer server = (VirtualServer) registry.lookup(serverName);
        new RMIClient(server).run();

    }



    @Override
    public void showCard(AdventureCard card) throws RemoteException {

    }
}
