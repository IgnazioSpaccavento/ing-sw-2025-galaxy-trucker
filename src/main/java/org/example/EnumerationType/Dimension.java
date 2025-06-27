package org.example.EnumerationType;

/**
 * Enumeration representing different size dimensions.
 * Used to categorize objects or components by their size.
 */
public enum Dimension {
    /** Small dimension - represents small size (0) */
    SMALL(0), 
    /** Big dimension - represents large size (1) */
    BIG(1);

    /** The numeric value representing this dimension (0-1) */
    private final int dim;
    
    /**
     * Constructs a Dimension with the specified numeric value.
     * 
     * @param dim the numeric value for this dimension (0-1)
     */
    Dimension(int dim){this.dim = dim;}
    
    /**
     * Returns the numeric value representing this dimension.
     * 
     * @return the dimension value (0-1)
     */
    public int getDim(){return dim;}
}
