package org.example;

import org.example.Components.Component;
import org.example.Ship.Ship;
import org.example.Ship.ShipOne;
import org.example.Ship.ShipTwo;

import java.awt.*;
import java.util.List;

public class Player{
    private final String nickname;
    private final Color color;
    private int credit;
    private Ship ship;

    private GameState gameState;

    public Player(String nickname, Color color, int level, GameState gameState) {
        this.nickname = nickname;
        this.color = color;
        this.credit = 0;
        if(level == 1){
            this.ship = new ShipOne();
        }else{
            this.ship = new ShipTwo();
        }

        this.gameState = gameState;
    }

    public int getCredit(){
        return credit;
    }

    public Color getColor(){
        return color;
    }

    public String getNickname(){
        return this.nickname;
    }
    public Ship getShip(){
        return ship;
    }

    public void setCredit(int credit){
        if(credit<0)
            throw new IllegalArgumentException("Credit can't be negative!");
        this.credit = credit;
    }

    public void drawCard() {
        gameState.drawCard(this);
    }

    public void declareCabines(List<Point> hitCabin) {
        gameState.declareCabines(this, hitCabin);
    }

    public void declareCannonPower(List<Point> cannon) {
        gameState.declareCannonPower(this, cannon);
    }

    public void declareEnginePower(List<Point> engine) {
        gameState.declareEnginePower(this, engine);
    }

    /*
   Il giocatore deve rimuovere 1 batterie, dalla plancia della nava, restituisce 1 se andato a buon fine 0 se non è possibile
    */
    public void removeBattery(){
    }

    public void visitStation(){
    }

    /*
        vedi il componente dal centro
    */
    public void takeComponent(Component component){
        gameState.takeComponent(this, component);
    }

    /*
        prenota componente
    */
    public void bookComponent(Component component){
        gameState.bookComponent(this, component);
    }

    /*
        prende il componente scegliendo le coordinate
    */
    public void putComponent(Component component, int row, int col){
        gameState.putComponent(this, component, row, col);
    }

    /*
    All'interno di questo metodo il giocatore finisce di costruire la nave e avvia le ultime clessidre
     */
    public void completedShip(){}

    /*
    Prendi il mazzetto
     */
    public void pickDeck(){}

    public int rollDice(){
    }

    @Override
    public boolean equals(Object o) {
        if (o instanceof Player) {
            Player p = (Player) o;
            return p.nickname.equals(this.nickname);
        }
        return false;
    }
}
