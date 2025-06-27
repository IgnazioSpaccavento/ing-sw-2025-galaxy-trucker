package org.example.States.Pirates;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Components.Shield;
import org.example.DataStructures.MutablePair;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class SmallCannonFireState extends PiratesState{
    private final Pirates card;
    private final int currentPlayer;
    private final CannonFire cannonFire;
    private List<List<Point>> shipPart;
    private boolean chooseShipPart = false;
    private final List<Player> readyPlayers = new ArrayList<>();
    private HashMap<Player, Boolean> hasShield;

    int diceResult;
    boolean needsThrown = true;

    public SmallCannonFireState(Game game, Pirates card, int currentPlayer, CannonFire cannonFire) {
        super(game);
        this.game = game;
        this.card = card;
        this.currentPlayer = currentPlayer;
        this.cannonFire = cannonFire;
        hasShield = new HashMap<>();
    }

    @Override
    public void throwDices(Player player){
        if (!player.equals(card.getDefeatedPlayers().getFirst())) {
            throw new IllegalStateException("It's not your turn to throw dice!");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (!needsThrown) {
            throw new IllegalStateException("Dice already thrown!");
        }

        game.processPlayerAction(player.getNickname(), "throwDices", () -> {
            diceResult = player.throwDices();
            card.setDices(diceResult);
            System.out.println("SERVER: SmallCannonFireState diceResult: " + diceResult);
            needsThrown = false;

            game.fireTuiMessage(player.getNickname() + " rolled: " + diceResult);
            game.notifyAllViews("playerAction", player.getNickname(), "throwDices",
                    "Dice thrown: " + diceResult);
        });
    }

    @Override
    public void pass(Player player){
        if (!card.getDefeatedPlayers().contains(player)) {
            throw new IllegalStateException("You are not in the defeated players!");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (needsThrown) {
            throw new IllegalStateException("Dice must be thrown first!");
        }

        game.processPlayerAction(player.getNickname(), "pass", () -> {
            readyPlayers.add(player);
            game.fireTuiMessage(player.getNickname() + " accepted the cannon fire damage!");
            game.notifyAllViews("playerAction", player.getNickname(), "pass",
                    "Accepted cannon fire damage");
        });
    }

    @Override
    public void activate(Player player, BatteryComponent battery) {
        if (!card.getDefeatedPlayers().contains(player)) {
            throw new IllegalStateException("You are not in the defeated players!");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (needsThrown) {
            throw new IllegalStateException("Dice must be thrown first!");
        }

        if(battery.getAvailability() == 0){
            throw new IllegalArgumentException("Battery is empty!");
        }

        List<MutablePair<Component, Point>> listShield = player.getShip().getComponentType(Shield.class);
        for(MutablePair<Component, Point> pair : listShield){
            Shield shield = (Shield) pair.getKey();
            if (shield.getDir1() == cannonFire.getDirection().getDirection() || shield.getDir2() == cannonFire.getDirection().getDirection()) {
                hasShield.put(player, true);
                break;
            }
        }
        if (!hasShield.get(player)) {
            throw new IllegalArgumentException(player.getNickname() + "You don't have a shield in the right direction");
        }

        game.processPlayerAction(player.getNickname(), "activateShield", () -> {
            battery.removeBattery();
            game.fireTuiMessage(player.getNickname() + " activated shield to deflect the cannon fire!");
            game.notifyAllViews("playerAction", player.getNickname(), "activateShield",
                    "Shield activated - cannon fire deflected");
        });
    }

    @Override
    public void choosePartShip(Player player, int choice) {
        if (!chooseShipPart) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }
        if (shipPart == null || choice < 0 || choice >= shipPart.size()) {
            throw new IllegalArgumentException("index of the choice invalid");
        }
        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(shipPart.get(choice));
            chooseShipPart = false;

            game.fireTuiMessage(player.getNickname() + " chose ship part " + choice + " successfully!");
            game.notifyAllViews("playerAction", player.getNickname(), "choosePartShip", "Ship part " + choice + " chosen");
        });
    }

    @Override
    public void ready(Player player) {
        if (!card.getDefeatedPlayers().contains(player)) {
            throw new IllegalStateException("You are not in the defeated players!");
        }

        if (readyPlayers.contains(player)) {
            throw new IllegalStateException("You're already ready!");
        }

        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship first!");
        }

        game.processPlayerAction(player.getNickname(), "ready", () -> {
            readyPlayers.add(player);

            game.fireTuiMessage("✅ " + player.getNickname() + " confirmed cannon fire damage!");
            game.notifyAllViews("playerAction", player.getNickname(), "ready",
                    player.getNickname() + " confirmed damage");

            if (readyPlayers.size() == card.getDefeatedPlayers().size()) {
                for (Player defeatedPlayer : card.getDefeatedPlayers()) {
                    if (!hasShield.containsKey(defeatedPlayer)) {
                        performCannonAttack(defeatedPlayer);
                    }
                }
                game.fireTuiMessage("🎯 All players have confirmed the cannon fire damage. Pirates attack completed!");
                card.nextState();
            }
        });
    }

    @Override
    public String stateToString(){
        return "Small Cannon Fire";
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
                snapshot.setPiratesCard(cardData);
            }

            snapshot.setCurrentPlayer(game.getRanking().get(currentPlayer).getKey());
            snapshot.setNeedsDiceThrow(needsThrown);
            snapshot.setDices(diceResult);
            snapshot.setChooseShipPart(chooseShipPart);
            snapshot.setCurrentCannonFireDimension(cannonFire.getDimension().getDim());
            snapshot.setCurrentCannonFireDirection(cannonFire.getDirection().getDirection());

            List<String> readyPlayerNames = new ArrayList<>();
            for (Player player : readyPlayers) {
                readyPlayerNames.add(player.getNickname());
            }
            snapshot.setReadyPlayers(readyPlayerNames);

            Map<String, PlayerShipData> allPlayersData = new HashMap<>();
            for (Player player : game.getPlayers()) {
                PlayerShipData playerData = new PlayerShipData();
                playerData.setPlayerNickname(player.getNickname());
                playerData.setPlayerColor(getColorString(player.getColor()));
                playerData.setCredit(player.getCredit());
                if (player.getShip() != null) {
                    playerData.setNumAstronaut(player.getShip().getNumAstronaut());
                    playerData.setExposedConnectors(player.getShip().getExposedConnectors());
                }
                allPlayersData.put(player.getNickname(), playerData);
            }
            snapshot.setAllPlayersData(allPlayersData);

            System.out.println("SERVER: SmallCannonFireState snapshot populated");
        } catch (Exception e) {
            System.err.println("Errore nel popolare SmallCannonFireState snapshot: " + e.getMessage());
        }
    }

    private void handleComponentDestruction(Player player, int line, int column) {
        shipPart = player.getShip().loseComponent(line, column);
        if (shipPart != null) {
            chooseShipPart = true;
            game.fireTuiMessage(player.getNickname() + " - Component destroyed at (" + line + "," + column +
                    ")! Choose a ship part to keep!");
        } else {
            game.fireTuiMessage(player.getNickname() + " - Component at (" + line + "," + column +
                    ") was destroyed!");
        }
    }

    private void performCannonAttack(Player player) {
        Point vulnerablePoint = player.getShip().getVulnerableComponent(diceResult, cannonFire.getDirection());

        if (vulnerablePoint != null) {
            handleComponentDestruction(player, vulnerablePoint.x, vulnerablePoint.y);
        } else {
            game.fireTuiMessage("Small cannon fire missed! No component hit at position " + diceResult +
                    " from " + cannonFire.getDirection());
        }
    }


    public List<Player> getReadyPlayers() {
        return new ArrayList<>(readyPlayers);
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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

}
