package org.example;

import org.example.Components.DoubleCannon;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;

import java.awt.*;
import java.util.List;
import java.util.Random;

import org.example.EnumerationType.ConnectionType;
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

    public Ship getShip(){
        return this.ship;
    }

    public void setCredit(int credit){
        if(credit < 0){
            throw new IllegalArgumentException("Credit cannot be negative");
        }
        this.credit = credit;
    }

    public void setPosition(int position){
        this.position = position;
    }

    public float declareCannonPower(){
        float cannonPower = 0;
        List<Point> cannon  = ship.findComponentByType(SingleCannon.class);
        for(Point p : cannon){
            Component c = ship.getComponent(p.x, p.y);
            if(c.getFront() == ConnectionType.FUNCTION){
                cannonPower++;
            }else{
                cannonPower+= 0.5F;
            }
        }
        cannon  = ship.findComponentByType(DoubleCannon.class);
        for(Point p : cannon){
            Component c = ship.getComponent(p.x, p.y);
            boolean flag = removeBattery();
            if(!flag){
                break;
            }
            if(c.getFront() == ConnectionType.FUNCTION){
                cannonPower++;
            }else{
                cannonPower+= 0.5F;
            }
        }
        return cannonPower;
    }

    /*
    Il giocatore deve rimuovere 1 batterie, dalla plancia della nava, restituisce 1 se andato a buon fine 0 se non è possibile
     */
    public boolean removeBattery(){
        if(ship.getNumBatteries() == 0){
            return false;
        }
        chooseCoor
        return true;
    }

    public void chooseAstronautToDelete(int numAstronaut){
    }

    public boolean visitStation(){
        return true;
    }

    public void redistributeCargo(){

    }

    public boolean chooseLand(){
        return true;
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

    public int rollDice(){
        return new Random().nextInt(1, 7);
    }
}