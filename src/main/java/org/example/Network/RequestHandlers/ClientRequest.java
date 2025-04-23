package org.example.Network.RequestHandlers;

import org.example.Network.Server.RMIServer;

import java.io.Serializable;
import java.rmi.RemoteException;

public abstract class ClientRequest implements Serializable {
    protected final String applicant;

    public ClientRequest(String applicant) {
        this.applicant = applicant;
    }

    public String getApplicant() {
        return applicant;
    }

    public abstract void handle(RMIServer server) throws RemoteException;
}

