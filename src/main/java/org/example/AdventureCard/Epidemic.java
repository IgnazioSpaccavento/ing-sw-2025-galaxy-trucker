package org.example.AdventureCard;

import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class Epidemic extends AdventureCard {
    public Epidemic(){}

    public void playCard(Game game) {

    }

    //prende come parametro le cabine con l'identificativo del player e toglie un astronauta per ogni cabina passata
    //nel match la funzione controlla che effettivamente le cabine siano adiacenti e che ci siano sufficienti astronauti
    public void playCard(List<MutablePair<Player, List<Point>>> hitCabin){
        for(MutablePair<Player, List<Point>> pair: hitCabin){
            Player player = pair.getKey();
            List<Point> cabin = pair.getValue();

            for(Point point: cabin){
                player.getShip().removeAstronaut(point.x, point.y, 1);
            }
        }
    }
}