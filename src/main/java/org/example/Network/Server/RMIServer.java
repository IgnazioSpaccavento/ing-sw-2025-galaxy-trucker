package org.example.Network.Server;

import java.net.InetAddress;
import java.rmi.AlreadyBoundException;
import java.rmi.RemoteException;
import java.rmi.UnknownHostException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.Set;

import org.example.Game;
import org.example.Main.ServerManager;
import org.example.Network.Client.VirtualView;
import org.example.Network.Lobby.Lobby;
import org.example.Network.RequestHandlers.ClientRequest;

public class RMIServer implements VirtualServer {
    private String getRealIP() throws UnknownHostException, java.net.UnknownHostException {
        try {
            for (java.net.NetworkInterface ni : java.util.Collections.list(java.net.NetworkInterface.getNetworkInterfaces())) {
                for (InetAddress address : java.util.Collections.list(ni.getInetAddresses())) {
                    if (!address.isLoopbackAddress() && address instanceof java.net.Inet4Address) {
                        return address.getHostAddress(); // ← questo è l’IP giusto (es. 172.20.10.4)
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return InetAddress.getLocalHost().getHostAddress(); // fallback
    }

    public void startServer(int PORT) throws AlreadyBoundException, UnknownHostException, java.net.UnknownHostException {
        String myIP = getRealIP();
        System.setProperty("java.rmi.server.hostname", myIP);
        System.out.println("Server IP set to: " + myIP);

        System.setProperty("java.rmi.server.useCodebaseOnly", "false");
        try {
            UnicastRemoteObject.exportObject(this, PORT);
        } catch (RemoteException e){
            e.printStackTrace();
        }

        Registry registry = null;
        try {
            registry = LocateRegistry.createRegistry(PORT);
        } catch (RemoteException e){
            e.printStackTrace();
        }

        try {
            registry.bind("GameServer", this);
        } catch (RemoteException e){
            e.printStackTrace();
        }
    }

    @Override
    public void connectGUI(VirtualView client) throws RemoteException, IllegalAccessException {
    }

    @Override
    public void connectTUI(VirtualView client) throws RemoteException, IllegalAccessException {
            int choice = client.chooseMode();
            String gameName;

            Set<String> activeGames = Lobby.getActiveGames();
            if (choice == 1){
                if (activeGames.isEmpty()) {
                    client.receiveError("No active games available, create a new one.");
                    do{
                        gameName = client.selectGameName();
                        if(activeGames.contains(gameName))
                            client.receiveError("This game name is already taken!");
                    }while(activeGames.contains(gameName));
                    Lobby.createNew(gameName);
                }
                else{
                    do{
                        client.receiveMessage("Insert the name of the game you want to join in among these:");
                        for(String aG : activeGames)
                            client.receiveMessage("Room: " + aG);

                        gameName = client.selectGame();
                        if(!activeGames.contains(gameName))
                            client.receiveError("This game does not exist! Try again.");
                    }while(!activeGames.contains(gameName));
                }

                client.setGameName(gameName);
            }
            else{
                do{
                    gameName = client.selectGameName();
                    if(activeGames.contains(gameName))
                        client.receiveError("This game name is already taken!");
                }while(activeGames.contains(gameName));
                Lobby.createNew(gameName);
            }

            ServerManager manager = Lobby.getExisting(gameName);
            manager.connectTUI(client);
    }

    @Override
    public Game getGame(String gameName) throws RemoteException {
        return Lobby.getExisting(gameName).getGame();
    }

    @Override
    public void chat(String gameName, String nickname, String message) throws RemoteException {
        Lobby.getExisting(gameName).chat(nickname, message);
    }

    @Override
    public void createNewRequest(String gameName, ClientRequest request) throws RemoteException{
        Lobby.getExisting(gameName).createNewRequest(request);
    }

    @Override
    public void getHelp(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).getHelp(nickname);
    }

    @Override
    public void activate(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).activate(nickname, x, y);
    }

    @Override
    public void addCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).addCargo(nickname, color, x, y);
    }

    @Override
    public void addBattery(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).addBattery(nickname, x, y);
    }

    @Override
    public void bookComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).bookComponent(nickname);
    }

    @Override
    public void chooseCabine(String gameName, String nickname, int x, int y) throws RemoteException {
        Lobby.getExisting(gameName).chooseCabine(nickname, x, y);
    }

    @Override
    public void chooseDoubleEngine(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException {
        Lobby.getExisting(gameName).chooseDoubleEngine(nickname, x, y, r, c);
    }

   @Override
   public void choosePlanet(String gameName, String nickname, int indexOfPlanet) throws RemoteException{
       Lobby.getExisting(gameName).choosePlanet(nickname, indexOfPlanet);
   }

    @Override
    public void declareDoubleCannon(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).declareDoubleCannon(nickname, x, y);
    }

    @Override
    public void declareDoubleCannon2(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException {
        Lobby.getExisting(gameName).declareDoubleCannon2(nickname, x, y, r, c);
    }

    @Override
    public void deselectDoubleCannon(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException {
        Lobby.getExisting(gameName).deselectDoubleCannon(nickname, x, y, r, c);
    }

    @Override
    public void deselectDoubleEngine(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException {
        Lobby.getExisting(gameName).deselectDoubleEngine(nickname, x, y, r, c);
    }

    @Override
    public void drawCard(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).drawCard(nickname);
    }

    @Override
    public void getGameState(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).getGameState(nickname);
    }

    @Override
    public void leaveComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).leaveComponent(nickname);
    }

    @Override
    public void pass(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).pass(nickname);
    }

    @Override
    public void pickDeck(String gameName, String nickname, int deckIndex) throws RemoteException{
        Lobby.getExisting(gameName).pickDeck(nickname, deckIndex);
    }

    @Override
    public void putComponent(String gameName, String nickname, int row, int col) throws RemoteException {
        Lobby.getExisting(gameName).putComponent(nickname, row, col);
    }

    @Override
    public void ready(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).ready(nickname);
    }

    @Override
    public void removeBattery(String gameName, String nickname, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).removeBattery(nickname, x, y);
    }

    @Override
    public void removeCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException{
        Lobby.getExisting(gameName).removeCargo(nickname, color, x, y);
    }

    @Override
    public void shiftComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).shiftComponent(nickname);
    }

    @Override
    public synchronized void startGame(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).startGame(nickname);
    }

    @Override
    public void takeComponent(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).takeComponent(nickname);
    }

    @Override
    public void takeBookedComponent(String gameName, String nickname, int index) throws RemoteException{
        Lobby.getExisting(gameName).takeBookedComponent(nickname, index);
    }

    @Override
    public void throwDices(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).throwDices(nickname);
    }

    @Override
    public void printShip(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).printShip(nickname);
    }

    @Override
    public void getShipLegend(String gameName, String nickname) throws RemoteException{
        Lobby.getExisting(gameName).getShipLegend(nickname);
    }

    @Override
    public void printBookedComponent(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).printBookedComponent(nickname);
    }

    @Override
    public void printTookComponent(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).printTookComponent(nickname);
    }

    @Override
    public void showUncoveredComponent(String gameName, String nickname) throws RemoteException {
        Lobby.getExisting(gameName).showUncoveredComponent(nickname);
    }

    @Override
    public void takeUncoveredComponent(String gameName, String nickname, int index) throws RemoteException {
        Lobby.getExisting(gameName).takeUncoveredComponent(nickname, index);
    }
}
