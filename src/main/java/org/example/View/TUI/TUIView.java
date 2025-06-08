package org.example.View.TUI;

import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.GameState;
import org.example.View.TUI.StateViews.*;

public class TUIView {
    private final ShipTUIView shipView;
    private final Game game;
    private final Player player;

    public TUIView(Game game, Player player) {
        this.game = game;
        this.player = player;
        Ship ship = player.getShip();
        this.shipView = new ShipTUIView(ship);
        ship.addPropertyChangeListener(shipView);
    }

    public void renderGame() {
        System.out.println(shipView.renderLegend());
        System.out.println(shipView.renderShip());
        System.out.println(shipView.renderEnemyShip());
        renderStateView();
    }

    private void renderStateView() {
        GameState currentState = game.getCurrState();
        String stateName = currentState.stateToString();
        System.out.println("Current State: " + stateName);

        switch (stateName) {
            case "Ship Building" -> {
                ShipBuildingStateTUIView view = new ShipBuildingStateTUIView(player.getShip());
                System.out.println(view.renderInstructions());
                System.out.println(view.renderBookedComponent());
                System.out.println(view.renderTookComponent());
                System.out.println(view.renderAvailableCommands());
            }
            case "Draw Card" -> {
                DrawCardStateTUIView view = new DrawCardStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Populate Ship" -> {
                PopulateShipStateTUIView view = new PopulateShipStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "No Action" -> {
                NoActionStateTUIView view = new NoActionStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Declare Cannon Power Smugglers" -> {
                DeclareCannonPowerStateSmugglersTUIView view = new DeclareCannonPowerStateSmugglersTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Land Ship" -> {
                LandShipTUIView view = new LandShipTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "RemoveAstronaut" -> {
                RemoveAstronautStateTUIView view = new RemoveAstronautStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Cargo Station" -> {
                CargoStationTUIView view = new CargoStationTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Land Station" -> {
                LandStationTUIView view = new LandStationTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Declare Cannon" -> {
                DeclareCannonStateTUIView view = new DeclareCannonStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Defend Cannon Fire" -> {
                DefendCannonFireStateTUIView view = new DefendCannonFireStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "ChooseAstronaut" -> {
                ChooseAstronautStateTUIView view = new ChooseAstronautStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Declare Engine Power" -> {
                DeclareEnginePowerStateTUIView view = new DeclareEnginePowerStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Remove Cargo" -> {
                RemoveCargoStateTUIView view = new RemoveCargoStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Defend Big Meteor" -> {
                DefendBigMeteorTUIView view = new DefendBigMeteorTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Defend Small Meteor" -> {
                DefendSmallMeteorTUIView view = new DefendSmallMeteorTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Activate Engine" -> {
                ActivateEngineStateTUIView view = new ActivateEngineStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Big Cannon Fire" -> {
                BigCannonFireStateTUIView view = new BigCannonFireStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Choose To Attack Pirates" -> {
                ChooseToAttackStatePiratesTUIView view = new ChooseToAttackStatePiratesTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Declare Cannon Power Pirates" -> {
                DeclareCannonPowerStatePiratesTUIView view = new DeclareCannonPowerStatePiratesTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Small Cannon Fire" -> {
                SmallCannonFireStateTUIView view = new SmallCannonFireStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "LandPlanet" -> {
                LandPlanetTUIView view = new LandPlanetTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Planet Cargo" -> {
                PlanetCargoTUIView view = new PlanetCargoTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "ChooseToAttackStateSlavers" -> {
                ChooseToAttackStateSlaversTUIView view = new ChooseToAttackStateSlaversTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Declare Cannon Power Slavers" -> {
                DeclareCannonPowerStateSlaversTUIView view = new DeclareCannonPowerStateSlaversTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Defeat Slavers" -> {
                DefeatSlaversStateTUIView view = new DefeatSlaversStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "ChooseToAttackStateSmugglers" -> {
                ChooseToAttackStateSmugglersTUIView view = new ChooseToAttackStateSmugglersTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Defeat Smugglers" -> {
                DefeatSmugglersStateTUIView view = new DefeatSmugglersStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            case "Victory Smugglers" -> {
                VictorySmugglersStateTUIView view = new VictorySmugglersStateTUIView();
                System.out.println(view.renderInstructions());
                System.out.println(view.renderAvailableCommands());
            }
            default -> {
                System.out.println("No view available for this state");
            }

        }
    }
}
