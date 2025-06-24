package org.example.States.CombatZone.ZoneThree;

import java.awt.Color;
import java.awt.Point;
import java.beans.PropertyChangeListener;
import java.beans.PropertyChangeSupport;
import java.util.List;
import java.util.Random;
import java.util.ArrayList;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.CombatZone;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Dimension;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Player;
import org.example.States.CombatZone.CombatZoneState;

public class DefendCannonFireState extends CombatZoneState {
    private final PropertyChangeSupport support = new PropertyChangeSupport(this);
    private final Player playerWeak;
    private final List<CannonFire> cannonFireList;
    private CannonFire current;
    public int dices;
    private List<List<Point>> shipPart;
    private boolean chooseShipPart = false;
    private final List<Player> readyPlayers = new ArrayList<>();

    public DefendCannonFireState(Game game, CombatZone card) {
        super(game, card);
        this.playerWeak = card.getPlayerThree();
        cannonFireList = card.getCannonFire();
        current = cannonFireList.getFirst();
        dices = -1;
    }

    public void addPropertyChangeListener(PropertyChangeListener listener) {
        support.addPropertyChangeListener(listener);
    }

    @Override
    public String stateToString(){
        return "Defend Cannon Fire";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setTimestamp(startTime);

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setCombatZoneCard(cardData);
            }

            snapshot.setCurrentZone(getCurrentZone());
            snapshot.setReadyPlayers(getReadyPlayersNicknames());
            snapshot.setPlayerCannonPowers(getPlayerCannonPowersMap());

