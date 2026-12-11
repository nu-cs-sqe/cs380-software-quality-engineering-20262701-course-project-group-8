# BVA Analysis: `SetupRounds`

## Design Under Test

```java
final class SetupRounds {
    SetupRounds(List<Player> players)
    Player currentPlayer()
    boolean isFinished()
    boolean isSecondRound()
    boolean isAwaitingRoad()
    Vertex pendingSettlement()
    void settlementPlaced(Vertex vertex)
    void roadPlaced()
}
```

- `SetupRounds` is package-private. Only `Game` uses it. It tracks whose turn it is during the two setup rounds and which piece comes next. `Game` keeps the placement rules (board membership, distance rule, occupied edges) and the phase checks.
- A placement is one settlement followed by one road.
- `currentPlayer()` returns the player who places next. The first round goes in seating order; the second round goes in reverse order, so the last player places twice in a row. After both rounds it returns the first player.
- `isFinished()` is true once every player has made two placements.
- `isSecondRound()` is true during the second round. `Game` uses it to grant starting resources for the second settlement.
- `settlementPlaced(Vertex vertex)` records the new settlement; `isAwaitingRoad()` becomes true and `pendingSettlement()` returns it.
- `roadPlaced()` finishes the placement, clears the waiting state, and moves to the next player.
- These fields and methods used to sit in `Game` next to building, trading, and turn logic (Clean Code ch. 10, Single Responsibility Principle). The setup tests in `GameSetupTest` still pass through `Game`.

## Step 1-3: Analysis

### Method: `currentPlayer()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | number of players | Interval [3, 4] | 3, 4 |
| Input | placements made | Interval [0, 2 x players] | 0, 1, players, 2 x players |
| Output | next player | Cases | first player, next in seating order, last player again, first player after setup |

### Method: `isFinished()` / `isSecondRound()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | placements made | Interval [0, 2 x players] | players - 1, players, 2 x players - 1, 2 x players |
| Output | flags | Boolean | `true`, `false` |

### Method: `isAwaitingRoad()` / `pendingSettlement()` / `settlementPlaced(Vertex)` / `roadPlaced()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | step of the current placement | Cases | nothing placed, settlement placed, road placed |
| Output | waiting state | Cases | not waiting; waiting with the new settlement |

## Step 4: Test Cases

### Method under test: `currentPlayer()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 1  | Players `A`, `B`, `C`; no placements | `A` |:white_check_mark:|
| Test Case 2  | Players `A`, `B`, `C`; 1 placement | `B` |:white_check_mark:|
| Test Case 3  | Players `A`, `B`, `C`; 3 placements (first round done) | `C` |:white_check_mark:|
| Test Case 4  | Players `A`, `B`, `C`; 4 placements | `B` |:white_check_mark:|
| Test Case 5  | Players `A`, `B`, `C`, `D`; 4 placements (first round done) | `D` |:white_check_mark:|
| Test Case 6  | Players `A`, `B`, `C`; 6 placements (setup done) | `A` |:white_check_mark:|

### Method under test: `isFinished()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 7  | Players `A`, `B`, `C`; 5 placements | `false` |:white_check_mark:|
| Test Case 8  | Players `A`, `B`, `C`; 6 placements | `true` |:white_check_mark:|

### Method under test: `isSecondRound()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 9  | Players `A`, `B`, `C`; 2 placements | `false` |:white_check_mark:|
| Test Case 10 | Players `A`, `B`, `C`; 3 placements | `true` |:white_check_mark:|

### Method under test: `isAwaitingRoad()` / `pendingSettlement()` / `settlementPlaced(Vertex)` / `roadPlaced()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 11 | No placements | `isAwaitingRoad()` is `false` |:white_check_mark:|
| Test Case 12 | `settlementPlaced(v)` called | `isAwaitingRoad()` is `true`; `pendingSettlement()` returns `v`; `currentPlayer()` is still `A` |:white_check_mark:|
| Test Case 13 | `settlementPlaced(v)` then `roadPlaced()` | `isAwaitingRoad()` is `false`; `currentPlayer()` is `B` |:white_check_mark:|
