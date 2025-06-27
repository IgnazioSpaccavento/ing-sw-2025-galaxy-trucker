package org.example.States.CombatZone.ZoneTwo;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

public class ChooseAstronautState extends CombatZoneState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Player playerWeak;
    private Integer astronautRemoved;
    private final HashMap<Cabine, Integer> tempAstronauts;

    public ChooseAstronautState(Game game, CombatZone card) {
        super(game, card);
        playerWeak = card.getPlayerTwo();
        astronautRemoved = 0;
        tempAstronauts = new HashMap<>();
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public String stateToString(){
        return "Choose Astronaut";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        try {
            snapshot.setTimestamp(System.currentTimeMillis());

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
            }

            if (playerWeak != null) {
                snapshot.setAstronautWeakPlayer(playerWeak.getNickname());
            }

            if (card != null) {
                snapshot.setAstronautsToRemove(card.getNumZoneTwo());
            }

            snapshot.setAstronautsRemoved(astronautRemoved);

            Map<String, Map<String, Integer>> tempSelectionsForClient = new HashMap<>();
            Map<String, Integer> playerSelections = new HashMap<>();
            
            if (playerWeak != null && playerWeak.getShip() != null) {
                List<MutablePair<Component, Point>> cabins =
                    playerWeak.getShip().getComponentType(org.example.Components.Cabine.class);
                
                for (Map.Entry<Cabine, Integer> entry : tempAstronauts.entrySet()) {
                    Cabine cabin = entry.getKey();
                    Integer selections = entry.getValue();

                    String coordinates = null;
                    for (MutablePair<Component, Point> pair : cabins) {
                        if (pair.getKey() == cabin) {
                            Point position = pair.getValue();
                            coordinates = position.x + "," + position.y;
                            break;
                        }
                    }
                    
                    if (coordinates != null) {
                        playerSelections.put(coordinates, selections);
                    } else {
                        String cabinKey = cabin.getClass().getSimpleName() + "@" + System.identityHashCode(cabin);
                        playerSelections.put(cabinKey, selections);
                    }
                }
            }
            
            tempSelectionsForClient.put(playerWeak != null ? playerWeak.getNickname() : "unknown", playerSelections);
            snapshot.setTempAstronautSelections(tempSelectionsForClient);

            boolean canFinish = astronautRemoved != null && card != null && 
                               astronautRemoved.equals(card.getNumZoneTwo());
            snapshot.setCanFinishAstronautRemoval(canFinish);

        } catch (Exception e) {
            System.err.println("Error populating ChooseAstronautState snapshot: " + e.getMessage());
        }
    }

    @Override
    public void ready(Player player) {
        if(!playerWeak.equals(player)) {
            throw new IllegalArgumentException(player.getNickname() + " hasn't landed.");
        }
        if(!astronautRemoved.equals(card.getNumZoneTwo())) {
            throw new IllegalStateException(player.getNickname() + " hasn't removed enough astronauts.");
        }

        game.processPlayerAction(player.getNickname(), "finishAstronautRemoval", () -> {
            for(Cabine c : tempAstronauts.keySet()) {
                c.removeAstronaut(tempAstronauts.get(c));
            }

            game.fireTuiMessage(player.getNickname() + " finished removing " + astronautRemoved + " astronaut(s) as zone 2 penalty!");
            game.notifyAllViews("playerAction", player.getNickname(), "finishAstronautRemoval",
                    player.getNickname() + " completed astronaut removal penalty");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "finishAstronautRemoval");
        support.firePropertyChange("astronautRemovalFinished", null, player);

    }

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        if(!playerWeak.equals(player)) {
            throw new IllegalArgumentException(player.getNickname() + " hasn't penalties.");
        }

        game.processPlayerAction(player.getNickname(), "selectAstronaut", () -> {
            if (!tempAstronauts.containsKey(cabine)) {
                tempAstronauts.put(cabine, 0);
            }

            if(cabine.getNumAstronauts() == tempAstronauts.get(cabine)) {
                astronautRemoved -= tempAstronauts.get(cabine);
                tempAstronauts.put(cabine, 0);
                game.fireTuiMessage(player.getNickname() + " deselected all astronauts from this cabin");
            } else {
                astronautRemoved++;
                tempAstronauts.put(cabine, tempAstronauts.get(cabine) + 1);
                game.fireTuiMessage(player.getNickname() + " selected astronaut for removal from cabin");
            }

            game.notifyAllViews("playerAction", player.getNickname(), "selectAstronaut",
                    player.getNickname() + " selected astronaut for removal");
        });

        game.forceSnapshotUpdate(player.getNickname(), "selectAstronaut");
        support.firePropertyChange("astronautSelected", cabine, tempAstronauts.get(cabine));
    }

    public Player getPlayerWeak() {
        return playerWeak;
    }

    public boolean isPlayerTurn(Player player) {
        return playerWeak.equals(player);
    }

    public int getAstronautsToRemove() {
        return card.getNumZoneTwo();
    }

    public int getAstronautsRemoved() {
        return astronautRemoved;
    }

    public HashMap<Cabine, Integer> getTempAstronauts() {
        return new HashMap<>(tempAstronauts);
    }

    public int getAstronautsSelectedFromCabin(Cabine cabin) {
        return tempAstronauts.getOrDefault(cabin, 0);
    }

    public boolean canFinish() {
        return astronautRemoved.equals(card.getNumZoneTwo());
    }

    public int getRemainingAstronautsToSelect() {
        return card.getNumZoneTwo() - astronautRemoved;
    }

    public CombatZone getCard() {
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
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}


    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void shiftClockWise90(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwDices(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }


}
