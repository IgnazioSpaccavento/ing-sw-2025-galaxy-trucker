package org.example.Network.RequestHandlers;

import java.io.Serializable;
import java.rmi.RemoteException;

import org.example.Main.ServerManager;

public abstract class ClientRequest implements Serializable {
    protected final String nickname;

    public ClientRequest(String nickname) {
        this.nickname = nickname;
    }

    public abstract void handle(ServerManager server) throws RemoteException;
    public String getNickname() {return nickname;}
}

