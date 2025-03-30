package org.example.EnumerationType;

import org.example.AdventureCard.AdventureCard;

public enum ConnectionType {
        FUNCTION(-1), SMOOTH(0), SINGLE(1), DOUBLE(2), UNIVERSAL(3);

        private int linkages;

        // Constructor:
        private ConnectionType(int linkages){this.linkages = linkages;}

        // Getters:
        public int getLinkages() {return linkages;}
}



