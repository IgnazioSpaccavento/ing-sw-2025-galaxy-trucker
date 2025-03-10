package org.example.Ship;

import org.example.AdventureCard.ExternalAttack.Meteor;
import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.Components.Empty;
import org.example.Components.NotPlaceble;
import org.example.DataStructures.MutablePair;
import org.example.EnumerationType.ComponentType;
import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;

import java.util.ArrayList;
import java.util.List;

public abstract class Ship {
    private int numLoseComponent;
    private int numBatteries;
    private int numAstronaut;
    private int bookableComponent;
    private int shipLevel;
    private Component shipMatrix[][];

    public Ship(int shipLevel) {
        this.numLoseComponent = 0;
        this.numBatteries = 0;
        this.numAstronaut = 0;
        this.bookableComponent = 2;
        this.shipLevel = shipLevel;
        shipMatrix = new Component[5][7];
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

    public abstract Component[][] getMatrix();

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

    public int getShipLevel(){
        return this.shipLevel;
    }

    public void setComponent(int row, int col) {
    }
    public void removeComponent(int row, int col) {
        /*
            remove
         */
        this.numLoseComponent -= 1;
    }
    public Component getComponent(int row, int col) {
        return this.shipMatrix[row][col];
    }
    public List<MutablePair<int[], Component>> findComponentByType(ComponentType targetType) {
        List<MutablePair<int[], Component>> targetComponent = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            for (int j = 0; j < 7; j++) {
                if (shipMatrix[i][j].getComponentType() == targetType)
                    targetComponent.add(new MutablePair<>(new int[]{i, j}, this.getComponent(i, j)));
            }
        }
        return targetComponent;
    }

    public boolean checkCompatibility() {
        return true;
    }

    /*
    Prendi un mazzetto durante la composizione della nave
     */
    public void pickDeck() {

    }

    //bisogna gestire il fatto che se si toglie un componente vanno tolti anche quelli che sono collegati solo a lui
    public void removeComponent(int row, int col){
        if(row >= 0 && row < getMatrix().length && col >= 0 && col < getMatrix()[0].length) {
            Component removed = getMatrix()[row][col];

            if (!(removed instanceof Empty) && !(removed instanceof NotPlaceble)) {
                numLoseComponent++;
                getMatrix()[row][col] = new Empty();
            }
        }
    }

    /*
    il giocatore sceglie che cargo eliminare, bisogna partire da quelli di più valore
     */
    public void cargosMoreExpensiveToDelete(int numCargo){

    }

    public void removeCargo(int lost){}

    //aggiunto per usarlo in sabotage
    public int getCrewCount() {
        int crewCount = 0;
        for(int i = 0; i < getMatrix().length; i++){
            for(int j = 0; j < getMatrix()[i].length; j++){
                Component component = getMatrix()[i][j];
                if(component instanceof Cabine){
                    Cabine cabine = (Cabine) component;
                    crewCount += cabine.getNumAstronauts();
                    if (cabine.hasPurpleAlien()) crewCount++;
                    if (cabine.hasBrownAlien()) crewCount++;
                }
            }
        }
        return crewCount;
    }

