package org.example.States;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.DataStructures.MutablePair;
import org.example.GameController;
import org.example.GameState;

import java.awt.Point;
import java.awt.Color;
import java.util.List;

public class CombatZoneState extends GameState {

    public CombatZoneState(GameController gameController) {
        super(gameController);
    }

    @Override
    public void processCombatZoneOne(List<Integer> crew, int playerMinCrew) {
        AdventureCard card = (CombatZone) gameController.getCurrentCard();

        gameController.checkCrewComponent(crew);
        if (!gameController.checkShipMinCrew(playerMinCrew)) {
            throw new IllegalStateException(gameController.getRanking().get(playerMinCrew).getKey().getNickname() +
                    "is not the player with the minimum number of astronauts");
        }

        ((CombatZone) card).playCard(gameController.getRanking(), playerMinCrew);

        gameController.setCurrentState(new WaitingCardState(gameController));
    }

    @Override
    public void processCombatZoneOneWithCannons(int playerMinCannonPower, List<List<Point>> cannons, List<List<MutablePair<Point, Integer>>> batteries) {
        CombatZone card = (CombatZone) gameController.getCurrentCard();

        gameController.checkMinCannonStrength(playerMinCannonPower, cannons, batteries);

        card.playCard(gameController.getRanking(), playerMinCannonPower, batteries);

        gameController.setCurrentState(new WaitingCardState(gameController));
    }

    @Override
    public void processCombatZoneTwoWithAstronaut(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, Integer>> astronauts) {
        CombatZone card = (CombatZone) gameController.getCurrentCard();

        gameController.checkMinEngineStrength(playerMinEnginePower, engine, batteries);

        if (gameController.checkAstronaut(playerMinEnginePower, astronauts)) {
            card.playCardAstronaut(gameController.getRanking(), playerMinEnginePower, batteries, astronauts);
        }

        gameController.setCurrentState(new WaitingCardState(gameController));
    }

    @Override
    public void processCombatZoneTwoWithCargo(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, List<Color>>> cargo) {
        CombatZone card = (CombatZone) gameController.getCurrentCard();

        gameController.checkMinEngineStrength(playerMinEnginePower, engine, batteries);

        gameController.checkRemovedCargo(playerMinEnginePower, cargo);
        gameController.checkMostValueCargo(playerMinEnginePower, cargo, card.getNumLostZone1());

        card.playCardCargo(gameController.getRanking(), playerMinEnginePower, batteries, cargo);

        gameController.setCurrentState(new WaitingCardState(gameController));
    }

}