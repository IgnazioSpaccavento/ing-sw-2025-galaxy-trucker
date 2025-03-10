package org.example.AdventureCard;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;
import org.example.Player;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;


public class CombatZone extends AdventureCard {

    public enum Cause {
        ASTRONAUT, CANNON, ENGINE;
    }

    public enum Effect {
        LOSTDAYS, ASTRONAUT, CARGO, CANNONFIRE;
    }

    private final Cause zone0;
    private final int numDays;
    private final Effect zone1;
    private final int numDamage;
    private final Cause zone2;
    private final List<CannonFire> fireDamage;

    public CombatZone(Cause zone0, int numDays, Effect zone1, int numDamage, Cause zone2, List<CannonFire> fireDamage) {
        this.zone0 = zone0;
        this.numDays = numDays;
        this.zone1 = zone1;
        this.numDamage = numDamage;
        this.zone2 = zone2;
        this.fireDamage = new ArrayList<>(fireDamage);
    }

    public void playCard(List<MutablePair<Player, Integer>> ranking) {
        int minValue;
        if(zone0 == Cause.ASTRONAUT){
            minValue = lessAstronaut(ranking);
        }else if(zone0 == Cause.CANNON){
            minValue = lessCannon(ranking);
        }else{
            throw new IllegalArgumentException("Wrong Zone 0");
        }
        stepBack(ranking, minValue, numDays);

        minValue = lessCannon(ranking);
        if(zone1 == Effect.ASTRONAUT){
            ranking.get(minValue).getKey().chooseAstronautToDelete(numDamage);
        }else if(zone1 == Effect.CARGO){
            ranking.get(minValue).getKey().getShip().cargosMoreExpensiveToDelete(numDamage);
        }else{
            throw new IllegalArgumentException("Wrong Zone 1");
        }

        if(zone2 == Cause.ASTRONAUT){
            minValue = lessAstronaut(ranking);
        }else if(zone2 == Cause.CANNON){
            minValue = lessCannon(ranking);
        }else{
            throw new IllegalArgumentException("Wrong Zone 2");
        }
        //ranking.get(minValue).getKey().defenseCannonFire(fireDamage);
    }

    public void stepBack(List<MutablePair<Player, Integer>> ranking, int indexOfPlayer, int lostDays){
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

    public int lessCannon(List<MutablePair<Player, Integer>> ranking){
        MutablePair<Integer, Integer> minCannon = new MutablePair<>(-1, Integer.MAX_VALUE);
        for(int i = 0; i < ranking.size(); i++){
            int cannonPower = ranking.get(i).getKey().declareCannonPower();
            if(cannonPower < minCannon.getValue()){
                minCannon = new MutablePair<>(i, cannonPower);
            }
        }
        return minCannon.getKey();
    }
}