package org.example.States;

import org.example.AdventureCard.*;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;

import java.awt.*;
import java.util.List;

public class WaitingCardState extends GameState {

    public WaitingCardState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processAbandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved) {
        // Verifica che la carta corrente sia del tipo corretto
        if (gameController.getCurrentCard() instanceof AbandonedShip) {
            gameController.setCurrentState(new AbandonedShipState(gameController));
            gameController.processAbandonedShip(choices, cabineRemoved);
        } else {
            throw new IllegalStateException("Current card is not AbandonedShip");
        }
    }

    @Override
    public void processAbandonedStation(List<Boolean> choices, List<List<Point>> selectedCabines, List<List<Integer>> removedAstronautFromCabine, List<List<Point>> selectedCargoHoldComponent, List<List<List<Color>>> cargoForEachHold) {
        if (gameController.getCurrentCard() instanceof AbandonedStation) {
            gameController.setCurrentState(new AbandonedStationState(gameController));
            gameController.processAbandonedStation(choices, selectedCabines, removedAstronautFromCabine, selectedCargoHoldComponent, cargoForEachHold);
        } else {
            throw new IllegalStateException("Current card is not AbandonedStation");
        }
    }

    @Override
    public void processCombatZoneOne(List<Integer> crew, int playerMinCrew) {
        if (gameController.getCurrentCard() instanceof CombatZone) {
            gameController.setCurrentState(new CombatZoneState(gameController));
            gameController.processCombatZoneOne(crew, playerMinCrew);
        } else {
            throw new IllegalStateException("Current card is not CombatZone");
        }
    }

    @Override
    public void processEpidemic(List<MutablePair<Player, List<Point>>> hitCabin) {
        if (gameController.getCurrentCard() instanceof Epidemic) {
            gameController.setCurrentState(new EpidemicState(gameController));
            gameController.processEpidemic(hitCabin);
        } else {
            throw new IllegalStateException("Current card is not Epidemic");
        }
    }

    @Override
    public void processOpenSpace(List<MutablePair<Player, List<Point>>> selectedEngines, List<MutablePair<Player, List<MutablePair<Point, Integer>>>> selectedBatteryComponent, List<Integer> usedBatteries, List<List<MutablePair<Point, Integer>>> batteryExtracted) {
        if (gameController.getCurrentCard() instanceof OpenSpace) {
            gameController.setCurrentState(new OpenSpaceState(gameController));
            gameController.processOpenSpace(selectedEngines, selectedBatteryComponent, usedBatteries, batteryExtracted);
        } else {
            throw new IllegalStateException("Current card is not Epidemic");
        }
    }

    @Override
    public List<Player> processPirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices) {
        if (gameController.getCurrentCard() instanceof Pirates) {
            gameController.setCurrentState(new PiratesState(gameController));
            gameController.processPirates(cannons, choices);
        } else {
            throw new IllegalStateException("Current card is not Pirates");
        }
        return gameController.processPirates(cannons, choices);
    }

    @Override
    public void processPlanets(List<MutablePair<Integer, Integer>> choices, List<List<MutablePair<Point, List<Color>>>> cargoHold) {
        if (gameController.getCurrentCard() instanceof Planets) {
            gameController.setCurrentState(new PlanetsState(gameController));
            gameController.processPlanets(choices, cargoHold);
        } else {
            throw new IllegalStateException("Current card is not Planets");
        }
    }

    @Override
    public void processSabotage(List<Integer> crew, int indexOfPlayer, List<Point> attempts) {
        if (gameController.getCurrentCard() instanceof Sabotage) {
            gameController.setCurrentState(new SabotageState(gameController));
            gameController.processSabotage(crew, indexOfPlayer, attempts);
        } else {
            throw new IllegalStateException("Current card is not Sabotage");
        }
    }

    @Override
    public void processSmugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<List<MutablePair<Point, Integer>>> batteriesCargo, List<Boolean> choices) {
        if (gameController.getCurrentCard() instanceof Smugglers) {
            gameController.setCurrentState(new SmugglersState(gameController));
            gameController.processSmugglers(cannons, cargo, batteriesCargo, choices);
        } else {
            throw new IllegalStateException("Current card is not Smugglers");
        }
    }

    @Override
    public void processSlavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices) {
        if (gameController.getCurrentCard() instanceof Slavers) {
            gameController.setCurrentState(new SlaversState(gameController));
            gameController.processSlavers(cannons, astronauts, choices);
        } else {
            throw new IllegalStateException("Current card is not Slavers");
        }
    }

    @Override
    public void processStarDust(List<MutablePair<Player, Integer>> exposedConnectors) {
        if (gameController.getCurrentCard() instanceof StarDust) {
            gameController.setCurrentState(new StarDustState(gameController));
            gameController.processStarDust(exposedConnectors);
        } else {
            throw new IllegalStateException("Current card is not Stardust");
        }
    }

    //@Override
    public void processCanonFire(List<CannonFire> cannonFires, List<Integer> dices, List<List<List<Point>>> lostComponents, List<List<MutablePair<Point, Point>>> shieldUsed, List<Player> players) {
        //non so come farlo
    }
}