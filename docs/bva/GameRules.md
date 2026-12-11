# BVA Analysis: `GameRules`

## Design Under Test

```java
public enum PurchaseType {
    ROAD,
    SETTLEMENT,
    CITY,
    DEVELOPMENT_CARD
}
```

```java
public class GameRules {
    public static final int MIN_PLAYERS = 3;
    public static final int MAX_PLAYERS = 4;
    public static final int DISCARD_THRESHOLD = 7;
    public static final int MIN_LONGEST_ROAD = 5;
    public static final int WINNING_POINTS = 10;
    public static final int ROBBER_ROLL = 7;
    public static final int MAX_ROADS = 15;
    public static final int MAX_SETTLEMENTS = 5;
    public static final int MAX_CITIES = 4;
    public static final int BUILDING_VICTORY_POINTS = 1;

    public boolean isValidPlayerCount(int playerCount)
    public int getDiscardCount(int handSize)
    public boolean canAfford(ResourceHand hand, PurchaseType type)
    public void payCost(ResourceHand hand, Bank bank, PurchaseType type)
    public boolean roadWins(int length)
}
```

Rules are taken from the official CATAN base rules (2020), see `docs/requirements/game-rules.md`.

- Callers never pass `null` to `GameRules`, so it has no null checks (Clean Code ch. 7).
- `isValidPlayerCount()`: a game needs 3 to 4 players. Any other count returns `false`.
- Rule constants live only in `GameRules`; `Game` and `GameLoop` read them from here instead of keeping their own copies (Clean Code ch. 17, G5 Duplication / G25 Replace Magic Numbers with Named Constants):
  - `MIN_PLAYERS` / `MAX_PLAYERS`: 3 and 4 players, the base game limits.
  - `ROBBER_ROLL`: a roll of 7 produces nothing and activates the robber.
  - `MAX_ROADS` / `MAX_SETTLEMENTS` / `MAX_CITIES`: each player's supply of 15 roads, 5 settlements, and 4 cities.
  - `BUILDING_VICTORY_POINTS`: a settlement is worth 1 point, and upgrading it to a city adds 1 more.
  - Constants have no behavior of their own; the existing `Game` piece-limit, player-count, and production tests cover them.
- `getDiscardCount()`: when a 7 is rolled, a player with more than 7 cards discards half, rounded down (p11). A player with 7 or fewer discards 0. `handSize` < 0 -> `IllegalArgumentException`.
- Building costs (p4-5):
  - `ROAD` = 1 `BRICK` + 1 `LUMBER`
  - `SETTLEMENT` = 1 `BRICK` + 1 `LUMBER` + 1 `WOOL` + 1 `GRAIN`
  - `CITY` = 3 `ORE` + 2 `GRAIN`
  - `DEVELOPMENT_CARD` = 1 `ORE` + 1 `WOOL` + 1 `GRAIN`
- `canAfford()`: `true` when the hand holds at least the cost of `type`.
- `payCost()` is the only payment. It checks that the hand can afford `type`, then that the bank can hold every returned resource, and only then moves the cost from the hand to the bank. A short hand -> `IllegalStateException` with `Error: Hand cannot afford` plus the purchase type. A bank that would pass 19 of a cost resource -> `IllegalStateException` with `Error: Bank cannot receive payment`. Either failure leaves the hand and the bank unchanged. Roads, settlements, cities, and development cards all pay through this method.
- `roadWins()`: the game's win. `Game.buildRoad` calls it with the current player's longest road. A length of at least `MIN_LONGEST_ROAD` (5) returns `true`. A negative length -> `IllegalArgumentException`.

## Step 1-3: Analysis

### Method: `isValidPlayerCount(int playerCount)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `playerCount` | Interval [3, 4] | 2, 3, 4, 5 |
| Output | | Boolean | `true`, `false` |

### Method: `getDiscardCount(int handSize)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `handSize` | Interval [0, ∞) | -1, 0 |
| Input | `handSize` | Interval [0, 7] / [8, ∞) | 7, 8 |
| Input | `handSize` | Cases | even, odd (8, 9) |
| Output | number of cards to discard | Interval [0, ∞) / exception | 0, 4, `IllegalArgumentException` |

### Method: `canAfford(ResourceHand hand, PurchaseType type)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `type` | Cases | `ROAD`, `SETTLEMENT`, `CITY`, `DEVELOPMENT_CARD` |
| Input | count of each required resource | Interval [cost, ∞) | cost - 1, cost |
| Output | | Boolean | `true`, `false` |

### Method: `payCost(ResourceHand hand, Bank bank, PurchaseType type)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `hand` | Cases | cannot afford, exactly the cost, more than the cost |
| Output | state change or exception | Cases | hand decreases by the cost and bank increases by the cost, `IllegalStateException` |

### Method: `roadWins(int length)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `length` | Interval [0, ∞) | -1, 0 |
| Input | `length` | Interval [5, ∞) | 4, 5 |
| Output | | Boolean / exception | `true`, `false`, `IllegalArgumentException` |

### Method: `costOf(PurchaseType type)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `type` | Cases | `ROAD`, `SETTLEMENT`, `CITY`, `DEVELOPMENT_CARD` |
| Output | Resource costs | Cases | Correct immutable map for each purchase type |
| Output | Attempt to modify returned map | Exception | `UnsupportedOperationException` |

