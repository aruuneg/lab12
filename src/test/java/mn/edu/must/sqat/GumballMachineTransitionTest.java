package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GumballMachineTransitionTest {

    @Test
    void initialZeroGumballsStartsSoldOut() {
        GumballMachine machine = new GumballMachine(0);

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
    }

    @Test
    void initialPositiveGumballsStartsIdle() {
        GumballMachine machine = new GumballMachine(1);

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(1, machine.getGumballs());
    }

    @Test
    void idleInsertCoinTransitionsToReady() {
        GumballMachine machine = new GumballMachine(1);

        assertTrue(machine.insertCoin());

        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(1, machine.getGumballs());
    }

    @Test
    void idleEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(1);

        assertFalse(machine.ejectCoin());

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(1, machine.getGumballs());
    }

    @Test
    void idleTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(1);

        assertFalse(machine.turnCrank());

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(1, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void readyInsertCoinReturnsExtraCoin() {
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        assertFalse(machine.insertCoin());

        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
    }

    @Test
    void readyEjectCoinReturnsCoinToIdle() {
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        assertTrue(machine.ejectCoin());

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
    }

    @Test
    void readyTurnCrankWithGumballsRemainingReturnsToIdle() {
        GumballMachine machine = new GumballMachine(2);
        machine.insertCoin();

        assertTrue(machine.turnCrank());

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(1, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void readyTurnCrankWithLastGumballEntersSoldOut() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();

        assertTrue(machine.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(1, machine.getDispensed());
    }

    @Test
    void soldOutInsertCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.insertCoin());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
    }

    @Test
    void soldOutEjectCoinIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.ejectCoin());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(0, machine.getGumballs());
    }

    @Test
    void soldOutTurnCrankIsIgnored() {
        GumballMachine machine = new GumballMachine(0);

        assertFalse(machine.turnCrank());

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertEquals(0, machine.getDispensed());
    }

    @Test
    void idlePositiveRefillAddsGumballsAndRemainsIdle() {
        GumballMachine machine = new GumballMachine(1);

        assertTrue(machine.refill(2));

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertEquals(3, machine.getGumballs());
    }

    @Test
    void readyPositiveRefillAddsGumballsAndRemainsReady() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();

        assertTrue(machine.refill(2));

        assertEquals(GumballMachine.State.READY, machine.getState());
        assertTrue(machine.hasCoin());
        assertEquals(3, machine.getGumballs());
    }

    @Test
    void positiveRefillMovesSoldOutToIdle() {
        GumballMachine machine = new GumballMachine(0);

        assertTrue(machine.refill(2));

        assertEquals(GumballMachine.State.IDLE, machine.getState());
        assertFalse(machine.hasCoin());
        assertEquals(2, machine.getGumballs());
    }

    @Test
    void nonPositiveRefillIsIgnoredInEveryState() {
        GumballMachine idleMachine = new GumballMachine(1);
        GumballMachine readyMachine = new GumballMachine(1);
        GumballMachine soldOutMachine = new GumballMachine(0);
        readyMachine.insertCoin();

        assertFalse(idleMachine.refill(0));
        assertFalse(readyMachine.refill(0));
        assertFalse(soldOutMachine.refill(0));

        assertEquals(GumballMachine.State.IDLE, idleMachine.getState());
        assertEquals(1, idleMachine.getGumballs());
        assertEquals(GumballMachine.State.READY, readyMachine.getState());
        assertTrue(readyMachine.hasCoin());
        assertEquals(1, readyMachine.getGumballs());
        assertEquals(GumballMachine.State.SOLD_OUT, soldOutMachine.getState());
        assertEquals(0, soldOutMachine.getGumballs());
    }
}
