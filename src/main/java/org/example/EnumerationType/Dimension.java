package org.example.EnumerationType;

public enum Dimension {
    SMALL(0), BIG(1);

    private final int dim;
    Dimension(int dim){this.dim = dim;}
    public int getDim(){return dim;}
}
