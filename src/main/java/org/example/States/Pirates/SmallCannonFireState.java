package org.example.States.Pirates;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Random;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.Direction.BACK;
import static org.example.EnumerationType.Direction.FRONT;
import static org.example.EnumerationType.Direction.LEFT;
import static org.example.EnumerationType.Direction.RIGHT;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;

public class SmallCannonFireState extends PiratesState{
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Pirates card;
    private final int currentPlayer;
    private final CannonFire cannonFire;
    private List<List<Point>> shipPart;
    private boolean chooseShipPart = false;
    private int lostDays;

    public SmallCannonFireState(Game game, Pirates card, int currentPlayer, CannonFire cannonFire) {
        super(game);
        this.game = game;
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.cannonFire = cannonFire;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void throwDices(Player player){
        if(!card.checkPlayerCannon(player)) {
            throw new IllegalStateException("Not your turn!");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }

        game.processPlayerAction(player.getNickname(), "throwDices", () -> {
            if(card.getDices() == 0) {
                Random rand = new Random();
                card.setDices(rand.nextInt(6) + 1);
                game.fireTuiMessage(player.getNickname() + " rolled: " + card.getDices() + " for small cannon fire");
            }
            game.notifyAllViews("playerAction", player.getNickname(), "throwDices", "Dice thrown: " + card.getDices());
        });
        game.forceSnapshotUpdate(player.getNickname(), "throwDices");
        support.firePropertyChange(null, null, null);
    }

    @Override
    public void pass(Player player){
        if(!card.checkPlayerCannon(player)) {
            throw new IllegalStateException("Not your time to choose");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }

        game.processPlayerAction(player.getNickname(), "acceptCannonHit", () -> {
            performCannonAttack(player);
            card.nextPlayerCannon();

            game.fireTuiMessage(player.getNickname() + " accepted the cannon hit!");
            game.notifyAllViews("playerAction", player.getNickname(), "acceptCannonHit", "Cannon hit accepted");
        });

        game.forceSnapshotUpdate(player.getNickname(), "acceptCannonHit");
        support.firePropertyChange(null, null, null);
    }


    @Override
    public void activate(Player player, BatteryComponent battery) {
        if(!card.checkPlayerCannon(player)) {
            throw new IllegalStateException("Not your time to choose");
        }
        if(battery.getAvailability() == 0) {
            throw new IllegalArgumentException("Wrong BatteryComponent");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        boolean hasShield = false;
        List<MutablePair<Component, Point>> listShield = player.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            if (shield.getDir1() == cannonFire.getDirection().getDirection() || shield.getDir2() == cannonFire.getDirection().getDirection()) {
                hasShield = true;
            }
        }
        if (!hasShield) {
            throw new IllegalArgumentException(player.getNickname() + "You don't have a shield in the right direction");
        }

        game.processPlayerAction(player.getNickname(), "activateShield", () -> {
            battery.removeBattery();
            card.nextPlayerCannon();

            game.fireTuiMessage(player.getNickname() + " activated shield to deflect the cannon fire!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateShield",
                    "Shield activated - cannon fire deflected");
        });

        game.forceSnapshotUpdate(player.getNickname(), "activateShield");
        support.firePropertyChange("shieldActivated", null, new Object[]{player, battery});
    }

    @Override
    public void choosePartShip(Player player, int choice) {
        if (!chooseShipPart) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }
        if (choice < 0 || choice > shipPart.size()) {
            throw new IllegalArgumentException("index of the choice invalid");
        }
        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(shipPart.get(choice));
            chooseShipPart = false;

            game.fireTuiMessage(player.getNickname() + " chose ship part " + choice + " successfully!");
            game.notifyAllViews("playerAction", player.getNickname(), "choosePartShip",
                    "Ship part " + choice + " chosen");
        });

        game.forceSnapshotUpdate(player.getNickname(), "choosePartShip");
        support.firePropertyChange("shipPartChosen", null, new Object[]{player, choice});
    }

    @Override
    public String stateToString(){
        return "Small Cannon Fire";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setPiratesCard(cardData);
            }

            snapshot.setLostDays(getLostDays());
            long endTime = System.currentTimeMillis();
            System.out.println("SERVER: SmallCannonFireState snapshot populated in " + (endTime - startTime) + "ms");

        } catch (Exception e) {
            System.err.println("Errore nel popolare SmallCannonFireState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void handleComponentDestruction(Player player, int line, int column) {
        shipPart = player.getShip().loseComponent(line, column);
        if (shipPart != null) {
            chooseShipPart = true;
            game.fireTuiMessage(player.getNickname() + " - Component destroyed at (" + line + "," + column +
                    ")! Choose a ship part to keep!");
        } else {
            game.fireTuiMessage(player.getNickname() + " - Component at (" + line + "," + column +
                    ") was destroyed!");
        }
    }

    private boolean isValidComponent(Player player, int line, int column) {
        int componentId = player.getShip().getComponent(line, column).getId();
        return componentId != -1 && componentId != -2;
    }

    private void performCannonAttack(Player player) {
        int column, line;
        boolean componentHit = false;

        switch (cannonFire.getDirection()) {
            case FRONT:
                column = card.getDices();
                for (line = 0; line < 11 && !isValidComponent(player, line, column); line++);
                if (line != 11) {
                    componentHit = true;
                    handleComponentDestruction(player, line, column);
                }
                break;

            case RIGHT:
                line = card.getDices();
                for (column = 10; column > -1 && !isValidComponent(player, line, column); column--);
                if (column != -1) {
                    componentHit = true;
                    handleComponentDestruction(player, line, column);
                }
                break;

            case LEFT:
                line = card.getDices();
                for (column = 0; column < 11 && !isValidComponent(player, line, column); column++);
                if (column != 11) {
                    componentHit = true;
                    handleComponentDestruction(player, line, column);
                }
                break;

            case BACK:
                column = card.getDices();
                for (line = 10; line > -1 && !isValidComponent(player, line, column); line--);
                if (line != -1) {
                    componentHit = true;
                    handleComponentDestruction(player, line, column);
                }
                break;
        }

        if (!componentHit) {
            game.fireTuiMessage("Small cannon fire missed! No component hit at position " + card.getDices() +
                    " from " + cannonFire.getDirection());
        }
    }

    public Pirates getCard() {
        return card;
    }

    public CannonFire getCannonFire() {
        return cannonFire;
    }

    public boolean isChooseShipPart() {
        return chooseShipPart;
    }

    public List<List<Point>> getShipPart() {
        return shipPart;
    }

    public Player getCurrentPlayer() {
        return game.getRanking().get(currentPlayer).getKey();
    }

    public boolean isPlayerTurn(Player player) {
        return card.checkPlayerCannon(player);
    }

    public int getCurrentDiceValue() {
        return card.getDices();
    }

    public boolean hasShieldInDirection(Player player) {
        List<MutablePair<Component, Point>> listShield = player.getShip().getComponentType(Shield.class);
        for (MutablePair<Component, Point> pair : listShield) {
            Shield shield = (Shield) pair.getKey();
            if (shield.getDir1() == cannonFire.getDirection().getDirection() ||
                    shield.getDir2() == cannonFire.getDirection().getDirection()) {
                return true;
            }
        }
        return false;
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
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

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
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void ready(Player player) {throw new IllegalStateException("Wrong State");}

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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    public int getLostDays() { return lostDays; }
}
