//package org.example.Main.Server;
//
//import org.example.Network.Server.RMIServer;
//import org.example.Network.Server.VirtualServer;
//
//import java.rmi.registry.LocateRegistry;
//import java.rmi.registry.Registry;
//
//public class ServerMain {
////    static int numGame = 1;
//
//    public static void main(String[] args) throws Exception {
//        VirtualServer service = new RMIServer();
//        Registry registry = LocateRegistry.createRegistry(1234);
//
//        registry.rebind("GameServer", service);
//
//        System.out.println("Server pronto!");
//    }
//}
