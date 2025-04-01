package org.example.EnumerationType;

public enum Direction {
    FRONT(0), RIGHT(1), BACK(2), LEFT(3);

    private int direction;

    private Direction(int dir){
        direction = dir;
    }

    public int getDirection(){
        return direction;
    }
}
