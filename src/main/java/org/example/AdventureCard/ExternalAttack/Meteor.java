package org.example.AdventureCard.ExternalAttack;

import org.example.EnumerationType.Dimension;
import org.example.EnumerationType.Direction;

import java.util.Objects;

public class Meteor {
    private final Direction direction;
    private final Dimension dim;


    public Meteor(Direction direction, Dimension dim){
        this.dim = dim;
        this.direction = direction;
    }

    public Direction getDirection(){
        return this.direction;
    }
    public Dimension getDimension(){
        return this.dim;
    }

}
