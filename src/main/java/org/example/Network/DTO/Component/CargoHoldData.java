package org.example.Network.DTO.Component;

import org.example.Components.CargoHold;
import org.example.Components.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO specifico per CargoHold
 */
public class CargoHoldData extends ComponentData {
    private static final long serialVersionUID = 1L;
    
    private boolean isSpecialCargo;
    private int cargoSize;
    private List<String> cargoColors;

    public CargoHoldData() {
        super();
        this.cargoColors = new ArrayList<>();
    }

    public CargoHoldData(int id, String type, boolean discovered, boolean isSpecialCargo, 
                        int cargoSize, List<String> cargoColors) {
        super(id, type, discovered);
        this.isSpecialCargo = isSpecialCargo;
        this.cargoSize = cargoSize;
        this.cargoColors = cargoColors != null ? cargoColors : new ArrayList<>();
    }

    @Override
    public Component createComponent() {
        CargoHold cargoHold = new CargoHold(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId(),
            isSpecialCargo,
            cargoSize > 0 ? cargoSize : 2
        );
        
        if (cargoColors != null && !cargoColors.isEmpty()) {
            for (String colorStr : cargoColors) {
                java.awt.Color cargoColor = getColorFromString(colorStr);
                cargoHold.addCargo(cargoColor);
            }
        }
        
        return cargoHold;
    }

    public boolean isSpecialCargo() {
        return isSpecialCargo;
    }

    public void setSpecialCargo(boolean specialCargo) {
        isSpecialCargo = specialCargo;
    }

    public int getCargoSize() {
        return cargoSize;
    }

    public void setCargoSize(int cargoSize) {
        this.cargoSize = cargoSize;
    }

    public List<String> getCargoColors() {
        return cargoColors;
    }

    public void setCargoColors(List<String> cargoColors) {
        this.cargoColors = cargoColors != null ? cargoColors : new ArrayList<>();
    }

    @Override
    public String toString() {
        return "CargoHoldData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                ", isSpecialCargo=" + isSpecialCargo +
                ", cargoSize=" + cargoSize +
                ", cargoColors=" + cargoColors +
                '}';
    }
} 