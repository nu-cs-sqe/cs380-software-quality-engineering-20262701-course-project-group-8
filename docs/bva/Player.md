# BVA Analysis: `Player`

## Design Under Test

```java
public class Player {
    public Player(String name, PlayerColor color);
    public String getName();
    public PlayerColor getColor();
    public void addResource(ResourceType resource, int amount);
    public void removeResource(ResourceType resource, int amount);
    public int getResourceCount(ResourceType resource);
    public void addVictoryPoints(int points);
    public int getVictoryPoints();
    public int getCityCount();
    public List<Vertex> getCityLocations();
    public int getSettlementCount();
    public List<Vertex> getSettlementLocations();
    public int getRoadCount();
    public List<Edge> getRoadLocations();
    public void addIntersection(Vertex vertex, Building building);
    public void addRoad(Edge edge);
    public void addDevelopmentCard(DevelopmentCard card);
    public List<DevelopmentCard> getDevelopmentCards();
    public int getResourceTotal();
    public ResourceType removeRandomResource(Random random);
    public boolean hasBuildingAt(Vertex vertex);
}
```

- `Player(String name, PlayerColor color)` constructs a player with the supplied name and color. Rejects null names and colors with `NullPointerException`.
- `getName()` and `getColor()` return the stored name and color.
- `addResource(ResourceType resource, int amount)` adds resources. Rejects null resources with `NullPointerException` and nonpositive amounts with `IllegalArgumentException`.
- `removeResource(ResourceType resource, int amount)` removes resources. Rejects null resources with `NullPointerException`, nonpositive amounts with `IllegalArgumentException`, and insufficient resources with `IllegalStateException`.
- `getResourceCount(ResourceType resource)` returns the number of resources of the specified type. Rejects null resources with `NullPointerException`.
- `addVictoryPoints(int points)` increases the player's victory points. Rejects nonpositive amounts with `IllegalArgumentException`.
- `getVictoryPoints()` returns the current victory point total.
- `getCityCount()` and `getSettlementCount()` return the number of cities and settlements owned by the player, respectively.
- `getCityLocations()` and `getSettlementLocations()` return defensive copies of lists of vertices occupied by the player's cities and settlements, respectively. An empty list is returned if no matching buildings exist.
- `getRoadCount()` returns the number of unique roads owned by the player.
- `getRoadLocations()` returns a defensive copy of the list of edges occupied by the player's roads, or an empty list if none exist.
- `addIntersection(Vertex vertex, Building building)` delegates to `Intersections` to associate a city or settlement with a vertex. Rejects null vertices and buildings with `NullPointerException` and `Building.ROAD` with `IllegalArgumentException`. A building at the same vertex is replaced rather than counted twice.
- `addRoad(Edge edge)` delegates to `Intersections` to record a road. Rejects null edges with `NullPointerException`. Duplicate edges do not increase the road count.
- `addDevelopmentCard(DevelopmentCard card)` adds a bought development card to the player.
- `getDevelopmentCards()` returns a copy of the player's development cards in the order they were added, or an empty list if the player has none.
- `getResourceTotal()` returns the number of resource cards of all types in the player's hand.
- `removeRandomResource(Random random)` delegates to `ResourceHand.removeRandom`: removes one random card and returns its type. An empty hand throws `IllegalStateException`. The detailed index boundaries are tested in `ResourceHand.md`.
- `hasBuildingAt(Vertex vertex)` returns true when the player owns a settlement or a city at `vertex`. `Game`, `Robber`, and `HarborTradeRates` each repeated this check on the two location lists; they now ask `Player` (Clean Code ch. 17, G5 Duplication).

## Current Project Assumptions

- Each player owns an independent `ResourceHand` and `Intersections` instance.
- `PlayerColor` and `ResourceType` are enums.
- Players initially own zero resources, victory points, cities, settlements, and roads.
- Settlements and cities occupy `Vertex` objects; roads occupy `Edge` objects. `Board` manages topology.
- `Intersections` is responsible for building storage, counts, duplicate handling, and argument validation for building operations.
- Player placement methods track ownership; board membership, inter-player occupancy conflicts, placement legality, resource costs, and piece limits are outside this refactor.
- The legal piece-supply boundaries are 0–4 cities, 0–5 settlements, and 0–15 roads. They are not upper limits enforced by `Player` or `Intersections` in this design.
- Returned location lists are non-null defensive copies. Their order is unspecified.
- Replacing a settlement with a city at the same vertex changes ownership counts but does not itself award victory points or charge resources.
- Ten victory points is a winning threshold, not a maximum score.
- Players start with no development cards. `addDevelopmentCard` only stores a card. `Game.buyDevelopmentCard` calls package-private `purchaseDevelopmentCard`, which pays and draws through `DevelopmentCardActions.buyDevelopmentCard`, then stores the card. Checking whether a card can be played happens elsewhere. Package-private `payCost` passes the player's hand to `GameRules.payCost` so a road, settlement, or city uses that same payment.
- Resource and point tests assume arithmetic stays within the representable integer range. Blank-name validation and overflow handling appeared in the previous BVA but are not established by the current `Player` implementation; retain them as separate follow-up requirements rather than implementing them during this coordinate migration.

