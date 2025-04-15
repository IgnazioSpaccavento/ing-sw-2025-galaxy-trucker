package org.example.Ship;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;

public class ShipTest {
    Ship ship;

    @BeforeEach
    void setup(){
        ship = new ShipOne();
    }

}
