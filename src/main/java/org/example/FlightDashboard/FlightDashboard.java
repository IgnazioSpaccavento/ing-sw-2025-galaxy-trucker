package org.example.FlightDashboard;

import java.awt.*;
import java.util.*;
import java.util.List;

import org.example.AdventureCard.*;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Player;

public abstract class FlightDashboard {
    private Stack<AdventureCard> cardDeck;
    private List<Object> deckLock;
    private List<MutablePair<Player, Integer>> ranking;      //int è la posizione nella plancia

    public FlightDashboard(){

    }

    /*
    Ottieni la carte in testa alla pila e la rimuove
     */
    public void pickCard(){};

    public void setPosition(int row, int col){}

    /*
    Mazzetto preso durante la costruzione nella nave da un giocatore e quindi non più disponibile
     */
    public void pickedDeck(){}

    /*
    Mazzetti mischiati, dopo la fase di costruzione
    Livello 1: solo mischiati
    Livello 2: anche rimuovere carde
     */
    public void shuffleDeck(){}

}
