package org.example.States;

import org.example.AdventureCard.Smugglers;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;

import java.awt.Point;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;


public class SmugglersState extends GameState {

    public SmugglersState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processSmugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<List<MutablePair<Point, Integer>>> batteriesCargo, List<Boolean> choices) {
        Smugglers card = (Smugglers) gameController.getCurrentCard();
        boolean defeat = false;
        for (int i = 0; i < cannons.size() && !defeat; i++) {
            double cannonPower = gameController.checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength()) {
                defeat = true;
                if (choices.get(i)) { //se sceglie di sconfiggerli
                    List<Color> realCargos = card.getCargo();
                    List<Color> playerCargos = new ArrayList<>();
                    for (int j = 0; j < cargo.get(i).size(); j++) {
                        playerCargos.addAll(cargo.get(i).get(j).getValue());
                    }
                    if (countRed(realCargos) != countRed(playerCargos) || countYellow(realCargos) != countYellow(playerCargos) || countGreen(realCargos) != countGreen(playerCargos) || countBlue(realCargos) != countBlue(playerCargos)) {
                        throw new IllegalArgumentException("Wrong Cargos");
                    }
                    gameController.checkAddCargo(i, cargo.get(i));
                    card.playCard(i, 1, cannons.get(i).getValue(), cargo.get(i), batteriesCargo.get(i), gameController.getRanking());
                } else {
                    card.playCard(i, -1, cannons.get(i).getValue(), cargo.get(i), batteriesCargo.get(i), gameController.getRanking());
                }
            } else if (cannonPower < card.getCannonStrength()) {
                List<Color> playerCargos = new ArrayList<>();
                for(int j = 0; j < cargo.get(i).size(); j++) {
                    playerCargos.addAll(cargo.get(i).get(j).getValue());
                }
                int numBatteriesCargo = 0;
                for(int j = 0; j < batteriesCargo.get(i).size(); j++) {
                    numBatteriesCargo++;
                }
                if(numBatteriesCargo + playerCargos.size() != card.getLostCargo()) {
                    throw new IllegalArgumentException("Wrong Cargos");
                }
                gameController.checkRemovedCargo(i, cargo.get(i));
                gameController.checkBatteries(i, batteriesCargo.get(i));
                card.playCard(i, 0, cannons.get(i).getValue(), cargo.get(i), batteriesCargo.get(i), gameController.getRanking());
            }
        }
        gameController.setCurrentState(new WaitingCardState(gameController));
    }

    public int countRed(List<Color> cargo) {
        int result = 0;
        for(Color color : cargo) {
            if (color.equals(Color.RED)) {
                result++;
            }
        }
        return result;
    }

    public int countYellow(List<Color> cargo) {
        int result = 0;
        for(Color color : cargo) {
            if (color.equals(Color.YELLOW)) {
                result++;
            }
        }
        return result;
    }

    public int countGreen(List<Color> cargo) {
        int result = 0;
        for(Color color : cargo) {
            if (color.equals(Color.GREEN)) {
                result++;
            }
        }
        return result;
    }

    public int countBlue(List<Color> cargo) {
        int result = 0;
        for(Color color : cargo) {
            if (color.equals(Color.BLUE)) {
                result++;
            }
        }
        return result;
    }
}


