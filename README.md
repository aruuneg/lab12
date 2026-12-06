# Lab 12: Gumball Machine FSM

## Environment versions

Output of `java -version`:

```text
openjdk version "17.0.21.0.2" 2026-10-22 LTS
OpenJDK Runtime Environment Microsoft-15779939 (build 17.0.21.0.2+1-LTS)
OpenJDK 64-Bit Server VM Microsoft-15779939 (build 17.0.21.0.2+1-LTS, mixed mode, sharing)
```

Output of `mvn -version`:

```text
Apache Maven 3.9.16 (2bdd9fddda4b155ebf8000e807eb73fd829a51d5)
Maven home: C:\apache-maven-3.9.16
Java version: 17.0.21.0.2, vendor: Microsoft, runtime: C:\Program Files\Microsoft\jdk-17.0.21.21-hotspot
Default locale: en_US, platform encoding: Cp1252
OS name: "windows 11", version: "10.0", arch: "amd64", family: "windows"
```

**Student:** Anar Batbold  
**Student code:** B170910823

## Correction history

The original published Starter-to-D2 commits are preserved. Follow-up commits
record the corrections and regenerated evidence made after instructor
feedback; no earlier commits were rewritten.

## Model

The machine has three states:

- `IDLE`: no coin is held; at least one gumball is available.
- `READY`: a coin is held and at least one gumball is available.
- `SOLD_OUT`: no gumballs are available and no coin is held.

The constructor selects one of two initial paths: zero gumballs starts in
`SOLD_OUT`; a positive count starts in `IDLE`.

The model invariants are:

- **I1:** `gumballs >= 0`
- **I2:** `state == SOLD_OUT` if and only if `gumballs == 0`
- **I3:** `hasCoin == true` if and only if `state == READY`

### State diagram

```mermaid
stateDiagram-v2
    [*] --> SOLD_OUT: initialGumballs == 0
    [*] --> IDLE: initialGumballs > 0

    IDLE --> READY: insertCoin / accept coin, hasCoin = true
    IDLE --> IDLE: ejectCoin / ignored, no effect
    IDLE --> IDLE: turnCrank / ignored, no effect
    IDLE --> IDLE: refill(n > 0) / gumballs += n
    IDLE --> IDLE: refill(n <= 0) / ignored, no effect

    READY --> READY: insertCoin / return extra coin, no state change
    READY --> IDLE: ejectCoin / return held coin, hasCoin = false
    READY --> IDLE: turnCrank [gumballs > 1] / dispense, decrement, clear coin
    READY --> SOLD_OUT: turnCrank [gumballs == 1] / dispense, decrement to zero
    READY --> READY: refill(n > 0) / gumballs += n
    READY --> READY: refill(n <= 0) / ignored, no effect

    SOLD_OUT --> SOLD_OUT: insertCoin / return coin, no state change
    SOLD_OUT --> SOLD_OUT: ejectCoin / ignored, no effect
    SOLD_OUT --> SOLD_OUT: turnCrank / ignored, no effect
    SOLD_OUT --> IDLE: refill(n > 0) / gumballs += n
    SOLD_OUT --> SOLD_OUT: refill(n <= 0) / ignored, no effect
```

The diagram shows each state-specific edge, including ignored events and
refill self-loops. Each state-specific positive-refill transition has its own
test method, as does each other transition category.

## Transition tests

`GumballMachineTransitionTest` contains one isolated test for each of the 14
state-specific transition categories in the model, plus a separate test for
each constructor path. Each test creates its own machine and sets up only the
precondition needed for that transition.

| # | Transition | Test method |
|---:|---|---|
| 1 | `IDLE + insertCoin -> READY` | `idleInsertCoinTransitionsToReady` |
| 2 | `IDLE + ejectCoin -> IDLE` (ignored) | `idleEjectCoinIsIgnored` |
| 3 | `IDLE + turnCrank -> IDLE` (ignored) | `idleTurnCrankIsIgnored` |
| 4 | `READY + insertCoin -> READY` (return extra coin) | `readyInsertCoinReturnsExtraCoin` |
| 5 | `READY + ejectCoin -> IDLE` | `readyEjectCoinReturnsCoinToIdle` |
| 6 | `READY + turnCrank [gumballs > 1] -> IDLE` | `readyTurnCrankWithGumballsRemainingReturnsToIdle` |
| 7 | `READY + turnCrank [gumballs == 1] -> SOLD_OUT` | `readyTurnCrankWithLastGumballEntersSoldOut` |
| 8 | `SOLD_OUT + insertCoin -> SOLD_OUT` (coin returned) | `soldOutInsertCoinIsIgnored` |
| 9 | `SOLD_OUT + ejectCoin -> SOLD_OUT` (ignored) | `soldOutEjectCoinIsIgnored` |
| 10 | `SOLD_OUT + turnCrank -> SOLD_OUT` (ignored) | `soldOutTurnCrankIsIgnored` |
| 11 | `IDLE + refill(n > 0) -> IDLE` | `idlePositiveRefillAddsGumballsAndRemainsIdle` |
| 12 | `READY + refill(n > 0) -> READY` | `readyPositiveRefillAddsGumballsAndRemainsReady` |
| 13 | `SOLD_OUT + refill(n > 0) -> IDLE` | `positiveRefillMovesSoldOutToIdle` |
| 14 | Any state `+ refill(n <= 0)` (ignored) | `nonPositiveRefillIsIgnoredInEveryState` |

