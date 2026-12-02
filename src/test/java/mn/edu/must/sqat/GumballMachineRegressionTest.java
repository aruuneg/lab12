package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertEquals;

class GumballMachineRegressionTest {

    @Test
    void dispensingLastGumballClearsHeldCoin() {
        GumballMachine machine = new GumballMachine(1);
        machine.insertCoin();

        machine.turnCrank();

        assertEquals(GumballMachine.State.SOLD_OUT, machine.getState());
        assertEquals(0, machine.getGumballs());
        assertFalse(machine.hasCoin(), "dispensing must clear the held coin");
    }
}
