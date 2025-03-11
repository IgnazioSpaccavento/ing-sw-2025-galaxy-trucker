package org.example;


import org.example.Player;
import org.example.Components.*;
import java.util.*;


public class Match {
    private int playerNumber;
    private List<Player> players;
    private Stack<Component> availableComponent;

    /*
        prima chiamata nel main, questa funzione aspetta che il primo giocatore entri e poi
        mette in pausa il processo del server fin quando non arrivano il numero di giocatori predefiniti
        deciso dal primo, una volta che tutti i giocatori siano entrati termina questa funzione
    */
    public void createGame(){

    }

    /*
        Questa viene avviata subito dopo createGame e inizia la fase di costruzione della ship
    */
    public void startBuilding(){}
    public void assignBattery(){}
    public void assingAstronauts(){}
    public void startFly(){}
    public void assignCredit(int numCredit, int index){
        players.get(index).editCredit(numCredit);
    }
    public void sortPlayers(){}

    public static void main(String args[]){
    }
}
