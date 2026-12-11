# BVA Analysis: `Game`

## Design Under Test

```java
public final class Game {
    public Game(List<Player> players)
    public Game(List<Player> players, Random random)
    public void startGame()
    public GamePhase getPhase()
    public Board getBoard()
    public Bank getBank()
    public List<Player> getPlayers()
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
    public int longestRoadLength(Player player)
    public void buildSettlement(Vertex vertex)
    public void buildCity(Vertex vertex)
    public void trade(Player giver, ResourceType give, int giveAmount,
                      Player receiver, ResourceType receive, int receiveAmount)
    public void tradeWithBank(Player player, ResourceType offer, ResourceType request)
    public int getBankTradeRate(Player player, ResourceType resource)
    public List<Hex> robberMovableHexes()
    public void moveRobber(Hex hex)
    public List<Player> robberVictims()
    public ResourceType stealFrom(Player victim)
    public void discardToBank(Player player, ResourceType type)
    public int getTurnNumber()
    public DevelopmentCard buyDevelopmentCard()
    public void advanceTurn()
    public void endGame(Player winner)
    public Player getWinner()
}
```

- `Game(List<Player> players)` initializes a new game with the supplied players. The player list must not be `null` and must contain a valid number of players. A game requires 3–4 players, using the player-count bounds in `GameRules`. Invalid player counts throw `IllegalArgumentException`; a `null` list throws `NullPointerException`.
- `startGame()` starts the game. It can only be called when the game has not started. It transitions the game into `SETUP`, with the first player assigned as the setup player. The first normal turn begins after `completeSetup()`.
- `getPhase()` returns the current game phase. The possible phases are `NOT_STARTED`, `SETUP`, `PLAYING`, and `FINISHED`.
- `getCurrentPlayer()` returns the player whose turn it currently is. Throws `IllegalStateException` in `NOT_STARTED` and `SETUP`. Returns the current player in `PLAYING` and the winner in `FINISHED`.
- `advanceTurn()` advances the current turn to the next player. Turns proceed in player order and wrap around from the last player to the first player. It can only be called while the game is in the `PLAYING` phase.
- `endGame(Player winner)` ends the game and records the winning player. The winner must belong to the game. The game must be in `PLAYING`. An external winner throws `IllegalArgumentException`; a null winner throws `NullPointerException` with the current immutable player-list implementation. The score and current-turn winner restrictions are not yet enforced by `Game.endGame`.
- `getWinner()` returns the winning player after the game ends. Before the game ends, it throws `IllegalStateException`.
- `GamePhase` is an enum representing the lifecycle of the game: `NOT_STARTED`, `SETUP`, `PLAYING`, and `FINISHED`.
- `completeSetup()` transitions from `SETUP` to `PLAYING` only when both setup rounds have finished. It throws `IllegalStateException` in every other state, including incomplete setup. The console completes the required placements first.
- During `SETUP`, `getCurrentPlayer()` throws `IllegalStateException`. `getSetupPlayer()` is the player who places next. Turn order is the order of the player list: the first round walks that list, and the second round walks it in reverse. `GameLoop` shuffles the list before it builds the game.
- `isSetupFinished()` returns `true` only when the phase is `SETUP` and both setup rounds are finished.
- `placeSettlement(Vertex vertex)` requires an unfinished setup round with no pending road. It checks board membership and rejects occupied or adjacent-to-building vertices. It records a free settlement, adds 1 victory point, and requires a road before the next settlement. Only the second settlement grants one resource per adjacent productive hex from the bank; desert grants nothing. Each hex's resource comes from `TerrainType.getResource()`.
- `placeRoad(Edge edge)` requires a pending settlement, a valid board edge touching that settlement, and an unoccupied edge. It records a free road and advances setup to the next player or round. Invalid placement state throws `IllegalStateException`; invalid locations throw `IllegalArgumentException`.
- `legalSetupSettlements()` returns legal settlement vertices only during unfinished setup when no road is pending. `legalSetupRoads()` returns unoccupied edges touching the pending settlement only during unfinished setup when a road is pending. Both return empty lists outside `SETUP` and after both rounds finish.
- `distributeResources(int)` pays 1 resource per settlement and 2 per city adjacent to matching productive hexes, excluding desert and robber-blocked hexes. A roll of 7 pays nothing; robber resolution is not yet integrated. If the bank cannot meet total demand for a resource, no player receives it unless there is only one claimant, who receives the remaining stock. The calculation is delegated to `ResourceProduction`, which also grants second-round starting resources.
- `legalRoads()` lists unoccupied board edges connected to the current player's settlement, city, or existing road endpoint. An opponent's settlement or city blocks extension through that vertex, but another valid endpoint may still permit construction. When no edge qualifies it returns an empty list.
- `legalSettlements()` lists distinct board vertices connected to the current player's roads that are unoccupied and not adjacent to any settlement or city. When no vertex qualifies it returns an empty list.
- `buildRoad`, `buildSettlement`, and `buildCity` require `PLAYING`. They validate placement or settlement ownership and piece limits from `GameRules` (15 roads, 5 settlements, 4 cities), then pay through `GameRules.payCost`. Road costs are 1 brick and 1 lumber; settlement costs are 1 brick, 1 lumber, 1 wool, and 1 grain; city costs are 3 ore and 2 grain. Invalid locations throw `IllegalArgumentException`; invalid phase, insufficient resources, bank capacity, or exhausted pieces throw `IllegalStateException`. A successful settlement adds 1 victory point; a city replaces an owned settlement and adds 1 point; a road adds no immediate point. After a successful road, `buildRoad` asks `GameRules.roadWins` about the current player's longest road. A length of at least `MIN_LONGEST_ROAD` (5) ends the game with that player as winner. This is the only win condition.
- `buyDevelopmentCard()` requires `PLAYING`. It then calls `DevelopmentCardActions.buyDevelopmentCard` for the current player, which pays with `GameRules.payCost` and draws the top card. The card is added to that player. Any other phase throws `IllegalStateException` before the purchase. An empty deck throws `IllegalStateException` with `Error: No development cards left` (`Bank.NO_DEVELOPMENT_CARDS_MESSAGE`), and the hand is unchanged. A short hand throws `IllegalStateException` with `Error: Hand cannot afford DEVELOPMENT_CARD`, and nothing changes. If the bank cannot hold the payment, the purchase throws `IllegalStateException` with `Error: Bank cannot receive payment` before any cards move.
- Callers never pass `null` to `placeSettlement`, `placeRoad`, `buildRoad`, `buildSettlement`, or `buildCity`, so these methods have no null checks (Clean Code ch. 7). A location that is not on the board still throws `IllegalArgumentException`.
- `longestRoadLength(Player player)` returns the number of road segments in the player's longest continuous road. A segment is counted at most once, so branches do not add up and a closed loop counts every segment once. An opponent's settlement or city on a vertex breaks the road: the road may end there but does not continue through it. The player's own buildings do not break a road. A player with no roads has length 0. A player who is not in this game throws `IllegalArgumentException`. The path search is delegated to `RoadNetwork` (see `RoadNetwork.md`).
- `trade` exchanges resources between two players in this game. `giver` gives `giveAmount` of `give` and receives `receiveAmount` of `receive`. `receiver` does the opposite. The bank is unchanged. The intended rule requires both amounts to be positive and both players to belong to the game. Currently, only giver membership and positive `giveAmount` are explicitly validated, along with both players' ability to pay. A short hand throws `IllegalStateException` before transfer. Receiver membership, positive `receiveAmount`, distinct parties, current-player/phase restrictions, and mutual consent remain incomplete; invalid receive amounts can cause partial transfers.
- `tradeWithBank` exchanges resources using the best applicable
  exchange rate. Players without an applicable harbor use the
  standard 4:1 rate. Players with access to a general harbor
  use a 3:1 rate, and players with access to a matching
  resource-specific harbor use a 2:1 rate. The player's
  resources and the bank's supply and capacity are validated
  before any resources are transferred.
