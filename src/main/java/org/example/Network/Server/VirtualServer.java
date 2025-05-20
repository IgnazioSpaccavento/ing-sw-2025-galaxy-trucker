package org.example.Network.Server;

import java.rmi.Remote;
import java.rmi.RemoteException;

import org.example.Game;
import org.example.Network.Client.VirtualView;
import org.example.Network.RequestHandlers.ClientRequest;

public interface VirtualServer extends Remote {
    Game getGame() throws RemoteException;
    void chat(String nickname, String message) throws RemoteException;
    void connect(VirtualView client) throws RemoteException, IllegalAccessException;
    void createNewRequest(ClientRequest request) throws RemoteException;
    void getHelp(String nickname) throws RemoteException;

    // Card Actions:
    void activate(String nickname, int x, int y) throws RemoteException;
    void addBattery(String nickname, int x, int y) throws RemoteException;
    void addCargo(String nickname, String color, int x, int y) throws RemoteException;

    void bookComponent(String nickname) throws RemoteException;

    void chooseCabine(String nickname, int x, int y) throws RemoteException;
    void chooseDoubleEngine(String nicnkame, int x, int y, int r, int c) throws RemoteException;
    void choosePlanet(String nickname, int indexOfPlanet) throws RemoteException;

    void declareDoubleCannon(String nickname, int x, int y) throws RemoteException;
    void declareDoubleCannon2(String nickname, int x, int y, int r, int c) throws RemoteException;
    void deselectDoubleCannon(String nickname, int x, int y, int r, int c) throws RemoteException;
    void deselectDoubleEngine(String nickname, int x, int y, int r, int c) throws RemoteException;
    void drawCard(String nickname) throws RemoteException;

    void getGameState(String nickname) throws RemoteException;

    void leaveComponent(String nickname) throws RemoteException;

    void pass(String nickname) throws RemoteException;
    void pickDeck(String nickname, int deckIndex) throws RemoteException;
    void putComponent(String nickname, int row, int col) throws RemoteException;

    void ready(String nickname) throws RemoteException;
    void removeBattery(String nickname, int x, int y) throws RemoteException;
    void removeCargo(String nickname, String color, int x, int y) throws RemoteException;

    void shiftComponent(String nickname) throws RemoteException;
    void startGame(String nickname) throws RemoteException;

    void takeComponent(String nickname) throws RemoteException;
    void takeBookedComponent(String nickname, int index) throws RemoteException;
    void throwDices(String nickname) throws RemoteException;

    void printShip(String nickname) throws RemoteException;

    void getShipLegend(String nickname) throws RemoteException;

    void printBookedComponent(String nickname) throws RemoteException;

    void printTookComponent(String nickname) throws RemoteException;

    void showUncoveredComponent(String nickname) throws RemoteException;

    void takeUncoveredComponent(String nickname, int index) throws RemoteException;
}
