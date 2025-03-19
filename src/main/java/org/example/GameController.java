package org.example;


import org.example.AdventureCard.*;
import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Ship.Ship;

import java.awt.*;
import java.awt.geom.Arc2D;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Stack;
import java.util.ArrayList;

public class GameController {
    private List<MutablePair<Player, Integer>> ranking;
    private Stack<AdventureCard> deck;
    private List<List<AdventureCard>> smallDeck;
    private Stack<Component> availableComponent;

    public void setRanking(List<MutablePair<Player, Integer>> newranking) {
        this.ranking = newranking;
    }

    // true if the declared engine strength is coherent to the actual engine strength of the player's Ship
    public boolean checkEngineStrength(int indexOfPlayer, List<Point> engines, int declaredStrength){
        Player currentPlayer = this.ranking.get(indexOfPlayer).getKey();
        Ship currentShip = currentPlayer.getShip();
        double actualEngineStrength = 0.0;
        for(int i = 0; i<engines.size(); i++){
            int x = (int) engines.get(i).getX();
            int y = (int) engines.get(i).getY();
            Component toVerify = currentShip.getComponent(x, y);
            if(toVerify instanceof SingleEngine)
                actualEngineStrength += 1;
            else if(toVerify instanceof DoubleEngine)
                actualEngineStrength += 2;
        }

        if(actualEngineStrength == declaredStrength)
            return true;
        else return false;
    }