            // --- SERIALIZZO TUTTO IL NECESSARIO PER LA TUI ---
            snapshot.setWeakPlayer(playerWeak != null ? playerWeak.getNickname() : null);
            snapshot.setDices(dices);
            snapshot.setChooseShipPart(chooseShipPart);
            snapshot.setShipParts(shipPart);
            if (current != null) {
                snapshot.setCurrentCannonFireDirection(current.getDirection().getDirection());
                snapshot.setCurrentCannonFireDimension(current.getDimension().getDim());
            } else {
                snapshot.setCurrentCannonFireDirection(null);
                snapshot.setCurrentCannonFireDimension(null);
            }
            snapshot.setCanUseShield(canUseShield());
            snapshot.setNeedsDiceThrow(needsDiceThrow());
            // isPlayerTurn va calcolato lato client, ma se vuoi puoi serializzare qui per il playerWeak
            snapshot.setIsPlayerTurn(false); // default, il client lo può calcolare meglio
        } catch (Exception e) {
            System.err.println("Error popolating DefendCannonFireState snapshot: " + e.getMessage());
        }
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        if(!playerWeak.equals(player)){
            throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if(dices == -1){
            throw new IllegalArgumentException(player.getNickname() + ", you can't activate your shield now.");
        }
        if(batteryComponent.getAvailability() == 0) {
            throw new IllegalArgumentException(player.getNickname() + " wrong battery component.");
        }

        game.processPlayerAction(player.getNickname(), "activateShield", () -> {
            batteryComponent.removeBattery();
            cannonFireList.removeFirst();

            game.fireTuiMessage(player.getNickname() + " activated shield to block cannon fire!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateShield",
                    player.getNickname() + " blocked cannon fire with shield");

            if(cannonFireList.isEmpty()){
                game.fireTuiMessage("All cannon fires defended! Zone 3 penalty complete.");
                card.nextState();
            } else {
                current = cannonFireList.getFirst();
                game.fireTuiMessage("Next cannon fire incoming...");
            }

            Random rand = new Random();
            dices = rand.nextInt(6) + 1;
        });

        game.forceSnapshotUpdate(player.getNickname(), "activateShield");
        support.firePropertyChange("shieldActivated", null, batteryComponent);
    }

    @Override
    public void throwDices(Player player){
        if(!player.equals(playerWeak)) {
            throw new IllegalArgumentException(player.getNickname() + ", you can't throw dices now.");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if(cannonFireList.isEmpty()) {
            throw new IllegalStateException("No more cannon fires to defend against.");
        }

        game.processPlayerAction(player.getNickname(), "throwDicesDefense", () -> {
            dices = playerWeak.throwDices();
            game.fireTuiMessage(player.getNickname() + " rolled " + dices + " for cannon fire defense!");
            game.notifyAllViews("playerAction", player.getNickname(), "throwDicesDefense",
                    player.getNickname() + " rolled " + dices + " for defense");

            nextCannonFire();
        });

        game.forceSnapshotUpdate(player.getNickname(), "throwDicesDefense");
        support.firePropertyChange("dicesThrown", null, dices);
    }

    private void nextCannonFire() {
        while(current.getDimension() == Dimension.BIG || !hasShield()){
            Point p = playerWeak.getShip().getVulnerableComponent(dices, current.getDirection());
            if(p != null){
                if(playerWeak.getShip().getComponent(p.x, p.y).getConnectionType(current.getDirection())!= ConnectionType.SMOOTH || current.getDimension() == Dimension.BIG){
                    shipPart = playerWeak.getShip().loseComponent(p.x, p.y);
                    if (shipPart != null) {
                        chooseShipPart = true;
                        game.fireTuiMessage("Cannon fire hit! You must choose which part of the ship to lose!");
                        return; // Esce qui per far scegliere al giocatore
                    }
                }
            }
            cannonFireList.removeFirst();
            if(cannonFireList.isEmpty()){
                game.fireTuiMessage("All cannon fires defended! Zone 3 penalty complete.");
                card.nextState();
                return;
            } else {
                current = cannonFireList.getFirst();
            }
        }
        dices = -1;
    }

    private boolean hasShield() {
        boolean res = false;
        List<MutablePair<Component, Point>> listShield = playerWeak.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            int cannonFireDir = current.getDirection().getDirection();
            if (shield.getDir1() == cannonFireDir || shield.getDir2() == cannonFireDir) {
                res = true;
                break;
            }
        }
        return res;
    }

    @Override
    public void choosePartShip(Player player, int choice) {
        if (!chooseShipPart) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }
        if (choice < 0 || choice >= shipPart.size()) {
            throw new IllegalArgumentException("Index of the choice invalid");
        }

        game.processPlayerAction(player.getNickname(), "chooseShipPart", () -> {
            player.getShip().choosePart(shipPart.get(choice));
            chooseShipPart = false;

            game.fireTuiMessage(player.getNickname() + " lost a ship component to cannon fire!");
            game.notifyAllViews("playerAction", player.getNickname(), "chooseShipPart",
                    player.getNickname() + " lost ship component to cannon fire");

            // Continua con il prossimo cannon fire
            cannonFireList.removeFirst();
            if(cannonFireList.isEmpty()){
                game.fireTuiMessage("All cannon fires defended! Zone 3 penalty complete.");
                card.nextState();
            } else {
                current = cannonFireList.getFirst();
                dices = -1; // Reset per il prossimo round
                game.fireTuiMessage("Next cannon fire incoming...");
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseShipPart");
        support.firePropertyChange("shipPartChosen", null, choice);
    }

    // Metodi pubblici per permettere alla View di ottenere informazioni sullo stato
    public Player getPlayerWeak() {
        return playerWeak;
    }

    public boolean isPlayerTurn(Player player) {
        return playerWeak.equals(player);
    }

    public List<CannonFire> getCannonFireList() {
        return cannonFireList;
    }

    public CannonFire getCurrentCannonFire() {
        return current;
    }

    public int getDices() {
        return dices;
    }

    public boolean isChooseShipPart() {
        return chooseShipPart;
    }

    public List<List<Point>> getShipPart() {
        return shipPart;
    }

    public int getRemainingCannonFires() {
        return cannonFireList.size();
    }

    public boolean canUseShield() {
        return dices != -1 && hasShield() && current.getDimension() != Dimension.BIG;
    }

    public boolean needsDiceThrow() {
        return dices == -1 && !chooseShipPart && !cannonFireList.isEmpty();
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
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void chooseToAttack(Player player, boolean choice) {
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
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void pass(Player player) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {throw new IllegalStateException("Wrong State");}

    @Override
    public void putComponent(Player player, int x, int y) {
        throw new IllegalStateException("Wrong State");
    }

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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    public int getCurrentZone() { return card.getCurrentZone(); }
    public List<String> getReadyPlayersNicknames() {
        List<String> nicks = new ArrayList<>();
        for (Player p : readyPlayers) nicks.add(p.getNickname());
        return nicks;
    }
    public java.util.Map<String, Double> getPlayerCannonPowersMap() {
        java.util.Map<String, Double> map = new java.util.HashMap<>();
        for (Player p : game.getPlayers()) {
            map.put(p.getNickname(), getPlayerPower(p));
        }
        return map;
    }

    // Dummy implementation to fix compilation (adjust logic if needed)
    private double getPlayerPower(Player p) { return 0.0; }
}
