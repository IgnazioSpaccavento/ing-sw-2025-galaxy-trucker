package org.example.Network.Client;

import java.io.*;
import java.net.Socket;
import java.util.Scanner;

public class TCPClient {
    private static final String HOST = "localhost";
    private static final int PORT = 1352;

    public static void main(String[] args) {
        try (
                Socket socket = new Socket(HOST, PORT);
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
                Scanner scanner = new Scanner(System.in)
        ) {
            for (int i = 0; i < 3; i++) {
                String question = in.readLine();
                System.out.println(question);
                String answer = scanner.nextLine();
                out.println(answer);
            }

            String line;
            while ((line = in.readLine()) != null) {
                System.out.println(line);
                if (line.contains("Inizio del gioco!")) break;
            }

            while (true) {
                System.out.print("> ");
                String command = scanner.nextLine();
                out.println(command);

                if (command.equalsIgnoreCase("quit"))
                    break;

                if (command.equalsIgnoreCase("drawcard")) {
                }

                String serverResponse = in.readLine();
                if (serverResponse != null) {
                    System.out.println(serverResponse);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
