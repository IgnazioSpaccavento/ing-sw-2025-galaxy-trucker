package org.example;

import java.awt.Color;
import java.util.List;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;

/**
 * Controller class for managing game actions and delegating them to the current game state.
 * Provides methods for all possible player actions, acting as an interface between the UI and the game logic.
 */
public class GameController {
    /**
     * The game instance managed by this controller.
     */
    public Game game;

    /**
     * Constructs a GameController for the given game.
     *
     * @param game the game instance to control
     */
    public GameController(Game game) {
        this.game = game;
    }

    /**
     * Activates a battery component for the given player.
     *
     * @param player  the player performing the action
     * @param battery the battery component to activate
     */
    public void activate(Player player, BatteryComponent battery) {game.getCurrState().activate(player, battery);}

    /**
     * Adds an astronaut to the specified cabin for the player.
     *
     * @param player the player performing the action
     * @param cabin  the cabin to add the astronaut to
     */
    public void addAstronaut(Player player, Cabine cabin) {game.getCurrState().addAstronaut(player, cabin);}

    /**
     * Adds cargo of a specific color to the specified cargo hold for the player.
     *
     * @param player the player performing the action
     * @param color  the color of the cargo
     * @param cabin  the cargo hold to add the cargo to
     */
    public void addCargo(Player player, Color color, CargoHold cabin) {game.getCurrState().addCargo(player, color, cabin);}

    /**
     * Books a component for the player.
     *
     * @param player the player performing the action
     */
    public void bookComponent(Player player) {game.getCurrState().bookComponent(player);}

    /**
     * Allows the player to choose a cabin.
     *
     * @param player the player performing the action
     * @param cabine the cabin to choose
     */
    public void chooseCabine(Player player, Cabine cabine){game.getCurrState().chooseCabine(player, cabine);}

    /**
     * Allows the player to choose a double engine.
     *
     * @param player      the player performing the action
     * @param doubleEngine the double engine to choose
     */
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine) {game.getCurrState().chooseDoubleEngine(player, doubleEngine);}

    /**
     * Allows the player to choose a planet by its index.
     *
     * @param player        the player performing the action
     * @param indexOfPlanet the index of the planet to choose
     */
    public void choosePlanet(Player player, int indexOfPlanet) {game.getCurrState().choosePlanet(player, indexOfPlanet);}

    /**
     * Allows the player to choose a part of the ship.
     *
     * @param player the player performing the action
     * @param choice the part of the ship to choose
     */
    public  void choosePartShip(Player player, int choice) {game.getCurrState().choosePartShip(player, choice);};

    /**
     * Allows the player to choose a battery component.
     *
     * @param player  the player performing the action
     * @param battery the battery component to choose
     */
    public void chooseBattery(Player player, BatteryComponent battery) {game.getCurrState().chooseBattery(player, battery);}

    /**
     * Declares a double cannon for the player.
     *
     * @param player         the player performing the action
     * @param cannonComponent the double cannon to declare
     */
    public void declareDoubleCannon(Player player, DoubleCannon cannonComponent) {game.getCurrState().declareDoubleCannon(player, cannonComponent);}

    /**
     * Draws an adventure card for the player.
     *
     * @param player the player drawing the card
     * @return the drawn AdventureCard
     */
    public AdventureCard drawCard(Player player) {return game.getCurrState().drawCard(player);}

    /**
     * Finishes the ship for the player at the specified position.
     *
     * @param player   the player finishing the ship
     * @param position the position to finish the ship at
     */
    public void finishShip(Player player, int position) {game.getCurrState().finishShip(player, position);}

    /**
     * Allows the player to leave a component.
     *
     * @param player the player performing the action
     */
    public void leaveComponent(Player player) {game.getCurrState().leaveComponent(player);}

    /**
     * Allows the player to leave the deck.
     *
     * @param player the player performing the action
     */
    public void leaveDeck(Player player) {game.getCurrState().leaveDeck(player);}

    /**
     * Passes the turn for the player.
     *
     * @param player the player passing the turn
     */
    public void pass(Player player) {game.getCurrState().pass(player);}

    /**
     * Allows the player to pick a deck by its index.
     *
     * @param player    the player performing the action
     * @param deckIndex the index of the deck to pick
     * @return the list of AdventureCards picked
     */
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {return game.getCurrState().pickDeck(player, deckIndex);}

    /**
     * Puts a component at the specified coordinates for the player.
     *
     * @param player the player performing the action
     * @param x      the x coordinate
     * @param y      the y coordinate
     */
    public void putComponent(Player player, int x, int y) {game.getCurrState().putComponent(player, x, y);}

    /**
     * Marks the player as ready.
     *
     * @param player the player performing the action
     */
    public void ready(Player player) {game.getCurrState().ready(player);}

    /**
     * Removes an astronaut from the specified cabin for the player.
     *
     * @param player the player performing the action
     * @param cabine the cabin to remove the astronaut from
     */
    public void removeAstronaut(Player player, Cabine cabine) {game.getCurrState().removeAstronaut(player, cabine);}

    /**
     * Removes a battery component for the player.
     *
     * @param player  the player performing the action
     * @param battery the battery component to remove
     */
    public void removeBattery(Player player, BatteryComponent battery) {game.getCurrState().removeBattery(player, battery);}

    /**
     * Removes cargo of a specific color from the specified cargo hold for the player.
     *
     * @param player    the player performing the action
     * @param color     the color of the cargo to remove
     * @param cargoHold the cargo hold to remove the cargo from
     */
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {game.getCurrState().removeCargo(player, color, cargoHold);}

    /**
     * Removes a component at the specified coordinates for the player.
     *
     * @param player the player performing the action
     * @param x      the x coordinate
     * @param y      the y coordinate
     */
    public void removeComponent(Player player, int x, int y) {game.getCurrState().removeComponent(player, x, y);}

    /**
     * Rotates the player's ship 90 degrees clockwise.
     *
     * @param player the player performing the action
     */
    public void shiftClockWise90(Player player) {game.getCurrState().shiftClockWise90(player);}

    /**
     * Allows the player to take a booked component by its index.
     *
     * @param player the player performing the action
     * @param index  the index of the booked component
     */
    public void takeBookedComponent(Player player, int index){game.getCurrState().takeBookedComponent(player, index);}

    /**
     * Allows the player to take a component.
     *
     * @param player the player performing the action
     */
    public void takeComponent(Player player) {game.getCurrState().takeComponent(player);}

    /**
     * Throws the dice for the player.
     *
     * @param player the player performing the action
     */
    public void throwDices(Player player) {game.getCurrState().throwDices(player);}

    /**
     * Allows the player to throw a component.
     *
     * @param player the player performing the action
     */
    public void throwComponent(Player player) {game.getCurrState().throwComponent(player);}

    /**
     * Allows the player to take an uncovered component by its index.
     *
     * @param player the player performing the action
     * @param index  the index of the uncovered component
     * @return a string describing the result of the action
     */
    public String takeUncoveredComponent(Player player, int index) {return game.getCurrState().takeUncoveredComponent(player, index);}

    /**
     * Allows the player to view another player's ship.
     *
     * @param player       the player performing the action
     * @param targetPlayer the nickname of the target player
     */
    public void viewShip(Player player, String targetPlayer) {game.getCurrState().viewShip(player, targetPlayer);}

    /**
     * Hides the enemy ship view for the player.
     *
     * @param player the player performing the action
     */
    public void hideEnemyShip(Player player) {game.getCurrState().hideEnemyShip(player);}
}