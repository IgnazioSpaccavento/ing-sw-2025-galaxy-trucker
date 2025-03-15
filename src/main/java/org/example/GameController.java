package org.example;

import org.example.AdventureCard.*;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;

import java.awt.*;
import java.util.*;
import java.util.List;

public class GameController {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDeck;
    private Stack<Component> availableComponent;

    //nella lista gli indici corrispondono ai player per ordine di ranking
    public void abandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved){
        AbandonedShip card = (AbandonedShip) deck.peek();
        int necessaryNumAstronaut = card.getNumNeededAstronaut();
        for(int i = 0; i < choices.size(); i++){
            Player p = ranking.get(i).getKey();
            if(choices.get(i) == -1){
                break;
            }
            if(choices.get(i) == 1 && checkAstronaut(p, cabineRemoved.get(i))){
                card.playCard(p, cabineRemoved.get(i));
                stepBack(i, card.getLostDays());
                break;
            }
        }

    }

    //Il primo integer indica il numero della scelta (il primo è stato effettivamente primo?) parte da 0 perchè mi serve anche per l'indice
    //se l'utente non ha ancora inserito la scelta gli mettiamo -1 in entrambi gli
    //se non ha abbastanza spazio oppure è già pieno, non c'è un riferimento alla banca. qui vengono assegnati solo i point ai cargo
    public void planets(List<MutablePair<Integer, Integer>> choices, List<List<MutablePair<Point, List<Color>>>> cargoHold){
        Planets card = (Planets) deck.peek();
        int avaiablePlanets = card.getCargoPlanet().size();
        Stack<Integer> indexOfPlayers = new Stack<>();
        for(int i = 0; i < choices.size(); i++){
            MutablePair<Integer, Integer> choice = choices.get(i);
            if(choice.getKey() == -1 && choice.getValue() != -1){
                throw new IllegalStateException("You have not selected a planet");
            }
            if(choice.getKey() != i && !ranking.get(i).getKey().equals(choice.getKey())) {
                throw new IllegalStateException("The player order is not correct");
            }
            if(choice.getValue() > card.getCargoPlanet().size()){
                throw new IllegalStateException("You have selected a non-existent planet");
            }

            if(choice.getKey() == 1 && checkAddCargo(i, cargoHold.get(i))){
                List<Color> cargoPlanets = card.getCargoPlanet().get(choice.getValue());
                //check sulla list<Color> cargo sia contenuta nella lista dei cargo del pianeta scelto
                for(MutablePair<Point, List<Color>> cargo : cargoHold.get(i)){
                    if(!cargoPlanets.containsAll(cargo.getValue())){
                        throw new IllegalStateException("you have selected wrong cargo");
                    }
                    cargoPlanets.removeAll(cargo.getValue());
                }
                indexOfPlayers.push(i);
                avaiablePlanets--;
            }
            if(avaiablePlanets == 0){
                break;
            }
        }
        card.playCard(ranking, indexOfPlayers, cargoHold);
        stepBack(indexOfPlayers, card.getLostDays());
    }

    //controlla se sono tutti cargohold e se c'è abbastanza spazio per le merci scelte
    public boolean checkAddCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold){
        Player p = ranking.get(indexOfPlayer).getKey();
        for(MutablePair<Point, List<Color>> pair : cargoHold){
            Component cargo = p.getShip().getComponent(pair.getKey().x, pair.getKey().y);
            if(!(cargo instanceof CargoHold) && !(cargo instanceof SpecialCargoHold)){
                throw new IllegalStateException("You have selected a non-cargo component");
            }
            if(cargo instanceof CargoHold && pair.getValue().contains(Color.RED)){
                throw new IllegalStateException("You are putting a red cargo in a normal cargo hold");
            }
            int avaiability = 0;
            if(cargo instanceof CargoHold){
                avaiability = ((CargoHold) cargo).getAvaiableQuantity();
            }else{
                avaiability = ((SpecialCargoHold) cargo).getAvaiableQuantity();
            }
            if(avaiability < pair.getValue().size()){
                throw new IllegalStateException("You have more cargo then available quantity");
            }
        }
        return true;
    }

    public boolean checkRemovedCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold) {
        Player p = ranking.get(indexOfPlayer).getKey();
        for(MutablePair<Point, List<Color>> pair : cargoHold){
            Component cargoComponent = p.getShip().getComponent(pair.getKey().x, pair.getKey().y);
            if (cargoComponent instanceof CargoHold cargo) {
                for(Color color : pair.getValue()) {
                    if (!cargo.getCargo().contains(color)) {
                        throw new IllegalStateException("This cabin does not contain this cargo");
                    }
                }
            }
            if (cargoComponent instanceof SpecialCargoHold cargo) {
                for(Color color : pair.getValue()) {
                    if (!cargo.getCargo().contains(color)) {
                        throw new IllegalStateException("This cabin does not contain this cargo");
                    }
                }
            }
            else {
                throw new IllegalStateException("You have selected a non-cargo component");
            }
        }
        return true;
    }

    public boolean checkAstronaut(Player p, List<MutablePair<Point, Integer>> cabineRemoved){
        for(MutablePair<Point, Integer> cabine : cabineRemoved){
            Integer x = cabine.getKey().x;
            Integer y = cabine.getKey().y;
            if(!(p.getShip().getComponent(x, y) instanceof Cabine)){
                throw new IllegalStateException("You have not selected only cabins");
            }
            Cabine c = (Cabine) p.getShip().getComponent(x, y);
            if(c.getNumAstronauts() < cabine.getValue()){
                throw new IllegalStateException("You have not selected enough astronauts");
            }
        }
        return true;
    }

    public void Smugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<MutablePair<Point, Integer>> batteries_cargo){
        Smugglers card = (Smugglers) deck.peek();
        boolean defeat = false;
        for(int i = 0; i < cannons.size() && !defeat; i++){
            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength()&& checkAddCargo(i, cargo.get(i))) {
                card.playCard(ranking.get(i).getKey(), 1, cannons.get(i).getValue(), cargo.get(i), batteries_cargo);
                stepBack(i, card.getLostDays());
                defeat = true;
            }
            else if (cannonPower < card.getCannonStrength() && checkRemovedCargo(i, cargo.get(i)) && checkBatteriesCargo(i, batteries_cargo)){
                card.playCard(ranking.get(i).getKey(), 0, cannons.get(i).getValue(), cargo.get(i), batteries_cargo);
            }
        }
    }

    public void Slavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices){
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

    public void Pirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices){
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
        List<Point> cannons_ship = new ArrayList<>();
        for (int z = 0; z < 5; z++) {                ///// da correggere con dimensioni giuste
            for (int y = 0; y < 7; y++) {
                Component c = ranking.get(indexOfPlayer).getKey().getShip().getMatrix()[z][y];
                if (c instanceof SingleCannon) {
                    cannons_ship.add(new Point(z, y));
                }
            }
        }
        for(Point point : cannons_ship) {
            if (!cannons.contains(point)){
                throw new IllegalArgumentException("missing a cannon");
            }
        }
        int usedBatteries = 0;
        for(int  j = 0; j < batteries.size(); j++){
            Point coordinates = batteries.get(j).getKey();
            int quantity = batteries.get(j).getValue();
            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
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

    public void stepBack(Stack<Integer> players, int lostDays){
        while (!players.isEmpty()) {
            Integer p = players.pop();
            int newPosition = ranking.get(p).getValue() - lostDays;
            for(int i = p + 1; i < ranking.size(); i++){
                if(ranking.get(i).getValue() >= newPosition){
                    newPosition--;
                }else{
                    break;
                }
            }
            ranking.get(p).setValue(newPosition);
        }
        Collections.sort(ranking, Comparator.comparing(MutablePair<Player, Integer>::getValue).reversed());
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

    private boolean checkBatteriesCargo(int indexOfPlayer, List<MutablePair<Point, Integer>> batteries) {
        Player player = ranking.get(indexOfPlayer).getKey();
        for(int  j = 0; j < batteries.size(); j++){
            Point coordinates = batteries.get(j).getKey();
            int quantity = batteries.get(j).getValue();
            Component component = player.getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof BatteryComponent battery){
                if (battery.getAvailability() < quantity) {
                    throw new IllegalArgumentException("not enough batteries");
                }
            }
            else {
                throw new IllegalArgumentException("wrong component type");
            }
        }
        return true;
    }
}