## Step 1-3: Analysis

### Method: `Player(String name, PlayerColor color)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `name` | Pointer / String | `null`, non-null (blank-name behavior deferred) |
| Input | `color` | Pointer | `null`, non-null |
| Output | Player construction or exception | Cases | Player created, `NullPointerException` |

### Method: `getName()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Output | Player's name | String | Stored name |

### Method: `getColor()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Output | Player's color | Enumeration | Stored `PlayerColor` |

### Method: `addResource(ResourceType resource, int amount)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `resource` | Pointer / Enumeration | `null`, non-null resource type |
| Input | `amount` | Integer | -1, 0, 1 (overflow deferred) |
| Input | Current quantity | Integer | 0, 1, multiple |
| Output | Inventory update or exception | Cases | Resources added, `NullPointerException`, `IllegalArgumentException` |

### Method: `removeResource(ResourceType resource, int amount)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `resource` | Pointer / Enumeration | `null`, non-null resource type |
| Input | `amount` | Integer | -1, 0, 1, current quantity, current quantity + 1 |
| Output | Inventory update or exception | Cases | Resources removed, `NullPointerException`, `IllegalArgumentException`, `IllegalStateException` |

### Method: `getResourceCount(ResourceType resource)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `resource` | Pointer / Enumeration | `null`, non-null resource type |
| Output | Resource quantity or exception | Cases | 0, 1, multiple, `NullPointerException` |

### Method: `addVictoryPoints(int points)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `points` | Integer | -1, 0, 1 (overflow deferred) |
| Input | Current points | Integer | 0, 9, 10 (winning threshold) |
| Output | Points updated or exception | Cases | Points increased, `IllegalArgumentException` |

### Method: `getVictoryPoints()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Output | Victory point total | Integer | 0, 10 (winning threshold) |

### Method: `getCityCount()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of owned cities | Legal-state interval [0, 4] | 0, 1, 4 |
| Output | Number of cities | Integer | 0, 1, 4 |

### Method: `getCityLocations()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of owned cities | Integer | 0, 1, multiple |
| Output | City vertices | Collection | Empty `List<Vertex>`, singleton list, multiple vertices |

### Method: `getSettlementCount()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of owned settlements | Legal-state interval [0, 5] | 0, 1, 5 |
| Output | Number of settlements | Integer | 0, 1, 5 |

### Method: `getSettlementLocations()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of owned settlements | Integer | 0, 1, multiple |
| Output | Settlement vertices | Collection | Empty `List<Vertex>`, singleton list, multiple vertices |

### Method: `getRoadCount()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of owned roads | Legal-state interval [0, 15] | 0, 1, 15 |
| Output | Number of unique roads | Integer | 0, 1, 15 |

### Method: `getRoadLocations()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of owned roads | Integer | 0, 1, multiple |
| Output | Road edges | Collection | Empty `List<Edge>`, singleton list, multiple edges |

### Method: `addIntersection(Vertex vertex, Building building)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `vertex` | Pointer | `null`, non-null |
| Input | `building` | Pointer / Enumeration | `null`, `CITY`, `SETTLEMENT`, `ROAD` |
| Input | Vertex occupancy | Cases | Unoccupied, occupied by a settlement before city upgrade |
| Output | Ownership updated or exception | Cases | Building added or replaced, `NullPointerException`, `IllegalArgumentException` |

### Method: `addRoad(Edge edge)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `edge` | Pointer | `null`, non-null |
| Input | Edge ownership | Cases | Unoccupied by player, already owned by player |
| Output | Ownership updated or exception | Cases | Road added, duplicate ignored, `NullPointerException` |

### Method: `addDevelopmentCard(DevelopmentCard card)` and `getDevelopmentCards()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of owned cards | Integer | 0, 1, 2 |
| Output | Development cards | Collection | Empty `List<DevelopmentCard>`, singleton list, two cards in the order added |

### Method: `getResourceTotal()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Cards in hand | Interval [0, ∞) | 0, 1, several types |
| Output | Total | Integer | 0, 1, sum of all types |

### Method: `removeRandomResource(Random random)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Cards in hand | Interval [1, ∞) | 0, 1 |
| Output | Removed type or exception | Cases | That type and the hand loses 1; `IllegalStateException` |

