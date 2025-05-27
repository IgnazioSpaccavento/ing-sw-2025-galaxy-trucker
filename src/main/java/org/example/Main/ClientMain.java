package org.example.Main;

import org.example.Network.Client.RMIClient;
import org.example.Network.Lobby.Lobby;
import org.example.Network.Server.VirtualServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.Scanner;

import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClientMain {
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);

        System.out.println("Choose protocol:");
        System.out.println("1 -> RMI");
        System.out.println("2 -> TCP");
        int choice = Integer.parseInt(sc.nextLine().trim());

//        System.out.println("1 -> View active games");
//        System.out.println("2 -> New Game");
//        int choice2 = Integer.parseInt(sc.nextLine().trim());

//        switch (choice2) {
//            case 1: {
//                for(String gameName : ServerMain.lobby.getActiveGames())
//                    System.out.println("Room: " + gameName);
//
//                break;
//            }
//            case 2: {
//                System.out.println("Choose a name for your room");
//                ServerMain.lobby.createNewServerManager(sc.nextLine());
//                break;
//            }
//        }

        switch (choice) {
            case 1: {
                startRMI();
                break;
            }
            case 2: {
                startTCP();
                break;
            }
            default: {
                System.err.println("Invalid choice");
                break;
            }
        }
    }

    private static void startRMI() {
        try {
            String serverHost = "localhost";
            int serverPort = 1099;

            System.setProperty("java.rmi.server.useCodebaseOnly", "false");
            Registry registry = LocateRegistry.getRegistry(serverHost, serverPort);
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");

            RMIClient client = new RMIClient(stub);
            try{
                client.run();
            } catch (IllegalAccessException e) {
                System.exit(1);
            }
        } catch (Exception e) {
            System.err.println("Client exception: " + e.getMessage());
        }
    }

    private static void startTCP() {
        try (
                Socket socket = new Socket("localhost", 1352);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                Scanner scanner = new Scanner(System.in)
        ) {

            // listens to messages from Server and prints them to Client's CLI
            Thread listener = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        System.out.println(line);

                        while (in.ready()) {
                            String extraLine = in.readLine();
                            if (extraLine == null) break;
                            System.out.println(extraLine);
                        }
                    }
                } catch (IOException e) {
                    System.out.println("Server closed connection");
                }
            });

            listener.setDaemon(true);
            listener.start();

            while (true) {
                String input = scanner.nextLine();
                out.println(input);
                if (input.equals("quit")) break;
            }

        } catch (IOException e) {
            System.err.println("Client exception: " + e.getMessage());
        }
    }
}

