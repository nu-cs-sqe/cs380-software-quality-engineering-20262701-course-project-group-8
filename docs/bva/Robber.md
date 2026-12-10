# BVA Analysis: `Robber`

## Design Under Test

```java
public final class Robber {
    public Robber(Board board, Bank bank, Random random)
    public List<Hex> movableHexes()
    public void moveTo(Hex hex)
    public List<Player> victims(Player thief, List<Player> players)
    public ResourceType steal(Player thief, Player victim)
    public void discard(Player player, ResourceType type)
}
```

- `movableHexes()` returns every board hex except the one holding the robber, in board order.
- `moveTo()` moves the robber with `Board.moveRobber`, so the same hex or a hex off the board throws `IllegalArgumentException`.
- `victims()` returns the players other than `thief` that have a settlement or city on the robber hex and hold at least one resource card, in list order.
- `steal()` takes one random card from `victim` with `Player.removeRandomResource(random)` and gives it to `thief`. It returns the stolen type. An empty hand throws `IllegalStateException`. Stealing from yourself throws `IllegalArgumentException`.
- `discard()` moves one card of `type` from `player` to the bank. The bank is checked before the card leaves the player, so a failed discard changes nothing.
- In tests, `Random` is an EasyMock mock; "index k" means `random.nextInt(total)` returns k.

## Step 1-3: Analysis

### Method: `movableHexes()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | robber location | Cases | desert (start), a hex it was moved to |
| Output | listed hexes | Collection | 18 hexes, robber hex excluded, board order |

### Method: `moveTo(Hex hex)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | target hex | Cases | another board hex, the current robber hex, a hex not on the board |
| Output | robber location or exception | Cases | robber moved; `IllegalArgumentException` and robber unchanged |

### Method: `victims(Player thief, List<Player> players)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | building on the robber hex | Cases | none, settlement, city, only on a different hex |
| Input | opponent hand size | Interval [1, ∞) | 0, 1 |
| Input | owner of the building | Cases | thief, opponent |
| Output | victims | Collection | empty, one player, two players in list order |

### Method: `steal(Player thief, Player victim)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | victim hand size | Interval [1, ∞) | 0, 1, many |
| Input | random index | Interval [0, total - 1] | 0, total - 1 |
| Input | victim | Cases | an opponent, the thief |
| Output | hands | Cases | thief +1 of the stolen type and victim -1; exception and both unchanged |

### Method: `discard(Player player, ResourceType type)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | player's count of `type` | Interval [1, ∞) | 0, 1 |
| Input | bank count of `type` | Interval [0, 18] | 18, 19 |
| Output | player and bank | Cases | player -1 and bank +1; `IllegalStateException` and both unchanged |

## Step 4: Test Cases

### Method under test: `movableHexes()`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 1 | New board, robber on the desert | Returns 18 hexes in board order; the desert is not listed | :white_check_mark: |
| Test Case 2 | Robber moved from the desert to hex X | Returns 18 hexes; the desert is listed and X is not | :white_check_mark: |

### Method under test: `moveTo(Hex hex)`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 3 | Robber on the desert; target is another board hex X | X has the robber; the desert does not | :white_check_mark: |
| Test Case 4 | Target is the hex that already holds the robber | `IllegalArgumentException`; robber does not move | :white_check_mark: |
| Test Case 5 | Target is a hex from a different board | `IllegalArgumentException`; robber does not move | :white_check_mark: |

### Method under test: `victims(Player thief, List<Player> players)`
Players are `A` (thief), `B`, `C`. The robber is on hex X.

|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 6  | No player has a building on X | Empty list | :white_check_mark: |
| Test Case 7  | `B` has a settlement on X and 1 card | `[B]` | :white_check_mark: |
| Test Case 8  | `B` has a city on X and 1 card | `[B]` | :white_check_mark: |
| Test Case 9  | `B` has a settlement on X and 0 cards | Empty list | :white_check_mark: |
| Test Case 10 | `A` has a settlement on X and 1 card | Empty list (the thief is never a victim) | :white_check_mark: |
| Test Case 11 | `B` has a settlement on a hex next to X but not on X, and 1 card | Empty list | :white_check_mark: |
| Test Case 12 | `B` and `C` both have a settlement on X and 1 card each | `[B, C]` in list order | :white_check_mark: |

### Method under test: `steal(Player thief, Player victim)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 13 | `B` has 1 wool; index 0 | Returns `WOOL`; `A` has 1 wool; `B` has 0 cards | :white_check_mark: |
| Test Case 14 | `B` has 1 brick and 1 wool; index 0 | Returns `BRICK`; `B` keeps 1 wool | :white_check_mark: |
| Test Case 15 | `B` has 1 brick and 1 wool; index 1 (total - 1) | Returns `WOOL`; `B` keeps 1 brick | :white_check_mark: |
| Test Case 16 | `B` has 0 cards | `IllegalStateException`; both hands unchanged | :white_check_mark: |
| Test Case 17 | Victim is `A` itself, with 1 wool | `IllegalArgumentException`; `A` still has 1 wool | :white_check_mark: |

### Method under test: `discard(Player player, ResourceType type)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 18 | `A` has 1 lumber taken from the bank (bank has 18) | `A` has 0 lumber; bank has 19 | :white_check_mark: |
| Test Case 19 | `A` has 0 brick; the bank has 18 brick, so it has room | `IllegalStateException`; `A` has 0 brick and the bank still has 18 | :white_check_mark: |
| Test Case 20 | `A` has 1 lumber added directly; bank already has 19 lumber | `IllegalStateException`; `A` still has 1 lumber; bank has 19 | :white_check_mark: |