- Domestic and bank trades may only be initiated by the current
  player during the PLAYING phase.
- `getBankTradeRate(Player player, ResourceType resource)` returns the
  bank rate for offering `resource`: 4, 3 with a general harbor, or 2
  with a matching harbor. It delegates to `HarborTradeRates.getRate`
  with this game's harbors, so the console does not reach into the board.
- `Game` builds and owns one `Robber` from its board, bank, and `Random`.
  `robberMovableHexes()`, `moveRobber(Hex)`, `robberVictims()`,
  `stealFrom(Player)`, and `discardToBank(Player, ResourceType)` delegate
  to it; `robberVictims()` and `stealFrom(Player)` use the current player
  as the thief. Robber rules are tested in `Robber.md`; these cases only
  check the delegation.
- Invalid lifecycle operations throw `IllegalStateException`. Exception types for invalid player arguments depend on the specific method and input; see the test cases.

## Step 1-3: Analysis

### Method: `Game(List<Player> players)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `players` | Pointer | `null`, non-null |
| Input | number of players | Interval [3, 4] | 1, 2, 3, 4, 5 |
| Output | a new `Game` object, or an exception | Cases | object created, `NullPointerException`, `IllegalArgumentException` |

### Method: `startGame()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Output | updated game phase, or an exception | Cases | transitions to `SETUP`, `IllegalStateException` |
| Output | current player / setup player | Cases | `getCurrentPlayer()` throws `IllegalStateException` during setup; first setup player initialized |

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
| Output | current player, or an exception | Cases | valid player, `IllegalStateException` |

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
| Output | updated game phase, or an exception | Cases | transitions to `FINISHED`, `NullPointerException`, `IllegalArgumentException`, `IllegalStateException` |
| Output | winner | Pointer | valid winner recorded |

