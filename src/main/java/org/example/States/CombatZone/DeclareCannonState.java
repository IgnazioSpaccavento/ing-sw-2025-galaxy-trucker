package org.example.States.CombatZone;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Player;

import java.awt.*;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class DeclareCannonState extends CombatZoneState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final HashMap<Player, List<MutablePair<BatteryComponent, Integer>>> battery;
    private final HashMap<Player, List<DoubleCannon>> cannon;
    private final HashMap<Player, Double> power;
    public final List<Player> ready;
    private final int currentZone;


    public DeclareCannonState(Game game, CombatZone card, int currentZone) {
        super(game, card);
        ready = new ArrayList<>();
        cannon = new HashMap<>();
        power = new HashMap<>();
        battery = new HashMap<>();
        this.currentZone = currentZone;

        for(int i = 0; i < game.getRanking().size(); i++) {
            Player player = game.getRanking().get(i).getKey();
            battery.put(player, new ArrayList<>());
            cannon.put(player, new ArrayList<>());
            power.put(player, player.getShip().getSingleCannonStrength());
            if(player.getShip().getComponentType(DoubleCannon.class).isEmpty()){
                ready.add(player);
            }
        }

        if(ready.size() == game.getRanking().size()){
            if(currentZone == 1){
                card.setPlayerOne(getLessCannonPower());
            }else{
                card.setPlayerThree(getLessCannonPower());
            }
            card.nextState();
        }
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public String stateToString(){
        return "Declare Cannon";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            System.out.println("SERVER: Populating DeclareCannonState snapshot...");
            
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
                System.out.println("SERVER: CombatZone card data set in snapshot");
            }

            snapshot.setCurrentZone(getCurrentZone());
            snapshot.setReadyPlayers(getReadyPlayersNicknames());
            snapshot.setPlayerCannonPowers(getPlayerCannonPowersMap());
            
            // Popola le selezioni dei cannoni per ogni giocatore
            Map<String, List<String>> playerCannonsMap = new HashMap<>();
            Map<String, Map<String, Integer>> playerBatteriesMap = new HashMap<>();
            
            for (Player p : game.getPlayers()) {
                // Cannoni selezionati
                List<DoubleCannon> playerCannons = cannon.get(p);
                List<String> cannonNames = new ArrayList<>();
                if (playerCannons != null) {
                    for (DoubleCannon cannon : playerCannons) {
                        cannonNames.add(cannon.getClass().getSimpleName());
                    }
                }
                playerCannonsMap.put(p.getNickname(), cannonNames);
                
                // Batterie selezionate
                List<MutablePair<BatteryComponent, Integer>> playerBatteries = battery.get(p);
                Map<String, Integer> batteryMap = new HashMap<>();
                if (playerBatteries != null) {
                    for (MutablePair<BatteryComponent, Integer> batteryPair : playerBatteries) {
                        String batteryName = batteryPair.getKey().getClass().getSimpleName();
                        batteryMap.put(batteryName, batteryPair.getValue());
                    }
                }
                playerBatteriesMap.put(p.getNickname(), batteryMap);
            }
            
            snapshot.setPlayerSelectedCannons(playerCannonsMap);
            snapshot.setPlayerSelectedCannonBatteries(playerBatteriesMap);
            
            // DEBUG: Stampa informazioni dettagliate
            System.out.println("SERVER: Cannon Power Debug Info:");
            for (Player p : game.getPlayers()) {
                List<DoubleCannon> cannons = cannon.get(p);
                List<MutablePair<BatteryComponent, Integer>> batteries = battery.get(p);
                Double powerValue = power.get(p);
                int totalBatteries = batteries.stream().mapToInt(pair -> pair.getValue()).sum();
                
                System.out.println("SERVER: " + p.getNickname() + 
                    " - Cannons: " + (cannons != null ? cannons.size() : 0) + 
                    " - Batteries: " + (batteries != null ? batteries.stream().mapToInt(pair -> pair.getValue()).sum() : 0) + 
                    " - Total Batteries: " + totalBatteries +
                    " - Power: " + (powerValue != null ? powerValue : 0.0) +
                    " - Ready: " + ready.contains(p) +
                    " - Zone: " + getCurrentZone());
            }
            
            long endTime = System.currentTimeMillis();
            System.out.println("SERVER: DeclareCannonState snapshot populated in " + (endTime - startTime) + "ms");
            
        } catch (Exception e) {
            System.err.println("SERVER: Error populating DeclareCannonState snapshot: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you can't add battery when you are ready");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerBattery = player.getShip().getComponentType(BatteryComponent.class);
        for(MutablePair<Component, Point> p : playerBattery){
            BatteryComponent b = (BatteryComponent) p.getKey();
            if(b.equals(batteryComponent)){
                flag = true;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this battery");
        }

        game.processPlayerAction(player.getNickname(), "chooseBattery", () -> {
            boolean found = false;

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
                    found = true;
                    break;
                }
            }
            if(!found){
                batterys.add(new MutablePair<BatteryComponent, Integer>(batteryComponent, 1));
                game.fireTuiMessage(player.getNickname() + " selected " + batteryComponent.getClass().getSimpleName() + " for cannon power");
            }

            game.notifyAllViews("playerAction", player.getNickname(), "chooseBattery", player.getNickname() + " selected battery for cannon");
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseBattery");
        support.firePropertyChange("batteryChosen", null, batteryComponent);
    }

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {
        if(ready.contains(player)){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add Double Cannon when you are ready");
        }

        boolean flag = false;

        List<MutablePair<Component, Point>> playerCannon = player.getShip().getComponentType(DoubleCannon.class);
        for(MutablePair<Component, Point> p : playerCannon){
            DoubleCannon c = (DoubleCannon) p.getKey();
            if(c.equals(cannonComponent)){
                flag = true;
                break;
            }
        }
        if(!flag){
            throw new IllegalArgumentException(player.getNickname() + ", you can't add this cannon");
        }

        game.processPlayerAction(player.getNickname(), "declareDoubleCannon", () -> {
            boolean found = false;
            List<DoubleCannon> cannons = cannon.get(player);
            for(DoubleCannon d: cannons){
                if(cannonComponent.equals(d)){
                    found = true;
                    if(cannonComponent.getFront() == ConnectionType.FUNCTION){
                        power.put(player, power.get(player) - 2);
                        game.fireTuiMessage(player.getNickname() + " deselected functional double cannon (-2 power)");
                    }else{
                        power.put(player, power.get(player) - 1);
                        game.fireTuiMessage(player.getNickname() + " deselected double cannon (-1 power)");
                    }
                    cannons.remove(d);
                    break;
                }
            }
            if(!found){
                if(cannonComponent.getFront() == ConnectionType.FUNCTION){
                    power.put(player, power.get(player) + 2);
                    game.fireTuiMessage(player.getNickname() + " selected functional double cannon (+2 power)");
                }else{
                    power.put(player, power.get(player) + 1);
                    game.fireTuiMessage(player.getNickname() + " selected double cannon (+1 power)");
                }
                cannons.add(cannonComponent);
            }

            game.notifyAllViews("playerAction", player.getNickname(), "declareDoubleCannon", player.getNickname() + " declared double cannon");
        });

        game.forceSnapshotUpdate(player.getNickname(), "declareDoubleCannon");
        support.firePropertyChange("cannonDeclared", null, cannonComponent);
    }

    @Override
    public void ready(Player player) {
        if(ready.contains(player)){
            throw new IllegalStateException(player.getNickname() + ", you are already ready");
        }
        int numBatteries = 0;
        for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
            numBatteries += b.getValue();
        }
        if(numBatteries != cannon.get(player).size()){
            throw new IllegalStateException(player.getNickname() + ", you don't have selected the same number of batteries and Double cannons");
        }

        game.processPlayerAction(player.getNickname(), "readyForCombat", () -> {
            for(MutablePair<BatteryComponent, Integer> b: battery.get(player)){
                b.getKey().setAvailable(b.getKey().getAvailability() - b.getValue());
            }
            if (power.get(player) > 0) {
                power.put(player, power.get(player) + player.getShip().getPurpleAlien());
            }
            ready.add(player);

            double finalPower = power.get(player);
            game.fireTuiMessage(player.getNickname() + " is ready for combat with " + finalPower + " cannon power!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyForCombat",
                    player.getNickname() + " ready for combat: " + finalPower + " power");

            if(ready.size() == game.getRanking().size()){
                Player weakestPlayer = getLessCannonPower();
                if(currentZone == 1){
                    card.setPlayerOne(weakestPlayer);
                    game.fireTuiMessage("All players ready! " + weakestPlayer.getNickname() + " has lowest power and goes to zone 1!");
                }else{
                    card.setPlayerThree(weakestPlayer);
                    game.fireTuiMessage("All players ready! " + weakestPlayer.getNickname() + " has lowest power and goes to zone 3!");
                }
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyForCombat");
        support.firePropertyChange("combatReady", null, player);
    }

    private Player getLessCannonPower() {
        Double min = Double.MAX_VALUE;
        Player result = null;
        for(int i = 0; i<game.getRanking().size(); i++){
            if(min > power.get(game.getRanking().get(i).getKey())){
                min = power.get(game.getRanking().get(i).getKey());
                result = game.getRanking().get(i).getKey();
            }
        }
        return result;
    }

    public CombatZone getCard() {
        return card;
    }

    public int getCurrentZone() {
        return currentZone;
    }

    public boolean isPlayerReady(Player player) {
        return ready.contains(player);
    }

    public List<Player> getReadyPlayers() {
        return new ArrayList<>(ready);
    }

    public double getPlayerPower(Player player) {
        Double powerValue = power.get(player);
        return powerValue != null ? powerValue.doubleValue() : 0.0;
    }

    public List<DoubleCannon> getPlayerCannons(Player player) {
        return cannon.getOrDefault(player, new ArrayList<>());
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

    @Override
    public void viewShip(Player player, String playerName) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void hideEnemyShip(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePartShip(Player player, int choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        return List.of();
    }

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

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

    public void shiftClockWise90(Player player, int idComponent) {throw new IllegalStateException("Wrong State");}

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

    public List<String> getReadyPlayersNicknames() {
        List<String> nicks = new ArrayList<>();
        for (Player p : ready) nicks.add(p.getNickname());
        return nicks;
    }

    public java.util.Map<String, Double> getPlayerCannonPowersMap() {
        java.util.Map<String, Double> map = new java.util.HashMap<>();
        for (Player p : game.getPlayers()) {
            map.put(p.getNickname(), getPlayerPower(p));
        }
        return map;
    }
}
