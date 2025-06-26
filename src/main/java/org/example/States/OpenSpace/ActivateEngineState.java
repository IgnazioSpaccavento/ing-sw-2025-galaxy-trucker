package org.example.States.OpenSpace;

import java.awt.Color;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.OpenSpace;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class ActivateEngineState extends OpenSpaceState{
    private final OpenSpace card;
    private final HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> battery;
    private final HashMap<Player, List<DoubleEngine>> engine;
    private final HashMap<Player, Integer> power;
    private final List<Player> ready;
    private final PropertyChangeSupport propertyChangeSupport;

    public ActivateEngineState(Game game, OpenSpace card){
        super(game);
        this.card = card;
        this.propertyChangeSupport = new PropertyChangeSupport(this);
        ready = new ArrayList<>();
        engine = new HashMap<>();
        power = new HashMap<>();
        battery = new HashMap<>();
        for(int i = 0; i < game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            power.put(player, player.getShip().getSingleEngineStrength());
            engine.put(player, new ArrayList<>());
            battery.put(player, new ArrayList<>());
        }
        System.out.println("[SERVER] ActivateEngineState initialized for " + game.getRanking().size() + " players");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent){
        System.out.println("[SERVER] chooseDoubleEngine: " + player.getNickname() + " with component " + engineComponent.getClass().getSimpleName());
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add Double Engine when you are ready");
        }

        game.processPlayerAction(player.getNickname(), "chooseDoubleEngine", () -> {
            boolean found = false;
            List<DoubleEngine> engines = engine.get(player);
            for (DoubleEngine d : engines) {
                if (engineComponent.equals(d)) {
                    found = true;
                    power.put(player, power.get(player) - 2);
                    engines.remove(d);
                    System.out.println("[SERVER] chooseDoubleEngine: " + player.getNickname() + " deselected double engine (-2 power)");
                    break;
                }
            }
            if (!found) {
                power.put(player, power.get(player) + 2);
                engines.add(engineComponent);
                System.out.println("[SERVER] chooseDoubleEngine: " + player.getNickname() + " selected double engine (+2 power)");
            }
            game.fireTuiMessage(player.getNickname() + " modified double engine selection - Power: " + power.get(player));
            game.notifyAllViews("playerAction", player.getNickname(), "chooseDoubleEngine", "Engine selection updated");
            propertyChangeSupport.firePropertyChange("engineSelection", null, player.getNickname());
        });
        game.forceSnapshotUpdate(player.getNickname(), "chooseDoubleEngine");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {
        System.out.println("[SERVER] chooseBattery: " + player.getNickname() + " with component " + batteryComponent.getClass().getSimpleName());
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add battery when you are ready");
        }

        game.processPlayerAction(player.getNickname(), "chooseBattery", () -> {
            boolean found = false;
            List<MutablePair<BatteryComponent, Integer>> batteries = battery.get(player);
            for (MutablePair<BatteryComponent, Integer> b : batteries) {
                if (b.getKey().equals(batteryComponent)) {
                    b.setValue(b.getValue() + 1);
                    found = true;
                    System.out.println("[SERVER] chooseBattery: " + player.getNickname() + " increased battery count to " + b.getValue());
                    break;
                }
            }
            if (!found) {
                batteries.add(new MutablePair<>(batteryComponent, 1));
                System.out.println("[SERVER] chooseBattery: " + player.getNickname() + " added new battery");
            }

            game.fireTuiMessage(player.getNickname() + " selected battery for engine activation");
            game.notifyAllViews("playerAction", player.getNickname(), "chooseBattery", "Battery selection updated");
            propertyChangeSupport.firePropertyChange("batterySelection", null, player.getNickname());
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseBattery");
    }

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] ready: " + player.getNickname() + " attempting to ready");
        if(ready.contains(player))
            throw new IllegalStateException("Already ready!");
        int numBatteries = 0;
        for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
            numBatteries += b.getValue();
        }
        if(numBatteries != engine.get(player).size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double cannons");
        }

        game.processPlayerAction(player.getNickname(), "readyEngineActivation", () -> {
            if (power.get(player) > 0) {
                power.put(player, power.get(player) + player.getShip().getBrownAlien());
                System.out.println("[SERVER] ready: " + player.getNickname() + " ready with power " + power.get(player));
            } else {
                card.addEliminatedPlayer(player);
                System.out.println("[SERVER] ready: " + player.getNickname() + " eliminated due to insufficient power");
            }
            ready.add(player);

            game.fireTuiMessage(player.getNickname() + " is ready with engine power: " + power.get(player));

            game.notifyAllViews("playerAction", player.getNickname(), "readyEngineActivation", player.getNickname() + " ready with power " + power.get(player));
            propertyChangeSupport.firePropertyChange("playerReady", null, player.getNickname());

            if (ready.size() == game.getRanking().size()) {
                System.out.println("[SERVER] ready: All players ready, finishing engine activation");
                finishEngineActivation();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyEngineActivation");
    }

    private void finishEngineActivation() {
        List<Integer> steps = new ArrayList<>();
        for (int i = 0; i < game.getRanking().size(); i++) {
            steps.add(power.get(game.getRanking().get(i).getKey()));
        }

        game.stepForwardGroup(steps);
        game.fireTuiMessage("All players ready! Moving forward with engine power!");
        System.out.println("[SERVER] finishEngineActivation: Moving players forward with steps " + steps);
        card.nextState();
    }

    @Override
    public String stateToString() {
        return "Activate Engine";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setOpenSpaceCard(cardData);
            }

            snapshot.setEnginePowerMap(power);
            
            // Prepara la lista dei giocatori ready
            List<String> readyPlayerNames = new ArrayList<>();
            for (Player player : ready) {
                readyPlayerNames.add(player.getNickname());
            }
            snapshot.setReadyPlayers(readyPlayerNames);
            
            // Converte la mappa delle potenze dei motori usando i nomi dei giocatori
            HashMap<String, Integer> enginePowerByName = new HashMap<>();
            for (Map.Entry<Player, Integer> entry : power.entrySet()) {
                enginePowerByName.put(entry.getKey().getNickname(), entry.getValue());
            }
            snapshot.setEnginePowerByName(enginePowerByName);
            
            // Lista dei giocatori eliminati
            List<String> eliminated = new ArrayList<>();
            assert card != null;
            for(Player p : card.getEliminatedPlayers()){
                eliminated.add(p.getNickname());
            }
            snapshot.setEliminatedPlayers(eliminated);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

        } catch (Exception e) {
            System.err.println("Error populating ActivateEngineState snapshot: " + e.getMessage());
        }
    }

    public List<Player> getReady() {
        return new ArrayList<>(ready);
    }

    public HashMap<Player, Integer> getPower() {
        return new HashMap<>(power);
    }

    public HashMap<Player, List<DoubleEngine>> getEngine() {
        return new HashMap<>(engine);
    }

    public HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> getBattery() {
        return new HashMap<>(battery);
    }

    public OpenSpace getCard() {
        return card;
    }

    public boolean isPlayerReady(Player player) {
        return ready.contains(player);
    }

    public int getPlayerPower(Player player) {
        return power.getOrDefault(player, 0);
    }

    public List<DoubleEngine> getPlayerEngines(Player player) {
        return new ArrayList<>(engine.getOrDefault(player, new ArrayList<>()));
    }

    public List<MutablePair<BatteryComponent, Integer>> getPlayerBatteries(Player player) {
        return new ArrayList<>(battery.getOrDefault(player, new ArrayList<>()));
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
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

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