### Method: `getWinner()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Output | winner, or an exception | Cases | valid winning player, `IllegalStateException` |

### Method: `completeSetup()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Input | completed setup rounds | Interval | 0, 1, 2 |
| Input | required placements remaining | Boolean | true, false |
| Output | updated game phase or exception | Cases | `PLAYING` only after both rounds; `IllegalStateException` and unchanged phase otherwise |

### Method: `placeSettlement(Vertex vertex)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Input | setup completion | Boolean | incomplete, complete |
| Input | pending road | Boolean | false, true |
| Input | vertex | Cases | outside board, unoccupied, occupied, adjacent to building |
| Input | setup round | Cases | first, second |
| Output | placement and resources or exception | Cases | settlement and 1 victory point; second-round starting resources; `IllegalStateException`, `IllegalArgumentException` |

### Method: `placeRoad(Edge edge)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | pending settlement | Boolean | false, true |
| Input | edge | Cases | outside board, on board |
| Input | touches pending settlement | Boolean | false, true |
| Input | edge occupied | Boolean | false, true |
| Output | placement or exception | Cases | road recorded and setup advances; `IllegalStateException`, `IllegalArgumentException` |

### Method: `legalSetupSettlements()` and `legalSetupRoads()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Input | setup completion | Boolean | incomplete, complete |
| Input | pending road | Boolean | false, true |
| Input | qualifying board locations | Collection | none, one, multiple |
| Output | legal setup placements | Collection | empty list, one or more legal vertices or edges |

### Method: `legalRoads()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current player's pieces | Collection | settlements, cities, existing roads |
| Input | opponent building at road endpoint | Cases | none, settlement, city, other endpoint remains valid |
| Input | edges already taken | Collection | none, own road, another player's road |
| Output | legal edges | Collection | empty, one or more edges |

### Method: `legalSettlements()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | road end distance from any building | Interval | 0 (occupied), 1 (too close), 2 (allowed if otherwise legal) |
| Input | board membership | Boolean | on board, off board |
| Input | vertex already taken | Cases | free, settlement, city |
| Output | legal vertices | Collection | empty, one or more vertices |

### Method: `buildRoad(Edge edge)` / `buildSettlement(Vertex vertex)` / `buildCity(Vertex vertex)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Input | `edge` / `vertex` | Cases | legal road or settlement location, owned settlement for city upgrade, invalid location |
| Input | roads owned | Interval [0, 15] | 14, 15 |
| Input | settlements owned | Interval [0, 5] | 4, 5 |
| Input | cities owned | Interval [0, 4] | 3, 4 |
| Input | player's resources | Cases | exact cost, one required resource short |
| Input | bank capacity for required payment | Cases | sufficient capacity, insufficient capacity |
| Output | piece built, or an exception | Cases | built and paid; `IllegalArgumentException` or `IllegalStateException` with no state change on validation failure |

