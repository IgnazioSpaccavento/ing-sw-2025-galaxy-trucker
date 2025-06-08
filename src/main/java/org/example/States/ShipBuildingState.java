package org.example.States;

import java.awt.Color;
import java.awt.Point;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Stack;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import org.example.AdventureCard.AdventureCard;
import org.example.Components.BatteryComponent;
import org.example.Components.Cabine;
import org.example.Components.CargoHold;
import org.example.Components.Component;
import org.example.Components.DoubleCannon;
import org.example.Components.DoubleEngine;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import static org.example.EnumerationType.ConnectionType.FUNCTION;
import org.example.Game;
import org.example.GameStartHelpers.SetGame;
import org.example.GameState;
import org.example.Player;
import org.example.Ship.Ship;
import org.example.View.TUI.StateViews.ShipBuildingStateTUIView;
import org.json.simple.parser.ParseException;

public class ShipBuildingState extends GameState {
    private final Stack<Component> allTheComponents;
    private final List<List<AdventureCard>> smallDecks;
    private final List<Component> uncoveredComponents;
    private final List<MutablePair<Player, Integer>> initialRanking;
    private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
    private boolean secondTimerFinished = false;
    private boolean thirdTimerStarted = false;
    private boolean readyCalled = false;
    private boolean timeOut = false;


    public ShipBuildingState(Game game) throws IOException, ParseException {
        super(game);
        SetGame setGame = new SetGame();
        setGame.shuffleAndPrepareComponents(game);
        this.allTheComponents = game.getAllComponents();
        this.smallDecks = game.getSmallDecks();
        uncoveredComponents = new ArrayList<>();
        initialRanking = new ArrayList<>();
        if (game.getLevel() == 2) {
            scheduler.schedule(() -> {
                game.fireTuiMessage("First hourglass finished");
                game.fireTuiMessage("Second hourglass started");
                scheduler.schedule(() -> {
                    game.fireTuiMessage("Second hourglass finished");
                    secondTimerFinished = true;
                    tryStartThirdTimer();
                }, 90, TimeUnit.SECONDS);
            }, 90, TimeUnit.SECONDS);
        }
    }

    public void tryStartThirdTimer() {
        if (readyCalled && secondTimerFinished && !thirdTimerStarted) {
            game.fireTuiMessage("Third hourglass started");
            thirdTimerStarted = true;
            scheduler.schedule(() -> {
                game.fireTuiMessage("Third hourglass finished : TIMEOUT");
                timeOut = true;
            }, 90, TimeUnit.SECONDS);
        }
    }

    public void manageShipError(Player player){
        Ship ship = player.getShip();
        for(int i = 5; i < 10; i++){
            for(int j = 4; j < 11; j++){
                boolean front = ship.getComponent(i-1, j).getId() == -1 || ship.getComponent(i-1, j).getId() == -2;
                boolean right = ship.getComponent(i, j+1).getId() == -1 || ship.getComponent(i, j+1).getId() == -2;
                boolean back = ship.getComponent(i+1, j).getId() == -1 || ship.getComponent(i+1, j).getId() == -2;
                boolean left = ship.getComponent(i, j-1).getId() == -1 || ship.getComponent(i, j-1).getId() == -2;

                if(i != 7 && j != 7 && (ship.getComponent(i, j).getId() != -1 && ship.getComponent(i, j).getId() != -2) && (!front || !right || !back || !left)){
                    boolean putable = checkPutable(player, i, j);
                    boolean compatible = checkCompatibility(player, i, j);
                    boolean inFront = inFrontOfCannonEngine(player, i, j);
                    if(!putable || !compatible || inFront){
                        ship.loseComponent(i, j);
                    }
                }
            }
        }
    }

//    @Override
//    public String getAvailableCommands() {
//        String commands = super.getAvailableCommands();
//
//        commands += "  take component            - Take a component from the deck\n";
//        commands += "  book component            - Book a component\n";
//        commands += "  take booked component     - Get a reserved component (requires index)\n";
//        commands += "  put component             - Place a component on the ship (requires coordinates)\n";
//        commands += "  shift component           - Rotate the current component\n";
//        commands += "  leave component           - Discard the current component\n";
//        commands += "  ready                     - Report that you have finished building the ship\n";
//        commands += "  show booked components    - Print booked components\n";
//
//        return commands;
//    }

    @Override
    public String stateToString(){return "Ship Building";}