## Step 4: Test Cases

### Implementation Status

- :white_check_mark: Existing test present on `main` and unchanged by the coordinate migration (not a claim that it was rerun).
- :arrows_counterclockwise: Existing test requiring migration, correction, or verification against changed production code.
- :x: New test not yet implemented.

The original test numbers are retained. TC 2–3 were absent from the existing test suite and remain reserved. TC 46–47 migrate from road placement via `addIntersection` to `addRoad`.

### Method under test: `Player(String name, PlayerColor color)`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 1 | `name = null`, `color = RED` | `NullPointerException` | :white_check_mark: |
| Test Case 4 | `name = "Alice"`, `color = null` | `NullPointerException` | :white_check_mark: |
| Test Case 5 | `name = "Alice"`, `color = RED` | Player created successfully | :white_check_mark: |
| Test Case 55 | Two players exist; first player receives a city and a road | Second player's building and road collections remain empty | :white_check_mark: |

### Method under test: `getName()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 6 | Player constructed with name `"Alice"` | `"Alice"` | :white_check_mark: |

### Method under test: `getColor()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 7 | Player constructed with color `RED` | `PlayerColor.RED` | :white_check_mark: |

### Method under test: `addResource(ResourceType resource, int amount)`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 8 | `resource = null`, `amount = 1` | `NullPointerException` | :white_check_mark: |
| Test Case 9 | `resource = WOOL`, `amount = -1` | `IllegalArgumentException` | :white_check_mark: |
| Test Case 10 | `resource = WOOL`, `amount = 0` | `IllegalArgumentException` | :white_check_mark: |
| Test Case 11 | Player has 0 wool; add 1 wool | Wool quantity becomes 1 | :white_check_mark: |
| Test Case 12 | Player has 1 wool; add 1 wool | Wool quantity becomes 2 | :white_check_mark: |

### Method under test: `removeResource(ResourceType resource, int amount)`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 13 | `resource = null`, `amount = 1` | `NullPointerException` | :white_check_mark: |
| Test Case 14 | Player has 2 wool; remove -1 wool | `IllegalArgumentException` | :white_check_mark: |
| Test Case 15 | Player has 2 wool; remove 0 wool | `IllegalArgumentException` | :white_check_mark: |
| Test Case 16 | Player has 2 wool; remove 1 wool | Wool quantity becomes 1 | :white_check_mark: |
| Test Case 17 | Player has 2 wool; remove 2 wool | Wool quantity becomes 0 | :white_check_mark: |
| Test Case 18 | Player has 2 wool; remove 3 wool | `IllegalStateException` | :white_check_mark: |
| Test Case 68 | Player has 2 brick; remove 3 brick | `IllegalStateException` with message "Not enough BRICK to remove" | :white_check_mark: |

### Method under test: `getResourceCount(ResourceType resource)`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 19 | `resource = null` | `NullPointerException` | :white_check_mark: |
| Test Case 20 | Player has 0 brick; request `BRICK` | 0 | :white_check_mark: |
| Test Case 21 | Player has 1 brick; request `BRICK` | 1 | :white_check_mark: |

### Method under test: `addVictoryPoints(int points)`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 22 | `points = -1`, current points = 0 | `IllegalArgumentException` | :white_check_mark: |
| Test Case 23 | `points = 0`, current points = 0 | `IllegalArgumentException` | :white_check_mark: |
| Test Case 24 | `points = 1`, current points = 0 | Victory points become 1 | :white_check_mark: |
| Test Case 25 | `points = 1`, current points = 9 | Victory points become 10 | :white_check_mark: |

### Method under test: `getVictoryPoints()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 26 | Newly constructed player | 0 | :white_check_mark: |
| Test Case 27 | Player has 10 victory points | 10 | :white_check_mark: |

### Method under test: `getCityCount()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 28 | Player owns 0 cities | 0 | :white_check_mark: |
| Test Case 29 | Player owns 1 city | 1 | :white_check_mark: |
| Test Case 30 | Player owns 4 cities at distinct vertices | 4 | :white_check_mark: |

### Method under test: `getCityLocations()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 31 | Player owns 0 cities | Empty `List<Vertex>` | :white_check_mark: |
| Test Case 32 | Player owns 1 city | List containing its vertex | :white_check_mark: |
| Test Case 33 | Player owns 2 cities at distinct vertices | List containing both vertices, regardless of order | :white_check_mark: |

### Method under test: `getSettlementCount()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 34 | Player owns 0 settlements | 0 | :white_check_mark: |
| Test Case 35 | Player owns 1 settlement | 1 | :white_check_mark: |
| Test Case 36 | Player owns 5 settlements at distinct vertices | 5 | :white_check_mark: |

