package org.example.Network.Server;

import java.io.Serializable;

public class ClientRequest implements Serializable {
    private String request;
    private String applicant;

    public ClientRequest(String request, String applicant){
        this.request = request;
        this.applicant = applicant;
    }

    public String getRequest(){
        return request;
    }

    public String getApplicant(){
        return applicant;
    }
}
