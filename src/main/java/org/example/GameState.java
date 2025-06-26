package org.example;

import java.awt.Color;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.Network.DTO.GameStateSnapshot;
import org.example.Network.DTO.PlayerShipData;

public abstract class GameState {
    public Game game;

    public GameState(Game game) {
        this.game = game;
    }

    public Game getGame() {return this.game;}

    // METODI ABSTRACT ESISTENTI
    public abstract String stateToString();

    protected PlayerShipData convertPlayerToShipData(Player player) {
        PlayerShipData shipData = new PlayerShipData();

        try {
            shipData.setPlayerNickname(player.getNickname());
            shipData.setPlayerColor(getColorString(player.getColor()));
            shipData.setCredit(player.getCredit());

            if (player.getShip() != null) {
                shipData.setNumAstronaut(player.getShip().getNumAstronaut());
                shipData.setExposedConnectors(player.getShip().getExposedConnectors());
            }
        } catch (Exception e) {
            System.err.println("Errore nella conversione del giocatore: " + e.getMessage());
        }

        return shipData;
    }

    protected String getColorString(Color color) {
        if (color == null) return "unknown";
        if (color.equals(Color.RED)) return "red";
        if (color.equals(Color.BLUE)) return "blue";
        if (color.equals(Color.GREEN)) return "green";
        if (color.equals(Color.YELLOW)) return "yellow";
        if (color.equals(Color.BLACK)) return "black";
        if (color.equals(Color.WHITE)) return "white";
        return "unknown";
    }

    /**
     * Popola uno snapshot dello stato specifico per permettere alla TUI di accedere agli attributi dello stato
     * @param snapshot Lo snapshot del gioco da popolare con informazioni specifiche dello stato
     */
    public abstract void populateStateSnapshot(GameStateSnapshot snapshot);

    public abstract void activate(Player player, BatteryComponent batteryComponent);
    public abstract void addAstronaut(Player player, Cabine cabin);
    public abstract void addCargo(Player player, Color color, CargoHold cargoHold);

    public abstract void bookComponent(Player player);

    public abstract void chooseBattery(Player player, BatteryComponent batteryComponent);
    public abstract void chooseCabine(Player player, Cabine cabine);
    public abstract void chooseDoubleEngine(Player player, DoubleEngine doubleEngine);
    public abstract void choosePlanet(Player player, int indexOfPlanet);
    public abstract void choosePartShip(Player player, int choice);

    public abstract void declareDoubleCannon(Player player, DoubleCannon cannon);
    public abstract AdventureCard drawCard(Player player);

    public abstract void finishShip(Player player, int position);

    public abstract void hideEnemyShip(Player player);

    public abstract void leaveComponent(Player player);
    public abstract void leaveDeck(Player player);

    public abstract void pass(Player player);
    public abstract List<AdventureCard> pickDeck(Player player, int deckIndex);
    public abstract void putComponent(Player player, int x, int y);

    public abstract void ready(Player player);
    public abstract void removeAstronaut(Player player, Cabine cabine);
    public abstract void removeBattery(Player player, BatteryComponent battery);
    public abstract void removeCargo(Player player, Color color, CargoHold cargoHold);
    public abstract void removeComponent(Player player, int x, int y);

    public abstract void shiftClockWise90(Player player);
    public abstract void takeComponent(Player player);
    public abstract void takeBookedComponent(Player player, int index);
    public abstract String takeUncoveredComponent(Player player, int index);
    public abstract void throwDices(Player player);
    public abstract void throwComponent(Player player);

    public abstract void viewShip(Player player, String playerName);

    public boolean allowedToChoose(Player player, int allowedIndex){return game.getPlayerIndex(player) == allowedIndex;}
}
