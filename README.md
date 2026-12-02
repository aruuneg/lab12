# Lab 12: Gumball Machine FSM

**Student:** Anar Batbold  
**Student code:** B170910823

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
refill self-loops. The transition tests group the two positive-refill loops
for `IDLE` and `READY` as one transition category and test the shared
non-positive refill behavior in every state.

## Transition tests

`GumballMachineTransitionTest` contains one isolated test for each of the 13
transition categories in the model, plus a separate test for each constructor
path. Each test creates its own machine and sets up only the precondition
needed for that transition.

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
| 11 | `IDLE/READY + refill(n > 0)` (state-preserving) | `positiveRefillPreservesIdleAndReadyStates` |
| 12 | `SOLD_OUT + refill(n > 0) -> IDLE` | `positiveRefillMovesSoldOutToIdle` |
| 13 | Any state `+ refill(n <= 0)` (ignored) | `nonPositiveRefillIsIgnoredInEveryState` |

Two additional tests, `initialZeroGumballsStartsSoldOut` and
`initialPositiveGumballsStartsIdle`, cover the two initial paths.

Transition coverage shows that these chosen input cases execute and check each
listed transition. It does not prove that every possible event sequence is
correct, that the invariants hold on every reachable state, or that untested
data values and interleavings are safe.

### Phase B run

The full Maven test run passed: **15 tests, 0 failures, 0 errors, 0 skipped**.
The complete console output is saved in `results/mvn-test-B.txt`.

## Toolchain

- Java: `openjdk version "17.0.21.0.2" 2026-10-22 LTS`
- Runtime: OpenJDK Microsoft-15779939, 64-bit Server VM
- Maven: `Apache Maven 3.9.16`

## Bounded invariant checker

To be completed in phase C.

## Regression and repair

To be completed in phases D1 and D2.

## Conclusion

To be completed after all validation results have been recorded.