Two additional tests, `initialZeroGumballsStartsSoldOut` and
`initialPositiveGumballsStartsIdle`, cover the two initial paths.

Transition coverage shows that these chosen input cases execute and check each
listed transition. It does not prove that every possible event sequence is
correct, that the invariants hold on every reachable state, or that untested
data values and interleavings are safe.

### Phase B run

The focused transition-test run passed: **16 tests, 0 failures, 0 errors,
0 skipped**.
The complete console output is saved in `results/mvn-test-B.txt`.

## Bounded invariant checker

`ExplorerTest` exhaustively evaluates each event sequence at depths 0 through
5 for initial counts `[0, 1, 3]`, using the alphabet
`[insertCoin, ejectCoin, turnCrank, refill(2)]`. It checks I1, I2, and I3 after
each sequence, including the empty sequence. Iterative deepening processes
every sequence at a shorter depth before considering a longer sequence. It
continues checking all sequences after finding a violation, retaining the
first counterexample at the minimum failing depth.

The checker asserts that the number of violating executions is zero, after
printing the complete exploration summary and shortest counterexample. With
the intentionally buggy Starter behavior, it examined **4095 executions**,
including the three empty paths, found **196 violating executions** with
**196 invariant failures**, and fails the JUnit test with `BUILD FAILURE`.
The shortest counterexample has length 2:

1. Start with one gumball: `IDLE`, `hasCoin == false`.
2. `insertCoin` enters `READY` and sets `hasCoin == true`.
3. `turnCrank` dispenses the last gumball and sets the state to `SOLD_OUT`,
   but the starter implementation leaves `hasCoin == true`.

The final state has `gumballs == 0`, so I1 and I2 hold, but I3 fails because
the machine is no longer `READY` while `hasCoin` remains true. The full phase C
Maven output, including the checker report, is saved in
`results/checker-bug.txt`.

This is bounded evidence, not a proof over all possible executions. The
checker explores only the three selected initial counts, the four-event
alphabet with a fixed `refill(2)`, and sequences no longer than five events.
It does not cover arbitrary refill amounts, integer overflow, concurrency, or
behaviors that require longer sequences. Since every shorter prefix is also
explored as its own sequence, the reported shortest counterexample is minimal
within this chosen alphabet and bound.

## Regression and repair

### D1: regression test

`GumballMachineRegressionTest.dispensingLastGumballClearsHeldCoin` reproduces
the shortest counterexample directly. The focused run is intentionally red:
**1 test, 1 failure**, because the last-gumball transition leaves `hasCoin`
true. Its full output is saved in `results/mvn-test-regression-red.txt`.

### D2: repair

The last-gumball branch now clears `hasCoin` before entering `SOLD_OUT`, fixing
the I3 violation without changing other transitions. The repaired checker
again explored **4095 executions** and reported **0 violating executions and
0 invariant failures**; its output is in `results/checker-clean.txt`. The final
full Maven run passed **18 tests, 0 failures, 0 errors, 0 skipped**, with
output saved in `results/mvn-test-final.txt`.

## Conclusion

Model-based transition tests define concrete event, guard, and state changes,
so each individual behavior is readable and independently reproducible.
Transition coverage establishes that the listed cases ran, but it does not
establish that invariants hold across every reachable state or event sequence.
Invariant checking instead evaluates general properties such as I1-I3 over
many generated executions, which exposed the stale coin flag missed by the
transition tests. This checker explored every sequence only within its
specified initial counts, event alphabet, and depth bound, so a clean result
is evidence for that bounded space rather than an unbounded proof. TLA+ offers
a formal specification language for describing state variables, actions, and
invariants, with tools that can explore the resulting state space and produce
counterexamples. The Java explorer here is a small explicit-state checker, not
a TLA+ specification or proof. Transition tests, invariant checking, and
formal specification therefore complement one another: they provide examples,
systematic bounded property checks, and a more explicit mathematical model.
