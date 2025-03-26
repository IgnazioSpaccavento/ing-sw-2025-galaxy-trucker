package org.example.States;

import org.example.AdventureCard.Planets;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;

import java.awt.*;
import java.util.List;
import java.util.Stack;

public class PlanetsState extends GameState {

    public PlanetsState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processPlanets(List<MutablePair<Integer, Integer>> choices, List<List<MutablePair<Point, List<Color>>>> cargoHold) {
        Planets card = (Planets) gameController.getCurrentCard();
        int avaiablePlanets = card.getCargoPlanet().size();
        Stack<Integer> indexOfPlayers = new Stack<>();
        for (int i = 0; i < choices.size(); i++) {
            MutablePair<Integer, Integer> choice = choices.get(i);
            if (choice.getKey() == -1 && choice.getValue() != -1) {
                throw new IllegalStateException("You have not selected a planet");
            }
            if (choice.getKey() != i && !gameController.getRanking().get(i).getKey().equals(choice.getKey())) {
                throw new IllegalStateException("The player order is not correct");
            }
            if (choice.getValue() > card.getCargoPlanet().size()) {
                throw new IllegalStateException("You have selected a non-existent planet");
            }
            if (choice.getKey() == 1) {
                gameController.checkAddCargo(i, cargoHold.get(i));
                List<Color> cargoPlanets = card.getCargoPlanet().get(choice.getValue());
                //check sulla list<Color> cargo sia contenuta nella lista dei cargo del pianeta scelto
                for (MutablePair<Point, List<Color>> cargo : cargoHold.get(i)) {
                    if (!cargoPlanets.containsAll(cargo.getValue())) {
                        throw new IllegalStateException("you have selected wrong cargo");
                    }
                    cargoPlanets.removeAll(cargo.getValue());
                }
                indexOfPlayers.push(i);
                avaiablePlanets--;
            }
            if (avaiablePlanets == 0) {
                break;
            }
        }
        card.playCard(gameController.getRanking(), indexOfPlayers, cargoHold);
        gameController.setCurrentState(new WaitingCardState(gameController));
    }
}
