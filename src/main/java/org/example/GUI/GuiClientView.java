//package org.example.GUI;
//
//import javax.swing.*;
//import org.example.AdventureCard.AdventureCard;
//import org.example.Network.Client.VirtualView;
//
//import java.awt.*;
//import java.rmi.RemoteException;
//import java.rmi.server.UnicastRemoteObject;
//
//public class GuiClientView extends UnicastRemoteObject implements VirtualView {
//    protected GuiClientView() throws RemoteException {
//    }
//
//
//    @Override
//    public int selectGame() throws RemoteException {
//        return 0;
//    }
//
//    @Override
//    public int selectLevel() throws RemoteException {
//        return 0;
//    }
//
//    @Override
//    public void receiveMessage(String message) throws RemoteException {
//
//    }
//
//    @Override
//    public void showCard(AdventureCard card) throws RemoteException {
//
//    }
//
//    @Override
//    public String selectNickname() throws RemoteException {
//        return "";
//    }
//
//    @Override
//    public void associatePlayer(String nick, String color, int level) throws RemoteException {
//
//    }
//}
