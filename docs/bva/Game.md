# BVA Analysis: `Game`

## Design Under Test

```java
public class Game {
    public Game(List<Player> players)
    public Game(List<Player> players, Random random)
    public void startGame()
    public GamePhase getPhase()
    public Board getBoard()
    public Bank getBank()
    public Player getCurrentPlayer()
    public Player getSetupPlayer()
    public boolean isSetupFinished()
    public List<Vertex> legalSetupSettlements()
    public List<Edge> legalSetupRoads()
    public void placeSettlement(Vertex vertex)
    public void placeRoad(Edge edge)
    public void completeSetup()
    public void distributeResources(int roll)
    public List<Edge> legalRoads()
    public List<Vertex> legalSettlements()
    public void buildRoad(Edge edge)
    public void buildSettlement(Vertex vertex)
    public void buildCity(Vertex vertex)
    public void trade(Player giver, ResourceType give, int giveAmount,
                      Player receiver, ResourceType receive, int receiveAmount)
    public void tradeWithBank(Player player, ResourceType offer, ResourceType request)
    public void advanceTurn()
    public void endGame(Player winner)
    public Player getWinner()
}
```

- `Game(List<Player> players)` initializes a new game with the supplied players. The player list must not be `null` and must contain a valid number of players. For this analysis, assume a game requires 3–4 players. Invalid player counts or a `null` list throw `IllegalArgumentException`.
- `startGame()` starts the game. It can only be called when the game has not started. It transitions the game into the setup phase and initializes the first player's turn.
- `getPhase()` returns the current game phase. The possible phases are `NOT_STARTED`, `SETUP`, `PLAYING`, and `FINISHED`.
- `getCurrentPlayer()` returns the player whose turn it currently is. Before the game starts, there is no current player.
- `advanceTurn()` advances the current turn to the next player. Turns proceed in player order and wrap around from the last player to the first player. It can only be called while the game is in the `PLAYING` phase.
- `endGame(Player winner)` ends the game and records the winning player. The winner must belong to the game. The game must already have started and must not already be finished.
- `getWinner()` returns the winning player after the game ends. Before the game ends, it returns `null`.
- `GamePhase` is an enum representing the lifecycle of the game: `NOT_STARTED`, `SETUP`, `PLAYING`, and `FINISHED`.
- `completeSetup()` transitions between `GamePhase`. The console places every starting piece before it calls this. The method itself still moves `SETUP` to `PLAYING` so the lifecycle tests can enter play without a full placement.
- During `SETUP`, `getCurrentPlayer()` stays `null`. `getSetupPlayer()` is the player who places next. Turn order is the order of the player list: the first round walks that list, and the second round walks it in reverse. `GameLoop` shuffles the list before it builds the game.
- Each setup turn places one settlement, then one road that touches that settlement. A settlement cannot sit on or beside another settlement or city. The second settlement pays one resource for each adjacent non-desert hex. Each settlement is worth 1 victory point.
- After setup, `distributeResources(int)` pays 1 resource for a settlement and 2 for a city on every hex whose number was rolled. A roll of 7 pays nothing. `buildRoad`, `buildSettlement`, and `buildCity` spend the usual costs and follow the distance rule, road connection, and city-upgrade rule.
- `legalRoads()` lists, for the current player, every edge with no road on it where at least one endpoint has that player's settlement or city, or touches one of that player's roads. When no edge qualifies it returns an empty list.
- `legalSettlements()` lists, for the current player, every vertex that passes the distance rule and touches one of that player's roads. When no vertex qualifies it returns an empty list.
- `buildRoad` and `buildSettlement` throw `IllegalArgumentException` for a spot that is not in the matching legal list. They check the spot before taking any resources, so a rejected build leaves the hand unchanged.
- `trade` exchanges resources between two players in this game. `giver` gives `giveAmount` of `give` and receives `receiveAmount` of `receive`. `receiver` does the opposite. The bank is unchanged. Both amounts must be at least 1, and each player must already hold what they give. A short hand throws `IllegalStateException` and leaves both hands unchanged.
- `tradeWithBank` trades 4 of `offer` to the bank for 1 of `request`. The player must hold at least 4. The bank must hold at least 1 of `request` and must have room for 4 more of `offer` without passing `Bank.RESOURCE_SUPPLY` (19). A trade that fails one of those checks throws `IllegalStateException` and leaves the hand and the bank unchanged.
- Invalid lifecycle operations throw `IllegalStateException`. Invalid player arguments throw `IllegalArgumentException`.

