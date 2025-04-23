package org.example.Network.Server;

import java.io.*;
import java.net.Socket;


// Viene istanziato quando il server accetta la connessione con un nuovo client
// l'oggetto istanziato deve gestire la comunicazione con il client al quale è associato
public class ClientHandler implements Runnable{
    private Socket clientSocket;

    public ClientHandler(Socket socket) {
        this.clientSocket = socket;
    }

    @Override
    public void run() {

    }

}
