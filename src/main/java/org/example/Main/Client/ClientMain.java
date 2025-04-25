//package org.example.Main.Client;
//
//import org.example.Network.Client.RMIClient;
//import org.example.Network.Server.RMIServer;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.Scanner;
//
//
//class ServerInfo {
//    final String host;
//    final int port;
//    final String name;
//    ServerInfo(String host, int port, String name) {
//        this.host = host;
//        this.port = port;
//        this.name = name;
//    }
//    @Override public String toString() {
//        return host + ":" + port + " [" + name + "]";
//    }
//}
//
//public class ClientMain {
//    // lista di server creati in questo processo
//    private static final List<ServerInfo> servers = new ArrayList<>();
//    // porta da usare per il prossimo server
//    private static int nextPort = 1352;
//
//    public static void main(String[] args) throws Exception {
//        Scanner in = new Scanner(System.in);
//
//        while (true) {
//            System.out.println("\n--- Galaxy Trucker Launcher ---");
//            System.out.println("1) RMI");
//            System.out.println("2) TCP (non ancora)");
//            System.out.println("0) Esci");
//            System.out.print("Seleziona protocollo: ");
//            String choice = in.nextLine().trim();
//
//            if (choice.equals("0")) break;
//            if (choice.equals("2")) {
//                System.out.println("TCP non ancora implementato.");
//                continue;
//            }
//            if (!choice.equals("1")) {
//                System.out.println("Scelta non valida.");
//                continue;
//            }
//
//            // Mostra i server RMI locali
//            System.out.println("\nServer RMI disponibili:");
//            for (int i = 0; i < servers.size(); i++) {
//                System.out.printf(" [%d] %s%n", i, servers.get(i));
//            }
//            System.out.printf(" [-1] Crea nuovo server su porta %d%n", nextPort);
//            System.out.print("Scegli indice o -1: ");
//
//            int idx = Integer.parseInt(in.nextLine().trim());
//            if (idx == -1) {
//                // --- crea un nuovo server in questo processo ---
//                int port = nextPort++;
//                String bindName = "GameServer" + port;
//                RMIServer.startServer(port, bindName);
//                servers.add(new ServerInfo("localhost", port, bindName));
//                System.out.println("Server creato: " + bindName + " su localhost:" + port);
//                // torna a inizio menu
//                continue;
//            }
//
//            if (idx < 0 || idx >= servers.size()) {
//                System.out.println("Indice non valido.");
//                continue;
//            }
//
//            // --- connettiti al server scelto ---
//            ServerInfo si = servers.get(idx);
//            System.out.println("Connetto al server " + si + "...");
//            // qui parte il client vero e proprio
//            RMIClient.startClient(si.host, si.port, si.name);
//            // quando il client finisce (es. digita "quit"), torno al menu
//        }
//        System.out.println("Bye!");
//    }
//}
