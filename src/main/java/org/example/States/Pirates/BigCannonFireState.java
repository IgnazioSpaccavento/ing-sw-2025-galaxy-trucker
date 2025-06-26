package org.example.States.Pirates;

import java.awt.Color;
import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.example.AdventureCard.AdventureCard;
import org.example.AdventureCard.ExternalAttack.CannonFire;
import org.example.AdventureCard.Pirates;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import static org.example.EnumerationType.Direction.BACK;
import static org.example.EnumerationType.Direction.FRONT;
import static org.example.EnumerationType.Direction.LEFT;
import static org.example.EnumerationType.Direction.RIGHT;
import org.example.Game;
import org.example.Network.DTO.AdventureCardData;
import org.example.Network.DTO.AdventureCardDataFactory;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;
import org.example.Player;

public class BigCannonFireState extends PiratesState {
    private final Pirates card;
    private final CannonFire cannonFire;
    private List<List<Point>> shipPart;
    private boolean chooseShipPart = false;
    private final List<Player> readyPlayers = new ArrayList<>();
    private boolean allPlayersReady = false;
    boolean needsThrown = true;
    int diceResult = 0;

    public BigCannonFireState(Game game, Pirates card, int currentPlayer, CannonFire cannonFire) {
        super(game);
        this.card = card;
        this.cannonFire = cannonFire;
    }

    @Override
    public void choosePartShip(Player player, int choice) {
        if (!chooseShipPart) {
            throw new IllegalStateException("You don't have to choose a part of the ship now!");
        }
        if (shipPart == null || choice < 0 || choice >= shipPart.size()) {
            throw new IllegalArgumentException("index of the choice invalid");
        }
        if (needsThrown) {
            throw new IllegalStateException("Dice must be thrown first!");
        }
        game.processPlayerAction(player.getNickname(), "choosePartShip", () -> {
            player.getShip().choosePart(shipPart.get(choice));
            chooseShipPart = false;

            game.fireTuiMessage(player.getNickname() + " chose ship part " + choice + " successfully!");
            game.notifyAllViews("playerAction", player.getNickname(), "choosePartShip",
                    "Ship part " + choice + " chosen");
        });

        game.forceSnapshotUpdate(player.getNickname(), "choosePartShip");

    }

    @Override
    public void throwDices(Player player) {
        if (!player.equals(card.getDefeatedPlayers().getFirst())) {
            throw new IllegalStateException("Only the first defeated player can throw dice!");
        }
        if (chooseShipPart) {
            throw new IllegalStateException("You have to choose a part of the ship now!");
        }
        if (!needsThrown) {
            throw new IllegalStateException("Dice already thrown!");
        }

        game.processPlayerAction(player.getNickname(), "throwDices", () -> {
            needsThrown = false;
            diceResult = player.throwDices();
            game.fireTuiMessage(player.getNickname() + " (first defeated) rolled: " + diceResult);

            attackAllDefeatedPlayers();

            game.notifyAllViews("playerAction", player.getNickname(), "throwDices",
                    "Dice thrown: " + diceResult);
        });

        game.forceSnapshotUpdate(player.getNickname(), "throwDices");
    }

    @Override
    public void ready(Player player) {
        if (!card.getDefeatedPlayers().contains(player)) {
            throw new IllegalStateException("You are not in the defeated players!");
        }

        if (needsThrown) {
            throw new IllegalStateException("Dice must be thrown first!");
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
                allPlayersReady = true;
                game.fireTuiMessage("🎯 All players have confirmed the cannon fire damage. Pirates attack completed!");
                card.nextState();
            }
        });

        game.forceSnapshotUpdate(player.getNickname(), "ready");
    }

    private void attackAllDefeatedPlayers() {
        for (Player defeatedPlayer : card.getDefeatedPlayers()) {
            performCannonAttack(defeatedPlayer);
        }
    }

    private void performCannonAttack(Player player) {
        Point vulnerablePoint = player.getShip().getVulnerableComponent(diceResult, cannonFire.getDirection());

        if (vulnerablePoint != null) {
            handleComponentDestruction(player, vulnerablePoint.x, vulnerablePoint.y);
        } else {
            game.fireTuiMessage("Cannon fire missed! No component hit at position " + diceResult +
                    " from " + cannonFire.getDirection());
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

    @Override
    public String stateToString() {
        return "Big Cannon Fire";
    }

    @Override
    public void populateStateSnapshot(GameStateSnapshot snapshot) {
        snapshot.setRanking(game.getRanking());
        try {
            snapshot.setTimestamp(System.currentTimeMillis());

            if (card != null) {
                AdventureCardData cardData = AdventureCardDataFactory.createAdventureCardData(card);
                snapshot.setPiratesCard(cardData);

                int currentPlayerIndex = card.getCurrentPlayerCannon();
                if (currentPlayerIndex >= 0 && currentPlayerIndex < game.getRanking().size()) {
                    snapshot.setCurrentPlayer(game.getRanking().get(currentPlayerIndex).getKey());
                }

                snapshot.setChooseShipPart(chooseShipPart);
                snapshot.setCurrentCannonFireDirection(cannonFire.getDirection().getDirection());
                snapshot.setCurrentCannonFireDimension(cannonFire.getDimension().getDim());
                snapshot.setDices(getCurrentDiceValue());
                snapshot.setShipParts(shipPart);

                List<String> readyPlayerNames = new ArrayList<>();
                for (Player player : readyPlayers) {
                    readyPlayerNames.add(player.getNickname());
                }
                snapshot.setReadyPlayers(readyPlayerNames);

                Map<String, PlayerShipData> allPlayersData = new HashMap<>();
                for (Player player : game.getPlayers()) {
                    PlayerShipData playerData = convertPlayerToShipData(player);
                    allPlayersData.put(player.getNickname(), playerData);
                }
                snapshot.setAllPlayersData(allPlayersData);
            }
        } catch (Exception e) {
            System.err.println("Errore durante il popolamento dello snapshot: " + e.getMessage());
        }
    }

    public Pirates getCard() {
        return card;
    }

    public boolean isPlayerTurn(Player player) {
        return card.checkPlayerCannon(player);
    }

    public int getCurrentDiceValue() {
        return diceResult;
    }

    public boolean isAllPlayersReady() {
        return allPlayersReady;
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
    public String takeUncoveredComponent(Player player, int index) {
        throw new IllegalStateException("Wrong State");
    }

    @Override
    public void leaveDeck(Player player) {throw new IllegalStateException("Wrong State");}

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
    public void activate(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}

    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}

    @Override
    public void chooseBattery(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}

    @Override
    public void throwComponent(Player player) {throw new IllegalStateException("Wrong State");}

}
