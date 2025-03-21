//package org.example;
//
//import org.example.AdventureCard.ExternalAttack.CannonFire;
//import org.example.Components.*;
//import org.example.Components.Component;
//import org.example.DataStructures.MutablePair;
//import org.example.EnumerationType.ConnectionType;
//import org.example.EnumerationType.Direction;
//import org.example.Ship.Ship;
//
//import java.awt.*;
//import java.util.*;
//import java.util.List;
//
//import static org.example.EnumerationType.ConnectionType.FUNCTION;
//import static org.example.EnumerationType.Dimension.BIG;
//import static org.example.EnumerationType.Dimension.SMALL;
//import static org.example.EnumerationType.Direction.*;
//
//public class GameController {
//    private List<MutablePair<Player, Integer>> ranking;
//    private Stack<AdventureCard> deck;
//    private List<List<AdventureCard>> smallDeck;
//    private Stack<Component> availableComponent;
//
//    // true if the declared engine strength is coherent to the actual engine strength of the player's Ship
//    public boolean checkEngineStrength(int indexOfPlayer, List<Point> engines, int declaredStrength) {
//        Player currentPlayer = this.ranking.get(indexOfPlayer).getKey();
//        Ship currentShip = currentPlayer.getShip();
//        double actualEngineStrength = 0.0;
//        for (int i = 0; i < engines.size(); i++) {
//            int x = (int) engines.get(i).getX();
//            int y = (int) engines.get(i).getY();
//            Component toVerify = currentShip.getComponent(x, y);
//            if (toVerify instanceof SingleEngine)
//                actualEngineStrength += 1;
//            else if (toVerify instanceof DoubleEngine)
//                actualEngineStrength += 2;
//        }
//
//        if (actualEngineStrength == declaredStrength)
//            return true;
//        else return false;
//    }
//
//    //nella lista gli indici corrispondono ai player per ordine di ranking
//    public void abandonedShip(List<Integer> choices, List<List<MutablePair<Point, Integer>>> cabineRemoved) {
//        AbandonedShip card = (AbandonedShip) deck.peek();
//        int necessaryNumAstronaut = card.getNumNeededAstronaut();
//        for (int i = 0; i < choices.size(); i++) {
//            Player p = ranking.get(i).getKey();
//            if (choices.get(i) == -1) {
//                break;
//            }
//            if (choices.get(i) == 1 && checkAstronaut(i, cabineRemoved.get(i))) {
//                card.playCard(ranking, i, cabineRemoved.get(i));
//                break;
//            }
//        }
//    }
//
//    public void combatZoneOne(List<Integer> crew, int playerMinCrew) {
//        CombatZone card = (CombatZone) deck.peek();
//        checkCrewComponent(crew);
//        if (!checkShipMinCrew(playerMinCrew)) {
//            throw new IllegalStateException(ranking.get(playerMinCrew).getKey().getNickname() + "is not the player with the minimum number of astronauts");
//        }
//        card.playCard(ranking, playerMinCrew);
//    }
//
//    public void CombatZoneOne(int playerMinCannonPower, List<List<Point>> cannons, List<List<MutablePair<Point, Integer>>> batteries) {
//        CombatZone card = (CombatZone) deck.peek();
//
//        checkMinCannonStrength(playerMinCannonPower, cannons, batteries);
//
//        card.playCard(ranking, playerMinCannonPower, batteries);
//    }
//
//    public void CombatZoneTwoWithAstronaut(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, Integer>> astronauts) {
//        CombatZone card = (CombatZone) deck.peek();
//
//        checkMinEngineStrength(playerMinEnginePower, engine, batteries);
//
//        if (checkAstronaut(playerMinEnginePower, astronauts)) {
//            card.playCardAstronaut(ranking, playerMinEnginePower, batteries, astronauts);
//        }
//    }
//
//    public void CombatZoneTwoWithCargo(int playerMinEnginePower, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries, List<MutablePair<Point, List<Color>>> cargo) {
//        CombatZone card = (CombatZone) deck.peek();
//
//        checkMinEngineStrength(playerMinEnginePower, engine, batteries);
//
//        checkRemovedCargo(playerMinEnginePower, cargo);
//        checkMostValueCargo(playerMinEnginePower, cargo, card.getNumLostZone1());
//
//        card.playCardCargo(ranking, playerMinEnginePower, batteries, cargo);
//
//    }
//
//    //da fare in seguito
//    public void CombatZoneThree() {
//
//    }
//
//    //prende la lista delle cabine selezionate dal player e deve controllare che le cabine siano adiacenti e che ci siano astronauti
//    public void epidemic(List<MutablePair<Player, List<Point>>> hitCabin) {
//        Epidemic card = (Epidemic) deck.peek();
//        for (int i = 0; i < hitCabin.size(); i++) {
//            Player player = hitCabin.get(i).getKey();
//            for (Point p : hitCabin.get(i).getValue()) {
//                boolean found = false;
//                Component component = player.getShip().getComponent(p.x, p.y);
//                if (!(component instanceof Cabine)) {
//                    throw new IllegalStateException("You have selected a non-cabine component");
//                }
//                Cabine cabine = (Cabine) component;
//                if (cabine.getNumAstronauts() == 0 && !cabine.hasPurpleAlien() && !cabine.hasBrownAlien()) {
//                    throw new IllegalStateException("You have selected a cabine without astronauts or aliens");
//                }
//                if (player.getShip().getComponent(p.x, p.y + 1) instanceof Cabine) {
//                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x, p.y + 1);
//                    if (cabine2.getLeft() != ConnectionType.SMOOTH) {
//                        found = true;
//                    }
//                }
//                if (player.getShip().getComponent(p.x, p.y - 1) instanceof Cabine) {
//                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x, p.y - 1);
//                    if (cabine2.getRight() != ConnectionType.SMOOTH) {
//                        found = true;
//                    }
//                }
//                if (player.getShip().getComponent(p.x + 1, p.y) instanceof Cabine) {
//                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x + 1, p.y);
//                    if (cabine2.getFront() != ConnectionType.SMOOTH) {
//                        found = true;
//                    }
//                }
//                if (player.getShip().getComponent(p.x - 1, p.y) instanceof Cabine) {
//                    Cabine cabine2 = (Cabine) player.getShip().getComponent(p.x - 1, p.y);
//                    if (cabine2.getBack() != ConnectionType.SMOOTH) {
//                        found = true;
//                    }
//                }
//                if (found == false) {
//                    throw new IllegalStateException("You have selected a cabine that doesn't have other cabines around");
//                }
//
//            }
//        }
//        card.playCard(hitCabin);
//    }
//
//    public List<Player> Pirates(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<Boolean> choices) {
//        Pirates card = (Pirates) deck.peek();
//        boolean defeat = false;
//        List<Player> defeated = new ArrayList<Player>();
//        for (int i = 0; i < cannons.size() && !defeat; i++) {
//            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
//            if (cannonPower > card.getCannonStrength() && choices.get(i)) {
//                card.playCard(i, 1, cannons.get(i).getValue(), ranking);
//                defeat = true;
//            } else if (cannonPower < card.getCannonStrength()) {
//                card.playCard(i, 0, cannons.get(i).getValue(), ranking);
//                defeated.add(ranking.get(i).getKey());
//            }
//        }
//        return defeated;
//    }
//
//    //Il primo integer indica il numero della scelta (il primo è stato effettivamente primo?) parte da 0 perchè mi serve anche per l'indice
//    //se l'utente non ha ancora inserito la scelta gli mettiamo -1 in entrambi gli
//    //se non ha abbastanza spazio oppure è già pieno, non c'è un riferimento alla banca. qui vengono assegnati solo i point ai cargo
//    public void planets(List<MutablePair<Integer, Integer>> choices, List<List<MutablePair<Point, List<Color>>>> cargoHold) {
//        Planets card = (Planets) deck.peek();
//        int avaiablePlanets = card.getCargoPlanet().size();
//        Stack<Integer> indexOfPlayers = new Stack<>();
//        for (int i = 0; i < choices.size(); i++) {
//            MutablePair<Integer, Integer> choice = choices.get(i);
//            if (choice.getKey() == -1 && choice.getValue() != -1) {
//                throw new IllegalStateException("You have not selected a planet");
//            }
//            if (choice.getKey() != i && !ranking.get(i).getKey().equals(choice.getKey())) {
//                throw new IllegalStateException("The player order is not correct");
//            }
//            if (choice.getValue() > card.getCargoPlanet().size()) {
//                throw new IllegalStateException("You have selected a non-existent planet");
//            }
//            if (choice.getKey() == 1) {
//                checkAddCargo(i, cargoHold.get(i));
//                List<Color> cargoPlanets = card.getCargoPlanet().get(choice.getValue());
//                //check sulla list<Color> cargo sia contenuta nella lista dei cargo del pianeta scelto
//                for (MutablePair<Point, List<Color>> cargo : cargoHold.get(i)) {
//                    if (!cargoPlanets.containsAll(cargo.getValue())) {
//                        throw new IllegalStateException("you have selected wrong cargo");
//                    }
//                    cargoPlanets.removeAll(cargo.getValue());
//                }
//                indexOfPlayers.push(i);
//                avaiablePlanets--;
//            }
//            if (avaiablePlanets == 0) {
//                break;
//            }
//        }
//        card.playCard(ranking, indexOfPlayers, cargoHold);
//    }
//
//    //prende la lista di giocatori con la lista dei tentativi che hanno fatto (coordinate)
//    public void sabotage(List<Integer> crew, int indexOfPlayer, List<Point> attempts) {
//        Sabotage card = (Sabotage) deck.peek();
//        checkCrewComponent(crew);
//        if (!checkShipMinCrew(indexOfPlayer)) {
//            throw new IllegalArgumentException("not player with minimum crew");
//        }
//
//        if (attempts.size() > 3) {
//            throw new IllegalArgumentException("too many attempts");
//        }
//        Player player = ranking.get(indexOfPlayer).getKey();
//        for (int i = 0; i < attempts.size(); i++) {
//            Point attempt = attempts.get(i);
//            int row = attempt.x;
//            int col = attempt.y;
//
//            if (!(player.getShip().getComponent(row, col) instanceof Empty) && !(player.getShip().getComponent(row, col) instanceof NotPlaceble)) {
//                throw new IllegalArgumentException("attempt " + (i + 1) + " is already sabotage");
//            }
//        }
//
//        int row = attempts.get(attempts.size() - 1).x;
//        int col = attempts.get(attempts.size() - 1).y;
//
//        card.playCard(player, row, col);
//    }
//
//    public boolean checkAstronaut(Player p, List<MutablePair<Point, Integer>> cabineRemoved) {
//        for (MutablePair<Point, Integer> cabine : cabineRemoved) {
//            Integer x = cabine.getKey().x;
//            Integer y = cabine.getKey().y;
//            if (!(p.getShip().getComponent(x, y) instanceof Cabine)) {
//                throw new IllegalStateException("You have not selected only cabins");
//            }
//            Cabine c = (Cabine) p.getShip().getComponent(x, y);
//            if (c.getNumAstronauts() < cabine.getValue()) {
//                throw new IllegalStateException("You have not selected enough astronauts");
//            }
//        }
//        return true;
//    }
//
//    public void Smugglers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, List<Color>>>> cargo, List<MutablePair<Point, Integer>> batteries_cargo, List<Boolean> choices) {
//        Smugglers card = (Smugglers) deck.peek();
//        boolean defeat = false;
//        for (int i = 0; i < cannons.size() && !defeat; i++) {
//            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
//            if (cannonPower > card.getCannonStrength() && choices.get(i)) {
//                checkAddCargo(i, cargo.get(i));
//                card.playCard(i, 1, cannons.get(i).getValue(), cargo.get(i), batteries_cargo, ranking);
//                defeat = true;
//            } else if (cannonPower < card.getCannonStrength()) {
//                checkBatteries(i, batteries_cargo);
//                checkRemovedCargo(i, cargo.get(i));
//                card.playCard(i, 0, cannons.get(i).getValue(), cargo.get(i), batteries_cargo, ranking);
//            }
//        }
//    }
//
//    public void Slavers(List<MutablePair<List<Point>, List<MutablePair<Point, Integer>>>> cannons, List<List<MutablePair<Point, Integer>>> astronauts, List<Boolean> choices) {
//        Slavers card = (Slavers) deck.peek();
//        boolean defeat = false;
//        for (int i = 0; i < cannons.size() && !defeat; i++) {
//            double cannonPower = checkCannonStrength(i, cannons.get(i).getKey(), cannons.get(i).getValue());
//            if (cannonPower > card.getCannonStrength() && checkAstronaut(i, astronauts.get(i))) {
//                card.playCard(i, 1, choices.get(i), cannons.get(i).getValue(), astronauts.get(i), ranking);
//                defeat = true;
//            } else if (cannonPower < card.getCannonStrength()) {
//                card.playCard(i, 0, false, cannons.get(i).getValue(), astronauts.get(i), ranking);
//            }
//        }
//    }
//
//    public void starDust(List<MutablePair<Player, Integer>> exposedConnectors) {
//        StarDust card = (StarDust) deck.peek();
//        for (int i = 0; i < exposedConnectors.size(); i++) {
//            Player player = exposedConnectors.get(i).getKey();
//            if (exposedConnectors.get(i).getValue() != (numExposedConnectors(player.getShip()))) {
//                throw new IllegalArgumentException("exposed connectors do not match");
//            }
//        }
//
//        int exposedConnectorsIndex = 0;
//        for (int i = ranking.size() - 1; i >= 0 && exposedConnectorsIndex < exposedConnectors.size(); i--) {
//            Player player = ranking.get(i).getKey();
//            int numExposedConnectors = numExposedConnectors(player.getShip());
//            if (numExposedConnectors > 0) {
//                Player rightPlayer = exposedConnectors.get(exposedConnectorsIndex).getKey();
//                if (!rightPlayer.equals(player)) {
//                    throw new IllegalArgumentException("players are not in reversed order");
//                }
//                exposedConnectorsIndex++;
//            }
//        }
//        card.playCard(exposedConnectors, ranking);
//    }
//
//    //lostComponents e shieldUsed ordinate: prima ogni cannonata poi ogni giocatore
//    public void cannonFire(List<CannonFire> cannonFires, List<Integer> dices, List<List<List<Point>>> lostComponents, List<List<MutablePair<Point, Point>>> shieldUsed, List<Player> players) {
//        for (int i = 0; i < cannonFires.size(); i++) {
//            for (int j = 0; j < players.size(); j++) {
//                //se ha attivato lo scudo controllo se l'ha fatto bene
//                if (shieldUsed.get(i).get(j).getKey().x != -1) {  //se in un turno non si usa lo scudo, prima coordinata = -1
//                    Component component1 = players.get(j).getShip().getComponent(shieldUsed.get(i).get(j).getKey().x, shieldUsed.get(i).get(j).getKey().y);
//                    Component component2 = players.get(j).getShip().getComponent(shieldUsed.get(i).get(j).getValue().x, shieldUsed.get(i).get(j).getValue().y);
//                    Direction direction = cannonFires.get(i).getDirection();
//                    if (component1 instanceof Shield) {
//                        if (cannonFires.get(i).getDimension().equals(BIG)) {
//                            throw new IllegalArgumentException("Shield activated for nothing");
//                        }
//                        if (direction.equals(FRONT) && !component1.getFront().equals(FUNCTION)) {
//                            throw new IllegalArgumentException("Wrong side");
//                        }
//                        if (direction.equals(BACK) && !component1.getBack().equals(FUNCTION)) {
//                            throw new IllegalArgumentException("Wrong side");
//                        }
//                        if (direction.equals(LEFT) && !component1.getLeft().equals(FUNCTION)) {
//                            throw new IllegalArgumentException("Wrong side");
//                        }
//                        if (direction.equals(RIGHT) && !component1.getRight().equals(FUNCTION)) {
//                            throw new IllegalArgumentException("Wrong side");
//                        }
//                    } else {
//                        throw new IllegalArgumentException("Component is not a shield");
//                    }
//                    if (component2 instanceof BatteryComponent battery) {
//                        if (battery.getAvailability() == 0) {
//                            throw new IllegalArgumentException("Not enough batteries in that battery component");
//                        }
//                    } else {
//                        throw new IllegalArgumentException("Component is not a battery");
//                    }
//                }
//
//                if (cannonFires.get(i).getDirection().equals(FRONT)) {
//                    int column = dices.get(i), line;
//                    for (line = 0; line < 11 && (players.get(j).getShip().getComponent(line, column) instanceof Empty || players.get(j).getShip().getComponent(line, column) instanceof NotPlaceble); line++)
//                        ;
//                    if (line == 11) {  //cannonata manca la nave
//                        if (shieldUsed.get(i).get(j).getKey().x != -1) {
//                            throw new IllegalArgumentException("Shield activated for nothing");
//                        }
//                        if (!lostComponents.get(i).get(j).isEmpty()) {
//                            throw new IllegalArgumentException("Component lost for nothing");
//                        }
//                    }
//                    if (line < 11) {  //cannonata colpisce la nave
//                        Point attacked_component = new Point(line, column);
//                        if (cannonFires.get(i).getDimension().equals(BIG) || (cannonFires.get(i).getDimension().equals(SMALL) && shieldUsed.get(i).get(j).getKey().x == -1)) { //se è grande o se non attiva scudo
//                            if (!lostComponents.get(i).get(j).contains(attacked_component)) {
//                                throw new IllegalArgumentException("Wrong lost component");
//                            }
//                            //rimuovi componente (da fare)
//                            List<Point> realLostComponents = checkLostComponents(players.get(j).getShip());
//                            realLostComponents.add(attacked_component);
//                            if (!lostComponents.get(i).get(j).containsAll(realLostComponents)) {
//                                throw new IllegalArgumentException("Missing lost component");
//                            }
//                            if (!realLostComponents.containsAll(lostComponents.get(i).get(j))) {
//                                throw new IllegalArgumentException("Component lost for nothing");
//                            }
//                            //rimuovi altri componenti (da fare)
//
//                        } else if (cannonFires.get(i).getDimension().equals(SMALL)) { //forse la cond non serve neanche
//                            if (!lostComponents.get(i).get(j).isEmpty()) {
//                                throw new IllegalArgumentException("Component lost for nothing");
//                            }
//                        }
//                    }
//                }
//
//                if (cannonFires.get(i).getDirection().equals(BACK)) {
//                    int column = dices.get(i), line;
//                    for (line = 10; line >= 0 && (players.get(j).getShip().getComponent(line, column) instanceof Empty || players.get(j).getShip().getComponent(line, column) instanceof NotPlaceble); line--)
//                        ;
//                    if (line == -1) {  //cannonata manca la nave
//                        if (shieldUsed.get(i).get(j).getKey().x != -1) {
//                            throw new IllegalArgumentException("Shield activated for nothing");
//                        }
//                        if (!lostComponents.get(i).get(j).isEmpty()) {
//                            throw new IllegalArgumentException("Component lost for nothing");
//                        }
//                    }
//                    if (line >= 0) {  //cannonata colpisce la nave
//                        Point attacked_component = new Point(line, column);
//                        if (cannonFires.get(i).getDimension().equals(BIG) || (cannonFires.get(i).getDimension().equals(SMALL) && shieldUsed.get(i).get(j).getKey().x == -1)) { //se è grande o se non attiva scudo
//                            if (!lostComponents.get(i).get(j).contains(attacked_component)) {
//                                throw new IllegalArgumentException("Wrong lost component");
//                            }
//                            //rimuovi componente (da fare)
//                            List<Point> realLostComponents = checkLostComponents(players.get(j).getShip());
//                            realLostComponents.add(attacked_component);
//                            if (!lostComponents.get(i).get(j).containsAll(realLostComponents)) {
//                                throw new IllegalArgumentException("Missing lost component");
//                            }
//                            if (!realLostComponents.containsAll(lostComponents.get(i).get(j))) {
//                                throw new IllegalArgumentException("Component lost for nothing");
//                            }
//                            //rimuovi altri componenti (da fare)
//
//                        } else if (cannonFires.get(i).getDimension().equals(SMALL)) { //forse la cond non serve neanche
//                            if (!lostComponents.get(i).get(j).isEmpty()) {
//                                throw new IllegalArgumentException("Component lost for nothing");
//                            }
//                        }
//                    }
//                }
//
//                if (cannonFires.get(i).getDirection().equals(LEFT)) {
//                    int line = dices.get(i), column;
//                    for (column = 0; column < 12 && (players.get(j).getShip().getComponent(line, column) instanceof Empty || players.get(j).getShip().getComponent(line, column) instanceof NotPlaceble); column--)
//                        ;
//                    if (column == 12) {  //cannonata manca la nave
//                        if (shieldUsed.get(i).get(j).getKey().x != -1) {
//                            throw new IllegalArgumentException("Shield activated for nothing");
//                        }
//                        if (!lostComponents.get(i).get(j).isEmpty()) {
//                            throw new IllegalArgumentException("Component lost for nothing");
//                        }
//                    }
//                    if (column < 12) {  //cannonata colpisce la nave
//                        Point attacked_component = new Point(line, column);
//                        if (cannonFires.get(i).getDimension().equals(BIG) || (cannonFires.get(i).getDimension().equals(SMALL) && shieldUsed.get(i).get(j).getKey().x == -1)) { //se è grande o se non attiva scudo
//                            if (!lostComponents.get(i).get(j).contains(attacked_component)) {
//                                throw new IllegalArgumentException("Wrong lost component");
//                            }
//                            //rimuovi componente (da fare)
//                            List<Point> realLostComponents = checkLostComponents(players.get(j).getShip());
//                            realLostComponents.add(attacked_component);
//                            if (!lostComponents.get(i).get(j).containsAll(realLostComponents)) {
//                                throw new IllegalArgumentException("Missing lost component");
//                            }
//                            if (!realLostComponents.containsAll(lostComponents.get(i).get(j))) {
//                                throw new IllegalArgumentException("Component lost for nothing");
//                            }
//                            //rimuovi altri componenti (da fare)
//                        } else if (cannonFires.get(i).getDimension().equals(SMALL)) { //forse la cond non serve neanche
//                            if (!lostComponents.get(i).get(j).isEmpty()) {
//                                throw new IllegalArgumentException("Component lost for nothing");
//                            }
//                        }
//                    }
//                }
//
//                if (cannonFires.get(i).getDirection().equals(RIGHT)) {
//                    int line = dices.get(i), column;
//                    for (column = 11; column >= 0 && (players.get(j).getShip().getComponent(line, column) instanceof Empty || players.get(j).getShip().getComponent(line, column) instanceof NotPlaceble); column--)
//                        ;
//                    if (column == -1) {  //cannonata manca la nave
//                        if (shieldUsed.get(i).get(j).getKey().x != -1) {
//                            throw new IllegalArgumentException("Shield activated for nothing");
//                        }
//                        if (!lostComponents.get(i).get(j).isEmpty()) {
//                            throw new IllegalArgumentException("Component lost for nothing");
//                        }
//                    }
//                    if (column >= 0) {  //cannonata colpisce la nave
//                        Point attacked_component = new Point(line, column);
//                        if (cannonFires.get(i).getDimension().equals(BIG) || (cannonFires.get(i).getDimension().equals(SMALL) && shieldUsed.get(i).get(j).getKey().x == -1)) { //se è grande o se non attiva scudo
//                            if (!lostComponents.get(i).get(j).contains(attacked_component)) {
//                                throw new IllegalArgumentException("Wrong lost component");
//                            }
//                            //rimuovi componente (da fare)
//                            List<Point> realLostComponents = checkLostComponents(players.get(j).getShip());
//                            realLostComponents.add(attacked_component);
//                            if (!lostComponents.get(i).get(j).containsAll(realLostComponents)) {
//                                throw new IllegalArgumentException("Missing lost component");
//                            }
//                            if (!realLostComponents.containsAll(lostComponents.get(i).get(j))) {
//                                throw new IllegalArgumentException("Component lost for nothing");
//                            }
//                            //rimuovi altri componenti (da fare)
//                        } else if (cannonFires.get(i).getDimension().equals(SMALL)) { //forse la cond non serve neanche
//                            if (!lostComponents.get(i).get(j).isEmpty()) {
//                                throw new IllegalArgumentException("Component lost for nothing");
//                            }
//                        }
//                    }
//                }
//            }
//        }
//    }
//
//    private List<Point> checkLostComponents(Ship ship) {
//        List<Point> result = new ArrayList<>();
//        return result;
//    }
//
//    //controlla che ogni componenti in batteries siano componenti batteria, che contengano quel numero di batterie, poi controlla che ogni componente in cannons sia un cannone, un cannone doppio o una cabina che contiene un alieno marrone,
//    // che ci siano le batterie necessarie per attivarli tutti, e infine che siano stati selezionati tutti i cannoni singoli
//    public double checkCannonStrength(int indexOfPlayer, List<Point> cannons, List<MutablePair<Point, Integer>> batteries) {
//        double cannonPower = 0.0;
//        int neededBatteries = 0;
//        for (Point coordinates : cannons) {
//            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
//            if (component instanceof SingleCannon) {
//                if (component.getFront() == ConnectionType.FUNCTION) {
//                    cannonPower++;
//                } else {
//                    cannonPower += 0.5;
//                }
//            } else if (component instanceof DoubleCannon) {
//                neededBatteries++;
//                if (component.getFront() == ConnectionType.FUNCTION) {
//                    cannonPower += 2;
//                } else {
//                    cannonPower++;
//                }
//            } else if (component instanceof Cabine cabine) {
//                if (!cabine.hasPurpleAlien()) {
//                    throw new IllegalArgumentException("Wrong cabine");
//                }
//                cannonPower += 2;
//            } else {
//                throw new IllegalArgumentException("Wrong component type");
//            }
//        }
//        List<Point> cannons_ship = new ArrayList<>();
//        for (int z = 0; z < 11; z++) {
//            for (int y = 0; y < 12; y++) {
//                Component c = ranking.get(indexOfPlayer).getKey().getShip().getShip()[z][y];
//                if (c instanceof SingleCannon) {
//                    cannons_ship.add(new Point(z, y));
//                }
//            }
//        }
//        for (Point point : cannons_ship) {
//            if (!cannons.contains(point)) {
//                throw new IllegalArgumentException("Missing a cannon");
//            }
//        }
//        int usedBatteries = 0;
//        for (int j = 0; j < batteries.size(); j++) {
//            Point coordinates = batteries.get(j).getKey();
//            int quantity = batteries.get(j).getValue();
//            Component component = ranking.get(indexOfPlayer).getKey().getShip().getComponent(coordinates.x, coordinates.y);
//            if (component instanceof BatteryComponent battery) {
//                if (battery.getAvailability() < quantity) {
//                    throw new IllegalArgumentException("Not enough batteries");
//                } else {
//                    usedBatteries++;
//                }
//            } else {
//                throw new IllegalArgumentException("Wrong component type");
//            }
//        }
//        if (usedBatteries != neededBatteries) {
//            throw new IllegalArgumentException("Not enough batteries");
//        }
//        return cannonPower;
//    }
//
//    public void checkMostValueCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoToRemove, int numberOfCargo) {
//        Map<Color, Integer> selectedCargo = new HashMap<>();
//        String playerName = ranking.get(indexOfPlayer).getKey().getNickname();
//        selectedCargo.put(Color.RED, 0);
//        selectedCargo.put(Color.YELLOW, 0);
//        selectedCargo.put(Color.GREEN, 0);
//        selectedCargo.put(Color.BLUE, 0);
//
//        for (MutablePair<Point, List<Color>> pair : cargoToRemove) {
//            for (Color color : pair.getValue()) {
//                selectedCargo.put(color, selectedCargo.get(color) + 1);
//            }
//        }
//
//        int totalSelected = 0;
//        for (Integer count : selectedCargo.values()) {
//            totalSelected += count;
//        }
//        if (totalSelected != numberOfCargo) {
//            throw new IllegalStateException(playerName + ", you have not entered the most valuable cargo");
//        }
//
//        Ship ship = ranking.get(indexOfPlayer).getKey().getShip();
//        Map<Color, Integer> availableCargo = ship.getAllCargo();
//
//        Color[] priorityColors = {Color.RED, Color.YELLOW, Color.GREEN, Color.BLUE};
//        int remainingToSelect = numberOfCargo;
//
//        for (Color color : priorityColors) {
//            int available = availableCargo.getOrDefault(color, 0);
//            int selected = selectedCargo.get(color);
//
//            if (remainingToSelect == 0) {
//                if (selected > 0) {
//                    throw new IllegalStateException(playerName + ", you have not selected the most valuable cargo");
//                }
//                continue;
//            }
//
//            int shouldSelect = Math.min(available, remainingToSelect);
//            if (selected != shouldSelect) {
//                throw new IllegalStateException(playerName + ", you have not selected the most valuable cargo");
//            }
//            remainingToSelect -= selected;
//        }
//    }
//
//    public void checkMinCannonStrength(int index, List<List<Point>> cannons, List<List<MutablePair<Point, Integer>>> batteries) {
//        double strength, minStrength = Double.MAX_VALUE;
//        int indexOfPlayer = -1;
//        for (int i = 0; i < ranking.size(); i++) {
//            strength = checkCannonStrength(i, cannons.get(i), batteries.get(i));
//            if (strength < minStrength) {
//                minStrength = strength;
//                indexOfPlayer = i;
//            }
//        }
//        if (indexOfPlayer != index) {
//            throw new IllegalStateException(ranking.get(index).getKey().getNickname() + "is not the player with the minimum cannon strength");
//        }
//    }
//
//    public void checkMinEngineStrength(int index, List<List<Point>> engine, List<List<MutablePair<Point, Integer>>> batteries) {
//        double strength, minStrength = Double.MAX_VALUE;
//        int indexOfPlayer = -1;
//
//        for (int i = 0; i < ranking.size(); i++) {
//            //strength = checkEngineStrength(i, engine.get(i), batteries.get(i));
//            /*if (strength < minStrength) {
//                minStrength = strength;
//                indexOfPlayer = i;
//            }*/
//        }
//        if (indexOfPlayer != index) {
//            throw new IllegalStateException(ranking.get(index).getKey().getNickname() + "is not the player with the minimum engine strength");
//        }
//    }
//
//    public void checkCrewComponent(List<Integer> crew) {
//        for (int i = 0; i < ranking.size(); i++) {
//            Player p = ranking.get(i).getKey();
//            if (p.getShip().getNumAstronaut() != crew.get(i)) {
//                throw new IllegalStateException(p.getNickname() + "did not communicate the correct number of astronauts");
//            }
//        }
//    }
//
//    //controlla se sono tutti cargohold e se c'è abbastanza spazio per le merci scelte
//    public void checkAddCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold) {
//        Player p = ranking.get(indexOfPlayer).getKey();
//        for (MutablePair<Point, List<Color>> pair : cargoHold) {
//            Component cargo = p.getShip().getComponent(pair.getKey().x, pair.getKey().y);
//            if (!(cargo instanceof CargoHold) && !(cargo instanceof SpecialCargoHold)) {
//                throw new IllegalStateException("You have selected a non-cargo component");
//            }
//            if (cargo instanceof CargoHold && pair.getValue().contains(Color.RED)) {
//                throw new IllegalStateException("You are putting a red cargo in a normal cargo hold");
//            }
//            int avaiability = 0;
//            if (cargo instanceof CargoHold) {
//                avaiability = ((CargoHold) cargo).getAvaiableQuantity();
//            } else {
//                avaiability = ((SpecialCargoHold) cargo).getAvaiableQuantity();
//            }
//            if (avaiability < pair.getValue().size()) {
//                throw new IllegalStateException("You have more cargo then available quantity");
//            }
//        }
//    }
//
//    public void checkRemovedCargo(int indexOfPlayer, List<MutablePair<Point, List<Color>>> cargoHold) {
//        Player p = ranking.get(indexOfPlayer).getKey();
//        for (MutablePair<Point, List<Color>> pair : cargoHold) {
//            Component cargoComponent = p.getShip().getComponent(pair.getKey().x, pair.getKey().y);
//            if (cargoComponent instanceof CargoHold cargo) {
//                for (Color color : pair.getValue()) {
//                    if (!cargo.getCargo().contains(color)) {
//                        throw new IllegalStateException("This cabin does not contain this cargo");
//                    }
//                }
//            }
//            if (cargoComponent instanceof SpecialCargoHold cargo) {
//                for (Color color : pair.getValue()) {
//                    if (!cargo.getCargo().contains(color)) {
//                        throw new IllegalStateException("This cabin does not contain this cargo");
//                    }
//                }
//            } else {
//                throw new IllegalStateException("You have selected a non-cargo component");
//            }
//        }
//    }
//
//    public boolean checkAstronaut(int indexOfPlayer, List<MutablePair<Point, Integer>> cabineRemoved) {
//        Player p = ranking.get(indexOfPlayer).getKey();
//        for (MutablePair<Point, Integer> cabine : cabineRemoved) {
//            Integer x = cabine.getKey().x;
//            Integer y = cabine.getKey().y;
//            if (!(p.getShip().getComponent(x, y) instanceof Cabine)) {
//                throw new IllegalStateException("You have not selected only cabins");
//            }
//            Cabine c = (Cabine) p.getShip().getComponent(x, y);
//            if (c.getNumAstronauts() < cabine.getValue()) {
//                throw new IllegalStateException("You have not selected enough astronauts");
//            }
//        }
//        return true;
//    }
//
//    private void checkBatteries(int indexOfPlayer, List<MutablePair<Point, Integer>> batteries) {
//        Player player = ranking.get(indexOfPlayer).getKey();
//        for (int j = 0; j < batteries.size(); j++) {
//            Point coordinates = batteries.get(j).getKey();
//            int quantity = batteries.get(j).getValue();
//            Component component = player.getShip().getComponent(coordinates.x, coordinates.y);
//            if (component instanceof BatteryComponent battery) {
//                if (battery.getAvailability() < quantity) {
//                    throw new IllegalArgumentException("Not enough batteries");
//                }
//            } else {
//                throw new IllegalArgumentException("Wrong component type");
//            }
//        }
//    }
//
//    public Boolean checkShipMinCrew(int indexOfPlayer) {
//        int minCrew = Integer.MAX_VALUE;
//        int index = -1;
//
//        for (int i = 0; i < ranking.size(); i++) {
//            int numCrew = ranking.get(i).getKey().getShip().getNumAstronaut();
//            if (numCrew < minCrew) {
//                minCrew = numCrew;
//                index = i;
//            }
//        }
//        if (index == indexOfPlayer) {
//            return true;
//        }
//        return false;
//    }
//
//    private int numExposedConnectors(Ship ship) {
//        int exposedComp = 0;
//        Component[][] shipMatrix = ship.getShip();
//
//        int rows = shipMatrix.length;
//        int cols = shipMatrix[0].length;
//
//        for (int r = 1; r < rows - 1; r++) {
//            for (int c = 1; c < cols - 1; c++) {
//
//                Component comp = shipMatrix[r][c];
//
//                if (comp instanceof Empty || comp instanceof NotPlaceble) {
//                    if (!(shipMatrix[r][c + 1] instanceof Empty) && !(shipMatrix[r][c + 1] instanceof NotPlaceble)) {
//                        if (shipMatrix[r][c + 1].getRight() == ConnectionType.SINGLE || shipMatrix[r][c + 1].getRight() == ConnectionType.DOUBLE || shipMatrix[r][c + 1].getRight() == ConnectionType.UNIVERSAL) {
//                            exposedComp++;
//                        }
//                    }
//                    if (!(shipMatrix[r][c - 1] instanceof Empty) && !(shipMatrix[r][c - 1] instanceof NotPlaceble)) {
//                        if (shipMatrix[r][c - 1].getLeft() == ConnectionType.SINGLE || shipMatrix[r][c - 1].getLeft() == ConnectionType.DOUBLE || shipMatrix[r][c - 1].getLeft() == ConnectionType.UNIVERSAL) {
//                            exposedComp++;
//                        }
//                    }
//                    if (!(shipMatrix[r + 1][c] instanceof Empty) && !(shipMatrix[r + 1][c] instanceof NotPlaceble)) {
//                        if (shipMatrix[r + 1][c].getFront() == ConnectionType.SINGLE || shipMatrix[r + 1][c].getFront() == ConnectionType.DOUBLE || shipMatrix[r + 1][c].getFront() == ConnectionType.UNIVERSAL) {
//                            exposedComp++;
//                        }
//                    }
//                    if (!(shipMatrix[r - 1][c] instanceof Empty) && !(shipMatrix[r - 1][c] instanceof NotPlaceble)) {
//                        if (shipMatrix[r - 1][c].getBack() == ConnectionType.SINGLE || shipMatrix[r - 1][c].getBack() == ConnectionType.DOUBLE || shipMatrix[r - 1][c].getBack() == ConnectionType.UNIVERSAL) {
//                            exposedComp++;
//                        }
//                    }
//                }
//            }
//        }
//        return exposedComp;
//    }
//
//    public boolean checkIfAllCabine(List<Point> components, Ship ship) {
//        for (int i = 0; i < components.size(); i++) {
//            int x = (int) components.get(i).getX();
//            int y = (int) components.get(i).getY();
//            if (!(ship.getComponent(x, y) instanceof Cabine))
//                return false;
//        }
//
//        return true;
//    }
//
//    public boolean checkIfAllCargoHolds(List<Point> components, Ship ship) {
//        for (int i = 0; i < components.size(); i++) {
//            int x = (int) components.get(i).getX();
//            int y = (int) components.get(i).getY();
//            if (!(ship.getComponent(x, y) instanceof CargoHold) && !(ship.getComponent(x, y) instanceof SpecialCargoHold))
//                return false;
//        }
//        return true;
//    }
//
//    public void AbandonedStation(List<Boolean> choices, List<List<Point>> selectedCabines, List<List<Integer>> removedAstronautFromCabine, List<List<Point>> selectedCargoHoldComponent, List<List<List<Color>>> cargoForEachHold) {
//        AbandonedStation card = (AbandonedStation) deck.peek();
//        for (int i = 0; i < this.ranking.size(); i++) {
//            Player currentPlayer = this.ranking.get(i).getKey();
//            Ship currentShip = currentPlayer.getShip();
//            boolean choice = choices.get(i);
//            if (choice) {
//                // Coordinates of the cabines the current player chose
//                List<Point> cabines = selectedCabines.get(i);
//                List<Integer> astronautsToRemove = removedAstronautFromCabine.get(i);
//                List<Point> cargoHolds = selectedCargoHoldComponent.get(i);
//                List<List<Color>> cargoToPut = cargoForEachHold.get(i);
//
//                // For every Point in cabines, check if it is actually a Cabine type
//                if (!checkIfAllCabine(cabines, currentShip))
//                    throw new IllegalArgumentException("Didn't select only Cabines!");
//                // For every Cabine, check if the number of the astronauts in them is >= removedAstronautFromCabine
//                for (int j = 0; j < cabines.size(); j++) {
//                    int requiredAstro = astronautsToRemove.get(j);
//                    int x = (int) cabines.get(j).getX();
//                    int y = (int) cabines.get(j).getY();
//                    Cabine currentCabine = (Cabine) currentShip.getComponent(x, y);
//                    if (currentCabine.getNumAstronauts() < requiredAstro)
//                        throw new IllegalArgumentException("Not enough astro in the cabine");
//                }
//
//                // For every Point in cargoHolds, check if it is actually a CargoHold type
//                if (!checkIfAllCargoHolds(cargoHolds, currentShip))
//                    throw new IllegalArgumentException("Didn't select only Cargo Holds!");
//                // For every Cargo Hold, check if the number of available space in them is >= cargoForEachHold
//                for (int j = 0; j < cargoHolds.size(); j++) {
//                    List<Color> listOfCargos = cargoToPut.get(j);
//                    int x = (int) cargoHolds.get(j).getX();
//                    int y = (int) cargoHolds.get(j).getY();
//                    Component currentCargoHold = currentShip.getComponent(x, y);
//                    for (int z = 0; z < listOfCargos.size(); z++) {
//                        Color currentCargo = listOfCargos.get(z);
//                        if (currentCargo == Color.RED) {
//                            if (!(currentCargoHold instanceof SpecialCargoHold))
//                                throw new IllegalArgumentException("Not a Special Cargo Hold!");
//                            else if (((SpecialCargoHold) currentCargoHold).getAvaiableQuantity() == 0)
//                                throw new IllegalArgumentException("Not enough Space for Red Cargo");
//                            else
//                                ((SpecialCargoHold) currentCargoHold).addCargo(currentCargo);   //ATTENZIONE: MODIFICA MODELLO
//                        } else {
//                            if (currentCargoHold instanceof CargoHold && ((CargoHold) currentCargoHold).getAvaiableQuantity() == 0)
//                                throw new IllegalArgumentException("Not enough space");
//                            else if (currentCargoHold instanceof SpecialCargoHold && ((SpecialCargoHold) currentCargoHold).getAvaiableQuantity() == 0) {
//                                throw new IllegalArgumentException("Not enough space");
//                            }
//
//                            if (currentCargoHold instanceof CargoHold)
//                                ((CargoHold) currentCargoHold).addCargo(currentCargo);
//                            else if (currentCargoHold instanceof SpecialCargoHold)
//                                ((SpecialCargoHold) currentCargoHold).addCargo(currentCargo);   //ATTENZIONE: MODIFICA MODELLO
//
//                        }
//
//                    }
//                }
//            }
//        }
//    }
//
//    // Control for 'Open Space' card:
//    public void OpenSpace(List<MutablePair<Player, List<Point>>> selectedEngines, List<MutablePair<Player, List<MutablePair<Point, Integer>>>> selectedBatteryComponent, List<Integer> usedBatteries, List<List<MutablePair<Point, Integer>>> batteryExtracted) {
//        OpenSpace card = (OpenSpace) deck.peek();
//        for (int i = 0; i < this.ranking.size(); i++) {
//            Player currentPlayer = selectedEngines.get(i).getKey();
//            Ship currentShip = selectedEngines.get(i).getKey().getShip();
//            List<Point> coordSelectedEngine = selectedEngines.get(i).getValue();
//            List<MutablePair<Point, Integer>> listBatteryComponent = selectedBatteryComponent.get(i).getValue();
//            int contDoubleEngines = 0;
//
//            if (currentShip.getNumBatteries() >= usedBatteries.get(i)) {
//                // Check if the selected components are actually engines (single or double)
//                for (int j = 0; j < coordSelectedEngine.size(); j++) {
//                    Point coordinates = coordSelectedEngine.get(j);
//                    int x = (int) coordinates.getX();
//                    int y = (int) coordinates.getY();
//                    Component currentComponent = currentShip.getComponent(x, y);
//                    if (!(currentComponent instanceof Cabine) && !(currentComponent instanceof SingleEngine) && !(currentComponent instanceof DoubleEngine))
//                        throw new IllegalArgumentException("Not a valid component");
//                    // if the component is a cabine with no brown alien:
//                    if (currentComponent instanceof Cabine && !((Cabine) currentComponent).hasBrownAlien())
//                        throw new IllegalArgumentException("No brown Alien");
//
//                    if (currentComponent instanceof DoubleEngine)
//                        contDoubleEngines++;
//                }
//
//                if (!(contDoubleEngines == usedBatteries.get(i)))
//                    throw new IllegalArgumentException();
//
//                // Checks if the selected components are actually battery components
//                for (int j = 0; j < listBatteryComponent.size(); j++) {
//                    int selectedNumBatteries = listBatteryComponent.get(j).getValue();
//                    Point coordSelectedBatteryComponent = listBatteryComponent.get(j).getKey();
//                    int x = (int) coordSelectedBatteryComponent.getX();
//                    int y = (int) coordSelectedBatteryComponent.getY();
//
//                    if (!(currentShip.getComponent(x, y) instanceof BatteryComponent))
//                        throw new IllegalArgumentException("Not a Battery Component");
//                    else {
//                        BatteryComponent currentBatteryComponent = (BatteryComponent) currentShip.getComponent(x, y);
//                        if (currentBatteryComponent.getAvailability() < selectedNumBatteries)
//                            throw new IllegalArgumentException("Not enough batteries in this component");
//                        else
//                            currentBatteryComponent.setAvailable(currentBatteryComponent.getAvailable() + selectedNumBatteries);
//                    }
//                }
//                for (int j = 0; j < batteryExtracted.get(i).size(); j++) {
//                    checkBatteries(i, batteryExtracted.get(i));
//                }
//            } else
//                throw new IllegalArgumentException("Not enough battery in the ship");
//        }
//    }
//
//}