    public void manageSmallMeteor(Meteor met, int diceRes) {
        // Returns a List of the player's shields, if they exist
        List<MutablePair<int[], Component>> listOfShields = this.findComponentByType(ComponentType.SHIELD);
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
                        if (riskingComponent.getComponentType() == ComponentType.EMPTY || riskingComponent.getComponentType() == ComponentType.NOTPLACEABLE)
                            i++;
                        else if (this.nBatteries == 0  && riskingComponent.getFront() != ConnectionType.SMOOTH)
                            this.removeComponent(i, diceRes);
                        else{
                            /*
                                Ask player if he wants to discard battery
                             */
                            if(/*Sceglie di usare*/ true)
                                this.nBatteries -= 1;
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
                        if (riskingComponent.getComponentType() == ComponentType.EMPTY || riskingComponent.getComponentType() == ComponentType.NOTPLACEABLE) {
                            j--;
                        }
                        else if (this.numBatteries == 0 && riskingComponent.getRight() != ConnectionType.SMOOTH)
                            this.removeComponent(diceRes, j);
                        else{
                            /*
                            Chiedi al giocatore se vuole usare una batteria
                             */
                            if(/*Sceglie di usare*/ true)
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
                        if (riskingComponent.getComponentType() == ComponentType.EMPTY || riskingComponent.getComponentType() == ComponentType.NOTPLACEABLE)
                            i--;
                        else if (this.numBatteries == 0 && riskingComponent.getBack() != ConnectionType.SMOOTH)
                            this.removeComponent(i, diceRes);
                        else{
                            /*
                            Chiedi al giocatore se vuole usare una batteria
                             */
                            if(/*Sceglie di usare*/ true)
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
                        if (riskingComponent.getComponentType() == ComponentType.EMPTY || riskingComponent.getComponentType() == ComponentType.NOTPLACEABLE)
                            j++;
                        else if (this.numBatteries == 0 && riskingComponent.getLeft() != ConnectionType.SMOOTH)
                            this.removeComponent(diceRes, j);
                        else{
                            /*
                            Chiedi al giocatore se vuole usare una batteria
                             */
                            if(/*Sceglie di usare*/ true)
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
                        if (this.shipMatrix[i][diceRes].getComponentType() == ComponentType.NOTPLACEABLE || this.shipMatrix[i][diceRes].getComponentType() == ComponentType.EMPTY) {
                            i++;
                        } else if (this.shipMatrix[i][diceRes].getComponentType() == ComponentType.SINGLECANNON && this.shipMatrix[i][diceRes].getFront() == ConnectionType.FUNCTION) {
                            break; // Nothing happens;
                        } else if (this.shipMatrix[i][diceRes].getComponentType() == ComponentType.DOUBLECANNON && this.shipMatrix[i][diceRes].getFront() == ConnectionType.FUNCTION) {
                            /*
                            Ask player if he wants to discard battery
                             */
                            if (/*wants it*/ true) {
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
                        if (this.shipMatrix[diceRes][j].getComponentType() == ComponentType.NOTPLACEABLE || this.shipMatrix[diceRes][j].getComponentType() == ComponentType.EMPTY) {
                            j--;
                        } else if ((this.shipMatrix[diceRes][j].getComponentType() == ComponentType.SINGLECANNON && this.shipMatrix[diceRes][j].getRight() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes+1][j].getComponentType() == ComponentType.SINGLECANNON && this.shipMatrix[diceRes+1][j].getRight() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes-1][j].getComponentType() == ComponentType.SINGLECANNON && this.shipMatrix[diceRes-1][j].getRight() == ConnectionType.FUNCTION)){
                            break; // Nothing happens;
                        } else if ((this.shipMatrix[diceRes][j].getComponentType() == ComponentType.DOUBLECANNON && this.shipMatrix[diceRes][j].getRight() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes+1][j].getComponentType() == ComponentType.DOUBLECANNON && this.shipMatrix[diceRes+1][j].getRight() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes-1][j].getComponentType() == ComponentType.DOUBLECANNON && this.shipMatrix[diceRes-1][j].getRight() == ConnectionType.FUNCTION)) {
                            /*
                            Ask player if he wants to discard battery
                             */
                            if (/*wants it*/ true) {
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
                        if (this.shipMatrix[row][diceRes].getComponentType() == ComponentType.NOTPLACEABLE || this.shipMatrix[row][diceRes].getComponentType() == ComponentType.EMPTY) {
                            row--;
                        } else if (this.shipMatrix[row][diceRes].getComponentType() == ComponentType.SINGLECANNON && this.shipMatrix[row][diceRes].getBack() == ConnectionType.FUNCTION) {
                            break; // Nothing happens;
                        } else if (this.shipMatrix[row][diceRes].getComponentType() == ComponentType.DOUBLECANNON && this.shipMatrix[row][diceRes].getBack() == ConnectionType.FUNCTION) {
                            /*
                            Ask player if he wants to discard battery
                             */
                            if (/*wants it*/ true) {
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
                        if (this.shipMatrix[diceRes][col].getComponentType() == ComponentType.NOTPLACEABLE || this.shipMatrix[diceRes][col].getComponentType() == ComponentType.EMPTY) {
                            col++;
                        } else if ((this.shipMatrix[diceRes][col].getComponentType() == ComponentType.SINGLECANNON && this.shipMatrix[diceRes][col].getLeft() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes+1][col].getComponentType() == ComponentType.SINGLECANNON&& this.shipMatrix[diceRes+1][col].getLeft() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes-1][col].getComponentType() == ComponentType.SINGLECANNON && this.shipMatrix[diceRes-1][col].getLeft() == ConnectionType.FUNCTION)) {
                            break; // Nothing happens;
                        } else if ((this.shipMatrix[diceRes][col].getComponentType() == ComponentType.DOUBLECANNON && this.shipMatrix[diceRes][col].getLeft() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes+1][col].getComponentType() == ComponentType.DOUBLECANNON && this.shipMatrix[diceRes+1][col].getLeft() == ConnectionType.FUNCTION) ||
                                (this.shipMatrix[diceRes-1][col].getComponentType() == ComponentType.DOUBLECANNON && this.shipMatrix[diceRes-1][col].getLeft() == ConnectionType.FUNCTION)){
                            /*
                            Ask player if he wants to discard battery
                             */
                            if (/*wants it*/ true) {
                                this.numBatteries -= 1;
                            } else {
                                removeComponent(diceRes, col);
                            }
                        }
                    }
                    break;
            }
        }
}
