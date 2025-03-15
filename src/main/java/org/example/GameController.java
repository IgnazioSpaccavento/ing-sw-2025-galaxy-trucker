package org.example;

import org.example.AdventureCard.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Components.*;

import java.awt.*;
import java.util.*;
import java.util.List;


public class GameController {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDeck;
    private Stack<Component> availableComponent;

    //DA COMPLETARE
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
                //stepBack(i, card.getLostDays());          fatto da ale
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

            if(choice.getKey() == 1 && checkCargoHold(i, cargoHold.get(i))){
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
    public boolean checkCargoHold(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold){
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
                throw new IllegalStateException("You have more cargo then avaiable quantity");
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

    public void combatZone(){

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

    public static void main(String args[]){
    }
}
