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
