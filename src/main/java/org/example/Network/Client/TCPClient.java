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

            while(true) {
                System.out.print("> ");
                String command = scanner.nextLine();
                out.println(command);
                switch (command){
                    case "activate":{

                    }
                    case "add cargo":{

                    }
                    case "add battery":{

                    }
                    case "book component":{

                    }
                    case "choose cabin":{

                    }
                    case "choose double engine + battery":{

                    }
                    case "choose planet":{

                    }
                    case "declare double cannon":{

                    }
                    case "declare double cannon + battery":{

                    }
                    case "deselect double cannon + battery":{

                    }
                    case "deselect double engine + battery":{

                    }
                    case "draw card":{

                    }
                    case "state":{

                    }
                    case "leave component":{

                    }
                    case "pass":{

                    }
                    case "pick deck":{

                    }
                    case "put component":{

                    }
                    case "ready":{

                    }
                    case "remove battery":{

                    }
                    case "remove cargo":{

                    }
                    case "shift component":{

                    }
                    case "start game":{

                    }
                    case "take component":{

                    }
                    case "take booked component":{

                    }
                    case "throw dices":{

                    }
                    case "chat":{

                    }
                    default: {
                        System.out.println(command + " command does not exist!");
                    }
                    case "quit":{
                        System.out.println("uscitaaa");
                        break;
                    }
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
