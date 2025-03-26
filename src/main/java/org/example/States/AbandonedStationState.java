package org.example.States;

import org.example.AdventureCard.AbandonedStation;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;

import java.awt.*;
import java.util.List;


public class AbandonedStationState extends GameState {

    public AbandonedStationState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processAbandonedStation(List<Boolean> choices, List<List<Point>> selectedCabines, List<List<Integer>> removedAstronautFromCabine, List<List<Point>> selectedCargoHoldComponent, List<List<List<Color>>> cargoForEachHold) {
        AbandonedStation card = (AbandonedStation) gameController.getCurrentCard();
        for (int i = 0; i < this.gameController.getRanking().size(); i++) {
            Player currentPlayer = this.gameController.getRanking().get(i).getKey();
            Ship currentShip = currentPlayer.getShip();
            boolean choice = choices.get(i);
            if (choice) {
                // Coordinates of the cabines the current player chose
                List<Point> cabines = selectedCabines.get(i);
                List<Integer> astronautsToRemove = removedAstronautFromCabine.get(i);
                List<Point> cargoHolds = selectedCargoHoldComponent.get(i);
                List<List<Color>> cargoToPut = cargoForEachHold.get(i);

                // For every Point in cabines, check if it is actually a Cabine type
                if (!gameController.checkIfAllCabin(cabines, currentShip))
                    throw new IllegalArgumentException("Didn't select only Cabines!");
                // For every Cabine, check if the number of the astronauts in them is >= removedAstronautFromCabine
                for (int j = 0; j < cabines.size(); j++) {
                    int requiredAstro = astronautsToRemove.get(j);
                    int x = (int) cabines.get(j).getX();
                    int y = (int) cabines.get(j).getY();
                    Cabine currentCabine = (Cabine) currentShip.getComponent(x, y);
                    if (currentCabine.getNumAstronauts() < requiredAstro)
                        throw new IllegalArgumentException("Not enough astro in the cabine");
                }

                // For every Point in cargoHolds, check if it is actually a CargoHold type
                if (!gameController.checkIfAllCargoHolds(cargoHolds, currentShip))
                    throw new IllegalArgumentException("Didn't select only Cargo Holds!");
                // For every Cargo Hold, check if the number of available space in them is >= cargoForEachHold
                for (int j = 0; j < cargoHolds.size(); j++) {
                    List<Color> listOfCargos = cargoToPut.get(j);
                    int x = (int) cargoHolds.get(j).getX();
                    int y = (int) cargoHolds.get(j).getY();
                    Component currentCargoHold = currentShip.getComponent(x, y);
                    for (int z = 0; z < listOfCargos.size(); z++) {
                        Color currentCargo = listOfCargos.get(z);
                        if (currentCargo == Color.RED) {
                            if (!(currentCargoHold instanceof SpecialCargoHold))
                                throw new IllegalArgumentException("Not a Special Cargo Hold!");
                            else if (((SpecialCargoHold) currentCargoHold).getAvaiableQuantity() == 0)
                                throw new IllegalArgumentException("Not enough Space for Red Cargo");
                            else
                                ((SpecialCargoHold) currentCargoHold).addCargo(currentCargo);   //ATTENZIONE: MODIFICA MODELLO
                        } else {
                            if (currentCargoHold instanceof CargoHold && ((CargoHold) currentCargoHold).getAvaiableQuantity() == 0)
                                throw new IllegalArgumentException("Not enough space");
                            else if (currentCargoHold instanceof SpecialCargoHold && ((SpecialCargoHold) currentCargoHold).getAvaiableQuantity() == 0) {
                                throw new IllegalArgumentException("Not enough space");
                            }

                            if (currentCargoHold instanceof CargoHold)
                                ((CargoHold) currentCargoHold).addCargo(currentCargo);
                            else if (currentCargoHold instanceof SpecialCargoHold)
                                ((SpecialCargoHold) currentCargoHold).addCargo(currentCargo);   //ATTENZIONE: MODIFICA MODELLO

                        }

                        }
                    }
                }
            }
        gameController.setCurrentState(new WaitingCardState(gameController));

    }
}
