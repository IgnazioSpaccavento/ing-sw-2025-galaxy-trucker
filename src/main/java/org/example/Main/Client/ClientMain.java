package org.example.Main.Client;

import org.example.Network.Client.RMIClient;
import org.example.Network.Server.RMIServer;

import java.rmi.AlreadyBoundException;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.util.Scanner;

public class ClientMain {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Specify the communication protocol: [rmi/tcp] as an argument");
            return;
        }

        String protocol = args[0].toLowerCase();

        try {
            if (protocol.equals("rmi")) {
//                RMIClient.startClient();
            } else if (protocol.equals("tcp")) {
                System.out.println("Ancora da implementare");
            } else {
                System.out.println("Not valid protocol");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}
