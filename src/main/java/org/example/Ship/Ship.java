package org.example.Ship;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Components.*;
import org.example.Components.Component;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;
import org.example.Player;

import java.awt.*;
import java.util.*;
import java.util.List;

public abstract class Ship {
    private int numLoseComponent;
    private int numBatteries;
    private int numAstronaut;
    private int bookableComponent;
    protected Component shipMatrix[][];

    public Ship() {
        this.numLoseComponent = 0;
        this.numBatteries = 0;
        this.numAstronaut = 0;
        this.bookableComponent = 2;
        this.shipMatrix = new Component[11][12];
    }

    public int getNumAstronaut(){
        return this.numAstronaut;
    }

    public int getNumLoseComponent(){
        return this.numLoseComponent;
    }

    public int getNumBatteries(){
        return this.numBatteries;
    }

    public Component[][] getShip(){
        return this.shipMatrix;
    }

    /*
    * Se è prenotabile, decrementa e restituisce true, altrimenti restituisce false
     */
    public boolean decreaseBookableComponent(){
        if(bookableComponent > 0){
            this.bookableComponent --;
            return true;
        }
        return false;
    }

    /*
    public Map<Color, Integer> getAllCargo() {
        // Inizializza la mappa con i colori utilizzati
        Map<Color, Integer> cargoCount = new HashMap<>();
        cargoCount.put(Color.RED, 0);
        cargoCount.put(Color.BLUE, 0);
        cargoCount.put(Color.GREEN, 0);
        cargoCount.put(Color.YELLOW, 0);

        List<Point> cargoHolds = findComponentByType(CargoHold.class);
        for (Point p : cargoHolds) {
            CargoHold ch = (CargoHold) getComponent(p.x, p.y);
            for (Color color : ch.getCargo()) {
                cargoCount.put(color, cargoCount.get(color) + 1);
            }
        }

        List<Point> specialCargoHolds = findComponentByType(SpecialCargoHold.class);
        for (Point p : specialCargoHolds) {
            SpecialCargoHold sch = (SpecialCargoHold) getComponent(p.x, p.y);
            for (Color color : sch.getCargo()) {
                cargoCount.put(color, cargoCount.get(color) + 1);
            }
        }

        return cargoCount;
    }
    */

    public Component getComponent(int row, int col) {
        return this.shipMatrix[row][col];
    }