    @Override
    public void ready(Player player) {
        MutablePair<Player, Integer> readyPlayer;
        if(initialRanking.isEmpty()){
            readyPlayer = new MutablePair<>(player, 0);
            initialRanking.add(readyPlayer);
        }
        else{
            int pos = initialRanking.size()+1;
            initialRanking.add(new MutablePair<>(player, pos));
        }

        manageShipError(player);

        if (game.getLevel() == 2) {
            readyCalled = true;
            tryStartThirdTimer();
        }

        if(initialRanking.size() == game.getNumPlayers()){
            game.setRanking(initialRanking);
            if(game.getLevel() == 1) {
                game.setNewGameState(new DrawCardState(game));
            }
            else{
                game.setNewGameState(new PopulateShipState(game));
            }
        }
    }

    @Override
    public List<AdventureCard> pickDeck(Player player, int deckIndex) {
        if(timeOut)
            throw new IllegalStateException("Time out!");
        if(deckIndex == 0)
            throw new IllegalArgumentException("This is a secret yet!");
        if(deckIndex > 3)
            throw new IllegalArgumentException("Not valid index of deck!");
        return smallDecks.get(deckIndex);
    }

    @Override
    public void putComponent(Player player, int x, int y) {
        if(timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if(x >= 10 || x <= 4 || y >= 11 || y <= 3)
            throw new NullPointerException("That's not even an existing point in the Universe!");

        Ship ship = player.getShip();
        Component tookComponent = ship.getTookComponent();
        if(tookComponent == null)
            throw new NullPointerException("You haven't taken any component!");

        ship.putComponent(x, y, ship.leaveComponent());
    }

    @Override
    public void bookComponent(Player player) {
        if(timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if(player.getShip().getBookableComponent() > 0){
            Ship ship = player.getShip();
            Component component = ship.leaveComponent();
            if(component != null)
                ship.bookComponent(component);
            else throw new NullPointerException("You haven't taken any component!");
        }
        else throw new IllegalCallerException("You have already booked 2 components!");
    }

    @Override
    public void shiftClockWise90(Player player) {
        if(timeOut) {
            throw new IllegalStateException("Time out!");
        }
        if(player.getShip().getTookComponent() != null) {
            player.getShip().getTookComponent().shiftClockWise90();
        }else{
            throw new NullPointerException("You haven't taken any component!");
        }
    }

    @Override
    public void takeComponent(Player player) {
        if(timeOut) {
            throw new IllegalStateException("Time out!");
        }
        Ship ship = player.getShip();
        if(allTheComponents.peek() != null){
            if(ship.getTookComponent() == null){
                Component component = allTheComponents.pop();
                component.discoverComponent();
                ship.takeComponent(component);
            } else throw new IllegalStateException("You've already taken a component! |^ _ ^|");
        } else throw new NullPointerException("No components remained!");
    }

    @Override
    public void leaveComponent(Player player){
        if(timeOut) {
            throw new IllegalStateException("Time out!");
        }
        Ship ship = player.getShip();
        Component tookComponent = ship.getTookComponent();

        if (tookComponent != null)
            uncoveredComponents.add(ship.leaveComponent());
        else throw new NullPointerException("You haven't taken any component!");
    }

    @Override
    public void takeBookedComponent(Player player, int index){
        if(timeOut) {
            throw new IllegalStateException("Time out!");
        }
        Ship ship = player.getShip();
        if(ship.getBookableComponent() == 2)
            throw new NullPointerException("You haven't booked any component yet!");
        if(index != 0 && index != 1)
            throw new IndexOutOfBoundsException("Choose 0 or 1");
        if(ship.getBookedComponent(index) == null)
            throw new NullPointerException("Wrong index");

        ship.takeComponent(ship.getBookedComponent(index));
    }

    //////////////////////////////////////////////////////////////////////////////////////////////////
    /// --------->>>>> PERFAVORE NON CANCELLATEMELI <<<---------  ////////////////////////////////////
    //////////////////////////////////////////////////////////////////////////////////////////////////
    public boolean checkPutable(Player player, int x, int y){
        Ship ship = player.getShip();
        int frontId = ship.getComponent(x-1, y).getId();
        int rightId = ship.getComponent(x, y+1).getId();
        int backId = ship.getComponent(x+1, y).getId();
        int leftId = ship.getComponent(x, y-1).getId();

        return ship.getComponent(x, y).getId() == -2 && ((frontId != -1 && frontId != -2) || (rightId != -1 && rightId != -2) || (backId != -1 && backId != -2) || (leftId != -1 && leftId != -2));
    }

    public boolean checkCompatibility(Player player, int x, int y){
        Ship ship = player.getShip();
        Component temp = ship.leaveComponent();

        ConnectionType front = temp.getFront();
        ConnectionType right = temp.getRight();
        ConnectionType back = temp.getBack();
        ConnectionType left = temp.getLeft();

        Component frontComponent = ship.getComponent(x-1, y);
        Component rightComponent = ship.getComponent(x, y+1);
        Component backComponent = ship.getComponent(x+1, y);
        Component leftComponent = ship.getComponent(x, y-1);

        int frontId = frontComponent.getId();
        int rightId = rightComponent.getId();
        int backId = backComponent.getId();
        int leftId = leftComponent.getId();
        ConnectionType frontComponentConnection = ship.getComponent(x-1, y).getBack();
        ConnectionType rightComponentConnection = ship.getComponent(x, y+1).getLeft();
        ConnectionType backComponentConnection = ship.getComponent(x+1, y).getFront();
        ConnectionType leftComponentConnection = ship.getComponent(x, y-1).getRight();

        boolean frontCheck = false;
        boolean rightCheck = false;
        boolean backCheck = false;
        boolean leftCheck = false;

        if(frontId == -1 || frontId == -2)
            frontCheck = true;
        if(rightId == -1 || rightId == -2)
            rightCheck = true;
        if(backId == -1 || backId == -2)
            backCheck = true;
        if(leftId == -1 || leftId == -2)
            leftCheck = true;

        if((frontCheck || front.checkCompatibility(frontComponentConnection)) && (rightCheck || right.checkCompatibility(rightComponentConnection)) && (backCheck || back.checkCompatibility(backComponentConnection)) && (leftCheck || left.checkCompatibility(leftComponentConnection))) {
            ship.takeComponent(temp);
            return true;
        }
        else return false;
    }

    public boolean inFrontOfCannonEngine(Player player, int x, int y){
        Ship ship = player.getShip();

        ConnectionType frontComponentConnection = ship.getComponent(x-1, y).getBack();
        ConnectionType rightComponentConnection = ship.getComponent(x, y+1).getLeft();
        ConnectionType backComponentConnection = ship.getComponent(x+1, y).getFront();
        ConnectionType leftComponentConnection = ship.getComponent(x, y-1).getRight();

        return frontComponentConnection == FUNCTION || rightComponentConnection == FUNCTION || backComponentConnection == FUNCTION || leftComponentConnection == FUNCTION;
    }

    @Override
    public String printBookedComponent(Player player) {
        return new ShipBuildingStateTUIView(player.getShip()).renderBookedComponent();
    }

    @Override
    public String printTookComponent(Player player) {
        return new ShipBuildingStateTUIView(player.getShip()).renderTookComponent();
    }

    @Override
    public String printUncoveredComponent(Player player){
        if (uncoveredComponents.isEmpty()) {
            return "";
        }
        // Preparo le righe di ogni componente
        List<String[]> compLines = new ArrayList<>();
        int maxLines = 0;
        for (int i = 0; i < uncoveredComponents.size(); i++) {
            String[] lines = uncoveredComponents.get(i).showComponent().split("\n");
            compLines.add(lines);
            maxLines = Math.max(maxLines, lines.length);
        }
        // Calcolo la larghezza totale
        int totalWidth = 0;
        for (int c = 0; c < compLines.size(); c++) {
            totalWidth += compLines.get(c)[0].length();
            if (c < compLines.size() - 1) totalWidth += 4; // 4 spazi tra i componenti
        }
        StringBuilder horizontal = new StringBuilder();
        // Riga titolo Took Component
        String tookTitle = "Took Component:";
        int leftPadTitle = (totalWidth - tookTitle.length()) / 2;
        int rightPadTitle = totalWidth - tookTitle.length() - leftPadTitle;
        horizontal.append(" ".repeat(Math.max(0, leftPadTitle))).append(tookTitle).append(" ".repeat(Math.max(0, rightPadTitle))).append("\n");
        // Riga TookComponent
        if (player.getShip().getTookComponent() != null) {
            String[] tookLines = player.getShip().getTookComponent().showComponent().split("\n");
            for (String tookLine : tookLines) {
                int leftPad = (totalWidth - tookLine.length()) / 2;
                int rightPad = totalWidth - tookLine.length() - leftPad;
                horizontal.append(" ".repeat(leftPad)).append(tookLine).append(" ".repeat(rightPad)).append("\n");
            }
        } else {
            // Riga vuota della stessa altezza di un componente (di solito 3 righe)
            int compHeight = compLines.get(0).length;
            for (int i = 0; i < compHeight; i++) {
                horizontal.append(" ".repeat(totalWidth)).append("\n");
            }
        }
        // Riga divisoria
        horizontal.append("_".repeat(totalWidth)).append("\n");
        // Riga degli indici
        for (int c = 0; c < compLines.size(); c++) {
            String[] lines = compLines.get(c);
            int width = lines[0].length();
            String idx = String.valueOf(c);
            int leftPad = (width - idx.length()) / 2;
            int rightPad = width - idx.length() - leftPad;
            horizontal.append(" ".repeat(leftPad)).append(idx).append(" ".repeat(rightPad));
            if (c < compLines.size() - 1) horizontal.append("    ");
        }
        horizontal.append("\n");
        // Stampa orizzontale dei componenti
        for (int l = 0; l < maxLines; l++) {
            for (int c = 0; c < compLines.size(); c++) {
                String[] lines = compLines.get(c);
                if (l < lines.length) {
                    horizontal.append(lines[l]);
                } else {
                    horizontal.append(" ".repeat(lines[0].length()));
                }
                if (c < compLines.size() - 1) horizontal.append("    ");
            }
            horizontal.append("\n");
        }
        return horizontal.toString();
    }

    public void setSecondTimerFinished(boolean bool) {
        this.secondTimerFinished = bool;
    }

    public boolean getThirdTimerFinished() {
        return thirdTimerStarted;
    }

    //DA FARE
    @Override
    public String takeUncoveredComponent(Player player, int index) {
        return "Da fare!!!";
    }

    // NOT IMPLEMENTED:
    @Override
    public void chooseCabine(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}
    @Override
    public void activate(Player player, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}
    @Override
    public void addAstronaut(Player player, Cabine cabin) {throw new IllegalStateException("Wrong State");}
    @Override
    public void addCargo(Player player, Color color){throw new IllegalStateException("Wrong State");}
    @Override
    public void addCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}
    @Override
    public void addCargos(Player player, List<MutablePair<Point, Color>> addedCargo) {throw new IllegalStateException("Wrong State");}
    @Override
    public void addBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}
    @Override
    public void pass(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void removeAstronaut(Player player, Cabine cabine) {throw new IllegalStateException("Wrong State");}
    @Override
    public void removeCargo(Player player, int indexCargo1, CargoHold cargoHold1, int indexCargo2, CargoHold cargoHold2) {throw new IllegalStateException("Wrong State");}
    @Override
    public void removeBattery(Player player, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}
    @Override
    public void removeCargo(Player player, Color color, CargoHold cargoHold) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCabine(Player player, Cabine cabine, int chosen) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCabineComponent(Player player, Cabine cabine, int astros) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCabineComponent(Player player, List<MutablePair<Point, Integer>> chosenCabAndAstros) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCargoHoldComponent(Player player, List<Point> cargoHolds) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseCargoToAdd(Player player, Color cargo) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseDoubleEngine(Player player, DoubleEngine doubleEngine, BatteryComponent batteryComponent) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseEngineComponent(Player player, List<Point> engines) {throw new IllegalStateException("Wrong State");}
    @Override
    public void choosePlanet(Player player, int indexOfPlanet) {throw new IllegalStateException("Wrong State");}
    @Override
    public void chooseToAttack(Player player, boolean choice) {throw new IllegalStateException("Wrong State");}
    @Override
    public AdventureCard drawCard(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareCannonPower(Player player) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareEnginePower(Player player, List<Point> engine) {throw new IllegalStateException("Wrong State");}
    @Override
    public void deselectDoubleCannon(Player player, DoubleCannon cannon, BatteryComponent battery) {throw new IllegalStateException("Wrong State");}
    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engineComponent){throw new IllegalStateException("Wrong State");}
    @Override
    public void deselectDoubleEngine(Player player, DoubleEngine engine, BatteryComponent component) {throw new IllegalStateException("Wrong State");}
    @Override
    public void declareCabines(Player player, List<Point> hitCabin) {throw new IllegalStateException("Wrong State");}
    @Override
    public void throwDices(Player player) {throw new IllegalStateException("Wrong State");}
}
