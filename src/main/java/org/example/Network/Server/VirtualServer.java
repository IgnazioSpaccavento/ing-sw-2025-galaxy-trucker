package org.example.Network.Server;

import java.rmi.Remote;
import java.rmi.RemoteException;

import org.example.Network.Client.VirtualView;
import org.example.Network.RequestHandlers.ClientRequest;
import org.example.Network.DTO.GameStateSnapshot;

public interface VirtualServer extends Remote {
    GameStateSnapshot getGameSnapshot(String gameName, String playerNickname) throws RemoteException;

    // Metodi di comunicazione
    void chat(String gameName, String nickname, String message) throws RemoteException;
    void createNewRequest(String gameName, ClientRequest request) throws RemoteException;
    void getHelp(String gameName, String nickname) throws RemoteException;

    void connect(VirtualView client) throws RemoteException, IllegalAccessException;

    // Card Actions:
    void activate(String gameName, String nickname, int x, int y) throws RemoteException;
    void addBattery(String gameName, String nickname, int x, int y) throws RemoteException;
    void addCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException;

    void bookComponent(String gameName, String nickname) throws RemoteException;

    void chooseCabine(String gameName, String nickname, int x, int y) throws RemoteException;
    void chooseDoubleEngine(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException;
    void choosePlanet(String gameName, String nickname, int indexOfPlanet) throws RemoteException;

    void declareDoubleCannon(String gameName, String nickname, int x, int y) throws RemoteException;
    void declareDoubleCannon2(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException;
    void deselectDoubleCannon(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException;
    void deselectDoubleEngine(String gameName, String nickname, int x, int y, int r, int c) throws RemoteException;
    void drawCard(String gameName, String nickname) throws RemoteException;

    void getGameState(String gameName, String nickname) throws RemoteException;

    void leaveComponent(String gameName, String nickname) throws RemoteException;

    void pass(String gameName, String nickname) throws RemoteException;
    void pickDeck(String gameName, String nickname, int deckIndex) throws RemoteException;
    void putComponent(String gameName, String nickname, int row, int col) throws RemoteException;

    void ready(String gameName, String nickname) throws RemoteException;
    void removeBattery(String gameName, String nickname, int x, int y) throws RemoteException;
    void removeCargo(String gameName, String nickname, String color, int x, int y) throws RemoteException;

    void shiftComponent(String gameName, String nickname) throws RemoteException;
    void startGame(String gameName, String nickname) throws RemoteException;

    void takeComponent(String gameName, String nickname) throws RemoteException;
    void takeBookedComponent(String gameName, String nickname, int index) throws RemoteException;
    void throwDices(String gameName, String nickname) throws RemoteException;

    void printShip(String gameName, String nickname) throws RemoteException;

    void getShipLegend(String gameName, String nickname) throws RemoteException;

    void printBookedComponent(String gameName, String nickname) throws RemoteException;

    void printTookComponent(String gameName, String nickname) throws RemoteException;

    void showUncoveredComponent(String gameName, String nickname) throws RemoteException;

    void takeUncoveredComponent(String gameName, String nickname, int index) throws RemoteException;

    void registerForUpdates(String gameName, VirtualView view) throws RemoteException;
    void unregisterFromUpdates(String gameName, VirtualView view) throws RemoteException;
}