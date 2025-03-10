package org.example.Components;

import java.awt.Color;
import org.example.EnumerationType.ConnectionType;

public class Cabine extends Component {
    private int numAstronauts;
    private boolean purpleAlien;
    private boolean brownAlien;
    private boolean isCentral;

    public Cabine(ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, boolean isCentral) {
        super(front, left, right, back);
        numAstronauts = 0;
        purpleAlien = false;
        brownAlien = false;
        this.isCentral = isCentral;
    }

    public void addAstronaut() {

    }

    public void removeAstronaut() {
        numAstronauts--;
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