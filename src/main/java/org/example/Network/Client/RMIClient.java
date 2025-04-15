package org.example.Network.Client;

import org.example.AdventureCard.AdventureCard;
import org.example.Network.Server.VirtualServer;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;

public class RMIClient extends UnicastRemoteObject implements VirtualView {
    final VirtualServer stub;

    public RMIClient(VirtualServer server) throws RemoteException {
        this.stub = server; // Fornisco al CLient lo STUB
    }

    public void run() throws RemoteException {
        this.stub.connect(this);
        System.out.print("Welcome to Galaxy Trucker!\n");
    }

    public static void start() throws RemoteException, NotBoundException {
        final String serverName = "ServerGame";
        Registry registry = LocateRegistry.getRegistry("127.0.0.1", 1234);

        //STUB:
        VirtualServer server = (VirtualServer) registry.lookup(serverName);
        new RMIClient(server).run();
    }


    @Override
    public void showUpdate() throws RemoteException{
        System.out.println("A new Player joined!");
    }

    @Override
    public void showCard(AdventureCard card) throws RemoteException {

    }
}
