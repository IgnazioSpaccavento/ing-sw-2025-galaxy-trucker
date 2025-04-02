package org.example.EnumerationType;

public enum Dimension {
    SMALL(0), BIG(1);

    private int dim;
    private Dimension(int dim){this.dim = dim;}
    public int getDim(){return dim;}
}
