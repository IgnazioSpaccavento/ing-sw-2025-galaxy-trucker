package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.Shield;

/**
 * DTO specifico per Shield
 */
public class ShieldData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private int dir1;
    private int dir2;

    public ShieldData() {
        super();
        this.dir1 = 0;
        this.dir2 = 1;
    }

    public ShieldData(int id, String type, boolean discovered) {
        super(id, type, discovered);
        this.dir1 = 0;
        this.dir2 = 1;
    }

    public int getDir1() {
        return dir1;
    }

    public void setDir1(int dir1) {
        this.dir1 = dir1;
    }

    public int getDir2() {
        return dir2;
    }

    public void setDir2(int dir2) {
        this.dir2 = dir2;
    }

    @Override
    public Component createComponent() {
        Shield shield = new Shield(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
        
        // Imposta le direzioni dal DTO
        shield.setDir1(this.dir1);
        shield.setDir2(this.dir2);
        
        return shield;
    }

    @Override
    public String toString() {
        return "ShieldData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", dir1=" + dir1 +
                ", dir2=" + dir2 +
                '}';
    }
} 