### Method: `longestRoadLength(Player player)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `player` | Cases | player in this game, player not in this game |
| Input | roads owned | Interval [0, 15] | 0, 1, 2 |
| Input | road shape | Cases | single chain, two separate chains, branch, closed loop, loop with a tail |
| Input | vertex inside a chain | Cases | empty, own building, opponent settlement, opponent city |
| Output | longest continuous length, or an exception | Interval [0, 15] / Cases | 0, 1, 2, 4, 5, `IllegalArgumentException` |

### Method: `buildRoad(Edge edge)` Longest Road win

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | longest road after the build | Interval [0, 15] | 4, 5 |
| Input | total roads vs. longest road | Cases | all roads continuous, roads split into separate chains, chain split by an opponent's building |
| Output | game phase and winner | Cases | `PLAYING` with no winner, `FINISHED` with the current player as winner |

### Method: `trade(Player giver, ResourceType give, int giveAmount, Player receiver, ResourceType receive, int receiveAmount)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `giveAmount`, `receiveAmount` | Interval [1, hand size] | 0, 1, exact hand size, hand size + 1 |
| Input | each player's hand | Cases | can afford, one short |
| Input | players | Pointer | both in the game, one outside the game |
| Output | both hands, or an exception | Cases | amounts swapped; `IllegalStateException` with both hands unchanged; `IllegalArgumentException` |
| Input | Game phase | Enum | NOT_STARTED, SETUP, PLAYING, FINISHED |
| Input | Initiating player | Cases | Current player, non-current player |

### Method: `tradeWithBank(Player player, ResourceType offer, ResourceType request)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | offered cards | Interval; the rate is 4 | 3, 4, 5 |
| Input | bank stock of `request` | Interval [0, 19] | 0, 1 |
| Input | bank stock of `offer` | Interval; room for 4 more, up to 19 | 15, 16 |
| Output | player hand and bank, or an exception | Cases | 4 given and 1 received; `IllegalStateException` with both unchanged |
| Input | Game phase | Enum | NOT_STARTED, SETUP, PLAYING, FINISHED |
| Input | Initiating player | Cases | Current player, non-current player |
| Input | Applicable exchange rate | Discrete | 2, 3, 4 |
| Input | Number of offered cards | Interval | rate - 1, rate, rate + 1 |
| Input | Bank stock of offered resource | Interval | 19 - rate, 20 - rate |

### Method: `getBankTradeRate(Player player, ResourceType resource)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | harbor the player can use | Cases | none, general harbor, harbor matching `resource` |
| Output | trade rate | Discrete | 4, 3, 2 |

### Method: robber delegation (`robberMovableHexes`, `moveRobber`, `robberVictims`, `stealFrom`, `discardToBank`)

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | robber hex | Cases | desert (new game), another board hex |
| Input | opponent on the robber hex | Cases | settlement with 1 card |
| Input | cards of the type to discard | Integer | 1 |
| Output | hexes, victims, stolen card, or changed hands and bank | Cases | same result as the matching `Robber` method |

### Method: `distributeResources(int roll)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | terrain of the rolled hex | Enum | `FORESTS`, `HILLS`, `MOUNTAINS`, `FIELDS`, `PASTURES`, desert |
| Input | dice result / hex | Cases | matching roll, nonmatching roll, 7, robber-blocked hex |
| Input | adjacent building | Cases | none, settlement, city |
| Input | bank stock relative to demand | Cases | 0, insufficient for one claimant, insufficient for multiple claimants, sufficient |
| Output | resource paid to the owner | Cases | `FORESTS` -> `LUMBER`, `HILLS` -> `BRICK`, `MOUNTAINS` -> `ORE`, `FIELDS` -> `GRAIN`, `PASTURES` -> `WOOL` |

