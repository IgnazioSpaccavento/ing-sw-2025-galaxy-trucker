package org.example;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;
import java.util.List;
import java.awt.Color;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;
import org.example.Ship.*;
import org.example.Components.Component;


public class Player {
    private final String nickname;
    private final Color color;
    private int credit;
    private int position;
    Ship ship;
    Boolean leader;

    public Player(String nickname, Color color, int credit, int level){
        this.nickname = nickname;
        this.color = color;
        this.credit = 0;
        this.leader = false;
        this.position = -1;
        if(level == 1){
            this.ship = new ShipOne();
        }else{
            this.ship = new ShipTwo();
        }
    }

    public int getCredit(){
        return credit;
    }

    public Color getColor(){
        return this.color;
    }

    public String getNickname(){
        return this.nickname;
    }

    public Ship getShip(){ return this.ship; }

    public int declareCannonPower(){
        return 1;
    }

    /*
    il giocatore sceglie che astronauti elinimare, inoltre bisogna sottrarre il numero di astronauti dall'attributo
    della ship
     */
    public void chooseAstronautToDelete(int numAstronauts){}

    /*
    Il giocatore riceve nella lista i CannonFire che subirà, sarà suo compito decidere come difenderli
     */
    public void fireAttack(Direction dir, Dimension dim, int line, int column){}

    /*
    Puoi cambiare il valore del credito il parametro passato può essere sia positivo che negativo
     */
    public void editCredit(int addedCredit){
        this.credit += credit;
    }

    /*
    Scegli il pianeta sul quale atterrare della carta avventura pianeti
    return -1 if il giocatre non sceglie nessun pianeta altrimenti restituisce la posizione della lista
    non elimina il pianeta, di quello si occupa la carta planet visto che è una cosa che riguarda la carta
    */
    public int choosePlanet(List<List<Color> > cargoPlanet){
        return 1;
    }

    /*
    * il giocatore sceglie i cargo dei pianeti da aggiungere alla sua ship
    * può anche toglierli da quelli che già ha???
    * */
    public void chooseCargoToAdd(List<Color> planets){}

    /*
        vedi il componente dal centro
    */
    public void takeComponent(Component component){
        component.discoverComponent();
        /*
        Qui il player decide se prenotare il componente, sceglierlo, ruotarlo o lasciarlo
        Se sceglie di piazzarlo scegliere le coordinate
         */
    }

    /*
        prenota componente
    */
    public void bookComponent(Component component){}

    /*
        prende il componente scegliendo le coordinate
    */
    public void putComponent(Component component, int row, int col){}

    /*
    All'interno di questo metodo il giocatore finisce di costruire la nave e avvia le ultime clessidre
     */
    public void completedShip(){}

    /*
    Prendi il mazzetto
     */
    public void pickDeck(){}

    /*
    Pesca la carta durante la partita (leader)
     */
    public void drawCard(){}

    /*
    Per carta avventura stazione abbandonata, sceglie se atterrare o meno
     */
    public Boolean chooseLand(){
        return true;
    }

    /*
    The Player has to choose rather visiting the Station or not
     */
    public boolean visitStation(){return true;}

    /*
    The Player can redistribute his Cargos (only when allowed)
     */
    public void redistributeCargo(){};

    /*
    The Player throws dices
     */
    public int throwDices(){
        return 5;
    }
}