## Step 1-3: Analysis

### Method: `Game(List<Player> players)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `players` | Pointer | `null`, non-null |
| Input | number of players | Interval [3, 4] | 1, 2, 3, 4, 5 |
| Output | a new `Game` object, or an exception | Cases | object created, `IllegalArgumentException` |

### Method: `startGame()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Output | updated game phase, or an exception | Cases | transitions to `SETUP`, `IllegalStateException` |
| Output | current player | Pointer | first player initialized, no player initialized |

### Method: `getPhase()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game state | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Output | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |

### Method: `getCurrentPlayer()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Input | current player index | Interval [0, numberOfPlayers - 1] | 0, 1, middle index, last index |
| Output | current player | Pointer | valid player, `null` |

### Method: `advanceTurn()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Input | current player index | Interval [0, numberOfPlayers - 1] | 0, 1, middle index, last index |
| Input | number of players | Interval [3, 4] | 3, 4 |
| Output | current player | Pointer | next player, first player after wraparound |
| Output | updated game state, or an exception | Cases | turn advances, `IllegalStateException` |

### Method: `endGame(Player winner)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `winner` | Pointer | `null`, valid player, external player |
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Output | updated game phase, or an exception | Cases | transitions to `FINISHED`, `IllegalArgumentException`, `IllegalStateException` |
| Output | winner | Pointer | valid winner recorded |

### Method: `getWinner()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Output | winner | Pointer | `null`, valid winning player |

### Method: `completeSetup()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Output | updated game phase | Enum | `PLAYING`, unchanged phase when exception is thrown |

### Method: `legalRoads()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current player's pieces | Collection | settlements only, settlements and roads |
| Input | edges already taken | Collection | none, own road, another player's road |
| Output | legal edges | Collection | empty, one or more edges |

### Method: `legalSettlements()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | road end distance from own settlement | Interval | 1 (too close), 2 (allowed) |
| Input | vertex already taken | Boolean | free, occupied |
| Output | legal vertices | Collection | empty, one or more vertices |

### Method: `buildRoad(Edge edge)` / `buildSettlement(Vertex vertex)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `edge` / `vertex` | Cases | in the legal list, not in the legal list |
| Input | player's resources | Cases | enough, not enough |
| Output | piece built, or an exception | Cases | built and paid; `IllegalArgumentException` with nothing paid; `IllegalStateException` |

### Method: `trade(Player giver, ResourceType give, int giveAmount, Player receiver, ResourceType receive, int receiveAmount)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `giveAmount`, `receiveAmount` | Interval [1, hand size] | 0, 1, exact hand size, hand size + 1 |
| Input | each player's hand | Cases | can afford, one short |
| Input | players | Pointer | both in the game, one outside the game |
| Output | both hands, or an exception | Cases | amounts swapped; `IllegalStateException` with both hands unchanged; `IllegalArgumentException` |

### Method: `tradeWithBank(Player player, ResourceType offer, ResourceType request)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | offered cards | Interval; the rate is 4 | 3, 4, 5 |
| Input | bank stock of `request` | Interval [0, 19] | 0, 1 |
| Input | bank stock of `offer` | Interval; room for 4 more, up to 19 | 15, 16 |
| Output | player hand and bank, or an exception | Cases | 4 given and 1 received; `IllegalStateException` with both unchanged |

### Method: `distributeResources(int roll)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | terrain of the rolled hex | Enum | `FORESTS`, `HILLS`, `MOUNTAINS`, `FIELDS`, `PASTURES` |
| Output | resource paid to the owner | Cases | `FORESTS` -> `LUMBER`, `HILLS` -> `BRICK`, `MOUNTAINS` -> `ORE`, `FIELDS` -> `GRAIN`, `PASTURES` -> `WOOL` |

## Step 4: Test Cases

