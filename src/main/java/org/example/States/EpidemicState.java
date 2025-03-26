package org.example.States;

import org.example.AdventureCard.Epidemic;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.GameState;
import org.example.Player;

import static org.example.EnumerationType.ConnectionType.*;


import java.awt.*;
import java.util.List;

public class EpidemicState extends GameState {
    Game game;

    public EpidemicState(Game game) {
        this.game = game;
    }

    @Override
    public void declareCabines(List<Cabine> hitCabin){

    }

    @Override
    public void declareCannonPower(List<Point> cannon){
        System.out.println("non puoi");
    }

    @Override
    public void processEpidemic(List<MutablePair<Player, List<Point>>> hitCabin) {
        Epidemic card = (Epidemic) gameController.getCurrentCard();
        for (int i = 0; i < hitCabin.size(); i++) {
            Player player = hitCabin.get(i).getKey();
            for (Point p : hitCabin.get(i).getValue()) {
                boolean found = false;
                Component component = player.getShip().getComponent(p.x, p.y);

                Cabine cabine = (Cabine) component;
                if (cabine.getNumAstronauts() == 0 && !cabine.hasPurpleAlien() && !cabine.hasBrownAlien()) {
                    throw new IllegalStateException("You have selected a cabine without astronauts or aliens");
                }
                if (player.getShip().getComponent(p.x, p.y + 1) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x, p.y + 1);
                    if (cabine2.getLeft().equals(SMOOTH)) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x, p.y - 1) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x, p.y - 1);
                    if (cabine2.getRight().equals(SMOOTH)) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x + 1, p.y) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x + 1, p.y);
                    if (cabine2.getFront().equals(SMOOTH)) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x - 1, p.y) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x - 1, p.y);
                    if (cabine2.getBack().equals(SMOOTH)) {
                        found = true;
                    }
                }
                if (!found) {
                    throw new IllegalStateException("You have selected a cabine that doesn't have other cabines around");
                }

            }
        }
        card.playCard(hitCabin);
        gameController.setCurrentState(new WaitingCardState(gameController));
    }
}
