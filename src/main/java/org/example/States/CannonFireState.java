package org.example.States;

import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.Direction;
import org.example.GameController;
import org.example.GameState;
import org.example.Player;


import java.awt.*;
import java.util.List;

import static org.example.EnumerationType.ConnectionType.*;
import static org.example.EnumerationType.Dimension.*;
import static org.example.EnumerationType.Direction.*;

public class CannonFireState extends GameState {

    public CannonFireState(GameController gameController) {
        super(gameController);
    }

    public void processCanonFire (List<CannonFire> cannonFires, List<Integer> dices, List<List<List<Point>>> lostComponents, List<List<MutablePair<Point, Point>>> shieldUsed, List<Player> players) {
        for (int i = 0; i < cannonFires.size(); i++) {
            for (int j = 0; j < players.size(); j++) {
                //se ha attivato lo scudo controllo se l'ha fatto bene
                if (shieldUsed.get(i).get(j).getKey().x != -1) {  //se in un turno non si usa lo scudo, prima coordinata = -1
                    Component component1 = players.get(j).getShip().getComponent(shieldUsed.get(i).get(j).getKey().x, shieldUsed.get(i).get(j).getKey().y);
                    Component component2 = players.get(j).getShip().getComponent(shieldUsed.get(i).get(j).getValue().x, shieldUsed.get(i).get(j).getValue().y);
                    Direction direction = cannonFires.get(i).getDirection();
                    if (component1 instanceof Shield) {
                        if (cannonFires.get(i).getDimension().equals(BIG)) {
                            throw new IllegalArgumentException("Shield activated for nothing");
                        }
                        if (direction.equals(FRONT) && !component1.getFront().equals(FUNCTION)) {
                            throw new IllegalArgumentException("Wrong side");
                        }
                        if (direction.equals(BACK) && !component1.getBack().equals(FUNCTION)) {
                            throw new IllegalArgumentException("Wrong side");
                        }
                        if (direction.equals(LEFT) && !component1.getLeft().equals(FUNCTION)) {
                            throw new IllegalArgumentException("Wrong side");
                        }
                        if (direction.equals(RIGHT) && !component1.getRight().equals(FUNCTION)) {
                            throw new IllegalArgumentException("Wrong side");
                        }
                    } else {
                        throw new IllegalArgumentException("Component is not a shield");
                    }
                    if (component2 instanceof BatteryComponent battery) {
                        if (battery.getAvailability() == 0) {
                            throw new IllegalArgumentException("Not enough batteries in that battery component");
                        }
                    } else {
                        throw new IllegalArgumentException("Component is not a battery");
                    }
                }

                if (cannonFires.get(i).getDirection().equals(FRONT)) {
                    int column = dices.get(i), line;
                    for (line = 0; line < 11 && (players.get(j).getShip().getComponent(line, column) instanceof Empty || players.get(j).getShip().getComponent(line, column) instanceof NotPlaceble); line++)
                        ;
                    if (line == 11) {  //cannonata manca la nave
                        if (shieldUsed.get(i).get(j).getKey().x != -1) {
                            throw new IllegalArgumentException("Shield activated for nothing");
                        }
                        if (!lostComponents.get(i).get(j).isEmpty()) {
                            throw new IllegalArgumentException("Component lost for nothing");
                        }
                    }
                    if (line < 11) {  //cannonata colpisce la nave
                        Point attacked_component = new Point(line, column);
                        if (cannonFires.get(i).getDimension().equals(BIG) || (cannonFires.get(i).getDimension().equals(SMALL) && shieldUsed.get(i).get(j).getKey().x == -1)) { //se è grande o se non attiva scudo
                            if (!lostComponents.get(i).get(j).contains(attacked_component)) {
                                throw new IllegalArgumentException("Wrong lost component");
                            }
                            //rimuovi componente (da fare)
                            List<Point> realLostComponents = gameController.checkLostComponents(players.get(j).getShip());
                            realLostComponents.add(attacked_component);
                            if (!lostComponents.get(i).get(j).containsAll(realLostComponents)) {
                                throw new IllegalArgumentException("Missing lost component");
                            }
                            if (!realLostComponents.containsAll(lostComponents.get(i).get(j))) {
                                throw new IllegalArgumentException("Component lost for nothing");
                            }
                            //rimuovi altri componenti (da fare)

                        } else if (cannonFires.get(i).getDimension().equals(SMALL)) { //forse la cond non serve neanche
                            if (!lostComponents.get(i).get(j).isEmpty()) {
                                throw new IllegalArgumentException("Component lost for nothing");
                            }
                        }
                    }
                }

                if (cannonFires.get(i).getDirection().equals(BACK)) {
                    int column = dices.get(i), line;
                    for (line = 10; line >= 0 && (players.get(j).getShip().getComponent(line, column) instanceof Empty || players.get(j).getShip().getComponent(line, column) instanceof NotPlaceble); line--)
                        ;
                    if (line == -1) {  //cannonata manca la nave
                        if (shieldUsed.get(i).get(j).getKey().x != -1) {
                            throw new IllegalArgumentException("Shield activated for nothing");
                        }
                        if (!lostComponents.get(i).get(j).isEmpty()) {
                            throw new IllegalArgumentException("Component lost for nothing");
                        }
                    }
                    if (line >= 0) {  //cannonata colpisce la nave
                        Point attacked_component = new Point(line, column);
                        if (cannonFires.get(i).getDimension().equals(BIG) || (cannonFires.get(i).getDimension().equals(SMALL) && shieldUsed.get(i).get(j).getKey().x == -1)) { //se è grande o se non attiva scudo
                            if (!lostComponents.get(i).get(j).contains(attacked_component)) {
                                throw new IllegalArgumentException("Wrong lost component");
                            }
                            //rimuovi componente (da fare)
                            List<Point> realLostComponents = gameController.checkLostComponents(players.get(j).getShip());
                            realLostComponents.add(attacked_component);
                            if (!lostComponents.get(i).get(j).containsAll(realLostComponents)) {
                                throw new IllegalArgumentException("Missing lost component");
                            }
                            if (!realLostComponents.containsAll(lostComponents.get(i).get(j))) {
                                throw new IllegalArgumentException("Component lost for nothing");
                            }
                            //rimuovi altri componenti (da fare)

                        } else if (cannonFires.get(i).getDimension().equals(SMALL)) { //forse la cond non serve neanche
                            if (!lostComponents.get(i).get(j).isEmpty()) {
                                throw new IllegalArgumentException("Component lost for nothing");
                            }
                        }
                    }
                }

                if (cannonFires.get(i).getDirection().equals(LEFT)) {
                    int line = dices.get(i), column;
                    for (column = 0; column < 12 && (players.get(j).getShip().getComponent(line, column) instanceof Empty || players.get(j).getShip().getComponent(line, column) instanceof NotPlaceble); column--)
                        ;
                    if (column == 12) {  //cannonata manca la nave
                        if (shieldUsed.get(i).get(j).getKey().x != -1) {
                            throw new IllegalArgumentException("Shield activated for nothing");
                        }
                        if (!lostComponents.get(i).get(j).isEmpty()) {
                            throw new IllegalArgumentException("Component lost for nothing");
                        }
                    }
                    if (column < 12) {  //cannonata colpisce la nave
                        Point attacked_component = new Point(line, column);
                        if (cannonFires.get(i).getDimension().equals(BIG) || (cannonFires.get(i).getDimension().equals(SMALL) && shieldUsed.get(i).get(j).getKey().x == -1)) { //se è grande o se non attiva scudo
                            if (!lostComponents.get(i).get(j).contains(attacked_component)) {
                                throw new IllegalArgumentException("Wrong lost component");
                            }
                            //rimuovi componente (da fare)
                            List<Point> realLostComponents = gameController.checkLostComponents(players.get(j).getShip());
                            realLostComponents.add(attacked_component);
                            if (!lostComponents.get(i).get(j).containsAll(realLostComponents)) {
                                throw new IllegalArgumentException("Missing lost component");
                            }
                            if (!realLostComponents.containsAll(lostComponents.get(i).get(j))) {
                                throw new IllegalArgumentException("Component lost for nothing");
                            }
                            //rimuovi altri componenti (da fare)
                        } else if (cannonFires.get(i).getDimension().equals(SMALL)) { //forse la cond non serve neanche
                            if (!lostComponents.get(i).get(j).isEmpty()) {
                                throw new IllegalArgumentException("Component lost for nothing");
                            }
                        }
                    }
                }

                if (cannonFires.get(i).getDirection().equals(RIGHT)) {
                    int line = dices.get(i), column;
                    for (column = 11; column >= 0 && (players.get(j).getShip().getComponent(line, column) instanceof Empty || players.get(j).getShip().getComponent(line, column) instanceof NotPlaceble); column--)
                        ;
                    if (column == -1) {  //cannonata manca la nave
                        if (shieldUsed.get(i).get(j).getKey().x != -1) {
                            throw new IllegalArgumentException("Shield activated for nothing");
                        }
                        if (!lostComponents.get(i).get(j).isEmpty()) {
                            throw new IllegalArgumentException("Component lost for nothing");
                        }
                    }
                    if (column >= 0) {  //cannonata colpisce la nave
                        Point attacked_component = new Point(line, column);
                        if (cannonFires.get(i).getDimension().equals(BIG) || (cannonFires.get(i).getDimension().equals(SMALL) && shieldUsed.get(i).get(j).getKey().x == -1)) { //se è grande o se non attiva scudo
                            if (!lostComponents.get(i).get(j).contains(attacked_component)) {
                                throw new IllegalArgumentException("Wrong lost component");
                            }
                            //rimuovi componente (da fare)
                            List<Point> realLostComponents = gameController.checkLostComponents(players.get(j).getShip());
                            realLostComponents.add(attacked_component);
                            if (!lostComponents.get(i).get(j).containsAll(realLostComponents)) {
                                throw new IllegalArgumentException("Missing lost component");
                            }
                            if (!realLostComponents.containsAll(lostComponents.get(i).get(j))) {
                                throw new IllegalArgumentException("Component lost for nothing");
                            }
                            //rimuovi altri componenti (da fare)
                        } else if (cannonFires.get(i).getDimension().equals(SMALL)) { //forse la cond non serve neanche
                            if (!lostComponents.get(i).get(j).isEmpty()) {
                                throw new IllegalArgumentException("Component lost for nothing");
                            }
                        }
                    }
                }
            }
        }
        gameController.setCurrentState(new WaitingCardState(gameController));
    }
}
