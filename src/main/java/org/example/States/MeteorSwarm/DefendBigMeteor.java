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
import org.example.Components.SingleCannon;
import org.example.DataStructures.MutablePair;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import org.example.EnumerationType.Direction;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;
import org.example.Ship.Ship;

public class DefendBigMeteor extends MeteorSwarmState{
    private final Direction direction;
    private final MeteorSwarm card;
    private int diceResult;
    private int variable;

    public DefendBigMeteor(Game game, Direction direction, MeteorSwarm card){
        super(game);
        this.direction = direction;
        this.card = card;
        for(int i = 0; i < game.getNumPlayers(); i++){
            shipPart.add(i, null);
            chooseShipPart.add(false);
        }
    }

    @Override
    public void ready(Player player) {
        System.out.println("[SERVER] DefendBigMeteor.ready() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (getReady().get(playerIndex) == 1)
            throw new IllegalStateException("Already ready");
        if (chooseShipPart.get(playerIndex)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }

        game.processPlayerAction(player.getNickname(), "readyBigMeteorDefense", () -> {
            setReady(playerIndex);
            if (allReady()) {
                boolean flag = true;
                for (int i = 0; i < getReadySize(); i++) {
                    Player currentPlayer = game.getRanking().get(i).getKey();
                    if (getDefended(i) == 0 || getDefended(i) == 2) {
                        if (direction.getDirection() % 2 == 0) {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.set(i, true);
                                flag = false;
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        } else {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.set(i, true);
                                flag = false;
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        }
                    }
                }
                if(flag)
                    card.nextState();
            }

            game.fireTuiMessage(player.getNickname() + " is ready for big meteor defense!");
            game.notifyAllViews("playerAction", player.getNickname(), "readyBigMeteorDefense",
                    player.getNickname() + " ready for meteor defense");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });
        game.forceSnapshotUpdate(player.getNickname(), "readyBigMeteorDefense");
    }

    @Override
    public void pass(Player player){
        System.out.println("[SERVER] DefendBigMeteor.pass() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (getDefended(playerIndex) != 2 || getUsedComponent(player) == null)
            throw new IllegalStateException("You don't have to pass!");
        if (chooseShipPart.get(playerIndex))
            throw new IllegalStateException("You have to choose a part of the ship now!");


        game.processPlayerAction(player.getNickname(), "passBatteryUse", () -> {
            BatteryComponent usedComponent = getUsedComponent(player);
            int oldAvailability = usedComponent.getAvailability();
            usedComponent.setAvailable(oldAvailability + 1);
            getListUsedComponent().remove(playerIndex);

            setDefended(playerIndex, 2);

            setReady(playerIndex);
            if (allReady()) {
                boolean flag = true;
                for (int i = 0; i < getReadySize(); i++) {
                    Player currentPlayer = game.getRanking().get(i).getKey();
                    if (getDefended(i) == 0 || getDefended(i) == 2) {
                        if (direction.getDirection() % 2 == 0) {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.set(i, true);
                                flag = false;
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        } else {
                            List<List<Point>> broken = currentPlayer.getShip().loseComponent(variable, diceResult);
                            shipPart.set(i, broken);
                            if (broken != null) {
                                chooseShipPart.set(i, true);
                                flag = false;
                                game.fireTuiMessage(currentPlayer.getNickname() + " you have to choose a part of the ship!");
                            }
                        }
                    }
                }
                if(flag)
                    card.nextState();
            }
            game.fireTuiMessage(player.getNickname() + " decided not to use the battery for meteor defense");
            game.notifyAllViews("playerAction", player.getNickname(), "passBatteryUse", "Battery use declined");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "passBatteryUse");
    }

    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {
        System.out.println("[SERVER] DefendBigMeteor.activate() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if(!dicesThrown)
            throw new IllegalStateException("Throw the dices first");
        if (getDefended(playerIndex) != 2)
            throw new IllegalStateException("Not your time to choose");
        if (!(batteryComponent.getAvailability() > 0))
            throw new IllegalStateException("Not enough batteries");
        if (chooseShipPart.get(playerIndex)) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }

        game.processPlayerAction(player.getNickname(), "activateBatteryDefense", () -> {
            setUsedComponent(player, batteryComponent);
            batteryComponent.removeBattery();

            game.fireTuiMessage(player.getNickname() + " activated battery for meteor defense!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateBatteryDefense", "Battery activated for defense");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "activateBatteryDefense");
    }

    public void start(){
        initDefended();
        initReady();
        initUsedComponent();

        Point diceResultPoint = getDiceResult();
        diceResult = diceResultPoint.x + diceResultPoint.y;

        for(int i = 0; i < game.getRanking().size(); i++){
            Player currentPlayer = game.getRanking().get(i).getKey();
            Ship ship = currentPlayer.getShip();
            List<MutablePair<Component, Point>> listSingleCannon = ship.getComponentType(SingleCannon.class);
            List<MutablePair<Component, Point>> listDoubleCannon = ship.getComponentType(DoubleCannon.class);

            boolean defended = false;
            switch(direction.getDirection()){
                case 0:
                    for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                        Point coordinates = componentPointMutablePair.getValue();
                        SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                        if (cannon.getFront() == FUNCTION && coordinates.y == diceResult) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                    }
                    if(!defended){
                        for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                            Point coordinates = componentPointMutablePair.getValue();
                            DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                            if (doubleCannon.getFront() == FUNCTION && coordinates.y == diceResult) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    int emptyCount = 0;
                    if(!defended)
                        for(int j = 4; j < 11; j++)
                            if (ship.getComponent(j, diceResult).getId() == -1 && ship.getComponent(j, diceResult).getId() == -2)
                                emptyCount++;

                    if(emptyCount != 7 && !defended){
                        setDefended(i, 0);
                        List<List<Point>> broken = ship.loseComponent(variable, diceResult);
                        shipPart.set(i, broken);
                        if (broken != null) {
                            chooseShipPart.set(i, true);
                            game.fireTuiMessage("You have to choose a part of the ship!");
                        }
                    }
                    break;

                case 1:
                    for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                        Point coordinates = componentPointMutablePair.getValue();
                        SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                        if (cannon.getRight() == FUNCTION && coordinates.x == diceResult) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                        if (game.getLevel() == 2 && cannon.getRight() == FUNCTION && (coordinates.x == diceResult - 1 || coordinates.x == diceResult + 1)) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                    }
                    if(!defended){
                        for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                            Point coordinates = componentPointMutablePair.getValue();
                            DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                            if (doubleCannon.getRight() == FUNCTION && coordinates.x == diceResult) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                            if (game.getLevel() == 2 && doubleCannon.getRight() == FUNCTION && (coordinates.x == diceResult - 1 || coordinates.x == diceResult + 1)) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    emptyCount = 0;
                    if(!defended)
                        for(int j = 10; j > 4; j--)
                            if (ship.getComponent(diceResult, j).getId() == -1 && ship.getComponent(diceResult, j).getId() == -2)
                                emptyCount++;

                    if(emptyCount != 5 && !defended){
                        setDefended(i, 0);
                        List<List<Point>> broken = ship.loseComponent(diceResult, variable);
                        shipPart.set(i, broken);
                        if (broken != null) {
                            chooseShipPart.set(i, true);
                            game.fireTuiMessage("You have to choose a part of the ship!");
                        }
                    }
                    break;
                case 2:
                    for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                        Point coordinates = componentPointMutablePair.getValue();
                        SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                        if (cannon.getBack() == FUNCTION && coordinates.y == diceResult) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                    }
                    if(!defended) {
                        for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                            Point coordinates = componentPointMutablePair.getValue();
                            DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                            if (doubleCannon.getBack() == FUNCTION && coordinates.y == diceResult) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    emptyCount = 0;
                    if(!defended)
                        for(int j = 10; j > 4; j--)
                            if (ship.getComponent(j, diceResult).getId() == -1 && ship.getComponent(j, diceResult).getId()== -2)
                                emptyCount++;
                    if(emptyCount != 5 && !defended){
                        setDefended(i, 0);
                        List<List<Point>> broken = ship.loseComponent(variable, diceResult);
                        shipPart.set(i, broken);
                        if (broken != null) {
                            chooseShipPart.set(i, true);
                            game.fireTuiMessage("You have to choose a part of the ship!");
                        }
                    }
                    break;

                case 3:
                    for (MutablePair<Component, Point> componentPointMutablePair : listSingleCannon) {
                        Point coordinates = componentPointMutablePair.getValue();
                        SingleCannon cannon = (SingleCannon) componentPointMutablePair.getKey();
                        if (cannon.getLeft() == FUNCTION && coordinates.x == diceResult) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                        if (game.getLevel() == 2 && cannon.getLeft() == FUNCTION && (coordinates.x == diceResult - 1 || coordinates.x == diceResult + 1)) {
                            setDefended(i, 1);
                            defended = true;
                            break;
                        }
                    }
                    if(!defended) {
                        for (MutablePair<Component, Point> componentPointMutablePair : listDoubleCannon) {
                            Point coordinates = componentPointMutablePair.getValue();
                            DoubleCannon doubleCannon = (DoubleCannon) componentPointMutablePair.getKey();
                            if (doubleCannon.getLeft() == FUNCTION && coordinates.x == diceResult) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                            if (game.getLevel() == 2 && doubleCannon.getLeft() == FUNCTION && (coordinates.x == diceResult - 1 || coordinates.x == diceResult + 1)) {
                                setDefended(i, 2);
                                defended = true;
                                break;
                            }
                        }
                    }
                    emptyCount = 0;
                    if(!defended)
                        for(int j = 4; j < 10; j++)
                            if (ship.getComponent(diceResult, j).getId() == -1 && ship.getComponent(diceResult, j).getId() == -2)
                                emptyCount++;
                    if(emptyCount != 5 && !defended){
                        setDefended(i, 0);
                        List<List<Point>> broken = ship.loseComponent(diceResult, variable);
                        shipPart.set(i, broken);
                        if (broken != null) {
                            chooseShipPart.set(i, true);
                            game.fireTuiMessage("You have to choose a part of the ship!");
                        }
                    }
                    break;
            }
        }
    }
    @Override
    public void choosePartShip(Player player, int choice) {
        System.out.println("[SERVER] DefendBigMeteor.choosePartShip() called by " + player.getNickname());
        int playerIndex = game.getPlayerIndex(player);
        if (!chooseShipPart.get(playerIndex))
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        if (choice < 0 || choice >= shipPart.size())
            throw new IllegalArgumentException("Index of the choice invalid");

        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(shipPart.get(playerIndex).get(choice));
            chooseShipPart.set(playerIndex, false);

            boolean flag = true;
            for(Boolean b : chooseShipPart)
                if(b) flag = false;

            if(allReady() && flag)
                card.nextState();
            game.fireTuiMessage("Part of the ship choose successfully!");

            game.notifyAllViews("playerAction", player.getNickname(), "choosePartShip",
                    "Ship part " + choice + " chosen");
            propertyChangeSupport.firePropertyChange("gameState", null, this);
        });

        game.forceSnapshotUpdate(player.getNickname(), "choosePartShip");
    }

    @Override
    public void throwDices(Player player) {
        System.out.println("[SERVER] DefendBigMeteor.throwDices() called by " + player.getNickname());
        String firstPlayer = game.getRanking().getFirst().getKey().getNickname();
        if(!allowedToChoose(player, 0))
            throw new IllegalStateException("Only " + firstPlayer + " can throw the dices");
        if(dicesThrown)
            throw new IllegalStateException("Dices already thrown!");

        game.processPlayerAction(player.getNickname(), "dicesThrown", () -> {
            setDiceResult();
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
        return "Defend Big Meteor";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        long startTime = System.currentTimeMillis();
        try {
            snapshot.setStateName(stateToString());
            snapshot.setTimestamp(startTime);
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
            
            // Aggiungo i dati di tutti i giocatori per la vista TUI
            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = convertPlayerToShipData(player);
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: DefendBigMeteor snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare DefendBigMeteor snapshot: " + e.getMessage());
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
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}

    @Override
    public void bookComponent(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseCabine(Player player, Cabine cabine) {
        throw new IllegalStateException("Wrong state");
    }

    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {throw new IllegalStateException("Wrong State");}

    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}

    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}

    @Override
    public void finishShip(Player player, int position) {throw new IllegalStateException("Wrong State");}

    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}

    @Override
    public void leaveComponent(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void takeBookedComponent(Player player, int index) {throw new IllegalStateException("Wrong State");}

    @Override
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}
}