### Method under test: `Game(List<Player> players)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | `players` is `null` | `IllegalArgumentException` is thrown |:white_check_mark:|
| Test Case 2 | Player list contains 1 player | `IllegalArgumentException` is thrown |:white_check_mark:|
| Test Case 3 | Player list contains 2 players | `IllegalArgumentException` is thrown |:white_check_mark:|
| Test Case 4 | Player list contains 3 players | A `Game` object is created successfully |:white_check_mark:|
| Test Case 5 | Player list contains 4 players | A `Game` object is created successfully |:white_check_mark:|
| Test Case 6 | Player list contains 5 players | `IllegalArgumentException` is thrown |:white_check_mark:|

### Method under test: `startGame()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 7 | Game has been constructed but not started | Game phase changes to `SETUP` |:white_check_mark:|
| Test Case 8 | Game has been constructed with 3 players | First player is assigned as the current player |:white_check_mark:|
| Test Case 9 | Game has already entered `SETUP` | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 10 | Game is already in `PLAYING` | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 11 | Game is already `FINISHED` | `IllegalStateException` is thrown |:white_check_mark:|

### Method under test: `getPhase()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 12 | Game has just been constructed | Returns `NOT_STARTED` |:white_check_mark:|
| Test Case 13 | `startGame()` has been called | Returns `SETUP` |:white_check_mark:|
| Test Case 14 | Setup has been completed and game has entered active play | Returns `PLAYING` |:white_check_mark:|
| Test Case 15 | `endGame()` has been called successfully | Returns `FINISHED` |:white_check_mark:|

### Method under test: `getCurrentPlayer()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 16 | Game has not started | Returns `null` |:white_check_mark:|
| Test Case 17 | Game has started with 3 players | Returns the first player |:white_check_mark:|
| Test Case 18 | Game is in `PLAYING` and current player is the first player | Returns the first player |:white_check_mark:|
| Test Case 19 | Game is in `PLAYING` and current player is the last player | Returns the last player |:white_check_mark:|

### Method under test: `advanceTurn()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 20 | Game has not started | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 21 | Game is in `SETUP` | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 22 | Game is in `PLAYING` with 3 players; first player is current | Current player changes to the second player |:white_check_mark:|
| Test Case 23 | Game is in `PLAYING` with 3 players; last player is current | Current player wraps around to the first player |:white_check_mark:|
| Test Case 24 | Game is in `PLAYING` with 3 players; first player is current | Current player changes to the second player |:white_check_mark:|
| Test Case 25 | Game is in `PLAYING` with 4 players; second player is current | Current player changes to the third player |:white_check_mark:|
| Test Case 26 | Game is in `PLAYING` with 4 players; last player is current | Current player wraps around to the first player |:white_check_mark:|
| Test Case 27 | Game is `FINISHED` | `IllegalStateException` is thrown |:white_check_mark:|

### Method under test: `endGame(Player winner)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 28 | `winner` is `null` | `IllegalArgumentException` is thrown |:white_check_mark:|
| Test Case 29 | `winner` is a player belonging to the game, and game is in `PLAYING` | Game phase changes to `FINISHED` and winner is recorded |:white_check_mark:|
| Test Case 30 | `winner` is a player not belonging to the game | `IllegalArgumentException` is thrown |:white_check_mark:|
| Test Case 31 | Game has not started | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 32 | Game is in `SETUP` | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 33 | Game is already `FINISHED` | `IllegalStateException` is thrown |:white_check_mark:|

### Method under test: `getWinner()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 34 | Game has not started | Returns `null` |:white_check_mark:|
| Test Case 35 | Game is in `PLAYING` | Returns `null` |:white_check_mark:|
| Test Case 36 | Game has ended with the first player as winner | Returns the first player |:white_check_mark:|
| Test Case 37 | Game has ended with the last player as winner | Returns the last player |:white_check_mark:|

### Method under test: `completeSetup()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 38 | Game has not been started (`NOT_STARTED`) | `IllegalStateException` is thrown; phase remains `NOT_STARTED` |:white_check_mark:|
| Test Case 39 | Game is in the setup phase (`SETUP`) | Game phase changes to `PLAYING` |:white_check_mark:|
| Test Case 40 | Game is already in the playing phase (`PLAYING`) | `IllegalStateException` is thrown; phase remains `PLAYING` |:white_check_mark:|
| Test Case 41 | Game has finished (`FINISHED`) | `IllegalStateException` is thrown; phase remains `FINISHED` |:white_check_mark:|

