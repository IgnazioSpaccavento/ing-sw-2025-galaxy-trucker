package org.example.States.CombatZone.ZoneTwo;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.*;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeclareEnginePowerState extends CombatZoneState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    public final HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> battery;
    public final HashMap<Player, List<DoubleEngine>> engine;
    public final HashMap<Player, Integer> power;
    public final List<Player> ready;

    public DeclareEnginePowerState(Game game, CombatZone card) {
        super(game, card);
        ready = new ArrayList<>();
        engine = new HashMap<>();
        power = new HashMap<>();
        battery = new HashMap<>();
        for(int i = 0; i<game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            power.put(player, player.getShip().getSingleEngineStrength());
            engine.put(player, new ArrayList<>());
            battery.put(player, new ArrayList<>());
            if(player.getShip().getComponentType(DoubleEngine.class).isEmpty()){
                if (power.get(player) > 0) {
                    power.put(player, power.get(player) + player.getShip().getBrownAlien());
                }
                ready.add(player);
            }
        }
        if (ready.size() == game.getRanking().size()) {
            card.setPlayerTwo(getLessEnginePower());
            card.nextState();
        }
    }

    @Override
    public String stateToString(){
        return "Declare Engine Power";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            System.out.println("SERVER: Populating DeclareEnginePowerState snapshot...");
            
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
                System.out.println("SERVER: CombatZone card data set in snapshot");
            }

            // Imposta la zona corrente
            snapshot.setCurrentZone(2); // Zone 2 per engine power
            
            // Prepara la lista dei giocatori pronti
            List<String> readyPlayersList = new ArrayList<>();
            for (Player p : ready) {
                readyPlayersList.add(p.getNickname());
            }
            snapshot.setReadyPlayers(readyPlayersList);
            
            // Prepara la mappa delle potenze dei motori
            Map<String, Double> enginePowerMap = new HashMap<>();
            Map<String, List<String>> selectedEnginesMap = new HashMap<>();
            Map<String, Map<String, Integer>> selectedBatteriesMap = new HashMap<>();

            for (Player p : game.getPlayers()) {
                // Potenza motori
                Integer powerValue = power.get(p);
                if (powerValue != null) {
                    enginePowerMap.put(p.getNickname(), powerValue.doubleValue());
                }

                // Motori selezionati
                List<DoubleEngine> playerEngines = engine.get(p);
                if (playerEngines != null) {
                    List<String> engineNames = new ArrayList<>();
                    for (DoubleEngine de : playerEngines) {
                        engineNames.add(de.getClass().getSimpleName());
                    }
                    selectedEnginesMap.put(p.getNickname(), engineNames);
                }

                // Batterie selezionate
                List<MutablePair<BatteryComponent, Integer>> playerBatteries = battery.get(p);
                if (playerBatteries != null) {
                    Map<String, Integer> batteryInfo = new HashMap<>();
                    for (MutablePair<BatteryComponent, Integer> pair : playerBatteries) {
                        batteryInfo.put(pair.getKey().getClass().getSimpleName(), pair.getValue());
                    }
                    selectedBatteriesMap.put(p.getNickname(), batteryInfo);
                }
            }
            
            snapshot.setPlayerEnginePowers(enginePowerMap);
            snapshot.setPlayerSelectedEngines(selectedEnginesMap);
            snapshot.setPlayerSelectedBatteries(selectedBatteriesMap);
            
            // DEBUG: Stampa informazioni dettagliate
            System.out.println("SERVER: Engine Power Debug Info:");
            for (Player p : game.getPlayers()) {
                List<DoubleEngine> engines = engine.get(p);
                List<MutablePair<BatteryComponent, Integer>> batteries = battery.get(p);
                Integer powerValue = power.get(p);
                int totalBatteries = batteries.stream().mapToInt(pair -> pair.getValue()).sum();
                
                System.out.println("SERVER: " + p.getNickname() + 
                    " - Engines: " + (engines != null ? engines.size() : 0) + 
                    " - Batteries: " + (batteries != null ? batteries.stream().mapToInt(pair -> pair.getValue()).sum() : 0) + 
                    " - Total Batteries: " + totalBatteries +
                    " - Power: " + (powerValue != null ? powerValue : 0) +
                    " - Ready: " + ready.contains(p));
            }
            
            long endTime = System.currentTimeMillis();
            System.out.println("SERVER: DeclareEnginePowerState snapshot populated in " + (endTime - startTime) + "ms");
            
        } catch (Exception e) {
            System.err.println("SERVER: Error populating DeclareEnginePowerState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {
        System.out.println("SERVER: [chooseBattery] Chiamato da " + player.getNickname() + " con componente " + batteryComponent.getClass().getSimpleName());
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add battery when you are ready");
        }

        game.processPlayerAction(player.getNickname(), "chooseBattery", () -> {
            boolean flag = false;
            List<MutablePair<BatteryComponent, Integer>> batterys = battery.get(player);
            for(MutablePair<BatteryComponent, Integer> b: batterys){
                if(b.getKey().equals(batteryComponent)){
                    if(b.getValue() == b.getKey().getAvailability()){
                        b.setValue(0);
                        game.fireTuiMessage(player.getNickname() + " removed all batteries from " + batteryComponent.getClass().getSimpleName());
                    }else{
                        b.setValue(b.getValue() + 1);
                        game.fireTuiMessage(player.getNickname() + " added battery to " + batteryComponent.getClass().getSimpleName());
                    }
                    flag = true;
                    break;
                }
            }
            if(!flag){
                batterys.add(new MutablePair<BatteryComponent, Integer>(batteryComponent, 1));
                game.fireTuiMessage(player.getNickname() + " selected " + batteryComponent.getClass().getSimpleName() + " for engine power");
            }
            // DEBUG stato batterie dopo modifica
            System.out.println("SERVER: [chooseBattery] Stato batterie per " + player.getNickname() + ": " + batterys);
            game.notifyAllViews("playerAction", player.getNickname(), "chooseBattery",
                    player.getNickname() + " selected battery for engine");
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseBattery");
        support.firePropertyChange("batteryChosen", null, batteryComponent);
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine engineComponent) {
        System.out.println("SERVER: [chooseDoubleEngine] Chiamato da " + player.getNickname() + " con componente " + engineComponent.getClass().getSimpleName());
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add Double Engine when you are ready");
        }

        game.processPlayerAction(player.getNickname(), "chooseDoubleEngine", () -> {
            boolean flag = false;
            List<DoubleEngine> engines = engine.get(player);
            for(DoubleEngine d: engines){
                if(engineComponent.equals(d)){
                    flag = true;
                    power.put(player, power.get(player) - 2);
                    engines.remove(d);
                    game.fireTuiMessage(player.getNickname() + " deselected double engine (-2 power)");
                    break;
                }
            }
            if(!flag){
                power.put(player, power.get(player) + 2);
                engines.add(engineComponent);
                game.fireTuiMessage(player.getNickname() + " selected double engine (+2 power)");
            }
            // DEBUG stato motori dopo modifica
            System.out.println("SERVER: [chooseDoubleEngine] Stato motori per " + player.getNickname() + ": " + engines);
            System.out.println("SERVER: [chooseDoubleEngine] Power attuale: " + power.get(player));
            game.notifyAllViews("playerAction", player.getNickname(), "chooseDoubleEngine",
                    player.getNickname() + " toggled double engine");
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseDoubleEngine");
        support.firePropertyChange("engineToggled", null, engineComponent);
    }

    @Override
    public void ready(Player player) {
        System.out.println("SERVER: [ready] Chiamato da " + player.getNickname());
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you are already ready");
        }
        int numBatteries = 0;
        for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
            numBatteries += b.getValue();
        }
        if(numBatteries != engine.get(player).size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double engines");
        }

        game.processPlayerAction(player.getNickname(), "readyForSpeed", () -> {
            // Applica le batterie ai motori
            for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
                b.getKey().setAvailable(b.getKey().getAvailability() - b.getValue());
            }

            if (power.get(player) > 0) {
                power.put(player, power.get(player) + player.getShip().getBrownAlien());
            }
            ready.add(player);

            int finalPower = power.get(player);
            game.fireTuiMessage(player.getNickname() + " is ready for speed phase with " + finalPower + " engine power!");
            // DEBUG stato finale dopo ready
            System.out.println("SERVER: [ready] Stato finale per " + player.getNickname() + ": motori=" + engine.get(player) + ", batterie=" + battery.get(player) + ", power=" + finalPower);
            game.notifyAllViews("playerAction", player.getNickname(), "readyForSpeed",
                    player.getNickname() + " ready for speed: " + finalPower + " power");

            if(ready.size() == game.getRanking().size()){
                Player slowestPlayer = getLessEnginePower();
                card.setPlayerTwo(slowestPlayer);
                game.fireTuiMessage("All players ready! " + slowestPlayer.getNickname() + " has lowest speed and goes to zone 2!");
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyForSpeed");
        support.firePropertyChange("speedReady", null, player);
    }

    private Player getLessEnginePower() {
        int min = Integer.MAX_VALUE;
        Player result = null;

        for(int i = 0; i < game.getRanking().size(); i++){
            Player player = game.getRanking().get(i).getKey();
            int currentPower = power.get(player);
            System.out.println(player.getNickname() + " currentPower: " + currentPower);
            if(currentPower < min){
                min = currentPower;
                result = player;
            }
        }
        return result;
    }

    public CombatZone getCard() {
        return card;
    }

    public boolean isPlayerReady(Player player) {
        return ready.contains(player);
    }

    public List<Player> getReadyPlayers() {
        return new ArrayList<>(ready);
    }

    public int getPlayerPower(Player player) {
        return power.getOrDefault(player, 0);
    }

    public List<DoubleEngine> getPlayerEngines(Player player) {
        return engine.getOrDefault(player, new ArrayList<>());
    }

    public List<MutablePair<BatteryComponent, Integer>> getPlayerBatteries(Player player) {
        return battery.getOrDefault(player, new ArrayList<>());
    }

    public boolean canPlayerAct(Player player) {
        return !ready.contains(player);
    }

    public int getTotalPlayersReady() {
        return ready.size();
    }

    public int getTotalPlayers() {
        return game.getRanking().size();
    }

    public boolean allPlayersReady() {
        return ready.size() == game.getRanking().size();
    }

    public boolean hasDoubleEngines(Player player) {
        return !player.getShip().getComponentType(DoubleEngine.class).isEmpty();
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
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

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

    public List<String> getReadyPlayersNicknames() {
        List<String> nicks = new ArrayList<>();
        for (Player p : ready) nicks.add(p.getNickname());
        return nicks;
    }
}