## Step 4: Test Cases

### Method under test: `isValidPlayerCount(int playerCount)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 1  | `isValidPlayerCount(2)` | `false` | :white_check_mark: |
| Test Case 2  | `isValidPlayerCount(3)` | `true` | :white_check_mark: |
| Test Case 3  | `isValidPlayerCount(4)` | `true` | :white_check_mark: |
| Test Case 4  | `isValidPlayerCount(5)` | `false` | :white_check_mark: |

### Method under test: `getDiscardCount(int handSize)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 5  | `getDiscardCount(-1)` | `IllegalArgumentException` | :white_check_mark: |
| Test Case 6  | `getDiscardCount(0)` | `0` | :white_check_mark: |
| Test Case 7  | `getDiscardCount(7)` | `0` | :white_check_mark: |
| Test Case 8  | `getDiscardCount(8)` | `4` | :white_check_mark: |
| Test Case 9  | `getDiscardCount(9)` | `4` (rounded down) | :white_check_mark: |

### Method under test: `canAfford(ResourceHand hand, PurchaseType type)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 10 | Removed: callers never pass `null` | — | — |
| Test Case 11 | Removed: callers never pass `null` | — | — |
| Test Case 12 | Hand: 1 `BRICK`, 1 `LUMBER`; `canAfford(hand, ROAD)` | `true` | :white_check_mark: |
| Test Case 13 | Hand: 1 `BRICK`; `canAfford(hand, ROAD)` | `false` | :white_check_mark: |
| Test Case 14 | Hand: 1 `BRICK`, 1 `LUMBER`, 1 `WOOL`, 1 `GRAIN`; `canAfford(hand, SETTLEMENT)` | `true` | :white_check_mark: |
| Test Case 15 | Hand: 1 `BRICK`, 1 `LUMBER`, 1 `WOOL`; `canAfford(hand, SETTLEMENT)` | `false` | :white_check_mark: |
| Test Case 16 | Hand: 3 `ORE`, 2 `GRAIN`; `canAfford(hand, CITY)` | `true` | :white_check_mark: |
| Test Case 17 | Hand: 2 `ORE`, 2 `GRAIN`; `canAfford(hand, CITY)` | `false` | :white_check_mark: |
| Test Case 18 | Hand: 3 `ORE`, 1 `GRAIN`; `canAfford(hand, CITY)` | `false` | :white_check_mark: |
| Test Case 19 | Hand: 1 `ORE`, 1 `WOOL`, 1 `GRAIN`; `canAfford(hand, DEVELOPMENT_CARD)` | `true` | :white_check_mark: |
| Test Case 20 | Hand: 1 `ORE`, 1 `GRAIN`; `canAfford(hand, DEVELOPMENT_CARD)` | `false` | :white_check_mark: |

### Method under test: `payCost(ResourceHand hand, Bank bank, PurchaseType type)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 21 | Removed: callers never pass `null` | — | — |
| Test Case 22 | Bank gave out 3 `ORE` and 2 `GRAIN` (holds 16 `ORE`, 17 `GRAIN`); hand: 3 `ORE`, 2 `GRAIN`; `payCost(hand, bank, CITY)` | Hand has 0 `ORE`, 0 `GRAIN`; bank has 19 `ORE`, 19 `GRAIN` | :white_check_mark: |
| Test Case 23 | Bank gave out 2 `BRICK` and 2 `LUMBER`; hand: 2 `BRICK`, 2 `LUMBER`; `payCost(hand, bank, ROAD)` | Hand has 1 `BRICK`, 1 `LUMBER`; bank has 18 `BRICK`, 18 `LUMBER` | :white_check_mark: |
| Test Case 24 | Bank gave out 1 `BRICK`, 1 `LUMBER`, 1 `WOOL`; hand: 1 `BRICK`, 1 `LUMBER`, 1 `WOOL`; `payCost(hand, bank, SETTLEMENT)` | `IllegalStateException`; hand and bank counts do not change | :white_check_mark: |

### Method under test: `costOf(PurchaseType type)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 49 | `costOf(ROAD)` | Map containing 1 BRICK and 1 LUMBER | :white_check_mark: |
| Test Case 50 | `costOf(SETTLEMENT)` | Map containing 1 BRICK, 1 LUMBER, 1 WOOL, and 1 GRAIN | :white_check_mark: |
| Test Case 51 | `costOf(CITY)` | Map containing 3 ORE and 2 GRAIN | :white_check_mark: |
| Test Case 52 | `costOf(DEVELOPMENT_CARD)` | Map containing 1 ORE, 1 WOOL, and 1 GRAIN | :white_check_mark: |
| Test Case 53 | Removed: callers never pass `null` | — | — |
| Test Case 54 | Caller attempts to modify returned cost map | `UnsupportedOperationException`; original cost remains unchanged | :white_check_mark: |

### Method under test: `roadWins(int length)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 55 | `roadWins(-1)` | `IllegalArgumentException` | :white_check_mark: |
| Test Case 56 | `roadWins(4)` | `false` | :white_check_mark: |
| Test Case 57 | `roadWins(5)` | `true` | :white_check_mark: |