### Method: `getTurnNumber()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `advanceTurn()` calls in `PLAYING` | Integer | 0, 1, number of players |
| Output | turn number | Integer | 0, 1, 3 |

### Method: `buyDevelopmentCard()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | game phase | Enum | `NOT_STARTED`, `SETUP`, `PLAYING`, `FINISHED` |
| Input | current player's ore | Integer | 0, 1 |
| Input | cards left in the deck | Interval [0, 25] | 0, 25 |
| Input | bank stock of a cost resource | Interval [0, 19] | 18, 19 |
| Input | turn number | Integer | 0, 2 |
| Output | bought card, or an exception | Cases | card owned by the current player; `IllegalStateException` (`Error: No development cards left`, `Error: Hand cannot afford DEVELOPMENT_CARD`, or `Error: Bank cannot receive payment`) with nothing changed |

## Step 4: Test Cases

### Method under test: `Game(List<Player> players)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | `players` is `null` | `NullPointerException` is thrown | :white_check_mark: |
| Test Case 2 | Player list contains 1 player | `IllegalArgumentException` is thrown |:white_check_mark:|
| Test Case 3 | Player list contains 2 players | `IllegalArgumentException` is thrown | :white_check_mark: |
| Test Case 4 | Player list contains 3 players | A `Game` object is created successfully |:white_check_mark:|
| Test Case 5 | Player list contains 4 players | A `Game` object is created successfully |:white_check_mark:|
| Test Case 6 | Player list contains 5 players | `IllegalArgumentException` is thrown |:white_check_mark:|

### Method under test: `startGame()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 7 | Game has been constructed but not started | Game phase changes to `SETUP` |:white_check_mark:|
| Test Case 8 | Game has been constructed with 3 players; game starts and setup is completed | First player is assigned as the current player | :white_check_mark: |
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
| Test Case 16 | Game has not started | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 17 | Game has started with 3 players and setup is complete | Returns the first player | :white_check_mark: |
| Test Case 18 | Game is in `PLAYING` and current player is the first player | Returns the first player |:white_check_mark:|
| Test Case 19 | Game is in `PLAYING` and current player is the last player | Returns the last player |:white_check_mark:|
| Test Case 151 | Game is in `SETUP` | `IllegalStateException` is thrown |:white_check_mark:|

### Method under test: `advanceTurn()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 20 | Game has not started | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 21 | Game is in `SETUP` | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 22 | Game is in `PLAYING` with 3 players; second player is current | Current player changes to the third player | :white_check_mark: |
| Test Case 23 | Game is in `PLAYING` with 3 players; last player is current | Current player wraps around to the first player | :white_check_mark: |
| Test Case 24 | Game is in `PLAYING` with 3 players; first player is current | Current player changes to the second player |:white_check_mark:|
| Test Case 25 | Game is in `PLAYING` with 4 players; second player is current | Current player changes to the third player |:white_check_mark:|
| Test Case 26 | Game is in `PLAYING` with 4 players; last player is current | Current player wraps around to the first player |:white_check_mark:|
| Test Case 27 | Game is `FINISHED` | `IllegalStateException` is thrown |:white_check_mark:|

### Method under test: `endGame(Player winner)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 28 | `winner` is `null` | `NullPointerException` is thrown | :white_check_mark: |
| Test Case 29 | `winner` is a player belonging to the game, and game is in `PLAYING` | Game phase changes to `FINISHED` and winner is recorded |:white_check_mark:|
| Test Case 30 | `winner` is a player not belonging to the game | `IllegalArgumentException` is thrown |:white_check_mark:|
| Test Case 31 | Game has not started | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 32 | Game is in `SETUP` | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 33 | Game is already `FINISHED` | `IllegalStateException` is thrown |:white_check_mark:|

### Method under test: `getWinner()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 34 | Game has not started | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 35 | Game is in `PLAYING` | `IllegalStateException` is thrown |:white_check_mark:|
| Test Case 36 | Game has ended with the first player as winner | Returns the first player |:white_check_mark:|
| Test Case 37 | Game has ended with the last player as winner | Returns the last player |:white_check_mark:|

