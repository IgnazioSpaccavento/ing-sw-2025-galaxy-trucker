package org.example.Ship;

import org.example.Components.*;

import java.util.*;

public abstract class Ship {
    private int nBatteries;
    private int nAstronaut;
    private int bookableComponent;
    private int discardedComponent;

    public Ship(){
        this.nBatteries = 0;
        this.nAstronaut = 0;
        this.bookableComponent = 2;
        this.discardedComponent = 0;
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

    public void setComponent(int row, int col){}

    public boolean checkCompatibility(){
        return true;
    }

    /*
    Prendi un mazzetto durante la composizione della nave
     */
    public void pickDeck(){

    }

    public abstract Component[][] getMatrix();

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

    //bisogna gestire il fatto che se si toglie un componente vanno tolti anche quelli che sono collegati solo a lui
    public void removeComponent(int row, int col){
        if(row >= 0 && row < getMatrix().length && col >= 0 && col < getMatrix()[0].length) {
            Component removed = getMatrix()[row][col];

            if (!(removed instanceof Empty) && !(removed instanceof NotPlaceble)) {
                discardedComponent++;
                getMatrix()[row][col] = new Empty();
            }
        }
    }
}