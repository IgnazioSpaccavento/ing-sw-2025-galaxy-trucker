package org.example.Controller.Client;

import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.Player;

import java.awt.*;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.List;

public class ClientController extends UnicastRemoteObject implements RemoteController {
    private final GameController controller;

    public ClientController(GameController controller) throws RemoteException {
        super();
        this.controller = controller;
    }

    @Override
    public void drawCard(Player player) throws RemoteException{

    }
}
