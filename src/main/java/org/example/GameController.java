package org.example;


import org.example.AdventureCard.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Components.*;
import org.example.EnumerationType.ConnectionType;

import java.awt.*;
import java.util.*;
import java.util.List;


public class GameController {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDeck;
    private Stack<Component> availableComponent;

    //i player passati per parametro sono già in ordine di ranking
    public void chooseToLand(List<MutablePair<Player, Integer>> choices){
        AbandonedShip card = (AbandonedShip) deck.peek();
        int necessaryNumAstronaut = card.getNumNeededAstronaut();
        for(int i = 0; i < choices.size(); i++){
            Player p = choices.get(i).getKey();
            if(choices.get(i).getValue() == -1){
                break;
            }
            if(choices.get(i).getValue() == 1 && p.getShip().getNumAstronaut() >= necessaryNumAstronaut){
                card.playCard(ranking, i);
                break;
            }
        }
    }

    public void battleSmugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<MutablePair<Point, Integer>> batteries_cargo){
        Smugglers card = (Smugglers) deck.peek();
        boolean defeat = false;
        for(int i = 0; i < cannons.size() && !defeat; i++){
            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength()&& checkAddCargo(cargo.get(i))) {
                card.playCard(ranking.get(i).getKey(), 1, cannons.get(i).getValue(), cargo.get(i), batteries_cargo);
                stepBack(i, card.getLostDays());
                defeat = true;
            }
            else if (cannonPower < card.getCannonStrength() && checkRemovedCargo(cargo.get(i)) && checkBatteriesCargo(batteries_cargo)){
                card.playCard(ranking.get(i).getKey(), 0, cannons.get(i).getValue(), cargo.get(i), batteries_cargo);
            }
        }
    }

    public void battleSlavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices){
        Slavers card = (Slavers) deck.peek();
        boolean defeat = false;
        for(int i = 0; i < cannons.size() && !defeat; i++){
            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength()) {
                card.playCard(ranking.get(i).getKey(), 1, choices.get(i), cannons.get(i).getValue(), astronauts.get(i));
                defeat = true;
                if (choices.get(i)) {
                    stepBack(i, card.getLostDays());
                }
            }
            else if (cannonPower < card.getCannonStrength()){
                card.playCard(ranking.get(i).getKey(), 0, false, cannons.get(i).getValue(), astronauts.get(i));
            }
        }
    }

    public void battlePirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices){
        Pirates card = (Pirates) deck.peek();
        boolean defeat = false;
        for(int i = 0; i < cannons.size() && !defeat; i++){
            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength() && choices.get(i)) {
                card.playCard(ranking.get(i).getKey(), 1, choices.get(i), cannons.get(i).getValue());
                defeat = true;
                if (choices.get(i)) {
                    stepBack(i, card.getLostDays());
                }
            }
            else if (cannonPower < card.getCannonStrength()){
                card.playCard(ranking.get(i).getKey(), 0, false, cannons.get(i).getValue());
                ////cannonateee
            }
        }
    }

    public double checkCannonStrength(int indexOfPlayer, List<Point> cannons, List<MutablePair<Point, Integer>> batteries) {
            double cannonPower = 0.0;
            int neededBatteries = 0;
            for(Point coordinates : cannons) {
                Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
                if (component instanceof SingleCannon){
                    if (component.getFront() == ConnectionType.FUNCTION){
                        cannonPower++;
                    }
                    else{
                        cannonPower += 0.5;
                    }
                }
                else if (component instanceof DoubleCannon){
                    neededBatteries++;
                    if (component.getFront() == ConnectionType.FUNCTION){
                        cannonPower+= 2;
                    }
                    else{
                        cannonPower++;
                    }
                }
                else if (component instanceof Cabine cabine){
                    if (!cabine.hasPurpleAlien()) {
                        throw new IllegalArgumentException("wrong cabine");
                    }
                    cannonPower += 2;
                }
                else {
                    throw new IllegalArgumentException("wrong component type");
                }
            }
            for(Point point = ranking.get(indexOfPlayer).getKey().getShip().findComponentByType(SingleEngine)) {
                if (!cannons.contains(point)){
                    throw new IllegalArgumentException("missing a cannon");
                }
            }
            int usedBatteries = 0;
            for(int  j = 0; j < batteries.size(); j++){
                Point coordinates = batteries.get(j).getKey();
                int quantity = batteries.get(j).getValue();
                Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y)){}
                if (component instanceof BatteryComponent battery){
                    if (battery.getAvailability() < quantity) {
                        throw new IllegalArgumentException("not enough batteries");
                    }
                    else {
                        usedBatteries++;
                    }
                }
                else {
                    throw new IllegalArgumentException("wrong component type");
                }
            }
            if(usedBatteries != neededBatteries){
                throw new IllegalArgumentException("not enough batteries");
            }
    return cannonPower;
    }

    public void stepBack(int index, int lostDays) {
        int newPosition = ranking.get(index).getValue() - lostDays;
        for(int i = index + 1; i < ranking.size(); i++){
            if(ranking.get(i).getValue() >= newPosition){
                newPosition--;
            }
            else{
                break;
            }
        }
        ranking.get(index).setValue(newPosition);
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
    }

    public boolean checkAddCargo(List<MutablePair<Point, List<Color>>> cargo) {
        return true;
    }

    public boolean checkRemovedCargo(List<MutablePair<Point, List<Color>>> cargo) {
        return true;
    }

    private boolean checkBatteriesCargo(List<MutablePair<Point, Integer>> batteries) {
    return true;
    }
 }
public static void main(String args[]){
    }
}
