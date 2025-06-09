package org.example.Main;

import org.example.Network.Client.RMIClient;
import org.example.Network.Lobby.Lobby;
import org.example.Network.Server.RMIServer;
import org.example.Network.Server.TCPServer;
import org.example.Network.Server.VirtualServer;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.util.InputMismatchException;
import java.util.Scanner;

import java.net.Socket;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Scanner;

public class ClientMain {
    static int rmiPORT = 1099;
    static int tcpPORT = 1352;
    public static void main(String[] args) throws Exception {
        Scanner sc = new Scanner(System.in);
        int choice = 0;
        boolean valid = false;
        do{
            System.out.println("Choose protocol:");
            System.out.println("1 -> RMI");
            System.out.println("2 -> TCP");
            try{
                choice =  sc.nextInt();
                valid = true;
                switch (choice) {
                    case 1: {
                        startRMI();
                        break;
                    }
                    case 2: {
                        startTCP();
                        break;
                    }
                }
            }catch (InputMismatchException e){
                System.err.println("Invalid input");
                sc.nextLine();
            }
        }while(!valid || (choice != 1 && choice != 2));
    }

    private static void startRMI() {
        try {
            System.out.println("Enter IP:");
            Scanner sc = new Scanner(System.in);
            String serverHost = sc.nextLine().trim();

            System.setProperty("java.rmi.server.useCodebaseOnly", "false");
            Registry registry = LocateRegistry.getRegistry(serverHost, rmiPORT);
            VirtualServer stub = (VirtualServer) registry.lookup("GameServer");

            RMIClient client = new RMIClient(stub);

            int view = 0;
            boolean valid = false;
            do{
                System.out.println("Choose protocol:");
                System.out.println("1 -> TUI");
                System.out.println("2 -> GUI");
                try{
                    view =  sc.nextInt();
                    valid = true;
                    switch (view) {
                        case 1: {
                            client.runTUI();
                            break;
                        }
                        case 2: {
                            client.runGUI();
                            break;
                        }
                    }
                }catch (InputMismatchException e){
                    System.err.println("Invalid input");
                    sc.nextLine();
                }
            }while(!valid || (view != 1 && view != 2));
        } catch (Exception e) {
            System.err.println("Client exception: " + e.getMessage());
        }
    }

    private static void startTCP() {
        try {
            System.out.println("Enter IP: ");
            Scanner sc = new Scanner(System.in);
            String serverHost = sc.nextLine().trim();

            Socket socket = new Socket(serverHost, tcpPORT);
            try (
                    BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                    PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                    Scanner scanner = new Scanner(System.in)
            ) {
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
                    if (input.equals("quit"))
                        break;
                }

            } finally {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Client exception: " + e.getMessage());
        }
    }

}