package org.example.Network.DTO.Component;

import org.example.Components.Component;
import org.example.Components.StructuralModules;

/**
 * DTO specifico per StructuralModules
 */
public class StructuralModulesData extends ComponentData {
    private static final long serialVersionUID = 1L;

    public StructuralModulesData() {
        super();
    }

    public StructuralModulesData(int id, String type, boolean discovered) {
        super(id, type, discovered);
    }

    @Override
    public Component createComponent() {
        return new StructuralModules(
            parseConnectionType(getFrontConnection()),
            parseConnectionType(getLeftConnection()),
            parseConnectionType(getRightConnection()),
            parseConnectionType(getBackConnection()),
            getId()
        );
    }

    @Override
    public String toString() {
        return "StructuralModulesData{" +
                "id=" + getId() +
                ", type='" + getType() + '\'' +
                ", discovered=" + isDiscovered() +
                '}';
    }
} 