### Method under test: `completeSetup()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 38 | Game has not been started (`NOT_STARTED`) | `IllegalStateException` is thrown; phase remains `NOT_STARTED` |:white_check_mark:|
| Test Case 39 | Game is in SETUP and both setup rounds have been completed | Game phase changes to PLAYING | :white_check_mark: |
| Test Case 40 | Game is already in the playing phase (`PLAYING`) | `IllegalStateException` is thrown; phase remains `PLAYING` |:white_check_mark:|
| Test Case 41 | Game has finished (`FINISHED`) | `IllegalStateException` is thrown; phase remains `FINISHED` |:white_check_mark:|

### Method under test: setup placement

Covered by `GameTest` and `GameSetupTest`; fixtures use seeded boards or mocked boards depending on the test. Tests unrelated to setup may initialize the playing phase using the test-only `GameTestFixtures.completeSetupForTest()` helper. That helper calls package-private `Game.skipSetupPlacements()`, which records the remaining setup turns without placing pieces, and then calls `completeSetup()`.

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 42 | `placeSettlement` before `startGame` | `IllegalStateException` |:white_check_mark:|
| Test Case 43 | Removed: callers never pass `null` | — | — |
| Test Case 44 | `placeRoad` before the settlement | `IllegalStateException` |:white_check_mark:|
| Test Case 45 | Settlement on a corner adjacent to an existing settlement | `IllegalArgumentException`; the next player still has 0 settlements |:white_check_mark:|
| Test Case 46 | Road that does not touch the settlement just placed | `IllegalArgumentException`; that player still has 0 roads |:white_check_mark:|
| Test Case 47 | Three players place the first round, then the first player of the reverse round places a second settlement | First-round placements add no resources and 1 victory point. The next setup player is the last player. The second settlement adds one resource per adjacent non-desert hex |:white_check_mark:|
| Test Case 48 | Setup runs until `isSetupFinished` | Each player has 2 settlements, 2 roads, 0 cities, and 2 victory points |:white_check_mark:|
| Test Case 49 | One settlement is on a numbered hex, then the test fixture initializes `PLAYING`; that number is distributed, then 7 is distributed | The owner gains one resource per producing hex on that corner. The roll of 7 adds nothing |:white_check_mark:|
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
| Test Case 68 | Game contains 3 valid players; the giver is not a member of the game | `IllegalArgumentException`. Both hands stay unchanged | :white_check_mark: |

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
| Test Case 95 | Removed: callers never pass `null` | — | — |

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

The following board membership and phase-validation cases (TC102–111) are in `GameConstructionPhaseTest.java`.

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

The following setup validation and integration cases (TC112–121), along with TC39, are implemented in `GameSetupTest.java`.

### Method under test: `placeSettlement(Vertex vertex)` setup sequencing

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 112 | Player attempts to place another settlement before placing the required road | IllegalStateException; settlement count, road count, victory points, resources, and current setup player remain unchanged | :white_check_mark: |

### Method under test: `placeRoad(Edge edge)` board membership

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 113 | Player attempts to place a setup road on an edge outside the board that touches the newly placed settlement | IllegalArgumentException; game state remains unchanged | :white_check_mark: |

### Method under test: `placeRoad(Edge edge)` occupancy validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 114 | Player attempts to place a setup road on a board edge that touches the newly placed settlement but is already occupied by another player's road | IllegalArgumentException; game state remains unchanged | :white_check_mark: |

### Method under test: `placeSettlement(Vertex vertex)` setup completion validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 115 | Both setup rounds are finished; player attempts to place another settlement on an otherwise legal vertex | IllegalStateException; settlement counts, road counts, victory points, and game phase remain unchanged | :white_check_mark: |

### Method under test: `completeSetup()` placement completion validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 116 | Game is in SETUP but not all required settlements and roads have been placed | IllegalStateException; game phase remains SETUP | :white_check_mark: |

### Method under test: `placeRoad(Edge edge)` phase validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 117 | Player attempts to place a setup road in NOT_STARTED, PLAYING, or FINISHED | IllegalStateException; game phase and player state remain unchanged | :white_check_mark: |

