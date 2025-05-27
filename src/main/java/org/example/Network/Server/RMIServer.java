package org.example.Network.Server;

import java.awt.Color;
import static java.awt.Color.blue;
import static java.awt.Color.green;
import static java.awt.Color.red;
import static java.awt.Color.yellow;
import java.awt.Point;
import java.io.IOException;
import java.rmi.AlreadyBoundException;
import java.rmi.Remote;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.GameController;
import org.example.GameState;
import org.example.Main.ServerMain;
import org.example.Main.ServerManager;
import org.example.Network.Client.VirtualView;
import org.example.Network.RequestHandlers.ClientRequest;
import org.example.Player;
import org.example.Ship.Ship;
import org.json.simple.parser.ParseException;

public class RMIServer implements VirtualServer {
    private ServerManager manager;
    public RMIServer(ServerManager manager){this.manager = manager;}

    public void startServer(int PORT) throws IOException, AlreadyBoundException {
        String myIP = "localhost";

        System.setProperty("java.rmi.server.hostname", myIP);
        System.setProperty("java.rmi.server.useCodebaseOnly", "false");
        
        VirtualServer stub = null;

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

        System.out.println("RMI activated on: " + PORT);
    }

    @Override
    public void connect(VirtualView client) throws RemoteException, IllegalAccessException {
        manager.connect(client);
    }

    @Override
    public Game getGame() throws RemoteException {
        return manager.getGame();
    }

    @Override
    public void chat(String nickname, String message) throws RemoteException {
        manager.chat(nickname, message);
    }

    @Override
    public void createNewRequest(ClientRequest request) throws RemoteException{
        manager.createNewRequest(request);
    }

    @Override
    public void getHelp(String nickname) throws RemoteException {
        manager.getHelp(nickname);
    }

    @Override
    public void activate(String nickname, int x, int y) throws RemoteException{
        manager.activate(nickname, x, y);
    }

    @Override
    public void addCargo(String nickname, String color, int x, int y) throws RemoteException{
        manager.addCargo(nickname, color, x, y);
    }

    @Override
    public void addBattery(String nickname, int x, int y) throws RemoteException{
        manager.addBattery(nickname, x, y);
    }


    @Override
    public void bookComponent(String nickname) throws RemoteException{
        manager.bookComponent(nickname);
    }

    @Override
    public void chooseCabine(String nickname, int x, int y) throws RemoteException {
        manager.chooseCabine(nickname, x, y);
    }

    @Override
    public void chooseDoubleEngine(String nickname, int x, int y, int r, int c) throws RemoteException {
        manager.chooseDoubleEngine(nickname, x, y, r, c);
    }

   @Override
   public void choosePlanet(String nickname, int indexOfPlanet) throws RemoteException{
       manager.choosePlanet(nickname, indexOfPlanet);
   }

    @Override
    public void declareDoubleCannon(String nickname, int x, int y) throws RemoteException{
        manager.declareDoubleCannon(nickname, x, y);
    }

    @Override
    public void declareDoubleCannon2(String nickname, int x, int y, int r, int c) throws RemoteException {
        manager.declareDoubleCannon2(nickname, x, y, r, c);
    }

    @Override
    public void deselectDoubleCannon(String nickname, int x, int y, int r, int c) throws RemoteException {
        manager.deselectDoubleCannon(nickname, x, y, r, c);
    }

    @Override
    public void deselectDoubleEngine(String nickname, int x, int y, int r, int c) throws RemoteException {
        manager.deselectDoubleEngine(nickname, x, y, r, c);
    }

    @Override
    public void drawCard(String nickname) throws RemoteException {
        manager.drawCard(nickname);
    }

    @Override
    public void getGameState(String nickname) throws RemoteException {
        manager.getGameState(nickname);
    }

    @Override
    public void leaveComponent(String nickname) throws RemoteException{
        manager.leaveComponent(nickname);
    }

    @Override
    public void pass(String nickname) throws RemoteException{
        manager.pass(nickname);
    }

    @Override
    public void pickDeck(String nickname, int deckIndex) throws RemoteException{
        manager.pickDeck(nickname, deckIndex);
    }

    @Override
    public void putComponent(String nickname, int row, int col) throws RemoteException {
        manager.putComponent(nickname, row, col);
    }

    @Override
    public void ready(String nickname) throws RemoteException{
        manager.ready(nickname);
    }

    @Override
    public void removeBattery(String nickname, int x, int y) throws RemoteException{
        manager.removeBattery(nickname, x, y);
    }

    @Override
    public void removeCargo(String nickname, String color, int x, int y) throws RemoteException{
        manager.removeCargo(nickname, color, x, y);
    }

    @Override
    public void shiftComponent(String nickname) throws RemoteException{
        manager.shiftComponent(nickname);
    }

    @Override
    public synchronized void startGame(String nickname) throws RemoteException {
        manager.startGame(nickname);
    }

    @Override
    public void takeComponent(String nickname) throws RemoteException{
        manager.takeComponent(nickname);
    }

    @Override
    public void takeBookedComponent(String nickname, int index) throws RemoteException{
        manager.takeBookedComponent(nickname, index);
    }

    @Override
    public void throwDices(String nickname) throws RemoteException{
        manager.throwDices(nickname);
    }

    @Override
    public void printShip(String nickname) throws RemoteException {
        manager.printShip(nickname);
    }

    @Override
    public void getShipLegend(String nickname) throws RemoteException{
        manager.getShipLegend(nickname);
    }

    @Override
    public void printBookedComponent(String nickname) throws RemoteException {
        manager.printBookedComponent(nickname);
    }

    @Override
    public void printTookComponent(String nickname) throws RemoteException {
        manager.printTookComponent(nickname);
    }

    @Override
    public void showUncoveredComponent(String nickname) throws RemoteException {
        manager.showUncoveredComponent(nickname);
    }

    @Override
    public void takeUncoveredComponent(String nickname, int index) throws RemoteException {
        manager.takeUncoveredComponent(nickname, index);
    }
}
