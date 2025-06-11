package org.example.Network.Client;

import org.example.View.ViewController;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class TCPClient {
    private final Socket socket;
    private final ViewController ui;
    private BufferedReader in;
    private PrintWriter out;

    public TCPClient(Socket socket, ViewController ui) throws IOException {
        this.socket = socket;
        this.ui = ui;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }

    public void run() {
        Thread listener = new Thread(() -> {
            try {
                String line;
                while ((line = in.readLine()) != null) {
                    ui.displayMessage(line);

                    while (in.ready()) {
                        String extraLine = in.readLine();
                        if (extraLine == null) break;
                        ui.displayMessage(extraLine);
                    }
                }
            } catch (IOException e) {
                ui.displayMessage("Server closed connection");
            }
        });

        listener.setDaemon(true);
        listener.start();

        // Loop principale per l'input dell'utente
        String input;
        do {
            input = ui.getUserInput("> ");
            if (input != null && !input.isEmpty()) {
                out.println(input);
            }
        } while (input != null && !input.equals("quit"));
    }
}