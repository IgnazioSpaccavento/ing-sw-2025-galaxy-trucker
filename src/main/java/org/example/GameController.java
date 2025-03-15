package org.example;


import org.example.AdventureCard.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Components.*;
import org.example.EnumerationType.ConnectionType;
import org.example.Ship.Ship;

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

    //prende la lista delle cabine selezionate dal player e deve controllare che le cabine siano adiacenti e che ci siano astronauti
    public void epidemic(List<MutablePair<Player, List<Point>>> hitCabin){
        Epidemic card = (Epidemic) deck.peek();
        for(int i = 0; i < hitCabin.size(); i++){
            Player player = hitCabin.get(i).getKey();
            for(Point p : hitCabin.get(i).getValue()) {
                boolean found = false;
                Component component = player.getShip().getComponent(p.x, p.y);
                if (!(component instanceof Cabine)) {
                    throw new IllegalStateException("You have selected a non-cabine component");
                }
                Cabine cabine = (Cabine) component;
                if (cabine.getNumAstronauts() == 0 && !cabine.hasPurpleAlien() && !cabine.hasBrownAlien()) {
                    throw new IllegalStateException("You have selected a cabine without astronauts or aliens");
                }
                if (player.getShip().getComponent(p.x, p.y + 1) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x, p.y + 1);
                    if (cabine2.getLeft() != ConnectionType.SMOOTH) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x, p.y - 1) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x, p.y - 1);
                    if (cabine2.getRight() != ConnectionType.SMOOTH) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x + 1, p.y) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x + 1, p.y);
                    if (cabine2.getFront() != ConnectionType.SMOOTH) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x - 1, p.y) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x - 1, p.y);
                    if (cabine2.getBack() != ConnectionType.SMOOTH) {
                        found = true;
                    }
                }
                if (found == false) {
                    throw new IllegalStateException("You have selected a cabine that doesn't have other cabines around");
                }

            }
        }
        card.playCard(hitCabin);
    }

    //prende la lista di giocatori con la lista dei tentativi che hanno fatto (coordinate)
    public void sabotage(Player player, List<Point> attempts){
        Sabotage card = (Sabotage) deck.peek();
        if(!checkShipMinCrew(player)){
            throw new IllegalArgumentException("not player with minimum crew");
        }

        if(attempts.size() > 3){
            throw new IllegalArgumentException("too many attempts");
        }

            for(int i = 0; i < attempts.size(); i++){
                Point attempt = attempts.get(i);
                int row = attempt.x;
                int col = attempt.y;

                if(!(player.getShip().getComponent(row, col) instanceof Empty) && !(player.getShip().getComponent(row, col) instanceof NotPlaceble)) {
                    throw new IllegalArgumentException("attempt " + (i + 1) +" is already sabotage");
                }
            }

        int row = attempts.get(attempts.size() - 1).x;
        int col = attempts.get(attempts.size() - 1).y;

        card.playCard(player, row, col);
    }

    public Boolean checkShipMinCrew(Player player){
        int minCrew = Integer.MAX_VALUE;
        Player playerMinCrew = null;

        for(MutablePair<Player, Integer> pair : ranking) {
            int numCrew = pair.getKey().getShip().getNumAstronaut();
            if(numCrew < minCrew){
                minCrew = numCrew;
                playerMinCrew = pair.getKey();
            }
        }
        if(playerMinCrew.equals(player)){
            return true;
        }
        return false;
    }

    public void starDust(List<MutablePair<Player, Integer>> exposedConnectors){
        StarDust card = (StarDust) deck.peek();
        for(int i = 0; i < exposedConnectors.size(); i++){
            Player player = exposedConnectors.get(i).getKey();
            if(exposedConnectors.get(i).getValue() != (numExposedConnectors(player.getShip()))){
                throw new IllegalArgumentException("exposed connectors do not match");
            }
        }

        int exposedConnectorsIndex = 0;
        for (int i = ranking.size() - 1; i >= 0 && exposedConnectorsIndex < exposedConnectors.size(); i--) {
            Player player = ranking.get(i).getKey();
            int numExposedConnectors = numExposedConnectors(player.getShip());
            if (numExposedConnectors > 0) {
                Player rightPlayer = exposedConnectors.get(exposedConnectorsIndex).getKey();
                if(!rightPlayer.equals(player)){
                    throw new IllegalArgumentException("players are not in reversed order");
                }
                exposedConnectorsIndex++;
            }
        }
        card.playCard(exposedConnectors, ranking);
    }

    private int numExposedConnectors(Ship ship) {
        int exposedComp = 0;
        Component[][] shipMatrix = ship.getMatrix();

        int rows = shipMatrix.length;
        int cols = shipMatrix[0].length;

        for (int r = 1; r < rows-1; r++) {
            for (int c = 1; c < cols -1; c++) {

                Component comp = shipMatrix[r][c];

                if (comp instanceof Empty || comp instanceof NotPlaceble) {
                    if(!(shipMatrix[r][c+1] instanceof Empty) && !(shipMatrix[r][c+1] instanceof NotPlaceble)) {
                        if(shipMatrix[r][c+1].getRight() == ConnectionType.SINGLE || shipMatrix[r][c+1].getRight() == ConnectionType.DOUBLE || shipMatrix[r][c+1].getRight() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r][c-1] instanceof Empty) && !(shipMatrix[r][c-1] instanceof NotPlaceble)) {
                        if(shipMatrix[r][c-1].getLeft() == ConnectionType.SINGLE || shipMatrix[r][c-1].getLeft() == ConnectionType.DOUBLE || shipMatrix[r][c-1].getLeft() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r+1][c] instanceof Empty) && !(shipMatrix[r+1][c] instanceof NotPlaceble)) {
                        if(shipMatrix[r+1][c].getFront() == ConnectionType.SINGLE || shipMatrix[r+1][c].getFront() == ConnectionType.DOUBLE || shipMatrix[r+1][c].getFront() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r-1][c] instanceof Empty) && !(shipMatrix[r-1][c] instanceof NotPlaceble)) {
                        if(shipMatrix[r-1][c].getBack() == ConnectionType.SINGLE || shipMatrix[r-1][c].getBack() == ConnectionType.DOUBLE || shipMatrix[r-1][c].getBack() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                }
            }
        }
        return exposedComp;
    }

    public static void main(String args[]){}

}