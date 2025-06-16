package org.example.Components;

import java.awt.Color;

import org.example.EnumerationType.ConnectionType;
import org.example.EnumerationType.Direction;

public class Cabine extends Component {
    private int numAstronauts;
    private boolean purpleAlien;
    private boolean brownAlien;
    private final boolean isCentral;
    private boolean infected;

    public Cabine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isCentral) {
        super(front, left, right, back, id);
        numAstronauts = 0;
        purpleAlien = false;
        brownAlien = false;
        this.isCentral = isCentral;
    }

    @Override
    public String printComponent() {
        return "🛸 ";
    }

    @Override
    public String printEnemyComponent() {
        return "🛸";
    }

//    @Override
//    public String showComponent(){
//        String angolo;
//        if (brownAlien) {
//            angolo = "\u001B[38;5;94mA\u001B[0m"; // marrone
//        } else if (purpleAlien) {
//            angolo = "\u001B[35mA\u001B[0m"; // viola
//        } else {
//            angolo = "┌";
//        }
//        String result = angolo + "─" + getGraphicalConnectionType(front, Direction.FRONT) + "─┐\n";
//        result += getGraphicalConnectionType(left, Direction.LEFT) + printComponent() + getGraphicalConnectionType(right, Direction.RIGHT) + "\n";
//        String greenAstronauts = "\u001B[32m" + numAstronauts + "\u001B[0m";
//        result += greenAstronauts + "─" + getGraphicalConnectionType(back, Direction.BACK) + "─┘\n";
//        return result;
//    }

    public int getNumAstronauts() {
        return numAstronauts;
    }

    public void addAlien(Color color) {
        if(color.equals(Color.PINK)) {
            purpleAlien = true;
        } else {
            brownAlien = true;
        }
        numAstronauts = 1;
    }

    public void setNumAstronauts(int numAstronauts) {
        this.numAstronauts = numAstronauts;
    }

    public boolean getIsCentral(){
        return isCentral;
    }

    public void removeAstronaut(int numAstronautToRemove) {
        if(purpleAlien)
            purpleAlien = false;
        else if(brownAlien)
            brownAlien = false;

        numAstronauts = numAstronauts - numAstronautToRemove;
    }

    // Alien Manager:
    public boolean hasPurpleAlien(){return purpleAlien;}
    public boolean hasBrownAlien(){return brownAlien;}

    public void removeAlien(){
        brownAlien = false;
        purpleAlien = false;
        numAstronauts = 0;
    }
}