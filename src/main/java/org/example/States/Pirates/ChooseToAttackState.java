package org.example.States.Pirates;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Pirates;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;

public class ChooseToAttackState extends PiratesState{
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Pirates card;
    private final int currentPlayer;
    private final int lostDays;
    private final int credit;

    public ChooseToAttackState(Game game, Pirates card, int currentPlayer, int lostDays, int credit) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.credit = credit;
        this.lostDays = lostDays;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void pass(Player player) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "fleePirates", () -> {
            game.fireTuiMessage(player.getNickname() + " chose to flee from the pirates - avoiding the fight!");
            game.notifyAllViews("playerAction", player.getNickname(), "fleePirates",
                    player.getNickname() + " fled from the pirates");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "fleePirates");
        support.firePropertyChange("piratesFled", null, player);
    }

    @Override
    public void ready(Player player) {
        if (!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "attackPirates", () -> {
            player.setCredit(player.getCredit() + credit);
            game.stepBack(player, lostDays);

            game.fireTuiMessage(player.getNickname() + " chose to attack the pirates! Gained " + credit +
                    " credit(s), lost " + lostDays + " day(s)");
            game.notifyAllViews("playerAction", player.getNickname(), "attackPirates",
                    player.getNickname() + " attacked pirates: +" + credit + " credits, -" + lostDays + " days");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "attackPirates");
        support.firePropertyChange("piratesAttacked", null, player);
    }

    @Override
    public String stateToString(){
        return "Choose To Attack Pirates";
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
            snapshot.setCredit(getCredit());

            long endTime = System.currentTimeMillis();
        } catch (Exception e) {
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

    public int getLostDays() {
        return lostDays;
    }

    public int getCredit() {
        return credit;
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
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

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
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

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