### Method under test: `getSettlementLocations()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 37 | Player owns 0 settlements | Empty `List<Vertex>` | :white_check_mark: |
| Test Case 38 | Player owns 1 settlement | List containing its vertex | :white_check_mark: |
| Test Case 39 | Player owns 2 settlements at distinct vertices | List containing both vertices, regardless of order | :white_check_mark: |

### Method under test: `getRoadCount()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 40 | Player owns 0 roads | 0 | :white_check_mark: |
| Test Case 41 | Player owns 1 road | 1 | :white_check_mark: |
| Test Case 42 | Player owns 15 distinct roads | 15 | :white_check_mark: |

### Method under test: `getRoadLocations()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 43 | Player owns 0 roads | Empty `List<Edge>` | :white_check_mark: |
| Test Case 44 | Player owns 1 road | List containing its edge | :white_check_mark: |
| Test Case 45 | Player owns 2 distinct roads | List containing both edges, regardless of order | :white_check_mark: |

### Method under test: `addIntersection(Vertex vertex, Building building)`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 48 | Non-null vertex, `building = null` | `NullPointerException` | :white_check_mark: |
| Test Case 49 | Unoccupied vertex, `building = CITY` | Player owns one city at the vertex | :white_check_mark: |
| Test Case 50 | Unoccupied vertex, `building = SETTLEMENT` | Player owns one settlement at the vertex | :white_check_mark: |
| Test Case 51 | `vertex = null`, `building = CITY` | `NullPointerException` | :white_check_mark: |
| Test Case 52 | Non-null vertex, `building = ROAD` | `IllegalArgumentException` | :white_check_mark: |
| Test Case 53 | Player owns a settlement at a vertex; city added at same vertex | Settlement count becomes 0; city count becomes 1 | :white_check_mark: |

### Method under test: `addRoad(Edge edge)`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 46 | Valid edge, no prior road | Player owns one road at the supplied edge | :white_check_mark: |
| Test Case 47 | `edge = null` | `NullPointerException` | :white_check_mark: |
| Test Case 54 | Same edge added twice | Road count remains 1 | :white_check_mark: |

### Method under test: `addDevelopmentCard(DevelopmentCard card)` and `getDevelopmentCards()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 59 | Newly constructed player | Empty list | :white_check_mark: |
| Test Case 60 | Player has no cards; add a `KNIGHT` card | List contains only that card | :white_check_mark: |
| Test Case 61 | Player has a `KNIGHT` card; add a `MONOPOLY` card | List contains the `KNIGHT` card, then the `MONOPOLY` card | :white_check_mark: |

## Deferred Requirements

- Blank and empty player-name rejection: previously specified, but not implemented by the current constructor. Confirm the requirement separately.
- Integer overflow behavior for resources and victory points: confirm the intended exception and responsibility before adding dedicated tests.
- Placement legality and piece-supply enforcement: test in the game/rules layer when those responsibilities are implemented.

This document describes the final public API. Temporary method names used during TDD are not part of the final design.


### Encapsulation Tests

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 56 | Player owns one city; caller clears returned city locations list | Player still owns one city at the original vertex | :white_check_mark: |
| Test Case 57 | Player owns one settlement; caller clears returned settlement locations list | Player still owns one settlement at the original vertex | :white_check_mark: |
| Test Case 58 | Player owns one road; caller clears returned road locations list | Player still owns one road at the original edge | :white_check_mark: |
| Test Case 62 | Player owns one development card; caller clears returned card list | Player still owns that card | :white_check_mark: |

### Method under test: `getResourceTotal()`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 63 | New player | Returns 0 | :white_check_mark: |
| Test Case 64 | Player has 1 ore | Returns 1 | :white_check_mark: |
| Test Case 65 | Player has 2 brick and 3 wool | Returns 5 | :white_check_mark: |

### Method under test: `removeRandomResource(Random random)`

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 66 | Player has 1 grain; mock `nextInt(1)` returns 0 | Returns `GRAIN`; total is 0 | :white_check_mark: |
| Test Case 67 | New player | `IllegalStateException`; total stays 0 | :white_check_mark: |

### Method under test: `hasBuildingAt(Vertex vertex)`

TC 68 is used by the dead code refactor (PR #108), so this section starts at TC 69.

| | State of the System | Expected Output | Implemented? |
|---|---|---|---|
| Test Case 69 | Player owns a settlement at a different vertex | `false` |:white_check_mark:|
| Test Case 70 | Player owns a settlement at `vertex` | `true` |:white_check_mark:|
| Test Case 71 | Player owns a city at `vertex` | `true` |:white_check_mark:|