### Method under test: `legalSetupRoads()` occupancy filtering

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 118 | Two board edges touch the newly placed settlement; one edge is occupied by another player's road | Returns only the unoccupied edge | :white_check_mark: |

### Method under test: `legalSetupSettlements()` placement sequencing

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 119 | Current setup player has placed a settlement but has not placed the required road; another unoccupied vertex exists | Returns an empty list | :white_check_mark: |

### Method under test: `legalSetupSettlements()` and `legalSetupRoads()` completion validation

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 120 | Both setup rounds are finished while in `SETUP`, then the game transitions to `PLAYING` | Both legal setup placement methods return empty lists in both states | :white_check_mark: |

Additional phase coverage: the implementation also returns empty lists in `NOT_STARTED` and `FINISHED`; TC120 does not directly assert these two states.

### Method under test: Complete setup integration

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 121 | Four players complete both setup rounds using legal placements | Each player owns 2 settlements, 2 roads, 0 cities, and 2 victory points; starting resources are distributed correctly; game transitions to PLAYING with the first player as current player | :white_check_mark: |

### Trading Restrictions

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 130 | Domestic trade attempted during NOT_STARTED, SETUP, or FINISHED | IllegalStateException; hands remain unchanged | :white_check_mark: |
| Test Case 131 | Domestic trade initiated by a non-current player during PLAYING | Trade rejected; hands remain unchanged | :white_check_mark: |
| Test Case 132 | Bank trade attempted during NOT_STARTED, SETUP, or FINISHED | IllegalStateException; hand and bank remain unchanged | :white_check_mark: |
| Test Case 133 | Bank trade initiated by a non-current player during PLAYING | Trade rejected; hand and bank remain unchanged | :white_check_mark: |

### Method under test: `tradeWithBank(Player player, ResourceType offer, ResourceType request)` harbor trading

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 134| Current player owns a general harbor and has 3 offered resources | Exchanges 3 resources for 1 requested resource | :white_check_mark: |
| Test Case 135 | Current player owns a matching resource-specific harbor and has 2 offered resources | Exchanges 2 resources for 1 requested resource | :white_check_mark: |
| Test Case 136 | Current player has no accessible harbors and has 3 offered resources | IllegalStateException; balances remain unchanged | :white_check_mark: |
### Method under test: `getTurnNumber()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 122 | Game has just entered `PLAYING` | 0 | :white_check_mark: |
| Test Case 123 | `advanceTurn()` called once | 1 | :white_check_mark: |
| Test Case 124 | Three players; `advanceTurn()` called 3 times, so the first player is current again | 3 | :white_check_mark: |

### Method under test: `buyDevelopmentCard()`

The bank's `Random` keeps the deck in its built order, so the top card is `MONOPOLY`. Cards a player holds were taken from the bank first. A bank that already holds 19 of a cost resource is `DevelopmentCardActions` Test Case 38.

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 125 | `PLAYING`, turn 0. `A` has 1 ore, 1 grain, and 1 wool | Returns a `MONOPOLY` card that `A` now owns. `A` has 0 ore, grain, and wool. The bank has 19 of each. The deck has 24 cards | :white_check_mark: |
| Test Case 126 | `A` has 1 grain and 1 wool but no ore | `IllegalStateException` with `Error: Hand cannot afford DEVELOPMENT_CARD`. `A`'s hand, the bank, and the deck are unchanged. `A` has no cards | :white_check_mark: |
| Test Case 127 | All 25 cards were drawn. `A` has 1 ore, 1 grain, and 1 wool | `IllegalStateException` with `Error: No development cards left`. `A` keeps 1 ore, grain, and wool. `A` has no cards | :white_check_mark: |
| Test Case 128 | `advanceTurn()` called twice, so `C` buys on turn 2 | `C` owns the card. It cannot be played on turn 2 and can be played on turn 3 | :white_check_mark: |
| Test Case 129 | A player with 1 ore, grain, and wool buys in `SETUP` | `IllegalStateException`. The hand and the deck are unchanged | :white_check_mark: |
| Test Case 152 | Game is `FINISHED` with `A` as winner. `A` has 1 ore, grain, and wool | `IllegalStateException`. The hand and the deck are unchanged | :white_check_mark: |

