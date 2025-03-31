package org.example.Components;

import java.awt.Color;
import org.example.EnumerationType.*;

public class Cabine extends Component {
    private int numAstronauts;
    private boolean purpleAlien;
    private boolean brownAlien;
    private boolean isCentral;
    private boolean infected;

    public Cabine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, int id, boolean isCentral) {
        super(front, left, right, back, id);
        numAstronauts = 0;
        purpleAlien = false;
        brownAlien = false;
        this.isCentral = isCentral;
        infected = false;
    }

    public boolean getIsCentral(){
        return isCentral;
    }

    public void addAstronaut() {

    }
    public boolean isInfected(){return infected;}
    public void infect(){this.infected = true;}
    public void removeAstronaut(int numAstronautToRemove) {
        if(purpleAlien == true)
            purpleAlien = false;
        else if(brownAlien == true)
            brownAlien = false;

        numAstronauts = numAstronauts - numAstronautToRemove;
    }

    public int getNumAstronauts() {
        return numAstronauts;
    }

    public boolean hasPurpleAlien(){
        return purpleAlien;
    }

    public boolean hasBrownAlien(){
        return brownAlien;
    }

    public void removePurple(){
        purpleAlien = false;
    }

    public void removeBrown(){
        brownAlien = false;
    }
}