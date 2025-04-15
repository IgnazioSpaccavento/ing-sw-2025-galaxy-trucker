package org.example.Main.Client;

import org.example.Network.Client.RMIClient;

import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.Scanner;

public class ClientMain {

    public static void main(String[] args) throws RemoteException, NotBoundException {
        Scanner scanner = new Scanner(System.in);
        String communication;

        do{
            System.out.println("Select communication protocol: ");
            communication = scanner.nextLine().trim().toLowerCase();
            if(communication.equals("rmi"))
                RMIClient.start();

        }while(!communication.equals("rmi") && !communication.equals("tcp"));
    }
}
