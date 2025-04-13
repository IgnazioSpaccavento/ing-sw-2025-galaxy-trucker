package org.example.AdventureCard.ExternalAttack;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.example.EnumerationType.Direction.*;
import static org.example.EnumerationType.Dimension.*;

public class ExternalAttackTest {
    private Meteor sm1, sm2, sm3, sm4;
    private Meteor bm1, bm2, bm3, bm4;
    private CannonFire sc1, sc2, sc3, sc4;
    private CannonFire bc1, bc2, bc3, bc4;

    @Test
    void smallMeteor(){
        sm1 = new Meteor(FRONT, SMALL);
        sm2 = new Meteor(RIGHT, SMALL);
        sm3 = new Meteor(BACK, SMALL);
        sm4 = new Meteor(LEFT, SMALL);

        assertEquals(0, sm1.getDirection().getDirection());
        assertEquals(1, sm2.getDirection().getDirection());
        assertEquals(2, sm3.getDirection().getDirection());
        assertEquals(3, sm4.getDirection().getDirection());

        assertEquals(0, sm1.getDimension().getDim());
        assertEquals(0, sm2.getDimension().getDim());
        assertEquals(0, sm3.getDimension().getDim());
        assertEquals(0, sm4.getDimension().getDim());
    }

    @Test
    void bigMeteor(){
        bm1 = new Meteor(FRONT, BIG);
        bm2 = new Meteor(RIGHT, BIG);
        bm3 = new Meteor(BACK, BIG);
        bm4 = new Meteor(LEFT, BIG);

        assertEquals(0, bm1.getDirection().getDirection());
        assertEquals(1, bm2.getDirection().getDirection());
        assertEquals(2, bm3.getDirection().getDirection());
        assertEquals(3, bm4.getDirection().getDirection());

        assertEquals(1, bm1.getDimension().getDim());
        assertEquals(1, bm2.getDimension().getDim());
        assertEquals(1, bm3.getDimension().getDim());
        assertEquals(1, bm4.getDimension().getDim());
    }

    @Test
    void smallCannon(){
        sc1 = new CannonFire(FRONT, SMALL);
        sc2 = new CannonFire(RIGHT, SMALL);
        sc3 = new CannonFire(BACK, SMALL);
        sc4 = new CannonFire(LEFT, SMALL);

        assertEquals(0, sc1.getDirection().getDirection());
        assertEquals(1, sc2.getDirection().getDirection());
        assertEquals(2, sc3.getDirection().getDirection());
        assertEquals(3, sc4.getDirection().getDirection());

        assertEquals(0, sc1.getDimension().getDim());
        assertEquals(0, sc2.getDimension().getDim());
        assertEquals(0, sc3.getDimension().getDim());
        assertEquals(0, sc4.getDimension().getDim());
    }

    @Test
    void bigCannon(){
        bc1 = new CannonFire(FRONT, BIG);
        bc2 = new CannonFire(RIGHT, BIG);
        bc3 = new CannonFire(BACK, BIG);
        bc4 = new CannonFire(LEFT, BIG);

        assertEquals(0, bc1.getDirection().getDirection());
        assertEquals(1, bc2.getDirection().getDirection());
        assertEquals(2, bc3.getDirection().getDirection());
        assertEquals(3, bc4.getDirection().getDirection());

        assertEquals(1, bc1.getDimension().getDim());
        assertEquals(1, bc2.getDimension().getDim());
        assertEquals(1, bc3.getDimension().getDim());
        assertEquals(1, bc4.getDimension().getDim());
    }
}
