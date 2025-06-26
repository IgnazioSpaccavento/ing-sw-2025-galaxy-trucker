package org.example.States.Smugglers;

import java.awt.Color;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.Smugglers;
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

public class ChooseToAttackState extends SmugglersState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Smugglers card;
    private final int currentPlayer;

    public ChooseToAttackState(Game game, Smugglers card, int currentPlayer) {
        super(game);
        this.card = card;
        this.currentPlayer = currentPlayer;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public void pass(Player player) {
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "fleeFromSmugglers", () -> {
            game.fireTuiMessage(player.getNickname() + " has decided to flee from the smugglers!");
            game.notifyAllViews("playerAction", player.getNickname(), "fleeFromSmugglers",
                    player.getNickname() + " fled from the smugglers");
        });
        game.forceSnapshotUpdate(player.getNickname(), "fleeFromSmugglers");

        card.endCard();
        support.firePropertyChange("playerPass", null, player);
    }

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] ChooseToAttackState.ready called for " + player.getNickname());
        if(!allowedToChoose(player, currentPlayer))
            throw new IllegalStateException("Not your turn!");

        game.processPlayerAction(player.getNickname(), "attackSmugglers", () -> {
            card.setFinishChoose(1);

            game.fireTuiMessage(player.getNickname() + " has decided to attack the smugglers!");
            game.notifyAllViews("playerAction", player.getNickname(), "attackSmugglers",
                    player.getNickname() + " chose to attack the smugglers");
        });
        game.forceSnapshotUpdate(player.getNickname(), "attackSmugglers");

        System.out.println("[SERVER] Calling card.nextState() in ChooseToAttackState");
        card.nextState();
        System.out.println("[SERVER] card.nextState() called, new state: " + game.getCurrState().stateToString());

        support.firePropertyChange("ready", null, player);
    }

    @Override
    public String stateToString(){
        return "Choose To Attack Smugglers";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        snapshot.setStateName(stateToString());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);
            snapshot.setLevel(game.getLevel());
            System.out.println("[SERVER] Populating ChooseToAttackState snapshot, game level: " + game.getLevel());
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setSmugglersCard(cardData);
                snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            }
            
            Player currentPlayerObj = getCurrentPlayerObject();
            if (currentPlayerObj != null) {
                snapshot.setCurrentPlayer(currentPlayerObj);
            }
            snapshot.setCurrentPlayerIndex(currentPlayer);
            snapshot.setRanking(game.getRanking());

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
            
            System.out.println("SERVER: ChooseToAttackState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare ChooseToAttackState snapshot: " + e.getMessage());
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

    public Smugglers getCard() {
        return card;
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
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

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
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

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
