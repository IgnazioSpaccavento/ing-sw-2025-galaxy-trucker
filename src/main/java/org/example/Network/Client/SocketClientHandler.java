//package es3.socket;
//
//import org.example.GameController;
//import org.example.TCP.SocketServer;
//import org.example.TCP.VirtualView;
//
//import java.io.*;
//import java.net.*;
//
///*
//Lo scopo di questa classe è fare da interfaccia con il Client
//Rappresenta la stessa funzione che aveva lo stub del client che avevamo in RMI
//Per comodità, in questa classe implemento anche la logica con cui si leggono i
//messaggi che arrivano dal client
// */
//public class SocketClientHandler implements VirtualView {
//    final GameController controller;
//    final SocketServer server;
//    final BufferedReader input;
//    final PrintWriter output;
//
//    public SocketClientHandler(GameController controller, SocketServer server, BufferedReader input, PrintWriter output) {
//        this.controller = controller;
//        this.server = server;
//        this.input = input;
//        this.output = output;
//    }
//
//    public void runVirtualView() throws IOException{
//        String line;
//
//        while((line = input.readLine()) != null){
//            switch (line){
//                case "add" -> {
//                    this.controller.add(Integer.parseInt(input.readLine()));
//                    this.server.broadcastUpdate(this.controller.getState());
//                }
//                case "reset" ->{
//                    this.controller.reset();
//                    this.server.broadcastUpdate(this.controller.getState());
//                }
//                default -> System.err.println("[INVALID MESSAGE]");
//            }
//        }
//    }
//
//    @Override
//    public void showUpdate(Integer number) {
//        this.output.println("update");
//        this.output.println(number);
//        this.output.flush();
//    }
//
//    @Override
//    public void reportError(String details) {
//        this.output.println("error");
//        this.output.println(details);
//        this.output.flush();
//    }
//}