    //nella lista gli indici corrispondono ai player per ordine di ranking
    public void abandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved){
        AbandonedShip card = (AbandonedShip) deck.peek();
        int necessaryNumAstronaut = card.getNumNeededAstronaut();
        for(int i = 0; i < choices.size(); i++){
            Player p = ranking.get(i).getKey();
            if(choices.get(i) == -1){
                break;
            }
            if(choices.get(i) == 1 && checkAstronaut(p, cabineRemoved.get(i))){
                card.playCard(ranking, i, cabineRemoved.get(i));
                break;
            }
        }

    }

    //Il primo integer indica il numero della scelta (il primo è stato effettivamente primo?) parte da 0 perchè mi serve anche per l'indice
    //se l'utente non ha ancora inserito la scelta gli mettiamo -1 in entrambi gli
    //se non ha abbastanza spazio oppure è già pieno, non c'è un riferimento alla banca. qui vengono assegnati solo i point ai cargo
    public void planets(List<MutablePair<Integer, Integer>> choices, List<List<MutablePair<Point, List<Color>>>> cargoHold){
        Planets card = (Planets) deck.peek();
        int avaiablePlanets = card.getCargoPlanet().size();
        Stack<Integer> indexOfPlayers = new Stack<>();
        for(int i = 0; i < choices.size(); i++){
            MutablePair<Integer, Integer> choice = choices.get(i);
            if(choice.getKey() == -1 && choice.getValue() != -1){
                throw new IllegalStateException("You have not selected a planet");
            }
            if(choice.getKey() != i && !ranking.get(i).getKey().equals(choice.getKey())) {
                throw new IllegalStateException("The player order is not correct");
            }
            if(choice.getValue() > card.getCargoPlanet().size()){
                throw new IllegalStateException("You have selected a non-existent planet");
            }

            if(choice.getKey() == 1 && checkAddCargo(i, cargoHold.get(i))){
                List<Color> cargoPlanets = card.getCargoPlanet().get(choice.getValue());
                //check sulla list<Color> cargo sia contenuta nella lista dei cargo del pianeta scelto
                for(MutablePair<Point, List<Color>> cargo : cargoHold.get(i)){
                    if(!cargoPlanets.containsAll(cargo.getValue())){
                        throw new IllegalStateException("you have selected wrong cargo");
                    }
                    cargoPlanets.removeAll(cargo.getValue());
                }
                indexOfPlayers.push(i);
                avaiablePlanets--;
            }
            if(avaiablePlanets == 0){
                break;
            }
        }
        card.playCard(ranking, indexOfPlayers, cargoHold);
    }

    //controlla se sono tutti cargohold e se c'è abbastanza spazio per le merci scelte
    public boolean checkAddCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold){
        Player p = ranking.get(indexOfPlayer).getKey();
        for(MutablePair<Point, List<Color>> pair : cargoHold){
            Component cargo = p.getShip().getComponent(pair.getKey().x, pair.getKey().y);
            if(!(cargo instanceof CargoHold) && !(cargo instanceof SpecialCargoHold)){
                throw new IllegalStateException("You have selected a non-cargo component");
            }
            if(cargo instanceof CargoHold && pair.getValue().contains(Color.RED)){
                throw new IllegalStateException("You are putting a red cargo in a normal cargo hold");
            }
            int avaiability = 0;
            if(cargo instanceof CargoHold){
                avaiability = ((CargoHold) cargo).getAvaiableQuantity();
            }else{
                avaiability = ((SpecialCargoHold) cargo).getAvaiableQuantity();
            }
            if(avaiability < pair.getValue().size()){
                throw new IllegalStateException("You have more cargo then available quantity");
            }
        }
        return true;
    }

    public boolean checkRemovedCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold) {
        Player p = ranking.get(indexOfPlayer).getKey();
        for(MutablePair<Point, List<Color>> pair : cargoHold){
            Component cargoComponent = p.getShip().getComponent(pair.getKey().x, pair.getKey().y);
            if (cargoComponent instanceof CargoHold cargo) {
                for(Color color : pair.getValue()) {
                    if (!cargo.getCargo().contains(color)) {
                        throw new IllegalStateException("This cabin does not contain this cargo");
                    }
                }
            }
            if (cargoComponent instanceof SpecialCargoHold cargo) {
                for(Color color : pair.getValue()) {
                    if (!cargo.getCargo().contains(color)) {
                        throw new IllegalStateException("This cabin does not contain this cargo");
                    }
                }
            }
            else {
                throw new IllegalStateException("You have selected a non-cargo component");
            }
        }
        return true;
    }

    public boolean checkAstronaut(Player p, List<MutablePair<Point, Integer>> cabineRemoved){
        for(MutablePair<Point, Integer> cabine : cabineRemoved){
            Integer x = cabine.getKey().x;
            Integer y = cabine.getKey().y;
            if(!(p.getShip().getComponent(x, y) instanceof Cabine)){
                throw new IllegalStateException("You have not selected only cabins");
            }
            Cabine c = (Cabine) p.getShip().getComponent(x, y);
            if(c.getNumAstronauts() < cabine.getValue()){
                throw new IllegalStateException("You have not selected enough astronauts");
            }
        }
        return true;
    }

    public void Smugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<MutablePair<Point, Integer>> batteries_cargo){
        Smugglers card = (Smugglers) deck.peek();
        boolean defeat = false;
        for(int i = 0; i < cannons.size() && !defeat; i++){
            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength()&& checkAddCargo(i, cargo.get(i))) {
                card.playCard(ranking.get(i).getKey(), 1, cannons.get(i).getValue(), cargo.get(i), batteries_cargo);
                stepBack(i, card.getLostDays());
                defeat = true;
            }
            else if (cannonPower < card.getCannonStrength() && checkRemovedCargo(i, cargo.get(i)) && checkBatteriesCargo(i, batteries_cargo)){
                card.playCard(ranking.get(i).getKey(), 0, cannons.get(i).getValue(), cargo.get(i), batteries_cargo);
            }
        }
    }

    public void Slavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices){
        Slavers card = (Slavers) deck.peek();
        boolean defeat = false;
        for(int i = 0; i < cannons.size() && !defeat; i++){
            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength()) {
                card.playCard(ranking.get(i).getKey(), 1, choices.get(i), cannons.get(i).getValue(), astronauts.get(i));
                defeat = true;
                if (choices.get(i)) {
                    stepBack(i, card.getLostDays());
                }
            }
            else if (cannonPower < card.getCannonStrength()){
                card.playCard(ranking.get(i).getKey(), 0, false, cannons.get(i).getValue(), astronauts.get(i));
            }
        }
    }

    public void Pirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices){
        Pirates card = (Pirates) deck.peek();
        boolean defeat = false;
        for(int i = 0; i < cannons.size() && !defeat; i++){
            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
            if (cannonPower > card.getCannonStrength() && choices.get(i)) {
                card.playCard(ranking.get(i).getKey(), 1, choices.get(i), cannons.get(i).getValue());
                defeat = true;
                if (choices.get(i)) {
                    stepBack(i, card.getLostDays());
                }
            }
            else if (cannonPower < card.getCannonStrength()){
                card.playCard(ranking.get(i).getKey(), 0, false, cannons.get(i).getValue());
                ////cannonatee
            }
        }
    }

    public double checkCannonStrength(int indexOfPlayer, List<Point> cannons, List<MutablePair<Point, Integer>> batteries) {
        double cannonPower = 0.0;
        int neededBatteries = 0;
        for(Point coordinates : cannons) {
            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof SingleCannon){
                if (component.getFront() == ConnectionType.FUNCTION){
                    cannonPower++;
                }
                else{
                    cannonPower += 0.5;
                }
            }
            else if (component instanceof DoubleCannon){
                neededBatteries++;
                if (component.getFront() == ConnectionType.FUNCTION){
                    cannonPower+= 2;
                }
                else{
                    cannonPower++;
                }
            }
            else if (component instanceof Cabine cabine){
                if (!cabine.hasPurpleAlien()) {
                    throw new IllegalArgumentException("wrong cabine");
                }
                cannonPower += 2;
            }
            else {
                throw new IllegalArgumentException("wrong component type");
            }
        }
        List<Point> cannons_ship = new ArrayList<>();
        for (int z = 0; z < 5; z++) {                ///// da correggere con dimensioni giuste
            for (int y = 0; y < 7; y++) {
                Component c = ranking.get(indexOfPlayer).getKey().getShip().getMatrix()[z][y];
                if (c instanceof SingleCannon) {
                    cannons_ship.add(new Point(z, y));
                }
            }
        }
        for(Point point : cannons_ship) {
            if (!cannons.contains(point)){
                throw new IllegalArgumentException("missing a cannon");
            }
        }
        int usedBatteries = 0;
        for(int  j = 0; j < batteries.size(); j++){
            Point coordinates = batteries.get(j).getKey();
            int quantity = batteries.get(j).getValue();
            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof BatteryComponent battery){
                if (battery.getAvailability() < quantity) {
                    throw new IllegalArgumentException("not enough batteries");
                }
                else {
                    usedBatteries++;
                }
            }
            else {
                throw new IllegalArgumentException("wrong component type");
            }
        }
        if(usedBatteries != neededBatteries){
            throw new IllegalArgumentException("not enough batteries");
        }
        return cannonPower;
    }

    private boolean checkBatteriesCargo(int indexOfPlayer, List<MutablePair<Point, Integer>> batteries) {
        Player player = ranking.get(indexOfPlayer).getKey();
        for(int  j = 0; j < batteries.size(); j++){
            Point coordinates = batteries.get(j).getKey();
            int quantity = batteries.get(j).getValue();
            Component component = player.getShip().getComponent(coordinates.x, coordinates.y);
            if (component instanceof BatteryComponent battery){
                if (battery.getAvailability() < quantity) {
                    throw new IllegalArgumentException("not enough batteries");
                }
            }
            else {
                throw new IllegalArgumentException("wrong component type");
            }
        }
        return true;
    }

    //prende la lista delle cabine selezionate dal player e deve controllare che le cabine siano adiacenti e che ci siano astronauti
    public void epidemic(List<MutablePair<Player, List<Point>>> hitCabin){
        Epidemic card = (Epidemic) deck.peek();
        for(int i = 0; i < hitCabin.size(); i++){
            Player player = hitCabin.get(i).getKey();
            for(Point p : hitCabin.get(i).getValue()) {
                boolean found = false;
                Component component = player.getShip().getComponent(p.x, p.y);
                if (!(component instanceof Cabine)) {
                    throw new IllegalStateException("You have selected a non-cabine component");
                }
                Cabine cabine = (Cabine) component;
                if (cabine.getNumAstronauts() == 0 && !cabine.hasPurpleAlien() && !cabine.hasBrownAlien()) {
                    throw new IllegalStateException("You have selected a cabine without astronauts or aliens");
                }
                if (player.getShip().getComponent(p.x, p.y + 1) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x, p.y + 1);
                    if (cabine2.getLeft() != ConnectionType.SMOOTH) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x, p.y - 1) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x, p.y - 1);
                    if (cabine2.getRight() != ConnectionType.SMOOTH) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x + 1, p.y) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x + 1, p.y);
                    if (cabine2.getFront() != ConnectionType.SMOOTH) {
                        found = true;
                    }
                }
                if (player.getShip().getComponent(p.x - 1, p.y) instanceof Cabine) {
                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x - 1, p.y);
                    if (cabine2.getBack() != ConnectionType.SMOOTH) {
                        found = true;
                    }
                }
                if (found == false) {
                    throw new IllegalStateException("You have selected a cabine that doesn't have other cabines around");
                }

            }
        }
        card.playCard(hitCabin);
    }

    //prende la lista di giocatori con la lista dei tentativi che hanno fatto (coordinate)
    public void sabotage(Player player, List<Point> attempts){
        Sabotage card = (Sabotage) deck.peek();
        if(!checkShipMinCrew(player)){
            throw new IllegalArgumentException("not player with minimum crew");
        }

        if(attempts.size() > 3){
            throw new IllegalArgumentException("too many attempts");
        }

        for(int i = 0; i < attempts.size(); i++){
            Point attempt = attempts.get(i);
            int row = attempt.x;
            int col = attempt.y;

            if(!(player.getShip().getComponent(row, col) instanceof Empty) && !(player.getShip().getComponent(row, col) instanceof NotPlaceble)) {
                throw new IllegalArgumentException("attempt " + (i + 1) +" is already sabotage");
            }
        }

        int row = attempts.get(attempts.size() - 1).x;
        int col = attempts.get(attempts.size() - 1).y;

        card.playCard(player, row, col);
    }

    public Boolean checkShipMinCrew(Player player){
        int minCrew = Integer.MAX_VALUE;
        Player playerMinCrew = null;

        for(MutablePair<Player, Integer> pair : ranking) {
            int numCrew = pair.getKey().getShip().getNumAstronaut();
            if(numCrew < minCrew){
                minCrew = numCrew;
                playerMinCrew = pair.getKey();
            }
        }
        if(playerMinCrew.equals(player)){
            return true;
        }
        return false;
    }

    public void starDust(List<MutablePair<Player, Integer>> exposedConnectors){
        StarDust card = (StarDust) deck.peek();
        for(int i = 0; i < exposedConnectors.size(); i++){
            Player player = exposedConnectors.get(i).getKey();
            if(exposedConnectors.get(i).getValue() != (numExposedConnectors(player.getShip()))){
                throw new IllegalArgumentException("exposed connectors do not match");
            }
        }

        int exposedConnectorsIndex = 0;
        for (int i = ranking.size() - 1; i >= 0 && exposedConnectorsIndex < exposedConnectors.size(); i--) {
            Player player = ranking.get(i).getKey();
            int numExposedConnectors = numExposedConnectors(player.getShip());
            if (numExposedConnectors > 0) {
                Player rightPlayer = exposedConnectors.get(exposedConnectorsIndex).getKey();
                if(!rightPlayer.equals(player)){
                    throw new IllegalArgumentException("players are not in reversed order");
                }
                exposedConnectorsIndex++;
            }
        }
        card.playCard(exposedConnectors, ranking);
    }

    private int numExposedConnectors(Ship ship) {
        int exposedComp = 0;
        Component[][] shipMatrix = ship.getMatrix();

        int rows = shipMatrix.length;
        int cols = shipMatrix[0].length;

        for (int r = 1; r < rows-1; r++) {
            for (int c = 1; c < cols -1; c++) {

                Component comp = shipMatrix[r][c];

                if (comp instanceof Empty || comp instanceof NotPlaceble) {
                    if(!(shipMatrix[r][c+1] instanceof Empty) && !(shipMatrix[r][c+1] instanceof NotPlaceble)) {
                        if(shipMatrix[r][c+1].getRight() == ConnectionType.SINGLE || shipMatrix[r][c+1].getRight() == ConnectionType.DOUBLE || shipMatrix[r][c+1].getRight() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r][c-1] instanceof Empty) && !(shipMatrix[r][c-1] instanceof NotPlaceble)) {
                        if(shipMatrix[r][c-1].getLeft() == ConnectionType.SINGLE || shipMatrix[r][c-1].getLeft() == ConnectionType.DOUBLE || shipMatrix[r][c-1].getLeft() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r+1][c] instanceof Empty) && !(shipMatrix[r+1][c] instanceof NotPlaceble)) {
                        if(shipMatrix[r+1][c].getFront() == ConnectionType.SINGLE || shipMatrix[r+1][c].getFront() == ConnectionType.DOUBLE || shipMatrix[r+1][c].getFront() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                    if(!(shipMatrix[r-1][c] instanceof Empty) && !(shipMatrix[r-1][c] instanceof NotPlaceble)) {
                        if(shipMatrix[r-1][c].getBack() == ConnectionType.SINGLE || shipMatrix[r-1][c].getBack() == ConnectionType.DOUBLE || shipMatrix[r-1][c].getBack() == ConnectionType.UNIVERSAL) {
                            exposedComp++;
                        }
                    }
                }
            }
        }
        return exposedComp;
    }

    public boolean checkIfAllCabine(List<Point> components, Ship ship){
        for(int i = 0; i < components.size(); i++){
            int x = (int) components.get(i).getX();
            int y = (int) components.get(i).getY();
            if(!(ship.getComponent(x, y) instanceof Cabine))
                return false;
        }

        return true;
    }

    public boolean checkIfAllCargoHolds(List<Point> components, Ship ship){
        for(int i = 0; i< components.size(); i++){
            int x = (int) components.get(i).getX();
            int y = (int) components.get(i).getY();
            if(!(ship.getComponent(x, y) instanceof CargoHold) && !(ship.getComponent(x, y) instanceof SpecialCargoHold))
                return false;
        }
        return true;
    }

    public void AbandonedStation(List<Boolean> choices, List<List<Point>> selectedCabines, List<List<Integer>> removedAstronautFromCabine, List<List<Point>> selectedCargoHoldComponent, List<List<List<Color>>> cargoForEachHold){
        AbandonedStation card = (AbandonedStation) deck.peek();
        for(int i = 0; i < this.ranking.size(); i++){
            Player currentPlayer = this.ranking.get(i).getKey();
            Ship currentShip = currentPlayer.getShip();
            boolean choice = choices.get(i);
            if(choice){
                // Coordinates of the cabines the current player chose
                List<Point> cabines = selectedCabines.get(i);
                List<Integer> astronautsToRemove = removedAstronautFromCabine.get(i);
                List<Point> cargoHolds = selectedCargoHoldComponent.get(i);
                List<List<Color>> cargoToPut = cargoForEachHold.get(i);

                // For every Point in cabines, check if it is actually a Cabine type
                if(!checkIfAllCabine(cabines, currentShip))
                    throw new IllegalArgumentException("Didn't select only Cabines!");
                // For every Cabine, check if the number of the astronauts in them is >= removedAstronautFromCabine
                for(int j = 0; j < cabines.size(); j++){
                    int requiredAstro = astronautsToRemove.get(j);
                    int x = (int) cabines.get(j).getX();
                    int y = (int) cabines.get(j).getY();
                    Cabine currentCabine = (Cabine) currentShip.getComponent(x, y);
                    if(currentCabine.getNumAstronauts() < requiredAstro)
                        throw new IllegalArgumentException("Not enough astro in the cabine");
                }

                // For every Point in cargoHolds, check if it is actually a CargoHold type
                if(!checkIfAllCargoHolds(cargoHolds, currentShip))
                    throw new IllegalArgumentException("Didn't select only Cargo Holds!");
                // For every Cargo Hold, check if the number of available space in them is >= cargoForEachHold
                for(int j = 0; j < cargoHolds.size(); j++){
                    List<Color> listOfCargos = cargoToPut.get(j);
                    int x = (int) cargoHolds.get(j).getX();
                    int y = (int) cargoHolds.get(j).getY();
                    Component currentCargoHold = currentShip.getComponent(x, y);
                    for(int z = 0; z < listOfCargos.size(); z++){
                        Color currentCargo = listOfCargos.get(z);
                        if(currentCargo == Color.RED){
                            if(!(currentCargoHold instanceof SpecialCargoHold))
                                throw new IllegalArgumentException("Not a Special Cargo Hold!");
                            else if(((SpecialCargoHold) currentCargoHold).getAvaiableQuantity() == 0)
                                throw new IllegalArgumentException("Not enough Space for Red Cargo");
                            else
                                ((SpecialCargoHold) currentCargoHold).addCargo(currentCargo);   //ATTENZIONE: MODIFICA MODELLO
                        }
                        else{
                            if(currentCargoHold instanceof CargoHold && ((CargoHold) currentCargoHold).getAvaiableQuantity() == 0)
                                throw new IllegalArgumentException("Not enough space");
                            else if(currentCargoHold instanceof SpecialCargoHold && ((SpecialCargoHold) currentCargoHold).getAvaiableQuantity() == 0){
                                throw new IllegalArgumentException("Not enough space");
                            }

                            if(currentCargoHold instanceof CargoHold)
                                ((CargoHold) currentCargoHold).addCargo(currentCargo);
                            else if(currentCargoHold instanceof SpecialCargoHold)
                                ((SpecialCargoHold) currentCargoHold).addCargo(currentCargo);   //ATTENZIONE: MODIFICA MODELLO

                        }

                    }
                }
            }
        }
    }

    // Control for 'Open Space' card:
    public void OpenSpace(List<MutablePair<Player, List<Point>>> selectedEngines, List<MutablePair<Player, List<MutablePair<Point, Integer>>>> selectedBatteryComponent, List<Integer> usedBatteries, List<List<MutablePair<Point, Integer>>> batteryExtracted){
        OpenSpace card = (OpenSpace) deck.peek();
        for(int i = 0; i < this.ranking.size(); i++){
            Player currentPlayer = selectedEngines.get(i).getKey();
            Ship currentShip = selectedEngines.get(i).getKey().getShip();
            List<Point> coordSelectedEngine = selectedEngines.get(i).getValue();
            List<MutablePair<Point, Integer>> listBatteryComponent = selectedBatteryComponent.get(i).getValue();
            int contDoubleEngines = 0;

            if(currentShip.getNumBatteries() >= usedBatteries.get(i)){
                // Check if the selected components are actually engines (single or double)
                for(int j = 0; j < coordSelectedEngine.size(); j++){
                    Point coordinates = coordSelectedEngine.get(j);
                    int x = (int) coordinates.getX();
                    int y = (int) coordinates.getY();
                    Component currentComponent = currentShip.getComponent(x, y);
                    if(!(currentComponent instanceof Cabine) && !(currentComponent instanceof SingleEngine) && !(currentComponent instanceof DoubleEngine))
                        throw new IllegalArgumentException("Not a valid component");
                    // if the component is a cabine with no brown alien:
                    if(currentComponent instanceof Cabine && !((Cabine) currentComponent).hasBrownAlien())
                        throw new IllegalArgumentException("No brown Alien");

                    if(currentComponent instanceof DoubleEngine)
                        contDoubleEngines++;
                }

                if(!(contDoubleEngines == usedBatteries.get(i)))
                    throw new IllegalArgumentException();

                // Checks if the selected components are actually battery components
                for(int j = 0; j < listBatteryComponent.size(); j++){
                    int selectedNumBatteries = listBatteryComponent.get(j).getValue();
                    Point coordSelectedBatteryComponent = listBatteryComponent.get(j).getKey();
                    int x = (int) coordSelectedBatteryComponent.getX();
                    int y = (int) coordSelectedBatteryComponent.getY();

                    if(!(currentShip.getComponent(x, y) instanceof BatteryComponent))
                        throw new IllegalArgumentException("Not a Battery Component");
                    else{
                        BatteryComponent currentBatteryComponent = (BatteryComponent) currentShip.getComponent(x, y);
                        if(currentBatteryComponent.getAvailability() < selectedNumBatteries)
                            throw new IllegalArgumentException("Not enough batteries in this component");
                        else
                            currentBatteryComponent.editBattery(selectedNumBatteries);
                    }
                }
                for(int j = 0; j < batteryExtracted.get(i).size(); j++){
                    if(!(checkBatteriesCargo(i, batteryExtracted.get(i))))
                        throw new IllegalArgumentException("Hai cappato numero batterie nel componente");

                }
            }
            else
                throw new IllegalArgumentException("Not enough battery in the ship");
        }
    }

    // returns true if the selected Component by the Player can actually defend the ship from the Small Meteor
    public boolean checkDefenseSmallMeteor(int indexOfPlayer, int diceResult, Component component, Meteor meteor) {
        Direction meteorDirection = meteor.getDirection();
        Ship currentShip = this.ranking.get(indexOfPlayer).getKey().getShip();
        ConnectionType front = component.getFront();
        ConnectionType right = component.getRight();
        ConnectionType back = component.getBack();
        ConnectionType left = component.getLeft();
        // if the component chosen by the player is a Shield:
        if (component instanceof Shield) {
            switch (meteorDirection) {
                case FRONT:
                    if (front == ConnectionType.FUNCTION)
                        return true;
                case RIGHT:
                    if (right == ConnectionType.FUNCTION)
                        return true;
                case BACK:
                    if (back == ConnectionType.FUNCTION)
                        return true;
                case LEFT:
                    if (left == ConnectionType.FUNCTION)
                        return true;
            }
            return false;
        }
        // if the component chosen by the player is a generic component:
        switch(meteorDirection){
            case FRONT:
                int i = 5;
                int flagFront = 0;
                while(i < 10 && flagFront != 1){
                    if(currentShip.getComponent(i, diceResult) instanceof Empty || currentShip.getComponent(i, diceResult) instanceof NotPlaceble)
                        i++;
                    flagFront = 1;
                }
                if(currentShip.getComponent(i, diceResult).getFront() == ConnectionType.SMOOTH)
                    return true;
            case RIGHT:
                int j = 10;
                int flagRight = 0;
                while(j > 3 && flagRight != 1){
                    if(currentShip.getComponent(diceResult, j) instanceof Empty || currentShip.getComponent(diceResult, j) instanceof NotPlaceble)
                        j--;
                    flagRight = 1;
                }
                if(currentShip.getComponent(diceResult, j).getRight() == ConnectionType.SMOOTH)
                    return true;
            case BACK:
                int i1 = 9;
                int flagBack = 0;
                while(i1 > 4 && flagBack != 1){
                    if(currentShip.getComponent(i1, diceResult) instanceof Empty || currentShip.getComponent(i1, diceResult) instanceof NotPlaceble)
                        i1--;
                    flagBack = 1;
                }
                if(currentShip.getComponent(i1, diceResult).getBack() == ConnectionType.SMOOTH)
                    return true;
            case LEFT:
                int j1 = 4;
                int flagLeft = 0;
                while(j1 < 11 && flagLeft != 1){
                    if(currentShip.getComponent(diceResult, j1) instanceof Empty || currentShip.getComponent(diceResult, j1) instanceof NotPlaceble)
                        j1++;
                    flagLeft = 1;
                }
                if(currentShip.getComponent(diceResult, j1).getLeft() == ConnectionType.SMOOTH)
                    return true;
        }
        return false;
    }

    // returns true if the selected Component by the Player can actually defend the ship from the Big Meteor
    public boolean checkDefenseBigMeteorOne(int indexOfPlayer, int diceResult, Component component, Meteor meteor){
        if(!(component instanceof SingleCannon) && !(component instanceof DoubleCannon))
            return false;
        Direction meteorDirection = meteor.getDirection();
        Ship currentShip = this.ranking.get(indexOfPlayer).getKey().getShip();
        ConnectionType front = component.getFront();
        ConnectionType right = component.getRight();
        ConnectionType back = component.getBack();
        ConnectionType left = component.getLeft();
        if(component instanceof SingleCannon) {
            switch (meteorDirection) {
                case FRONT:
                    int i = 5;
                    int flagFront = 0;
                    while (i < 10 && flagFront != 1) {
                        if (currentShip.getComponent(i, diceResult) instanceof Empty || currentShip.getComponent(i, diceResult) instanceof NotPlaceble)
                            i++;
                        flagFront = 1;
                    }
                    if (currentShip.getComponent(i, diceResult).getFront() == ConnectionType.FUNCTION)
                        return true;
                case RIGHT:
                    int j = 10;
                    int flagRight = 0;
                    while (j > 3 && flagRight != 1) {
                        if (currentShip.getComponent(diceResult, j) instanceof Empty || currentShip.getComponent(diceResult, j) instanceof NotPlaceble)
                            j--;
                        flagRight = 1;
                    }
                    if (currentShip.getComponent(diceResult, j).getRight() == ConnectionType.FUNCTION)
                        return true;
                case BACK:
                    int i1 = 9;
                    int flagBack = 0;
                    while (i1 > 4 && flagBack != 1) {
                        if (currentShip.getComponent(i1, diceResult) instanceof Empty || currentShip.getComponent(i1, diceResult) instanceof NotPlaceble)
                            i1--;
                        flagBack = 1;
                    }
                    if (currentShip.getComponent(i1, diceResult).getBack() == ConnectionType.FUNCTION)
                        return true;
                case LEFT:
                    int j1 = 4;
                    int flagLeft = 0;
                    while (j1 < 11 && flagLeft != 1) {
                        if (currentShip.getComponent(diceResult, j1) instanceof Empty || currentShip.getComponent(diceResult, j1) instanceof NotPlaceble)
                            j1++;
                        flagLeft = 1;
                    }
                    if (currentShip.getComponent(diceResult, j1).getLeft() == ConnectionType.FUNCTION)
                        return true;
            }
        }
        return false;
    }

    public boolean checkDefenseBigMeteorTwo(int indexOfPlayer, int diceResult, Component component, Meteor meteor){
        if(!(component instanceof SingleCannon) && !(component instanceof DoubleCannon))
            return false;
        Direction meteorDirection = meteor.getDirection();
        Ship currentShip = this.ranking.get(indexOfPlayer).getKey().getShip();
        ConnectionType front = component.getFront();
        ConnectionType right = component.getRight();
        ConnectionType back = component.getBack();
        ConnectionType left = component.getLeft();

        switch(meteorDirection){
            case FRONT:
                int i = 5;
                int flagFront = 0;
                while(i < 10 && flagFront != 1){
                    if(currentShip.getComponent(i, diceResult) instanceof Empty || currentShip.getComponent(i, diceResult) instanceof NotPlaceble)
                        i++;
                    flagFront = 1;
                }
                if(currentShip.getComponent(i, diceResult).getFront() == ConnectionType.FUNCTION)
                    return true;
            case RIGHT:
                int j = 10;
                int flagRight = 0;
                while(j > 3 && flagRight != 1){
                    if(currentShip.getComponent(diceResult, j) instanceof Empty || currentShip.getComponent(diceResult, j) instanceof NotPlaceble)
                        j--;
                    flagRight = 1;
                }
                if(currentShip.getComponent(diceResult, j).getRight() == ConnectionType.FUNCTION)
                    return true;
            case BACK:
                int i1 = 9;
                int flagBack = 0;
                while(i1 > 4 && flagBack != 1){
                    if(currentShip.getComponent(i1, diceResult) instanceof Empty || currentShip.getComponent(i1, diceResult) instanceof NotPlaceble)
                        i1--;
                    flagBack = 1;
                }
                if(currentShip.getComponent(i1, diceResult).getBack() == ConnectionType.FUNCTION)
                    return true;
            case LEFT:
                int j1 = 4;
                int flagLeft = 0;
                while(j1 < 11 && flagLeft != 1){
                    if(currentShip.getComponent(diceResult, j1) instanceof Empty || currentShip.getComponent(diceResult, j1) instanceof NotPlaceble)
                        j1++;
                    flagLeft = 1;
                }
                if(currentShip.getComponent(diceResult, j1).getLeft() == ConnectionType.FUNCTION)
                    return true;
        }
        return false;
    }

    public static void main(String args[]){



    }

}