    public List<Point> findComponentByType(Class<? extends Component> targetType) {
        List<Point> targetComponent = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                if (shipMatrix[i][j].getClass().isInstance(targetType))
                    targetComponent.add(new Point(i, j));
            }
        }
        return targetComponent;
    }

    public boolean checkCompatibility() {
        return true;
    }

    //bisogna gestire il fatto che se si toglie un componente vanno tolti anche quelli che sono collegati solo a lui
    public void removeComponent(int row, int col){
        if(row >= 0 && row < 12 && col >= 0 && col < 11) {
            Component removed = shipMatrix[row][col];

            if (!(removed instanceof Empty) && !(removed instanceof NotPlaceble)) {
                numLoseComponent++;
                shipMatrix[row][col] = new Empty();
            }
        }
    }

    /*
    il giocatore sceglie che cargo eliminare, bisogna partire da quelli di più valore
     */
    public void cargosMoreExpensiveToDelete(int numCargo){

    }

    /*public void manageSmallMeteor(Meteor met, int diceRes) {
        // Returns a List of the player's shields, if they exist
        List<MutablePair<int[], Component>> listOfShields = this.findComponentByType(Shield.class);
        Direction metDirection = met.getDirection();

        switch (metDirection) {
            case FRONT:
                int countF = 0;
                for (MutablePair<int[], Component> listOfShield : listOfShields) {
                    Component shield = listOfShield.getValue();
                    if (shield.getFront() == ConnectionType.FUNCTION)
                        countF++;
                }

                if (countF == 0) {
                    int i = 0;
                    while (i<5) {
                        Component riskingComponent = this.getComponent(i, diceRes);
                        if (riskingComponent instanceof Empty || riskingComponent instanceof NotPlaceble)
                            i++;
                        else if (this.numBatteries == 0  && riskingComponent.getFront() != ConnectionType.SMOOTH)
                            this.removeComponent(i, diceRes);
                        else{

                                //Ask player if he wants to discard battery

                            if(//Sceglie di usare true)
                                this.numBatteries -= 1;
                        }

                    }
                }
                break;

            case RIGHT:
                int countR = 0;
                for (MutablePair<int[], Component> listOfShield : listOfShields) {
                    Component shield = listOfShield.getValue();
                    if (shield.getRight() == ConnectionType.FUNCTION)
                        countR++;
                }
                if (countR == 0) {
                    int j = 6;
                    while (j > 0) {
                        Component riskingComponent = this.getComponent(diceRes, j);
                        if (riskingComponent instanceof Empty || riskingComponent instanceof NotPlaceble) {
                            j--;
                        }
                        else if (this.numBatteries == 0 && riskingComponent.getRight() != ConnectionType.SMOOTH)
                            this.removeComponent(diceRes, j);
                        else{

                            //Chiedi al giocatore se vuole usare una batteria

                            if(//Sceglie di usare true)
                                this.numBatteries -= 1;
                        }
                    }
                }
                break;

            case BACK:
                int countB = 0;
                for (MutablePair<int[], Component> listOfShield : listOfShields) {
                    Component shield = listOfShield.getValue();
                    if (shield.getBack() == ConnectionType.FUNCTION)
                        countB++;
                }
                if (countB == 0) {
                    int i = 4;
                    while (i > 0) {
                        Component riskingComponent = this.getComponent(i, diceRes);
                        if (riskingComponent instanceof Empty || riskingComponent instanceof NotPlaceble)
                            i--;
                        else if (this.numBatteries == 0 && riskingComponent.getBack() != ConnectionType.SMOOTH)
                            this.removeComponent(i, diceRes);
                        else{

                            Chiedi al giocatore se vuole usare una batteria

                            if(//Sceglie di usare true)
                                this.numBatteries -= 1;
                        }

                    }
                }
                break;

            case LEFT:
                int countL = 0;
                for (int i = 0; i < listOfShields.size(); i++) {
                    Component shield = listOfShields.get(i).getValue();
                    if (shield.getLeft() == ConnectionType.FUNCTION)
                        countL++;
                }
                if (countL == 0) {
                    int j = 0;
                    while (j < 7) {
                        Component riskingComponent = this.getComponent(diceRes, j);
                        if (riskingComponent instanceof Empty || riskingComponent instanceof NotPlaceble)
                            j++;
                        else if (this.numBatteries == 0 && riskingComponent.getLeft() != ConnectionType.SMOOTH)
                            this.removeComponent(diceRes, j);
                        else{
                            /*
                            Chiedi al giocatore se vuole usare una batteria

                            if(//Sceglie di usare true)
                                this.numBatteries -= 1;
                        }

                    }
                }

                break;
        }

    }

    public void manageBigMeteor(Meteor met, int diceRes) {
        // Returns a List of the player's shields, if they exist
        Direction metDirection = met.getDirection();
            switch (metDirection) {
                case FRONT:
                    int i = 0;
                    while (i < 5) {
                        if (this.shipMatrix[i][diceRes] instanceof NotPlaceble || this.shipMatrix[i][diceRes] instanceof Empty) {
                            i++;
                        } else if (this.shipMatrix[i][diceRes] instanceof SingleCannon && this.shipMatrix[i][diceRes].getFront() == ConnectionType.FUNCTION) {
                            break; // Nothing happens;
                        } else if (this.shipMatrix[i][diceRes] instanceof DoubleCannon && this.shipMatrix[i][diceRes].getFront() == ConnectionType.FUNCTION) {
                            /*
                            Ask player if he wants to discard battery

                            if (/*wants it true) {
                                this.numBatteries -= 1;
                            } else {
                                removeComponent(i, diceRes);
                            }
                        }

                    }
                    break;

                case RIGHT:
                    int j = 6;
                    while (j > 0) {
                        if (this.shipMatrix[diceRes][j] instanceof NotPlaceble || this.shipMatrix[diceRes][j] instanceof Empty) {
                            j--;
                        } else if ((this.shipMatrix[diceRes][j] instanceof SingleCannon && this.shipMatrix[diceRes][j].getRight() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes+1][j] instanceof SingleCannon && this.shipMatrix[diceRes+1][j].getRight() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes-1][j] instanceof SingleCannon && this.shipMatrix[diceRes-1][j].getRight() == ConnectionType.FUNCTION)){
                            break; // Nothing happens;
                        } else if ((this.shipMatrix[diceRes][j] instanceof DoubleCannon && this.shipMatrix[diceRes][j].getRight() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes+1][j] instanceof DoubleCannon && this.shipMatrix[diceRes+1][j].getRight() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes-1][j] instanceof DoubleCannon&& this.shipMatrix[diceRes-1][j].getRight() == ConnectionType.FUNCTION)) {
                            /*
                            Ask player if he wants to discard battery

                            if (/*wants it true) {
                                this.numBatteries -= 1;
                            } else {
                                removeComponent(diceRes, j);
                            }
                        }

                    }
                    break;

                case BACK:
                    int row = 4;
                    while (row > 0) {
                        if (this.shipMatrix[row][diceRes]  instanceof NotPlaceble || this.shipMatrix[row][diceRes] instanceof Empty) {
                            row--;
                        } else if (this.shipMatrix[row][diceRes]  instanceof SingleCannon && this.shipMatrix[row][diceRes].getBack() == ConnectionType.FUNCTION) {
                            break; // Nothing happens;
                        } else if (this.shipMatrix[row][diceRes] instanceof DoubleCannon && this.shipMatrix[row][diceRes].getBack() == ConnectionType.FUNCTION) {
                            /*
                            Ask player if he wants to discard battery

                            if (/*wants it true) {
                                this.numBatteries -= 1;
                            } else {
                                removeComponent(row, diceRes);
                            }
                        }

                    }
                    break;
                case LEFT:
                    int col = 0;
                    while (col < 7) {
                        if (this.shipMatrix[diceRes][col] instanceof NotPlaceble || this.shipMatrix[diceRes][col] instanceof Empty) {
                            col++;
                        } else if ((this.shipMatrix[diceRes][col] instanceof SingleCannon && this.shipMatrix[diceRes][col].getLeft() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes+1][col] instanceof SingleCannon && this.shipMatrix[diceRes+1][col].getLeft() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes-1][col] instanceof SingleCannon && this.shipMatrix[diceRes-1][col].getLeft() == ConnectionType.FUNCTION)) {
                            break; // Nothing happens;
                        } else if ((this.shipMatrix[diceRes][col] instanceof DoubleCannon && this.shipMatrix[diceRes][col].getLeft() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes+1][col] instanceof DoubleCannon && this.shipMatrix[diceRes+1][col].getLeft() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes-1][col] instanceof DoubleCannon && this.shipMatrix[diceRes-1][col].getLeft() == ConnectionType.FUNCTION)){
                            /*
                            Ask player if he wants to discard battery

                            if (/*wants it true) {
                                this.numBatteries -= 1;
                            } else {
                                removeComponent(diceRes, col);
                            }
                        }
                    }
                    break;
            }
        }

    */

    public void removeAstronaut(int i, int j, int numAstronautToRemove){
        Cabine cabine = (Cabine) shipMatrix[i][j];
        cabine.removeAstronaut(numAstronautToRemove);
        numAstronaut -= numAstronautToRemove;
    }

    public void removeBatteries(List<MutablePair<Point, Integer>> usedBatteriesPerComponent) {
        int size = usedBatteriesPerComponent.size();
        for(int i = 0; i < size; i++){
            int x = (int) usedBatteriesPerComponent.get(i).getKey().getX();
            int y = (int) usedBatteriesPerComponent.get(i).getKey().getY();
            BatteryComponent component = (BatteryComponent) this.getComponent(x, y);
            int currentAvailable = component.getAvailability();
            int toRemove = usedBatteriesPerComponent.get(i).getValue();
            component.setAvailable(currentAvailable-toRemove);
        }
    }

    /*
    public void removeCargo(int i, int j, List<Color> cargoToRemove) {
        if(shipMatrix[i][j] instanceof CargoHold){
            CargoHold ch = (CargoHold) shipMatrix[i][j];
            ch.removeCargo(cargoToRemove);
        }else{
            SpecialCargoHold sch = (SpecialCargoHold) shipMatrix[i][j];
            sch.removeCargo(cargoToRemove);
        }
    }

    public void removeCargo(int i, int j, Color cargoToRemove) {
        if(shipMatrix[i][j] instanceof CargoHold){
            CargoHold ch = (CargoHold) shipMatrix[i][j];
            ch.removeCargo(cargoToRemove);
        }else{
            SpecialCargoHold sch = (SpecialCargoHold) shipMatrix[i][j];
            sch.removeCargo(cargoToRemove);
        }
    }
    */

}

