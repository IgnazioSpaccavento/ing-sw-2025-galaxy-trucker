package org.example.Network.Client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class TCPClient {
//    private static final String HOST = "localhost";
//    private static final int PORT = 1352;
//
//    public static void startTCP() {
//        try (
//                Socket socket = new Socket(HOST, PORT);
//                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
//                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
//                Scanner scanner = new Scanner(System.in)
//        ) {
//
//            // listens to messages from Server and prints them to Client's CLI
//            Thread listener = new Thread(() -> {
//                try {
//                    String line;
//                    while ((line = in.readLine()) != null) {
//                        System.out.println(line);
//
//                        while (in.ready()) {
//                            String extraLine = in.readLine();
//                            if (extraLine == null) break;
//                            System.out.println(extraLine);
//                        }
//                    }
//                } catch (IOException e) {
//                    System.out.println("Server closed connection");
//                }
//            });
//
//            listener.setDaemon(true);
//            listener.start();
//
//            while (true) {
//                String input = scanner.nextLine();
//                out.println(input);
//                if (input.equals("quit")) break;
//            }
//
//        } catch (IOException e) {
//            System.err.println("Client exception: " + e.getMessage());
//        }
//    }
}
