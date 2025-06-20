package org.example.View.TUI;

import java.util.ArrayList;
import java.util.List;

import org.example.Components.Component;
import org.example.Game;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.StateViews.ActivateEngineStateTUIView;
import org.example.View.TUI.StateViews.BigCannonFireStateTUIView;
import org.example.View.TUI.StateViews.CargoStationTUIView;
import org.example.View.TUI.StateViews.ChooseAstronautStateTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStatePiratesTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStateSlaversTUIView;
import org.example.View.TUI.StateViews.ChooseToAttackStateSmugglersTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStatePiratesTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStateSlaversTUIView;
import org.example.View.TUI.StateViews.DeclareCannonPowerStateSmugglersTUIView;
import org.example.View.TUI.StateViews.DeclareCannonStateTUIView;
import org.example.View.TUI.StateViews.DeclareEnginePowerStateTUIView;
import org.example.View.TUI.StateViews.DefeatSlaversStateTUIView;
import org.example.View.TUI.StateViews.DefeatSmugglersStateTUIView;
import org.example.View.TUI.StateViews.DefendBigMeteorTUIView;
import org.example.View.TUI.StateViews.DefendCannonFireStateTUIView;
import org.example.View.TUI.StateViews.DefendSmallMeteorTUIView;
import org.example.View.TUI.StateViews.DrawCardStateTUIView;
import org.example.View.TUI.StateViews.LandPlanetTUIView;
import org.example.View.TUI.StateViews.LandShipTUIView;
import org.example.View.TUI.StateViews.LandStationTUIView;
import org.example.View.TUI.StateViews.NoActionStateTUIView;
import org.example.View.TUI.StateViews.PlanetCargoTUIView;
import org.example.View.TUI.StateViews.PopulateShipStateTUIView;
import org.example.View.TUI.StateViews.RemoveAstronautStateTUIView;
import org.example.View.TUI.StateViews.RemoveCargoStateTUIView;
import org.example.View.TUI.StateViews.ShipBuildingStateTUIView;
import org.example.View.TUI.StateViews.SmallCannonFireStateTUIView;
import org.example.View.TUI.StateViews.VictorySmugglersStateTUIView;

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
        try {
            if ("No action".equals(game.getCurrState().stateToString()) && game.getConnectedPlayers() < game.getNumPlayers()) {
                renderWaitingScreen();
                return;
            }

            if (shipView != null) {
                System.out.println(shipView.renderShip());
                renderEnemyShips();
                System.out.println(shipView.renderLegend());
            }

            renderStateView();

        } catch (Exception e) {
            System.err.println("Error rendering game: " + e.getMessage());
            System.out.println("Unable to render game view due to an error.");
        }
    }

    private void renderEnemyShips() {
        try {
            List<Player> allPlayers = game.getConnectedPlayersList();
            List<Player> otherPlayers = new ArrayList<>();

            for (Player p : allPlayers) {
                if (!p.getNickname().equals(player.getNickname())) {
                    otherPlayers.add(p);
                }
            }

            if (otherPlayers.isEmpty()) {
                System.out.println("No other players to display");
                return;
            }

            for (Player otherPlayer : otherPlayers) {
                System.out.println("\n" + otherPlayer.getNickname() + "'s ship:");
                renderCompactEnemyShip(otherPlayer);
            }

        } catch (Exception e) {
            System.err.println("Error rendering enemy ships: " + e.getMessage());
        }
    }

    private void renderCompactEnemyShip(Player enemyPlayer) {
        try {
            if (enemyPlayer == null || enemyPlayer.getShip() == null) {
                System.out.println("Ship not available");
                return;
            }

            Ship enemyShip = enemyPlayer.getShip();
            Component[][] matrix = enemyShip.getShipMatrix();

            StringBuilder shipDisplay = new StringBuilder();

            for (int i = 5; i <= 9; i++) {
                for (int j = 4; j <= 10; j++) {
                    if (matrix != null && i < matrix.length && j < matrix[i].length) {
                        Component comp = matrix[i][j];
                        if (comp != null) {
                            if (comp.getId() == -1) {
                                shipDisplay.append("❌");
                            } else if (comp.getId() == -2) {
                                shipDisplay.append("◻️");
                            } else {
                                shipDisplay.append(getCompactComponentSymbol(comp));
                            }
                        } else {
                            shipDisplay.append("◻️");
                        }
                    } else {
                        shipDisplay.append("◻️");
                    }
                }
                shipDisplay.append("\n");
            }
            System.out.println(shipDisplay);

        } catch (Exception e) {
            System.err.println("Error rendering compact enemy ship: " + e.getMessage());
        }
    }

    private String getCompactComponentSymbol(Component comp) {
        String className = comp.getClass().getSimpleName();

        return switch (className) {
            case "Cabine" -> "🛸";
            case "SingleCannon" -> "🔫";
            case "DoubleCannon" -> "🔫D";
            case "SingleEngine" -> "🚂";
            case "DoubleEngine" -> "🚂D";
            case "BatteryComponent" -> "🔋";
            case "Shield" -> "🛡";
            case "StructuralModules" -> "⚙";
            case "VitalSupport" -> "👽";
            case "CargoHold" -> "📦";
            case "Empty" -> "📦";
            case "NotPlaceble" -> "◻️";
            default -> " ";
        };
    }

    private void renderWaitingScreen() {
        System.out.println("╔════════════════════════════════════════════════════════════════════════════════╗");
        System.out.println("║                          WAITING FOR PLAYERS                                   ║");
        System.out.println("╚════════════════════════════════════════════════════════════════════════════════╝");
        System.out.println();
        System.out.println("   Players connected: " + game.getConnectedPlayers() + "/" + game.getNumPlayers());
        System.out.println("   Waiting for " + (game.getNumPlayers() - game.getConnectedPlayers()) + " more players...");
        System.out.println();
        System.out.println("Available commands:");
        System.out.println("   -chat <message>    - Send a message to other players");
        System.out.println("   state              - Check current game status");
        System.out.println("   quit               - Exit the game");
        System.out.println();
    }


    private void renderStateView() {
        try {
            if (game == null || game.getCurrState() == null) {
                System.out.println("Current State: Unknown");
                System.out.println("Game state not yet initialized.");
                return;
            }

            String stateName = game.getCurrState().stateToString();

            switch (stateName) {
                case "No Action" -> {
                    try {
                        NoActionStateTUIView view = new NoActionStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("No Action state - waiting for game to start");
                    }
                }
                case "Ship Building" -> {
                    try {
                        ShipBuildingStateTUIView view = new ShipBuildingStateTUIView(player.getShip());
                        System.out.println(view.renderBookedComponent());
                        System.out.println(view.renderTookComponent());
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Error displaying Ship Building view: " + e.getMessage());
                        System.out.println("═══ SHIP BUILDING STATE ═══");
                        System.out.println("│ Commands available but │");
                        System.out.println("│ display error occurred │");
                        System.out.println("│ Use: take component    │");
                        System.out.println("│      put component <r> <c> │");
                        System.out.println("│      book component    │");
                        System.out.println("│      ready             │");
                        System.out.println("═══════════════════════════");
                    }
                }
                case "Draw Card" -> {
                    try {
                        DrawCardStateTUIView view = new DrawCardStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Draw Card state - use 'draw card' command");
                    }
                }
                case "Populate Ship" -> {
                    try {
                        PopulateShipStateTUIView view = new PopulateShipStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Populate Ship state - populate your ship");
                    }
                }
                case "Declare Cannon Power Smugglers" -> {
                    try {
                        DeclareCannonPowerStateSmugglersTUIView view = new DeclareCannonPowerStateSmugglersTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Declare Cannon Power Smugglers state");
                    }
                }
                case "Land Ship" -> {
                    try {
                        LandShipTUIView view = new LandShipTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Land Ship state");
                    }
                }
                case "Remove Astronaut" -> {
                    try {
                        RemoveAstronautStateTUIView view = new RemoveAstronautStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Remove Astronaut state");
                    }
                }
                case "Cargo Station" -> {
                    try {
                        CargoStationTUIView view = new CargoStationTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Cargo Station state");
                    }
                }
                case "Land Station" -> {
                    try {
                        LandStationTUIView view = new LandStationTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Land Station state");
                    }
                }
                case "Declare Cannon" -> {
                    try {
                        DeclareCannonStateTUIView view = new DeclareCannonStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Declare Cannon state");
                    }
                }
                case "Defend Cannon Fire" -> {
                    try {
                        DefendCannonFireStateTUIView view = new DefendCannonFireStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Defend Cannon Fire state");
                    }
                }
                case "Choose Astronaut" -> {
                    try {
                        ChooseAstronautStateTUIView view = new ChooseAstronautStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Choose Astronaut state");
                    }
                }
                case "Declare Engine Power" -> {
                    try {
                        DeclareEnginePowerStateTUIView view = new DeclareEnginePowerStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Declare Engine Power state");
                    }
                }
                case "Remove Cargo" -> {
                    try {
                        RemoveCargoStateTUIView view = new RemoveCargoStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Remove Cargo state");
                    }
                }
                case "Defend Big Meteor" -> {
                    try {
                        DefendBigMeteorTUIView view = new DefendBigMeteorTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Defend Big Meteor state");
                    }
                }
                case "Defend Small Meteor" -> {
                    try {
                        DefendSmallMeteorTUIView view = new DefendSmallMeteorTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Defend Small Meteor state");
                    }
                }
                case "Activate Engine" -> {
                    try {
                        ActivateEngineStateTUIView view = new ActivateEngineStateTUIView();
                        System.out.println(view.renderFeedback());
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Activate Engine state");
                    }
                }
                case "Big Cannon Fire" -> {
                    try {
                        BigCannonFireStateTUIView view = new BigCannonFireStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Big Cannon Fire state");
                    }
                }
                case "Choose To Attack Pirates" -> {
                    try {
                        ChooseToAttackStatePiratesTUIView view = new ChooseToAttackStatePiratesTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Choose To Attack Pirates state");
                    }
                }
                case "Declare Cannon Power Pirates" -> {
                    try {
                        DeclareCannonPowerStatePiratesTUIView view = new DeclareCannonPowerStatePiratesTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Declare Cannon Power Pirates state");
                    }
                }
                case "Small Cannon Fire" -> {
                    try {
                        SmallCannonFireStateTUIView view = new SmallCannonFireStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Small Cannon Fire state");
                    }
                }
                case "Land Planet" -> {
                    try {
                        LandPlanetTUIView view = new LandPlanetTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Land Planet state");
                    }
                }
                case "Planet Cargo" -> {
                    try {
                        PlanetCargoTUIView view = new PlanetCargoTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Planet Cargo state");
                    }
                }
                case "Choose To Attack State Slavers" -> {
                    try {
                        ChooseToAttackStateSlaversTUIView view = new ChooseToAttackStateSlaversTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Choose To Attack State Slavers state");
                    }
                }
                case "Declare Cannon Power Slavers" -> {
                    try {
                        DeclareCannonPowerStateSlaversTUIView view = new DeclareCannonPowerStateSlaversTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Declare Cannon Power Slavers state");
                    }
                }
                case "Defeat Slavers" -> {
                    try {
                        DefeatSlaversStateTUIView view = new DefeatSlaversStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Defeat Slavers state");
                    }
                }
                case "Choose To Attack State Smugglers" -> {
                    try {
                        ChooseToAttackStateSmugglersTUIView view = new ChooseToAttackStateSmugglersTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Choose To Attack State Smugglers state");
                    }
                }
                case "Defeat Smugglers" -> {
                    try {
                        DefeatSmugglersStateTUIView view = new DefeatSmugglersStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Defeat Smugglers state");
                    }
                }
                case "Victory Smugglers" -> {
                    try {
                        VictorySmugglersStateTUIView view = new VictorySmugglersStateTUIView();
                        System.out.println(view.renderAvailableCommands());
                    } catch (Exception e) {
                        System.out.println("Victory Smugglers state");
                    }
                }
                default -> {
                    System.out.println("State: " + stateName);
                    System.out.println("No specific view available for this state");
                    System.out.println("Available commands: type '-help' for help");
                }
            }
        } catch (Exception e) {
            System.err.println("Error in renderStateView: " + e.getMessage());
            System.out.println("Current State: Error displaying state");
            System.out.println("Try typing '-help' for available commands");
        }
    }
}