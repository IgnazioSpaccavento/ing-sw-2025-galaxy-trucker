package org.example;


import org.example.AdventureCard.AbandonedShip;
import org.example.AdventureCard.AdventureCard;
import org.example.DataStructures.MutablePair;
import org.example.Player;
import org.example.Components.*;
import java.util.*;


public class Match {
    private int playerNumber;
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDeck;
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
    /*public void assignCredit(int numCredit, int index){
        players.get(index).editCredit(numCredit);
    }*/
    public void sortPlayers(){}

    //-1 se non ha scelto, 0 ha detto no, 1 se ha detto si
    //player per parametro passati già in ordine di ranking
    //carta AbandonedShip
    public void chooseToLand(List<MutablePair<Player, Integer>> choices){
        AbandonedShip card = (AbandonedShip) deck.peek();
        int necessaryNumAstronaut = card.getNumNeededAstronaut();
        for(int i = 0; i < choices.size(); i++){
            Player p = choices.get(i).getKey();
            if(choices.get(i).getValue() == -1){
                break;
            }
            if(choices.get(i).getValue() == 1 && p.getShip().getNumAstronaut() >= necessaryNumAstronaut){
                deck.peek().playCard(ranking, i);
                break;
            }
        }
    }

    public static void main(String args[]){
    }
}
