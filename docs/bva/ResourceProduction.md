# BVA Analysis: `ResourceProduction`

## Design Under Test

```java
final class ResourceProduction {
    ResourceProduction(Board board, Bank bank, List<Player> players)
    void distribute(int roll)
    void grantStartingResources(Player player, Vertex vertex)
}
```

- `ResourceProduction` is package-private. Only `Game` uses it, and it shares the game's `Board` and `Bank`.
- `distribute(int roll)` pays 1 resource per settlement and 2 per city adjacent to each hex producing `roll`. Hexes come from `Board.getHexesProducingResource`, so a roll of 7, a desert, and a robber-blocked hex produce nothing. If the bank cannot meet the total demand for a resource, no player receives it, unless there is only one claimant, who receives the remaining stock. Other resources are still paid.
- `grantStartingResources(Player player, Vertex vertex)` gives `player` one resource from the bank for each productive hex touching `vertex`. Desert gives nothing. The setup-round check stays in `Game`.
- Each hex's resource comes from `TerrainType.getResource()`.
- `Game` delegates `distributeResources` and second-round starting resources to this class (Clean Code ch. 10, Single Responsibility Principle).

## Step 1-3: Analysis

### Method: `distribute(int roll)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | dice result / hex | Cases | matching roll, nonmatching roll, 7, robber-blocked hex |
| Input | adjacent building | Cases | none, settlement, city |
| Input | claimants for one resource | Cases | 1, 2 |
| Input | bank stock relative to demand | Cases | 0, demand - 1, demand |
| Output | resources paid | Cases | 0, 1, 2, remaining stock |

### Method: `grantStartingResources(Player player, Vertex vertex)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | hexes touching the vertex | Cases | only productive hexes, includes desert |
| Output | resources granted | Collection | one per productive hex, nothing for desert |

## Step 4: Test Cases

### Method under test: `distribute(int roll)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 1  | `A` has a settlement on a `FORESTS` hex; roll matches it | `A` has 1 lumber; bank has 18 lumber | :white_check_mark: |
| Test Case 2  | `A` has a city on a `FORESTS` hex; roll matches it | `A` has 2 lumber; bank has 17 lumber | :white_check_mark: |
| Test Case 3  | `A` has a settlement on a hex; roll does not match it | `A` has no resources; bank unchanged | :white_check_mark: |
| Test Case 4  | Roll is 7; `A` has a settlement on a productive hex | `A` has no resources; bank unchanged | :white_check_mark: |
| Test Case 5  | Robber is on the rolled hex; `A` has a city on it | `A` has no resources; bank unchanged | :white_check_mark: |
| Test Case 6  | `A` has a city and `B` a settlement on the rolled `FORESTS` hex; bank has 19 lumber | `A` has 2 lumber; `B` has 1 lumber; bank has 16 lumber | :white_check_mark: |
| Test Case 7  | Same as TC6, but bank has 2 lumber | Neither player receives lumber; bank keeps 2 lumber | :white_check_mark: |
| Test Case 8  | Only `A` has a city on the rolled `FORESTS` hex; bank has 1 lumber | `A` has 1 lumber; bank has 0 lumber | :white_check_mark: |
| Test Case 9  | Only `A` has a settlement on the rolled `FORESTS` hex; bank has 0 lumber | `A` has no lumber; bank has 0 lumber | :white_check_mark: |
| Test Case 10 | `A` and `B` claim lumber and brick from two rolled hexes; bank lacks lumber but has enough brick | No lumber paid; brick paid normally | :white_check_mark: |

### Method under test: `grantStartingResources(Player player, Vertex vertex)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 11 | Vertex touches 3 productive hexes | `A` gains 1 resource of each hex's type; bank loses the same | :white_check_mark: |
| Test Case 12 | Vertex touches the desert and 2 productive hexes | `A` gains only the 2 productive hexes' resources; bank loses the same | :white_check_mark: |