### Method under test: setup placement

Covered by `GameTest`. The board is created from a seeded `Random`.

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 42 | `placeSettlement` before `startGame` | `IllegalStateException` |:white_check_mark:|
| Test Case 43 | `placeSettlement(null)` during setup | `IllegalArgumentException` |:white_check_mark:|
| Test Case 44 | `placeRoad` before the settlement | `IllegalStateException` |:white_check_mark:|
| Test Case 45 | Settlement on a corner adjacent to an existing settlement | `IllegalArgumentException`; the next player still has 0 settlements |:white_check_mark:|
| Test Case 46 | Road that does not touch the settlement just placed | `IllegalArgumentException`; that player still has 0 roads |:white_check_mark:|
| Test Case 47 | Three players place the first round, then the first player of the reverse round places a second settlement | First-round placements add no resources and 1 victory point. The next setup player is the last player. The second settlement adds one resource per adjacent non-desert hex |:white_check_mark:|
| Test Case 48 | Setup runs until `isSetupFinished` | Each player has 2 settlements, 2 roads, 0 cities, and 2 victory points |:white_check_mark:|
| Test Case 49 | One settlement is on a numbered hex, then `completeSetup`, then that number is distributed, then 7 is distributed | The owner gains one resource per producing hex on that corner. The roll of 7 adds nothing |:white_check_mark:|
| Test Case 50 | During play, the current player pays for two roads, a connected settlement, and a city upgrade | Roads, settlement, and city are recorded and victory points increase. The hand is empty after the city |:white_check_mark:|
| Test Case 51 | During play, `buildRoad` when the player has no resources | `IllegalStateException`; the road count stays 1 |:white_check_mark:|

### Method under test: legal builds

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 52 | Current player has one settlement and no roads | `legalRoads()` lists exactly the edges touching that settlement |:white_check_mark:|
| Test Case 53 | An edge touching the settlement already has another player's road | `legalRoads()` does not list that edge |:white_check_mark:|
| Test Case 54 | Current player's only road ends next to their own settlement | `legalSettlements()` is empty |:white_check_mark:|
| Test Case 55 | Current player's road ends two steps away from every settlement | `legalSettlements()` lists that road end |:white_check_mark:|
| Test Case 56 | `buildRoad` on an edge not in `legalRoads()` with enough resources | `IllegalArgumentException`; the hand and road count are unchanged |:white_check_mark:|
| Test Case 57 | Current player has a settlement and one road from it | `legalRoads()` does not list that road's edge, and lists the edges touching that road's far end |:white_check_mark:|
| Test Case 58 | A vertex two steps from every settlement already has another player's settlement | `legalSettlements()` does not list that vertex |:white_check_mark:|
| Test Case 59 | `buildSettlement` on a vertex not in `legalSettlements()` with enough resources | `IllegalArgumentException`; the hand and settlement count are unchanged |:white_check_mark:|

### Method under test: `distributeResources(int roll)` resource types

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 60 | The rolled hex is `HILLS` and `A` has a settlement on it | The bank gives 1 `BRICK` to `A` | :white_check_mark: |
| Test Case 61 | The rolled hex is `MOUNTAINS` and `A` has a settlement on it | The bank gives 1 `ORE` to `A` | :white_check_mark: |
| Test Case 62 | The rolled hex is `FIELDS` and `A` has a settlement on it | The bank gives 1 `GRAIN` to `A` | :white_check_mark: |
| Test Case 63 | The rolled hex is `PASTURES` and `A` has a settlement on it | The bank gives 1 `WOOL` to `A` | :white_check_mark: |

### Method under test: `trade(Player giver, ResourceType give, int giveAmount, Player receiver, ResourceType receive, int receiveAmount)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 64 | `A` has 2 `WOOL` and `B` has 1 `BRICK` | `A` has 0 `WOOL` and 1 `BRICK`. `B` has 2 `WOOL` and 0 `BRICK`. The bank is unchanged | :white_check_mark: |
| Test Case 65 | `A` has 1 `WOOL` and offers 2; `B` has 1 `BRICK` | `IllegalStateException`. Both hands stay unchanged | :white_check_mark: |
| Test Case 66 | `A` has 2 `WOOL` and `B` has 0 `BRICK` | `IllegalStateException`. Both hands stay unchanged | :white_check_mark: |
| Test Case 67 | `giveAmount` is 0 | `IllegalArgumentException`. Both hands stay unchanged | :white_check_mark: |
| Test Case 68 | The giver is not a player in this game | `IllegalArgumentException`. Both hands stay unchanged | :white_check_mark: |

