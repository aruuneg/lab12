package mn.edu.must.sqat;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ExplorerTest {
    private static final int[] INITIAL_COUNTS = {0, 1, 3};
    private static final int MAX_DEPTH = 5;
    private static final Event[] EVENTS = {
            Event.INSERT_COIN, Event.EJECT_COIN, Event.TURN_CRANK, Event.REFILL_TWO
    };

    @Test
    void exhaustivelyChecksEverySequenceThroughDepthFive() {
        int executions = 0;
        int violatingExecutions = 0;
        int invariantFailures = 0;
        Counterexample shortestCounterexample = null;

        for (int depth = 0; depth <= MAX_DEPTH; depth++) {
            for (int initialCount : INITIAL_COUNTS) {
                List<Event> sequence = new ArrayList<>();
                for (List<Event> events : sequencesOfDepth(depth, sequence)) {
                    executions++;
                    Outcome outcome = execute(initialCount, events);
                    if (!outcome.failedInvariants().isEmpty()) {
                        violatingExecutions++;
                        invariantFailures += outcome.failedInvariants().size();
                        if (shortestCounterexample == null) {
                            shortestCounterexample =
                                    new Counterexample(initialCount, List.copyOf(events), outcome.failedInvariants());
                        }
                    }
                }
            }
        }

        System.out.println("Initial counts: [0, 1, 3]");
        System.out.println("Event alphabet: [insertCoin, ejectCoin, turnCrank, refill(2)]");
        System.out.println("Depths: 0..5 (iterative deepening; empty path included)");
        System.out.println("Executions: " + executions);
        System.out.println("Violating executions: " + violatingExecutions);
        System.out.println("Invariant failures: " + invariantFailures);
        assertEquals(4095, executions, "all bounded event sequences must be explored");
        if (shortestCounterexample == null) {
            System.out.println("Shortest counterexample: none");
        } else {
            System.out.println("Shortest counterexample: initialGumballs="
                    + shortestCounterexample.initialCount()
                    + "; events=" + labels(shortestCounterexample.events())
                    + "; failed=" + shortestCounterexample.failedInvariants());
        }
        assertEquals(0, violatingExecutions, "all bounded executions must preserve the invariants");
    }

    private static List<List<Event>> sequencesOfDepth(int depth, List<Event> prefix) {
        List<List<Event>> sequences = new ArrayList<>();
        collectSequences(depth, prefix, sequences);
        return sequences;
    }

    private static void collectSequences(int remaining, List<Event> prefix, List<List<Event>> sequences) {
        if (remaining == 0) {
            sequences.add(List.copyOf(prefix));
            return;
        }
        for (Event event : EVENTS) {
            prefix.add(event);
            collectSequences(remaining - 1, prefix, sequences);
            prefix.remove(prefix.size() - 1);
        }
    }

    private static Outcome execute(int initialCount, List<Event> events) {
        GumballMachine machine = new GumballMachine(initialCount);
        for (Event event : events) {
            event.apply(machine);
        }

        List<String> failedInvariants = new ArrayList<>();
        if (machine.getGumballs() < 0) {
            failedInvariants.add("I1: gumballs >= 0");
        }
        if ((machine.getState() == GumballMachine.State.SOLD_OUT) != (machine.getGumballs() == 0)) {
            failedInvariants.add("I2: SOLD_OUT iff gumballs == 0");
        }
        if (machine.hasCoin() != (machine.getState() == GumballMachine.State.READY)) {
            failedInvariants.add("I3: hasCoin iff READY");
        }
        return new Outcome(List.copyOf(failedInvariants));
    }

    private static List<String> labels(List<Event> events) {
        return events.stream().map(Event::label).toList();
    }

    private enum Event {
        INSERT_COIN("insertCoin"),
        EJECT_COIN("ejectCoin"),
        TURN_CRANK("turnCrank"),
        REFILL_TWO("refill(2)");

        private final String label;

        Event(String label) {
            this.label = label;
        }

        private String label() {
            return label;
        }

        private void apply(GumballMachine machine) {
            switch (this) {
                case INSERT_COIN -> machine.insertCoin();
                case EJECT_COIN -> machine.ejectCoin();
                case TURN_CRANK -> machine.turnCrank();
                case REFILL_TWO -> machine.refill(2);
            }
        }
    }

    private record Outcome(List<String> failedInvariants) {
    }

    private record Counterexample(int initialCount, List<Event> events, List<String> failedInvariants) {
    }
}
