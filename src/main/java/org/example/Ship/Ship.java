package org.example.Ship;

public abstract class Ship {
    private int nLoseComponent;
    private int nBatteries;
    private int nAstronaut;
    private int bookableComponent;

    public Ship(){
        this.nLoseComponent = 0;
        this.nBatteries = 0;
        this.nAstronaut = 0;
        this.bookableComponent = 2;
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

    /*
    Returns the current number of astronauts in the ship
     */
    public int getNumAstronauts(){
        return nAstronaut;
    }




}
