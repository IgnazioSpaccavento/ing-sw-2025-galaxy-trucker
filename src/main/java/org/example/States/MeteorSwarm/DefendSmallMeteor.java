package org.example.States.MeteorSwarm;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.MeteorSwarm;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.SMOOTH;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.Ship.Ship;

public class DefendSmallMeteor extends MeteorSwarmState {
    private final Direction direction;
    private int diceResult;
    private int variable;
    private final MeteorSwarm card;
    private List<List<List<Point>>> shipPart = new ArrayList<>();
    private final List<Boolean> chooseShipPart = new ArrayList<>();
    private boolean dicesThrown = false;

    public DefendSmallMeteor(Game game, Direction direction, MeteorSwarm card){
        super(game);
        this.direction = direction;
        this.card = card;
        for(int i = 0; i < game.getNumPlayers(); i++)
            chooseShipPart.add(false);
        for(int i = 0; i < game.getNumPlayers(); i++)
            shipPart.add(i, null);
    }

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] DefendSmallMeteor.ready() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first!");
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Already ready!");
        if (chooseShipPart.get(game.getPlayerIndex(player)))
            throw new IllegalStateException("You have to choose a part of the ship now!");


        game.processPlayerAction(player.getNickname(), "readyDefense", () -> {
            setReady(playerIndex);

            game.fireTuiMessage(player.getNickname() + " is ready to face the meteor impact!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyDefense",
                    player.getNickname() + " is ready for meteor defense");

            if(allReady()){
                for(int i = 0; i < getReadySize(); i++){
                    Player currentPlayer = game.getRanking().get(i).getKey();
                    if(getDefended(i) != 1){
                        if(direction.getDirection() % 2 == 0) {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.add(i, true);
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        }
                        else {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(diceResult, variable);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.add(i, true);
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        }
                    }
                }
                game.fireTuiMessage("All players ready - meteor impact resolved!");
                card.nextState();
            }
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "readyDefense");
    }

    @Override
    public void pass(Player player) {
        System.out.println("[SERVER] DefendSmallMeteor.pass() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("You are already ready!");
        if (chooseShipPart.get(game.getPlayerIndex(player)))
            throw new IllegalStateException("You have to choose a part of the ship now!");
        if(getDefended().get(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose!");

        game.processPlayerAction(player.getNickname(), "takeMeteorDamage", () -> {
            BatteryComponent usedComponent = getUsedComponent(player);
            if (usedComponent != null) {
                usedComponent.addBattery();
                removeUsedComponent(player);
            }

            setDefended(playerIndex, 2);

            game.fireTuiMessage(player.getNickname() + " chose to take meteor damage instead of using shield.");
            game.notifyAllViews("playerAction", player.getNickname(), "takeMeteorDamage",
                    player.getNickname() + " took meteor damage");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "takeMeteorDamage");
    }

    @Override
    public void choosePartShip(Player player, int choice) {
        System.out.println("[SERVER] DefendSmallMeteor.choosePartShip() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (!chooseShipPart.get(playerIndex))
            throw new IllegalStateException("Not the time to choose ship part!");

        game.processPlayerAction(player.getNickname(), "chooseShipPart", () -> {
            chooseShipPart.set(playerIndex, false);
            shipPart = null;

            game.fireTuiMessage(player.getNickname() + " chose which part of the ship to sacrifice to the meteor.");
            game.notifyAllViews("playerAction", player.getNickname(), "chooseShipPart",
                    player.getNickname() + " chose ship part for meteor damage");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "chooseShipPart");
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        System.out.println("[SERVER] DefendSmallMeteor.activate() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if(getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Not your time to choose!");
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (chooseShipPart.get(playerIndex))
            throw new IllegalStateException("You have to choose a part of the ship now!");

        game.processPlayerAction(player.getNickname(), "activateShield", () -> {
            setUsedComponent(player, batteryComponent);
            batteryComponent.removeBattery();

            setDefended(playerIndex, 1);

            game.fireTuiMessage(player.getNickname() + " activated shield defense against the meteor!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateShield",
                    player.getNickname() + " activated shield defense");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "activateShield");
    }

    public void start(){
        initDefended();
        initReady();
        initUsedComponent();

        // - Chi non può difendersi (defended.add(0))
        // - Chi riesce a difendersi automaticamente (defended.add(1))
        // - Chi può potenzialmente difendersi con lo scudo (defended.add(2))
        for(int i = 0; i < game.getRanking().size(); i++){
            Ship ship = game.getRanking().get(i).getKey().getShip();
            List<MutablePair<Component, Point>> listShields = ship.getComponentType(Shield.class);
            int numBatteries = getNumBatteries(ship);
            boolean defended = false;
            switch(direction.getDirection()){
                case 0:
                    for(int j = 4; j < 11; j++) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            variable = j;
                            Component component = ship.getComponent(j, diceResult);
                            if (component.getFront().equals(SMOOTH)) {
                                setDefended(i, 1);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(numBatteries > 0){
                            for (MutablePair<Component, Point> listShield : listShields) {
                                Shield shield = (Shield) listShield.getKey();
                                if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                    setDefended(i, 2);
                                    defended = true;
                                    break;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                shipPart.set(i, ship.loseComponent(variable, diceResult));
                                if (shipPart != null) {
                                    chooseShipPart.set(i, true);
                                    game.fireTuiMessage("You have to choose a part of the ship!");
                                }
                            }
                        }
                        else{
                            setDefended(i, 0);
                            shipPart.set(i, ship.loseComponent(variable, diceResult));
                            if (shipPart != null) {
                                chooseShipPart.set(i, true);
                                game.fireTuiMessage("You have to choose a part of the ship!");
                            }
                        }
                    }
                    break;

                case 1:
                    for(int j = 10; j > 3; j--) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            variable = j;
                            Component component = ship.getComponent(diceResult, j);
                            if (component.getRight().equals(SMOOTH)){
                                setDefended(i, 1);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(numBatteries > 0){
                            for (MutablePair<Component, Point> listShield : listShields) {
                                Shield shield = (Shield) listShield.getKey();
                                if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                    setDefended(i, 2);
                                    defended = true;
                                    break;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                shipPart.set(i, ship.loseComponent(diceResult, variable));
                                if (shipPart != null) {
                                    chooseShipPart.set(i, true);
                                    game.fireTuiMessage("You have to choose a part of the ship!");
                                }
                            }
                        }
                        else{
                            setDefended(i, 0);
                            shipPart.set(i, ship.loseComponent(diceResult, variable));
                            if (shipPart != null) {
                                chooseShipPart.set(i, true);
                                game.fireTuiMessage("You have to choose a part of the ship!");
                            }
                        }
                    }
                    break;

                case 2:
                    for(int j = 10; j > 4; j--) {
                        if (ship.getComponent(j, diceResult).getId() != -1 && ship.getComponent(j, diceResult).getId() != -2) {
                            variable = j;
                            Component component = ship.getComponent(j, diceResult);
                            if (component.getBack().equals(SMOOTH)){
                                setDefended(i, 1);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(numBatteries > 0){
                            for (MutablePair<Component, Point> listShield : listShields) {
                                Shield shield = (Shield) listShield.getKey();
                                if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                    setDefended(i, 2);
                                    defended = true;
                                    break;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                shipPart.set(i, ship.loseComponent(variable, diceResult));
                                if (shipPart != null) {
                                    chooseShipPart.set(i, true);
                                    game.fireTuiMessage("You have to choose a part of the ship!");
                                }
                            }
                        }else{
                            setDefended(i, 0);
                            shipPart.set(i, ship.loseComponent(variable, diceResult));
                            if (shipPart != null) {
                                chooseShipPart.set(i, true);
                                game.fireTuiMessage("You have to choose a part of the ship!");
                            }
                        }
                    }
                    break;

                case 3:
                    for(int j = 4; j < 11; j++) {
                        if (ship.getComponent(diceResult, j).getId() != -1 && ship.getComponent(diceResult, j).getId() != -2) {
                            this.variable = j;
                            Component component = ship.getComponent(diceResult, j);
                            if (component.getLeft() == SMOOTH){
                                setDefended(i, 1);
                                defended = true;
                                break;
                            }
                        }
                    }
                    if(!defended){
                        if(numBatteries > 0){
                            for (MutablePair<Component, Point> listShield : listShields) {
                                Shield shield = (Shield) listShield.getKey();
                                if (shield.getDir1() == direction.getDirection() || shield.getDir2() == direction.getDirection()) {
                                    setDefended(i, 2);
                                    defended = true;
                                    break;
                                }
                            }
                            if(!defended){
                                setDefended(i, 0);
                                shipPart.set(i, ship.loseComponent(diceResult, variable));
                                if (shipPart != null) {
                                    chooseShipPart.set(i, true);
                                    game.fireTuiMessage("You have to choose a part of the ship!");
                                }
                            }
                        }else {
                            setDefended(i, 0);
                            shipPart.set(i, ship.loseComponent(diceResult, variable));
                            if (shipPart != null) {
                                chooseShipPart.set(i, true);
                                game.fireTuiMessage("You have to choose a part of the ship!");
                            }
                        }
                    }
                    break;
            }
        }
    }


    @Override
    public void throwDices(Player player){
        System.out.println("[SERVER] DefendSmallMeteor.throwDices() called by " + player.getNickname());
        String firstPlayer = game.getRanking().getFirst().getKey().getNickname();
        if(!allowedToChoose(player, 0))
            throw new IllegalStateException("Only " + firstPlayer + " can throw the dices");
        if(dicesThrown)
            throw new IllegalStateException("Dices already thrown!");

        game.processPlayerAction(player.getNickname(), "dicesThrown", () -> {
            setDiceResult();
            Point diceResultPoint = getDiceResult();
            diceResult = diceResultPoint.x + diceResultPoint.y;
            dicesThrown = true;
            start();
            game.fireTuiMessage(player.getNickname() + " threw the dices");
            game.notifyAllViews("playerAction", player.getNickname(), "dicesThrown",
                    player.getNickname() + " threw the dices");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

    }

    @Override
    public String stateToString(){
        return "Defend Small Meteor";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setStateName(stateToString());
        try {
            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setMeteorSwarmCard(cardData);
            }

            snapshot.setDices(diceResult);
            snapshot.setChooseShipPartList(chooseShipPart);
            snapshot.setShipPartsList(shipPart);
            snapshot.setCanUseShield(getDefended());
            snapshot.setNeedsDiceThrow(!dicesThrown);
            snapshot.setRanking(game.getRanking());
            snapshot.setCurrentCannonFireDirection(direction.getDirection());

            List<String> readyPlayerNames = new ArrayList<>();
            for(Integer i : getReady()){
                readyPlayerNames.add(game.getRanking().get(i).getKey().getNickname());
            }
            snapshot.setReadyPlayers(readyPlayerNames);
            
            // Aggiungi dati di tutti i giocatori
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);
            
        } catch (Exception e) {
            System.err.println("Error populating DefendSmallMeteor snapshot: " + e.getMessage());
            e.printStackTrace();
        }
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

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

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
    public void shiftClockWise90(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void takeBookedComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }
}
