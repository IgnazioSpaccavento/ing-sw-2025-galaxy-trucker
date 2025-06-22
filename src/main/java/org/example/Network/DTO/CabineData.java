package org.example.Network.DTO;

import org.example.Components.Cabine;
import org.example.Components.Component;
import org.example.Network.DTO.Component.ComponentData;

/**
 * DTO specifico per Cabine
 */
public class CabineData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private boolean isCentral;
    private int numAstronauts;
    private boolean hasPurpleAlien;
    private boolean hasBrownAlien;

    public CabineData() {
        super();
    }

    public CabineData(int id, String type, boolean discovered, boolean isCentral, int numAstronauts, 
                      boolean hasPurpleAlien, boolean hasBrownAlien) {
        super(id, type, discovered);
        this.isCentral = isCentral;
        this.numAstronauts = numAstronauts;
        this.hasPurpleAlien = hasPurpleAlien;
        this.hasBrownAlien = hasBrownAlien;
    }

    @Override
    public Component createComponent() {
        return new Cabine(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId(),
            isCentral
        );
    }

    public boolean isCentral() {
        return isCentral;
    }

    public void setCentral(boolean central) {
        isCentral = central;
    }

    public int getNumAstronauts() {
        return numAstronauts;
    }

    public void setNumAstronauts(int numAstronauts) {
        this.numAstronauts = numAstronauts;
    }

    public boolean isHasPurpleAlien() {
        return hasPurpleAlien;
    }

    public void setHasPurpleAlien(boolean hasPurpleAlien) {
        this.hasPurpleAlien = hasPurpleAlien;
    }

    public boolean isHasBrownAlien() {
        return hasBrownAlien;
    }

    public void setHasBrownAlien(boolean hasBrownAlien) {
        this.hasBrownAlien = hasBrownAlien;
    }

    @Override
    public String toString() {
        return "CabineData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", isCentral=" + isCentral +
                ", numAstronauts=" + numAstronauts +
                ", hasPurpleAlien=" + hasPurpleAlien +
                ", hasBrownAlien=" + hasBrownAlien +
                '}';
    }
} 