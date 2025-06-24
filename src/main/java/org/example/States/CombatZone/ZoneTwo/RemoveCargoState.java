package org.example.States.CombatZone.ZoneTwo;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.HashMap;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

public class RemoveCargoState extends CombatZoneState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private HashMap<Color, Integer> cargoToRemove;
    private final Player playerWeak;
    public HashMap<Color, Integer> cargoRemoved;
    private final HashMap<BatteryComponent, Integer> batteryRemoved;
    private int batteryToRemove;
    public boolean cargoAllRemoved;

    public RemoveCargoState(Game game, CombatZone card) {
        super(game, card);
        setCargoHashMap();
        playerWeak = card.getPlayerTwo();
        cargoAllRemoved = checkIfCargoIsPresent();
        batteryRemoved = new HashMap<>();
        cargoRemoved = new HashMap<>();
        batteryToRemove = card.getNumZoneTwo();
        for(Color c : cargoToRemove.keySet()){
            batteryToRemove -= cargoToRemove.get(c);
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    private boolean checkIfCargoIsPresent() {
        boolean cargoFound = true;
        List<MutablePair<Component, Point>> cargoComponents = playerWeak.getShip().getComponentType(CargoHold.class);
        for(MutablePair<Component, Point> cargoComponent : cargoComponents) {
            CargoHold c = (CargoHold) cargoComponent.getKey();
            if(!c.getCargo().isEmpty()){
                cargoFound = false;
            }
        }
        return cargoFound;
    }

    private void setCargoHashMap() {
        cargoToRemove = new HashMap<>();
        List<Color> cargo = card.getCargoToRemove();
        for (Color c : cargo) {
            cargoToRemove.put(c, cargoToRemove.getOrDefault(c, 0) + 1);
        }
    }

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + " aren't able to add cargo");
        }
        if(!cargoRemoved.containsKey(color)){
            throw new IllegalArgumentException(color + " aren't able to remove this color of cargo");
        }

        game.processPlayerAction(player.getNickname(), "addCargoBack", () -> {
            cargoRemoved.put(color, cargoRemoved.get(color) - 1);
            cargoHold.addCargo(color);
            cargoAllRemoved = false;
            for(BatteryComponent b : batteryRemoved.keySet()){
                b.addBattery(batteryRemoved.get(b));
            }
            batteryRemoved.clear();

            String colorName = getColorName(color);
            game.fireTuiMessage(player.getNickname() + " added " + colorName + " cargo back to cargo hold!");
            game.notifyAllViews("playerAction", player.getNickname(), "addCargoBack",
                    player.getNickname() + " added " + colorName + " cargo back");
        });

        game.forceSnapshotUpdate(player.getNickname(), "addCargoBack");
        support.firePropertyChange("cargoAddedBack", color, cargoHold);
    }

    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + " aren't able to remove cargo");
        }
        if(cargoAllRemoved) {
            throw new IllegalArgumentException(player.getNickname() + ", you have to remove batteries");
        }
        if(!cargoHold.getCargo().contains(color)) {
            throw new IllegalArgumentException(color + " aren't able to remove this color of cargo from this Cargo Hold");
        }

        game.processPlayerAction(player.getNickname(), "removeCargo", () -> {
            cargoRemoved.put(color, cargoRemoved.getOrDefault(color, 0) + 1);
            cargoHold.removeCargo(color);
            cargoAllRemoved = checkIfCargoIsPresent();

            String colorName = getColorName(color);
            game.fireTuiMessage(player.getNickname() + " removed " + colorName + " cargo as penalty!");
            game.notifyAllViews("playerAction", player.getNickname(), "removeCargo",
                    player.getNickname() + " removed " + colorName + " cargo");

            if (cargoAllRemoved) {
                game.fireTuiMessage(player.getNickname() + " has removed all cargo! Now must remove batteries.");
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeCargo");
        support.firePropertyChange("cargoRemoved", color, cargoHold);
    }


    @Override
    public void removeComponent(Player player, int x, int y) {throw new IllegalStateException("Wrong State");}

    @Override
    public void removeBattery(Player player, BatteryComponent battery) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + " aren't able to remove battery");
        }

        if(!cargoAllRemoved) {
            throw new IllegalArgumentException(player.getNickname() + ", you have to remove all cargo before");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> p : playerBattery){
            BatteryComponent b = (BatteryComponent) p.getKey();
            if(b.equals(battery)){
                flag = true;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't remove this battery");
        }

        game.processPlayerAction(player.getNickname(), "removeBattery", () -> {
            boolean found = false;

            for(BatteryComponent b: batteryRemoved.keySet()){
                if(b.equals(battery)){
                    if(batteryRemoved.get(b) == b.getAvailability()){
                        batteryRemoved.put(b, 0);
                        game.fireTuiMessage(player.getNickname() + " reset battery removal for " + battery.getClass().getSimpleName());
                    }else{
                        batteryRemoved.put(b, batteryRemoved.get(b) + 1);
                        game.fireTuiMessage(player.getNickname() + " selected another battery from " + battery.getClass().getSimpleName() + " for removal");
                    }
                    found = true;
                    break;
                }
            }
            if(!found){
                batteryRemoved.put(battery, 1);
                game.fireTuiMessage(player.getNickname() + " selected " + battery.getClass().getSimpleName() + " for battery removal");
            }

            game.notifyAllViews("playerAction", player.getNickname(), "removeBattery",
                    player.getNickname() + " selected battery for removal");
        });

        game.forceSnapshotUpdate(player.getNickname(), "removeBattery");
        support.firePropertyChange("batteryRemoved", null, battery);

    }

    @Override
    public void ready(Player player) {
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't click ready now.");
        }
        for(Color c : cargoToRemove.keySet()) {
            if(!cargoRemoved.get(c).equals(cargoToRemove.get(c))) {
                throw new IllegalArgumentException(player.getNickname() + ", you haven't selected the exact number of " + c + " cargo.");
            }
        }
        int lessBattery = 0;
        for(BatteryComponent b : batteryRemoved.keySet()){
            lessBattery += batteryRemoved.get(b);
        }
        if(lessBattery != batteryToRemove) {
            throw new IllegalArgumentException(player.getNickname() + ", you haven't selected the exact number of batteries to remove.");
        }

        game.processPlayerAction(player.getNickname(), "finishCargoRemoval", () -> {
            // Applica effettivamente la rimozione delle batterie
            for(BatteryComponent b : batteryRemoved.keySet()){
                b.setAvailable(b.getAvailability() - batteryRemoved.get(b));
            }

            game.fireTuiMessage(player.getNickname() + " finished cargo and battery removal as zone 2 penalty!");
            game.notifyAllViews("playerAction", player.getNickname(), "finishCargoRemoval",
                    player.getNickname() + " completed zone 2 penalty");

            card.nextState();
        });

        game.forceSnapshotUpdate(player.getNickname(), "finishCargoRemoval");
        support.firePropertyChange("cargoRemovalFinished", null, player);
    }

    @Override
    public String stateToString(){
        return "Remove Cargo State";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            // Aggiorna il timestamp dello snapshot
            snapshot.setTimestamp(startTime);

            // Popola i dati della carta direttamente nel GameStateSnapshot
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
            }

            long endTime = System.currentTimeMillis();
            System.out.println("SERVER: RemoveCargoState snapshot populated in " + (endTime - startTime) + "ms");

        } catch (Exception e) {
            System.err.println("Errore nel popolare RemoveCargoState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    public CombatZone getCard(){
        return card;
    }

    public Player getPlayerWeak() {
        return playerWeak;
    }

    public boolean isPlayerTurn(Player player) {
        return player.equals(playerWeak);
    }

    public HashMap<Color, Integer> getCargoToRemove() {
        return new HashMap<>(cargoToRemove);
    }

    public HashMap<Color, Integer> getCargoRemoved() {
        return new HashMap<>(cargoRemoved);
    }

    public HashMap<BatteryComponent, Integer> getBatteryRemoved() {
        return new HashMap<>(batteryRemoved);
    }

    public int getBatteryToRemove() {
        return batteryToRemove;
    }

    public boolean isCargoAllRemoved() {
        return cargoAllRemoved;
    }

    public int getTotalCargoToRemove() {
        return cargoToRemove.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getTotalCargoRemoved() {
        return cargoRemoved.values().stream().mapToInt(Integer::intValue).sum();
    }

    public int getTotalBatteryToRemove() {
        return batteryToRemove;
    }

    public int getTotalBatteryRemoved() {
        return batteryRemoved.values().stream().mapToInt(Integer::intValue).sum();
    }

    public boolean canRemoveCargo() {
        return !cargoAllRemoved;
    }

    public boolean canRemoveBattery() {
        return cargoAllRemoved;
    }

    private String getColorName(Color color) {
        if (color.equals(Color.RED)) return "Red";
        if (color.equals(Color.BLUE)) return "Blue";
        if (color.equals(Color.GREEN)) return "Green";
        if (color.equals(Color.YELLOW)) return "Yellow";
        if (color.equals(Color.MAGENTA)) return "Purple";
        if (color.equals(Color.CYAN)) return "Cyan";
        if (color.equals(Color.ORANGE)) return "Orange";
        if (color.equals(Color.PINK)) return "Pink";
        return "Unknown";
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
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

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
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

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
}