### Method under test: `longestRoadLength(Player player)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 137 | `A` has no roads | 0 | :white_check_mark: |
| Test Case 138 | `A` has 1 road | 1 | :white_check_mark: |
| Test Case 139 | `A` has 2 roads sharing a vertex | 2 | :white_check_mark: |
| Test Case 140 | `A` has 2 roads that share no vertex | 1 | :white_check_mark: |
| Test Case 141 | `A` has 4 roads in one chain | 4 | :white_check_mark: |
| Test Case 142 | `A` has 5 roads in one chain | 5 | :white_check_mark: |
| Test Case 143 | `A` has a chain of 3 roads plus 1 road branching from the second vertex | 3 | :white_check_mark: |
| Test Case 144 | `A` has 6 roads forming a closed loop around one hex | 6 | :white_check_mark: |
| Test Case 145 | `A` has the 6-road loop plus 1 road leaving the loop | 7 | :white_check_mark: |
| Test Case 146 | `A` has 4 roads in one chain and a settlement on the middle vertex | 4 | :white_check_mark: |
| Test Case 147 | Player is not in this game | `IllegalArgumentException` | :white_check_mark: |
| Test Case 153 | `A` has 4 roads in one chain and `B` has a settlement on the middle vertex | 2 | :white_check_mark: |
| Test Case 154 | `A` has 4 roads in one chain and `B` has a city on the middle vertex | 2 | :white_check_mark: |

### Method under test: `buildRoad(Edge edge)` Longest Road win

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 148 | `PLAYING`; `A` has 4 roads in one chain and 1 brick, 1 lumber; builds a legal road extending the chain | Phase is `FINISHED`; winner is `A`; `A` has 5 roads and 0 brick, 0 lumber | :white_check_mark: |
| Test Case 149 | `PLAYING`; `A` has 3 roads in one chain; builds a legal road extending the chain | Phase stays `PLAYING`; `getWinner()` throws `IllegalStateException`; `A` has 4 roads | :white_check_mark: |
| Test Case 150 | `PLAYING`; `A` has two chains of 2 roads; builds a legal road that extends only one of them | `A` has 5 roads but longest is 3; phase stays `PLAYING`; `getWinner()` throws `IllegalStateException` | :white_check_mark: |
| Test Case 155 | `PLAYING`; `A` has 4 roads in one chain and `B` has a settlement on the vertex after the second road; `A` builds a legal road extending the chain | `A` has 5 roads but longest is 3; phase stays `PLAYING`; `getWinner()` throws `IllegalStateException` | :white_check_mark: |

### Method under test: `getBankTradeRate(Player player, ResourceType resource)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 156 | `PLAYING`; `A` has no building on a harbor; resource is `LUMBER` | 4 | :white_check_mark: |
| Test Case 157 | `PLAYING`; `A` has a settlement on a general harbor; resource is `LUMBER` | 3 | :white_check_mark: |
| Test Case 158 | `PLAYING`; `A` has a settlement on a `LUMBER` harbor; resource is `LUMBER` | 2 | :white_check_mark: |

### Method under test: robber delegation

Players are `A` (current), `B`, `C`, in `PLAYING`.

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 159 | New game; robber on the desert | `robberMovableHexes()` returns the 18 other hexes in board order | :white_check_mark: |
| Test Case 160 | Robber on the desert; `moveRobber(X)` for another board hex `X` | `X` has the robber; the desert does not | :white_check_mark: |
| Test Case 161 | Robber moved to `X`; `B` has a settlement on `X` and 1 wool | `robberVictims()` returns `[B]` | :white_check_mark: |
| Test Case 162 | Robber moved to `X`; `B` has a settlement on `X` and 1 wool; `stealFrom(B)` | Returns `WOOL`; `A` has 1 wool; `B` has 0 cards | :white_check_mark: |
| Test Case 163 | `A` has 1 lumber taken from the bank (bank has 18); `discardToBank(A, LUMBER)` | `A` has 0 lumber; bank has 19 lumber | :white_check_mark: |