### Method under test: `tradeWithBank(Player player, ResourceType offer, ResourceType request)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 69 | `A` has exactly 4 `LUMBER`. The bank has `GRAIN` and 15 `LUMBER` | `A` has 0 `LUMBER` and 1 more `GRAIN`. The bank has 19 `LUMBER` and 1 less `GRAIN` | :white_check_mark: |
| Test Case 70 | `A` has 3 `LUMBER` | `IllegalStateException`. `A`'s hand and the bank stay unchanged | :white_check_mark: |
| Test Case 71 | `A` has 4 `LUMBER` and the bank has 0 `GRAIN` | `IllegalStateException`. `A`'s hand and the bank stay unchanged | :white_check_mark: |
| Test Case 72 | `A` has 4 `LUMBER` and the bank already holds 19 `LUMBER` | `IllegalStateException`. `A`'s hand and the bank stay unchanged | :white_check_mark: |

### Method under test: `distributeResources(int roll)` city production

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 73 | Player owns a city adjacent to a producing forest hex | Player receives 2 lumber; bank loses 2 lumber | :white_check_mark: |
| Test Case 74 | Player owns a city adjacent to a hex whose number does not match the dice roll | Player receives no resources; bank remains unchanged | :white_check_mark: |
| Test Case 75 | Player owns a city adjacent to a producing hex occupied by the robber | Player receives no resources | :white_check_mark: |
| Test Case 76 | Player owns a city and another player owns a settlement adjacent to the same producing hex; bank has sufficient resources | City owner receives 2 resources; settlement owner receives 1 resource; bank loses 3 resources | :white_check_mark: |

### Method under test: `distributeResources(int roll)` insufficient bank resources

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 77 | City and settlement owners require 3 lumber in total; bank has 2 lumber | Neither player receives lumber; bank retains 2 lumber | :white_check_mark: |
| Test Case 78 | Only one player requires 2 lumber; bank has 1 lumber | Player receives 1 lumber; bank has 0 lumber | :white_check_mark: |
| Test Case 79 | Player requires resources; bank has none | Player receives no resources | :white_check_mark: |
| Test Case 80 | Multiple producing hexes require the same resource; bank cannot satisfy total demand from multiple players | No player receives that resource | :white_check_mark: |
| Test Case 81 | Bank has insufficient lumber but sufficient brick for all claims | Lumber is not distributed; brick is distributed normally | :white_check_mark: |

### Method under test: `buildRoad(Edge edge)` resource payment

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 82 | Player has 1 brick and 0 lumber and attempts to build on a legal edge | IllegalStateException; player's resources, bank resources, and road count remain unchanged | :white_check_mark: |

### Method under test: `buildSettlement(Vertex vertex)` resource payment

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 83 | Player has 1 brick, 1 lumber, 1 wool, and 0 grain and attempts to build at a legal vertex | IllegalStateException; player's resources, bank resources, settlement count, and victory points remain unchanged | :white_check_mark: |

### Method under test: `buildCity(Vertex vertex)` resource payment

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 84 | Player owns a settlement and has 3 ore and 1 grain | IllegalStateException; player's resources, bank resources, settlement count, city count, and victory points remain unchanged | :white_check_mark: |

### Method under test: Construction payment bank capacity

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 85 | Player can afford a road, but the bank already holds 19 lumber | IllegalStateException; player's resources, bank resources, and road count remain unchanged | :white_check_mark: |

### Method under test: `buildRoad(Edge edge)` piece limits

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 86 | Player owns 14 roads, has sufficient resources, and selects a legal edge | Player owns 15 roads; 1 brick and 1 lumber are transferred to the bank | :white_check_mark: |
| Test Case 87 | Player owns 15 roads, has sufficient resources, and selects an otherwise legal edge | IllegalStateException; player's roads, resources, and bank resources remain unchanged | :white_check_mark: |

