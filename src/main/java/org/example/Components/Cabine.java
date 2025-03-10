package org.example.Components;

import java.awt.Color;
import org.example.EnumerationType.*;

public class Cabine extends Component{
    private int numAstronauts;
    private boolean purpleAlien;
    private boolean brownAlien;
    private boolean isCentral;

    public Cabine(ComponentType component, ConnectionType front, ConnectionType left, ConnectionType right, ConnectionType back, boolean isCentral) {
        super(component, front, left, right, back);
        numAstronauts = 0;
        purpleAlien = false;
        brownAlien = false;
        this.isCentral = isCentral;
    }

    public void addAstronaut(){

    }

    public void removeAstronaut(){

    }

    public boolean checkAvailability(){
        return true;
    }

    public void addBrown(){

    }
    public void addPurple(){

    }
    public void removeBrown(){

    }

    public void removePurple(){}

    /*
    Indica se ci può essere o meno un alieno in questa cella
     */
    public boolean checkAlien(Color alienColor){
        return true;
    }

}
