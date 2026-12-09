package io.github.santiagosantofimio.grimoria.mana;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ManaPoolTest {

    @Test
    void startsFull() {
        ManaPool pool = ManaPool.full(0);
        assertEquals(ManaPool.DEFAULT_MAX, pool.mana());
    }

    @Test
    void spendingReducesMana() {
        ManaPool pool = ManaPool.full(0);
        assertTrue(pool.trySpend(30.0, 0));
        assertEquals(70.0, pool.mana(), 1e-9);
    }

    @Test
    void cannotSpendMoreThanAvailable() {
        ManaPool pool = new ManaPool(100.0, 0.1, 10.0, 0);
        assertFalse(pool.trySpend(11.0, 0));
        assertEquals(10.0, pool.mana(), 1e-9);
    }

    @Test
    void regeneratesWithElapsedTicks() {
        ManaPool pool = new ManaPool(100.0, 0.1, 0.0, 0);
        pool.update(200);
        assertEquals(20.0, pool.mana(), 1e-9);
    }

    @Test
    void regenerationIsCappedAtMax() {
        ManaPool pool = new ManaPool(100.0, 0.1, 95.0, 0);
        pool.update(10_000);
        assertEquals(100.0, pool.mana(), 1e-9);
    }

    @Test
    void clockGoingBackwardsDoesNotAddMana() {
        ManaPool pool = new ManaPool(100.0, 0.1, 50.0, 500);
        pool.update(100);
        assertEquals(50.0, pool.mana(), 1e-9);
        assertEquals(100L, pool.lastTick());
    }

    @Test
    void negativeCostIsRejected() {
        ManaPool pool = ManaPool.full(0);
        assertFalse(pool.trySpend(-5.0, 0));
        assertEquals(ManaPool.DEFAULT_MAX, pool.mana(), 1e-9);
    }
}
