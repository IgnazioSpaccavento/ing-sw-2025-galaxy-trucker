package org.example.View.TUI.StateViews;

import org.example.Components.Component;
import org.example.Ship.Ship;

import java.util.List;

public class ShipBuildingStateTUIView {
    private final Ship ship;

    public ShipBuildingStateTUIView(Ship ship) {
        this.ship = ship;
    }

    public String renderTookComponent() {
        try {
            if (ship == null) {
                return "No ship available.";
            }

            Component tookComponent = ship.getTookComponent();

            StringBuilder result = new StringBuilder();
            result.append("═══ TOOK COMPONENT ═══\n");

            if (tookComponent == null) {
                result.append("│                     │\n");
                result.append("│   No component      │\n");
                result.append("│     currently       │\n");
                result.append("│      taken          │\n");
                result.append("│                     │\n");
            } else {
                try {
                    result.append("│ ID: ").append(String.format("%-15d", tookComponent.getId())).append(" │\n");
                    result.append("│ Type: ").append(String.format("%-13s", tookComponent.getClass().getSimpleName())).append(" │\n");

                    boolean isCovered = tookComponent.getCovered();
                    result.append("│ Status: ").append(String.format("%-11s", isCovered ? "Covered" : "Discovered")).append(" │\n");

                    if (!isCovered) {
                        try {
                            String componentDisplay = tookComponent.showComponent();
                            if (componentDisplay != null && !componentDisplay.trim().isEmpty()) {
                                result.append("│                     │\n");

                                String[] lines = componentDisplay.split("\n");
                                for (String line : lines) {
                                    if (line.length() > 19) {
                                        line = line.substring(0, 19);
                                    }
                                    result.append("│ ").append(String.format("%-19s", line)).append(" │\n");
                                }
                            }
                        } catch (Exception e) {
                            result.append("│ (Display error)     │\n");
                        }
                    } else {
                        result.append("│                     │\n");
                        result.append("│   Component is      │\n");
                        result.append("│     covered         │\n");
                    }

                    if (!isCovered) {
                        try {
                            result.append("│                     │\n");
                            result.append("│ Connections:        │\n");

                            String front = tookComponent.getFront() != null ?
                                    tookComponent.getFront().toString().substring(0, Math.min(3, tookComponent.getFront().toString().length())) : "?";
                            String right = tookComponent.getRight() != null ?
                                    tookComponent.getRight().toString().substring(0, Math.min(3, tookComponent.getRight().toString().length())) : "?";
                            String back = tookComponent.getBack() != null ?
                                    tookComponent.getBack().toString().substring(0, Math.min(3, tookComponent.getBack().toString().length())) : "?";
                            String left = tookComponent.getLeft() != null ?
                                    tookComponent.getLeft().toString().substring(0, Math.min(3, tookComponent.getLeft().toString().length())) : "?";

                            result.append("│ F:").append(String.format("%-3s", front));
                            result.append(" R:").append(String.format("%-3s", right));
                            result.append(" B:").append(String.format("%-3s", back));
                            result.append(" L:").append(String.format("%-3s", left));
                            result.append(" │\n");
                        } catch (Exception e) {
                            // Ignora errori delle connessioni
                        }
                    }

                } catch (Exception e) {
                    result.append("│ Component present   │\n");
                    result.append("│ but cannot display  │\n");
                    result.append("│ Error: ").append(String.format("%-12s", e.getMessage().substring(0, Math.min(12, e.getMessage().length())))).append(" │\n");
                }
            }

            result.append("═══════════════════════");
            return result.toString();

        } catch (Exception e) {
            return "Error rendering took component: " + e.getMessage();
        }
    }

    public String renderBookedComponent() {
        try {
            if (ship == null) {
                return "No ship available.";
            }

            StringBuilder result = new StringBuilder();
            result.append("═══ BOOKED COMPONENTS ═══\n");

            boolean hasBookedComponents = false;

            try {
                int bookableLeft = ship.getBookableComponent();
                int bookedCount = 2 - bookableLeft;

                if (bookedCount > 0) {
                    hasBookedComponents = true;

                    try {
                        List<Component> bookedList = ship.getBookedComponents();

                        for (int i = 0; i < Math.min(2, bookedList.size()); i++) {
                            Component bookedComponent = bookedList.get(i);
                            result.append("│ Slot ").append(i).append(": ");

                            if (bookedComponent != null) {
                                result.append("Component ID ").append(bookedComponent.getId());
                                result.append(" (").append(bookedComponent.getClass().getSimpleName()).append(")");
                            } else {
                                result.append("Empty");
                            }
                            result.append("     │\n");
                        }

                        for (int i = bookedList.size(); i < 2; i++) {
                            result.append("│ Slot ").append(i).append(": Empty").append("               │\n");
                        }

                    } catch (Exception e) {
                        result.append("│ ").append(bookedCount).append(" component(s) booked    │\n");
                        result.append("│ (Details unavailable)    │\n");
                    }
                } else {
                    result.append("│ Slot 0: Empty               │\n");
                    result.append("│ Slot 1: Empty               │\n");
                }

                result.append("│ Available slots: ").append(bookableLeft).append("/2      │\n");

            } catch (Exception e) {
                result.append("│ Cannot access booking info  │\n");
                result.append("│ Error: ").append(e.getMessage()).append("         │\n");
            }

            if (!hasBookedComponents) {
                result.append("│                       │\n");
                result.append("│   No components       │\n");
                result.append("│      booked yet       │\n");
                result.append("│                       │\n");
            }

            result.append("═════════════════════════");
            return result.toString();

        } catch (Exception e) {
            return "Error rendering booked components: " + e.getMessage();
        }
    }

    public String renderAvailableCommands() {
        return """
               ═══ SHIP BUILDING COMMANDS ═══
               │ take component           │
               │ put component <r> <c>    │
               │ book component           │
               │ leave component          │
               │ shift component          │
               │ ready                    │
               │ show took component      │
               │ show booked components   │
               ═══════════════════════════
               """;
    }

    public String renderComponentsInfo() {
        try {
            if (ship == null) {
                return "No ship information available.";
            }

            StringBuilder info = new StringBuilder();
            info.append("═══ COMPONENT INFO ═══\n");

            try {
                int bookableLeft = ship.getBookableComponent();
                info.append("│ Bookable slots: ").append(bookableLeft).append("/2   │\n");
            } catch (Exception e) {
                info.append("│ Bookable slots: ?/2   │\n");
            }

            try {
                boolean hasTook = ship.getTookComponent() != null;
                info.append("│ Has component: ").append(hasTook ? "Yes" : "No").append("    │\n");
            } catch (Exception e) {
                info.append("│ Has component: ?      │\n");
            }

            try {
                int astronauts = ship.getNumAstronaut();
                info.append("│ Astronauts: ").append(astronauts).append("         │\n");
            } catch (Exception e) {
                info.append("│ Astronauts: ?         │\n");
            }

            info.append("═══════════════════════");
            return info.toString();

        } catch (Exception e) {
            return "Error rendering component info: " + e.getMessage();
        }
    }
}