### Method under test: `buildSettlement(Vertex vertex)` piece limits

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 88 | Player owns 4 settlements, has sufficient resources, and selects a legal vertex | Player owns 5 settlements; required resources are transferred to the bank; victory points increase by 1 | :white_check_mark: |
| Test Case 89 | Player owns 5 settlements, has sufficient resources, and selects an otherwise legal vertex | IllegalStateException; player's settlements, resources, bank resources, and victory points remain unchanged | :white_check_mark: |

### Method under test: `buildCity(Vertex vertex)` piece limits

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 90 | Player owns 3 cities and 1 settlement and has sufficient resources to upgrade the settlement | Player owns 4 cities and 0 settlements; required resources are transferred to the bank; victory points increase by 1 | :white_check_mark: |
| Test Case 91 | Player owns 4 cities and 1 settlement and has sufficient resources to upgrade the settlement | IllegalStateException; player's buildings, resources, bank resources, and victory points remain unchanged | :white_check_mark: |

### Method under test: `buildCity(Vertex vertex)` ownership validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 92 | Player attempts to build a city on an empty vertex with sufficient resources | IllegalArgumentException; buildings, resources, bank resources, and victory points remain unchanged | :white_check_mark: |
| Test Case 93 | Player attempts to upgrade another player's settlement | IllegalArgumentException; game state remains unchanged | :white_check_mark: |
| Test Case 94 | Player attempts to upgrade an existing city | IllegalArgumentException; game state remains unchanged | :white_check_mark: |
| Test Case 95 | Player attempts to build a city at a null vertex | IllegalArgumentException; game state remains unchanged | :white_check_mark: |

### Method under test: `legalRoads()` and `buildRoad(Edge edge)` connectivity

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 96 | Unoccupied board edge connects directly to player's city; player has sufficient resources | Road is built and required resources are transferred to bank | :white_check_mark: |
| Test Case 97 | Road extension is blocked by an opponent's settlement | IllegalArgumentException; game state remains unchanged | :white_check_mark: |
| Test Case 98 | Road extension is blocked by an opponent's city | IllegalArgumentException; game state remains unchanged | :white_check_mark: |
| Test Case 99 | One endpoint is blocked by an opponent's building, but the other endpoint provides a valid connection | Road is built successfully | :white_check_mark: |

### Method under test: `buildSettlement(Vertex vertex)` city occupancy and distance rule

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 100 | Player attempts to build a settlement on a vertex occupied by an opponent's city | IllegalArgumentException; buildings, resources, bank resources, and victory points remain unchanged | :white_check_mark: |
| Test Case 101 | Player attempts to build a settlement adjacent to an existing city | IllegalArgumentException; buildings, resources, bank resources, and victory points remain unchanged | :white_check_mark: |

### Method under test: `buildCity(Vertex vertex)` phase validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 102 | Game phase is NOT_STARTED; player owns a settlement and has sufficient resources | IllegalStateException; game state remains unchanged | :white_check_mark: |
| Test Case 103 | Game phase is SETUP; player owns a settlement and has sufficient resources | IllegalStateException; game state remains unchanged | :white_check_mark: |
| Test Case 104 | Game phase is FINISHED; player owns a settlement and has sufficient resources | IllegalStateException; game state remains unchanged | :white_check_mark: |

### Method under test: `buildSettlement(Vertex vertex)` board membership and phase validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 105 | Player attempts to build a settlement on a vertex outside the board that connects to an owned road | IllegalArgumentException; game state remains unchanged | :white_check_mark: |
| Test Case 106 | Player attempts to build a settlement in NOT_STARTED | IllegalStateException; game state remains unchanged | :white_check_mark: |
| Test Case 107 | Player attempts to build a settlement in SETUP | IllegalStateException; game state remains unchanged | :white_check_mark: |
| Test Case 108 | Player attempts to build a settlement in FINISHED | IllegalStateException; game state remains unchanged | :white_check_mark: |

### Method under test: `buildRoad(Edge edge)` phase validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 109 | Player attempts to build a road in NOT_STARTED | IllegalStateException; game state remains unchanged | :white_check_mark: |
| Test Case 110 | Player attempts to build a road in SETUP | IllegalStateException; game state remains unchanged | :white_check_mark: |
| Test Case 111 | Player attempts to build a road in FINISHED | IllegalStateException; game state remains unchanged | :white_check_mark: |