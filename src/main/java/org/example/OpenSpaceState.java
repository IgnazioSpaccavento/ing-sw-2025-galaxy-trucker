package org.example;

import org.example.AdventureCard.OpenSpace;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.List;

public class OpenSpaceState extends BaseGameState{

    public OpenSpaceState (GameController gameController) {
        super(gameController);
    }

    public void processOpenSpace(List<MutablePair<Player, List<Point>>> selectedEngines, List<MutablePair<Player, List<MutablePair<Point, Integer>>>> selectedBatteryComponent, List<Integer> usedBatteries, List<List<MutablePair<Point, Integer>>> batteryExtracted) {
        OpenSpace card = (OpenSpace) gameController.getCurrentCard();
        for (int i = 0; i < this.gameController.getRanking().size(); i++) {
            Player currentPlayer = selectedEngines.get(i).getKey();
            Ship currentShip = selectedEngines.get(i).getKey().getShip();
            List<Point> coordSelectedEngine = selectedEngines.get(i).getValue();
            List<MutablePair<Point, Integer>> listBatteryComponent = selectedBatteryComponent.get(i).getValue();
            int contDoubleEngines = 0;

            if (currentShip.getNumBatteries() >= usedBatteries.get(i)) {
                // Check if the selected components are actually engines (single or double)
                for (int j = 0; j < coordSelectedEngine.size(); j++) {
                    Point coordinates = coordSelectedEngine.get(j);
                    int x = (int) coordinates.getX();
                    int y = (int) coordinates.getY();
                    Component currentComponent = currentShip.getComponent(x, y);
                    if (!(currentComponent instanceof Cabine) && !(currentComponent instanceof SingleEngine) && !(currentComponent instanceof DoubleEngine))
                        throw new IllegalArgumentException("Not a valid component");
                    // if the component is a cabine with no brown alien:
                    if (currentComponent instanceof Cabine && !((Cabine) currentComponent).hasBrownAlien())
                        throw new IllegalArgumentException("No brown Alien");

                    if (currentComponent instanceof DoubleEngine)
                        contDoubleEngines++;
                }

                if (!(contDoubleEngines == usedBatteries.get(i)))
                    throw new IllegalArgumentException();

                // Checks if the selected components are actually battery components
                for (int j = 0; j < listBatteryComponent.size(); j++) {
                    int selectedNumBatteries = listBatteryComponent.get(j).getValue();
                    Point coordSelectedBatteryComponent = listBatteryComponent.get(j).getKey();
                    int x = (int) coordSelectedBatteryComponent.getX();
                    int y = (int) coordSelectedBatteryComponent.getY();

                    if (!(currentShip.getComponent(x, y) instanceof BatteryComponent))
                        throw new IllegalArgumentException("Not a Battery Component");
                    else {
                        BatteryComponent currentBatteryComponent = (BatteryComponent) currentShip.getComponent(x, y);
                        if (currentBatteryComponent.getAvailability() < selectedNumBatteries)
                            throw new IllegalArgumentException("Not enough batteries in this component");
                        else
                            currentBatteryComponent.setAvailable(currentBatteryComponent.getAvailable() + selectedNumBatteries);
                    }
                }
                for (int j = 0; j < batteryExtracted.get(i).size(); j++) {
                    gameController.checkBatteries(i, batteryExtracted.get(i));
                }
            } else
                throw new IllegalArgumentException("Not enough battery in the ship");
        }
        gameController.setCurrentState(new WaitingCardState(gameController));
    }
}
