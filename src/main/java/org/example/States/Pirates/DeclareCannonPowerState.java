package org.example.States.Pirates;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;

public class DeclareCannonPowerState extends PiratesState{
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Pirates card;
    private double cannonPower;
    private final int cannonPowerEnemy;
    private final int currentPlayer;
    private final List<MutablePair<BatteryComponent, Integer>> batteries = new ArrayList<>();
    private final List<DoubleCannon> cannons = new ArrayList<>();

    public DeclareCannonPowerState(Game game, Pirates card, int currentPlayer, int cannonPowerEnemy) {
        super(game);
        this.card = card;
        this.cannonPowerEnemy = cannonPowerEnemy;
        this.currentPlayer = currentPlayer;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent battery) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        if (battery.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + ", you didn't select a correct batteryComponent");
        }

        boolean flag = false;
        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for (MutablePair<Component, Point> p : playerBattery) {
            BatteryComponent b = (BatteryComponent) p.getKey();
            if (b.equals(battery)) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        game.processPlayerAction(player.getNickname(), "chooseBattery", () -> {
            boolean found = false;
            for (MutablePair<BatteryComponent, Integer> b : batteries) {
                if (b.getKey().equals(battery)) {
                    if (b.getValue() == b.getKey().getAvailability()) {
                        b.setValue(0);
                    } else {
                        b.setValue(b.getValue() + 1);
                    }
                    found = true;
                    break;
                }
            }
            if (!found) {
                batteries.add(new MutablePair<>(battery, 1));
            }

            game.fireTuiMessage(player.getNickname() + " selected battery for cannon power against pirates");
            game.notifyAllViews("playerAction", player.getNickname(), "chooseBattery", "Battery selection updated");
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseBattery");
        support.firePropertyChange("batteryChosen", null, battery);

    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        boolean flag = false;
        List<MutablePair<Component, Point>> playerCannon = player.getShip().getComponentType(DoubleCannon.class);
        for (MutablePair<Component, Point> p : playerCannon) {
            DoubleCannon c = (DoubleCannon) p.getKey();
            if (c.equals(cannonComponent)) {
                flag = true;
                break;
            }
        }
        if (!flag) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this cannon");
        }

        game.processPlayerAction(player.getNickname(), "declareDoubleCannon", () -> {
            boolean found = false;
            for (DoubleCannon d : cannons) {
                if (cannonComponent.equals(d)) {
                    found = true;
                    if (cannonComponent.getFront() == ConnectionType.FUNCTION) {
                        cannonPower -= 2;
                    } else {
                        cannonPower--;
                    }
                    cannons.remove(d);
                    break;
                }
            }
            if (!found) {
                if (cannonComponent.getFront() == ConnectionType.FUNCTION) {
                    cannonPower += 2;
                } else {
                    cannonPower++;
                }
                cannons.add(cannonComponent);
            }

            game.fireTuiMessage(player.getNickname() + " declared double cannon for battle against pirates");
            game.notifyAllViews("playerAction", player.getNickname(), "declareDoubleCannon", "Cannon selection updated");
        });

        game.forceSnapshotUpdate(player.getNickname(), "declareDoubleCannon");
        support.firePropertyChange("cannonDeclared", null, cannonComponent);
    }

    @Override
    public void ready(Player player) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        int numBatteries = 0;
        for (MutablePair<BatteryComponent, Integer> b : batteries) {
            numBatteries += b.getValue();
        }
        if (numBatteries != cannons.size()) {
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double cannons");
        }

        game.processPlayerAction(player.getNickname(), "confirmCannonPower", () -> {
            for (MutablePair<BatteryComponent, Integer> b : batteries) {
                b.getKey().setAvailable(b.getKey().getAvailability() - b.getValue());
            }

            cannonPower += player.getShip().getSingleCannonStrength();
            if (cannonPower > 0) {
                cannonPower += player.getShip().getPurpleAlien();
            }

            if (cannonPower > cannonPowerEnemy) {
                game.fireTuiMessage(player.getNickname() + " defeated the pirates with cannon power " + cannonPower + "!");
                card.nextState();
            } else if (cannonPower < cannonPowerEnemy) {
                game.fireTuiMessage(player.getNickname() + " was defeated by the pirates (power " + cannonPower + " vs " + cannonPowerEnemy + ")");
                card.addDefeatPlayer(player);
                card.nextPlayer();
            } else {
                game.fireTuiMessage("Tie! Next player will decide the battle outcome.");
                card.nextPlayer();
            }

            game.notifyAllViews("playerAction", player.getNickname(), "confirmCannonPower",
                    player.getNickname() + " declared final cannon power: " + cannonPower);
        });

        game.forceSnapshotUpdate(player.getNickname(), "confirmCannonPower");
        support.firePropertyChange("cannonPowerDeclared", null, player);
    }

    @Override
    public String stateToString() {
        return "Declare Cannon Power Pirates";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            // Set the current player as lastActionPlayer
//            Player currentPlayerObj = getCurrentPlayerObject();
//            if (currentPlayerObj != null) {
//                snapshot.setLastActionPlayer(currentPlayerObj.getNickname());
//            }

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                cardData.getCardSpecificData().put("currentCannonPower", this.cannonPower);
                snapshot.setPiratesCard(cardData);
                snapshot.setDefeatedPlayers(card.getDefeatPlayersNicknames());
            }
            snapshot.setCannonPower(cannonPower);
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setRanking(game.getRanking());
            snapshot.setCurrentPlayerIndex(currentPlayer);

            long endTime = System.currentTimeMillis();
            System.out.println("SERVER: DeclareCannonPowerState snapshot populated in " + (endTime - startTime) + "ms");

        } catch (Exception e) {
            System.err.println("Errore nel popolare DeclareCannonPowerState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public int getCurrentPlayer() {
        return currentPlayer;
    }

    public Player getCurrentPlayerObject() {
        if (currentPlayer >= 0 && currentPlayer < game.getRanking().size()) {
            return game.getRanking().get(currentPlayer).getKey();
        }
        return null;
    }

    public boolean isPlayerTurn(Player player) {
        return allowedToChoose(player, currentPlayer);
    }

    public Pirates getCard() {
        return card;
    }

    public int getCannonPowerEnemy() {
        return cannonPowerEnemy;
    }

    public List<MutablePair<BatteryComponent, Integer>> getBatteries() {
        return new ArrayList<>(batteries);
    }

    public List<DoubleCannon> getCannons() {
        return new ArrayList<>(cannons);
    }

    public double getCannonPower() {
        return cannonPower;
    }

    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}


}
