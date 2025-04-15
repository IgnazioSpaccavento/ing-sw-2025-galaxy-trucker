//package org.example.TCP;
//
//
//
//import org.example.Game;
//import org.example.GameController;
//
//import javax.imageio.spi.ServiceRegistry;
//import java.io.*;
//import java.lang.reflect.AnnotatedArrayType;
//import java.net.ServerSocket;
//import java.net.Socket;
//import java.util.*;
//
//// STAVOLTA NON ABBIAMO PIÙ IL REGISTRY
///*
//Dobbiamo fare delle connessioni utilizzando TCP.
//
//
// */
//public class SocketServer {
//    final ServerSocket listenSocket;
//    final GameController controller;
//    final List<es3.socket.SocketClientHandler> clients = new ArrayList<>();
//
//    public SocketServer(ServerSocket listenSocket, GameController controller){
//        this.listenSocket = listenSocket;
//        this.controller = controller;
//    }
//
//    private void runServer() throws IOException{
//        /*
//        Nel momento in cui accettiamo una connessione, abbiamo
//        un socket con cui comunicare al Client.
//        Inizializziamo una variabile clientSocket a null.
//        Quando arriva una connessione, la mettiamo nel clientSocket.
//         */
//        Socket clientSocket = null;
//        while((clientSocket = this.listenSocket.accept()) != null){
//            InputStreamReader socketRx = new InputStreamReader(clientSocket.getInputStream());
//            OutputStreamWriter socketTx = new OutputStreamWriter(clientSocket.getOutputStream());
//
//            es3.socket.SocketClientHandler handler = new es3.socket.SocketClientHandler(this.controller, this, new BufferedReader(socketRx), new PrintWriter(socketTx));
//
//            synchronized (this.clients){
//                clients.add(handler);
//            }
//
//            new Thread(()->{
//                try{
//                    handler.runVirtualView();
//                }catch(IOException e){
//                    throw new RuntimeException(e);
//                }
//            }).start();
//        }
//    }
//    public void broadcastUpdate(Integer value){
//        // Potrei usare un canale tramite BlockingQueue
//        synchronized (this.clients){
//            for(var client : this.clients){
//                client.showUpdate(value);
//            }
//        }
//    }
//
//    public static void main(String[] args) throws IOException{
//        /*
//        Prendiamo come argomenti: l'IP e la porta
//         */
//        String host = args[0];
//        int port = Integer.parseInt(args[1]);
//
//        // è un Server che permette di "ascoltare" se ci sono nuove connessioni:
//        ServerSocket listenSocket = new ServerSocket(port);
//        // Facciamo partire il server:
//        // Vogliamo un modo per ricevere connessioni
//        // Vogliamo avere il controller associato alla partita che stiamo gestendo.
//        new SocketServer(listenSocket, new GameController(new Game()));
//    }
//}
