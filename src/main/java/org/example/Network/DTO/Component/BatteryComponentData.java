package org.example.Network.DTO.Component;

import org.example.Components.BatteryComponent;
import org.example.Components.Component;

/**
 * DTO specifico per BatteryComponent
 */
public class    BatteryComponentData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private int batteryCapacity;
    private int batteryAvailable;

    public BatteryComponentData() {
        super();
    }

    public BatteryComponentData(int id, String type, boolean discovered, int batteryCapacity, int batteryAvailable) {
        super(id, type, discovered);
        this.batteryCapacity = batteryCapacity;
        this.batteryAvailable = batteryAvailable;
    }

    @Override
    public Component createComponent() {
        BatteryComponent battery = new BatteryComponent(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId(),
            batteryCapacity > 0 ? batteryCapacity : 3
        );
        
        if (batteryAvailable >= 0) {
            battery.setAvailable(batteryAvailable);
        }
        
        return battery;
    }

    public int getBatteryCapacity() {
        return batteryCapacity;
    }

    public void setBatteryCapacity(int batteryCapacity) {
        this.batteryCapacity = batteryCapacity;
    }

    public int getBatteryAvailable() {
        return batteryAvailable;
    }

    public void setBatteryAvailable(int batteryAvailable) {
        this.batteryAvailable = batteryAvailable;
    }

    @Override
    public String toString() {
        return "BatteryComponentData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", batteryCapacity=" + batteryCapacity +
                ", batteryAvailable=" + batteryAvailable +
                '}';
    }
} 