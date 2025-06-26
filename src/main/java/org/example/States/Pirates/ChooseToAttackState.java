package org.example.States.Pirates;

import java.awt.Color;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class ChooseToAttackState extends PiratesState{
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
    }

    @Override
    public String stateToString(){
        return "Choose To Attack Pirates";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setPiratesCard(cardData);
            }
            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());

            snapshot.setLostDays(getLostDays());
            snapshot.setCredit(getCredit());
            
            // Aggiungo i dati del giocatore corrente e ranking
            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setCurrentPlayer(currentPlayerObj);
            }
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setRanking(game.getRanking());

            // Aggiungo i dati di tutti i giocatori per la vista TUI
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.currentTimeMillis();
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
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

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
