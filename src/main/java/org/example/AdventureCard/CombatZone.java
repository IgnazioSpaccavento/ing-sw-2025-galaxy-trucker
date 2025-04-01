package org.example.AdventureCard;


import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameController;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class CombatZone extends AdventureCard {

    @Override
    public void playCard(Game game) {

    }

    @Override
    public void nextState() {

    }

    @Override
    public void playerWhoChose(int playerWhoChose) {

    }

    @Override
    public void endCard() {

    }

    @Override
    public void stepBack(Player player) {

    }

    public enum Cause {
        ASTRONAUT, CANNON, ENGINE;
    }

    public enum Effect {
        LOSTDAYS, ASTRONAUT, CARGO, CANNONFIRE;
    }

    private final Cause zone0;
    private final int lostDays;
    private final Effect zone1;
    private final int numLostZone1;
    private final int numDamage;
    private final Cause zone2;
    private final List<CannonFire> fireDamage;

    public CombatZone(Cause zone0, int lostDays, Effect zone1, int numLostZone1, int numDamage, Cause zone2, List<CannonFire> fireDamage) {
        this.zone0 = zone0;
        this.lostDays = lostDays;
        this.zone1 = zone1;
        this.numLostZone1 = numLostZone1;
        this.numDamage = numDamage;
        this.zone2 = zone2;
        this.fireDamage = new ArrayList<>(fireDamage);
    }

    public void playCard(Game game, GameController controller) {

    }

    public int getNumLostZone1(){
        return numLostZone1;
    }

    //Zone One
    public void playCard(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer) {
        stepBack(ranking, indexOfPlayer);
    }

    /*
    //Zone One
    public void playCard(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer, List<List<MutablePair<Point, Integer>>> batteries) {
        removeBattery(ranking, batteries);
        stepBack(ranking, indexOfPlayer);
    }

    //Zone Two
    public void playCardAstronaut(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, Integer>> astronauts) {
        removeBattery(ranking, batteries);
        Ship s = ranking.get(indexOfPlayer).getKey().getShip();
        for(MutablePair<Point, Integer> astronaut : astronauts){
            s.removeAstronaut(astronaut.getKey().x, astronaut.getKey().y, astronaut.getValue());
        }
    }

    //Zone Two
    public void playCardCargo(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, List<Color>>> cargo){
        removeBattery(ranking, batteries);
        Ship s = ranking.get(indexOfPlayer).getKey().getShip();
        for(MutablePair<Point, List<Color>> c: cargo){
            s.removeCargo(c.getKey().x, c.getKey().y, c.getValue());
        }
    }
    */



    /*
    public void removeBattery(List<MutablePair<Player, Integer>> ranking, List<List<MutablePair<Point, Integer>>> batteries) {
        for(int i = 0; i<ranking.size(); i++){
            Player p = ranking.get(i).getKey();
            for(MutablePair<Point, Integer> pair : batteries.get(i)){
                p.getShip().removeBatteries(pair.getKey().x, pair.getKey().y, pair.getValue());
            }
        }
    }*/

    public void stepBack(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer){
        int newPosition = ranking.get(indexOfPlayer).getValue() - lostDays;
        for(int i = indexOfPlayer + 1; i < ranking.size(); i++){
            if(ranking.get(i).getValue() >= newPosition){
                newPosition--;
            }else{
                break;
            }
        }
        ranking.get(indexOfPlayer).setValue(newPosition);
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }

    public int lessAstronaut(List<MutablePair<Player, Integer>> ranking){
        MutablePair<Integer, Integer> minAstronaut = new MutablePair<>(-1, Integer.MAX_VALUE);
        for(int i = 0; i < ranking.size(); i++){
            int nAstronaut = ranking.get(i).getKey().getShip().getNumAstronaut();
            if(nAstronaut < minAstronaut.getValue()){
                minAstronaut = new MutablePair<>(i, nAstronaut);
            }
        }
        return minAstronaut.getKey();
    }

    /*
    Da fixare
    public int lessCannon(List<MutablePair<Player, Integer>> ranking){
        MutablePair<Integer, Float> minCannon = new MutablePair<>(-1, Float.MAX_VALUE);
        for(int i = 0; i < ranking.size(); i++){
            float cannonPower = ranking.get(i).getKey().declareCannonPower();
            if(cannonPower < minCannon.getValue()){
                minCannon = new MutablePair<>(i, cannonPower);
            }
        }
        return minCannon.getKey();
    }
    */
}