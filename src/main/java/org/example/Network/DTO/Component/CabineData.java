package org.example.Network.DTO.Component;

import org.example.Components.Cabine;
import org.example.Components.Component;

/**
 * DTO specifico per Cabine
 */
public class CabineData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private boolean isCentral;
    private int numAstronauts;
    private boolean hasPurpleAlien;
    private boolean hasBrownAlien;
    private boolean canBeModified;
    private int x, y;

    public CabineData() {
        super();
    }

    public CabineData(int id, String type, boolean discovered, boolean isCentral, int numAstronauts,
                      boolean hasPurpleAlien, boolean hasBrownAlien, boolean canBeModified, int x, int y) {
        super(id, type, discovered);
        this.isCentral = isCentral;
        this.numAstronauts = numAstronauts;
        this.hasPurpleAlien = hasPurpleAlien;
        this.hasBrownAlien = hasBrownAlien;
        this.canBeModified = canBeModified;
        this.x = x;
        this.y = y;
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

    public int getX() { return x; }
    public void setX(int x) { this.x = x; }

    public int getY() { return y; }
    public void setY(int y) { this.y = y; }

    public boolean isCanBeModified() { return canBeModified; }
    public void setCanBeModified(boolean canBeModified) { this.canBeModified = canBeModified; }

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
                "modifiable =" + canBeModified +
                "position=(" + x + "," + y + ")" +
                '}';
    }
} 