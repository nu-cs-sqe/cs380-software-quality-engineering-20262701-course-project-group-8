# BVA Analysis: `GameLoop`

## Design Under Test

```java
package ui;

public final class GameLoop {
    public GameLoop(Scanner in, PrintStream out, LanguageSelector selector,
                    Messages defaultMessages, Dice dice, GameRules rules, Random random)
    public Messages chooseLanguage()
    public List<Player> readPlayers(Messages messages)
    public boolean playTurn(Game game, Messages messages)
    public void run()
    public void runSetup(Game game, Messages messages)
    private void chooseSetupSettlement(Game game, Messages messages)
    private void chooseSetupRoad(Game game, Messages messages)
    private boolean handleBuild(Game game, Messages messages, String choice)
    private void chooseBuildRoad(Game game, Messages messages)
    private void chooseBuildSettlement(Game game, Messages messages)
    private void chooseBuildCity(Game game, Messages messages)
    private void tryBuild(Messages messages, Player player, Runnable build)
    private boolean handleTrade(Game game, Messages messages, String choice)
    private void choosePlayerTrade(Game game, Messages messages)
    private void chooseBankTrade(Game game, Messages messages)
    private void tryTrade(Messages messages, Player player, Runnable trade)
    private Player readOtherPlayer(Game game, Messages messages)
    private ResourceType readResource(Messages messages)
    private ResourceType readListedResource(Messages messages)
    private int readPositiveAmount(Messages messages)
    private void resolveRobber(Game game, Messages messages)
    private void discardExtraCards(Game game, Messages messages)
    private void discardOneCard(Game game, Messages messages, Player player)
    private void chooseRobberHex(Game game, Messages messages)
    private void stealFromNeighbor(Game game, Messages messages)
    private void chooseBuyDevelopmentCard(Game game, Messages messages)
    private void printVertices(Game game, Messages messages, List<Vertex> sites)
    private void printEdges(Game game, Messages messages, List<Edge> sites)
    private String describeVertex(Game game, Messages messages, Vertex vertex)
    private String describeEdge(Game game, Messages messages, Edge edge)
    private void printStatus(Messages messages, Player player)
    private int readListedChoice(Messages messages, int optionCount)
}
```

`GameLoop` holds the console flow of the game. `Main` only creates the objects and calls `run()`.
Input and output are passed in, so tests drive it with a `Scanner` over a fixed string and read a `ByteArrayOutputStream`.

Test setup:
- `selector` is created from `languages_two.properties` with test bundles `loop_en` / `loop_ja` in `src/test/resources/i18n/`
- `defaultMessages` is the `loop_en` bundle
- `dice` uses a stub `Random` so `roll()` always returns 8, except where a case supplies a roll of 7
- `random` is a stub whose `nextInt(n)` returns `n - 1`, so shuffling keeps the entered order
- Players are named `A`, `B`, `C`, `D`

Rules:
- `chooseLanguage()` prints the prompt and the numbered language names, reads a line and calls `selector.select()`. On `IllegalArgumentException` it prints `language.invalid` and asks again.
- `readPlayers()` asks for a count in [`GameRules.MIN_PLAYERS`, `GameRules.MAX_PLAYERS`] = [3, 4]. Invalid count -> print `players.countInvalid`, ask again. Then asks each name; names are trimmed; empty name -> print `players.nameEmpty`, ask again. Colors are given in `PlayerColor` order.
- `playTurn()` prints whose turn it is and rolls the dice. A total other than 7 calls `distributeResources`. A total of 7 pays nothing and calls `resolveRobber()` before the menu. The hand is printed, then the turn menu is shown.
  - `1` (end turn): `advanceTurn()` and return `true`. Victory points do not end the game.
  - `2` (quit): print `game.goodbye`, return `false`.
  - `3` / `4` / `5`: build a road, settlement, or city from the legal list. An empty list or an unaffordable build prints `turn.cannot` and stays on the menu. If a road build makes `Game` finish, print `game.longestRoadWinner` with the winner's name and road length, and return `false`.
  - `6`: trade with another player in this game. The current player gives some of one resource and receives some of another. `Game.trade` moves those cards. The bank is unchanged. A short hand prints `turn.cannot` and stays on the menu.
  - `7`: trade 4 of one resource to the bank for 1 of another. `Game.tradeWithBank` moves those cards. A hand of fewer than 4, a bank with none of the requested resource, or a bank that already holds 19 of the offered resource prints `turn.cannot` and stays on the menu.
  - `8`: buy a development card through `chooseBuyDevelopmentCard()`.
  - Anything else -> print `turn.invalid`, show the menu again.
- `run()` = `chooseLanguage` -> `readPlayers` -> shuffle that list with `random` -> `new Game` -> `startGame` -> `runSetup` -> `completeSetup` -> call `playTurn` until it returns `false`.
- `runSetup()` repeats until `isSetupFinished()`. Each pass calls `chooseSetupSettlement()` and then `chooseSetupRoad()`, because every setup turn places one settlement followed by one road. Each player places 2 settlements and 2 roads: the first round follows the shuffled list, and the second round walks it in reverse.
- `chooseSetupSettlement()` prints `setup.settlement` and one `setup.option` per `legalSetupSettlements()` entry, reads a listed choice, places that settlement, then prints `turn.status`.
- `chooseSetupRoad()` does the same for `legalSetupRoads()` with `setup.road`, then places that road.
- `readListedChoice()` accepts an integer in [`1`, `optionCount`]. `0`, a number past the list, and a non-numeric line print `setup.invalid` and ask again. A non-numeric line parses as `-1`.
- `handleBuild()` returns `true` for `3`, `4`, and `5` and dispatches to the matching `chooseBuild*` method. Any other choice returns `false`.
- `handleTrade()` returns `true` for `6` and `7`. `6` calls `choosePlayerTrade()`. `7` calls `chooseBankTrade()`. Any other choice returns `false`. `playTurn()` prints `turn.invalid` only when `handleBuild()` and `handleTrade()` both return `false`. `turn.menu` lists both trades after the three builds.
- `choosePlayerTrade()` lists the other players in list order, then asks for the resource to give, a positive amount, the resource to receive, and a positive amount. Resources are listed in `ResourceType` order: `1` `BRICK`, `2` `LUMBER`, `3` `ORE`, `4` `GRAIN`, `5` `WOOL`. It calls `game.trade(current, give, giveAmount, receiver, receive, receiveAmount)` through `tryTrade()`.
- `chooseBankTrade()` asks for the offered resource and the requested resource, using that same list. The rate is fixed at 4 for 1, so it does not ask for an amount. It calls `game.tradeWithBank(current, offer, request)` through `tryTrade()`.
- `readOtherPlayer()` and `readResource()` use `readListedChoice()`. `readPositiveAmount()` accepts an integer of at least 1. `0`, a negative number, and a non-numeric line print `setup.invalid` and ask again.
- `tryTrade()` runs the trade. On success it prints `turn.traded` and `turn.status`. `IllegalArgumentException` or `IllegalStateException` prints `turn.cannot` and leaves both hands and the bank unchanged.
- `resolveRobber()` runs only after a roll of 7, and it runs before the turn menu. It discards, moves the robber, then steals. `GameLoop` only prints and reads input; every change to hands, the bank and the robber goes through the `Game` robber methods, which delegate to the `Robber` the game owns (see `Game.md` and `Robber.md`).
- `discardExtraCards()` walks the players in list order. `GameRules.getDiscardCount` is 0 for a hand of `DISCARD_THRESHOLD` (7) or fewer, and that player is not prompted. A larger hand discards half its cards, rounded down, one card at a time through `discardOneCard()`.
- `discardOneCard()` uses `readResource()`. A resource the player does not hold prints `setup.invalid` and does not count. An accepted card leaves the player and returns to the bank.
- `chooseRobberHex()` lists every board hex except the hex that currently holds the robber. Each option is the localized terrain name, its number, and ` @(q,r)` with the hex coordinate, numbered from 1. The desert has no number. `readListedChoice()` selects one, and `Game.moveRobber` moves the robber there. The previous hex no longer has it.
- `stealFromNeighbor()` lists the other players who have a settlement or city on the new robber hex and at least one card, in player-list order. An empty list skips the prompt. Otherwise `readListedChoice()` selects one victim. The game's `Random` picks one of that player's cards the same way `ResourceHand.removeRandom` does: `nextInt(hand size)` indexes `ResourceType` order. The test random returns `n - 1`, so the stolen card is the last resource type the victim holds. That card moves to the current player.
- `chooseBuildRoad()`, `chooseBuildSettlement()`, and `chooseBuildCity()` use `legalRoads()`, `legalSettlements()`, and the current player's `getSettlementLocations()` (any own settlement can become a city). An empty list prints `turn.cannot` and does not read a spot. Otherwise they print the same prompts and options as setup, read a listed choice, and call `tryBuild()`.
- `chooseBuyDevelopmentCard()` calls `game.buyDevelopmentCard()`. On success it prints `turn.boughtCard` without revealing the card type, then `turn.status`. `IllegalStateException` prints `turn.cannot`. `turn.menu` lists the purchase as option 8.
- `tryBuild()` runs the build. On success it prints `turn.built` and `turn.status`. `IllegalArgumentException` or `IllegalStateException` prints `turn.cannot` and leaves the pieces unchanged.
- `printVertices()` and `printEdges()` number each site from 1. `describeVertex()` joins each adjacent hex as `Terrain number`, separated by `, `, then adds ` @` and the three cell coordinates of the vertex, such as `@(-2,0)(-1,-1)(-1,0)`. The terrain name comes from the `terrain.<TYPE>` message key, and the desert has no number. Two corners that touch the same hexes still differ by their cells. `describeEdge()` joins the two endpoint hex lists with ` | `, then adds ` @` and the two cells on either side of the edge.
- `readListedResource()` lists the resources in `ResourceType` order, each named by its `resource.<TYPE>` message key.
- Harbor text names a 2:1 harbor's resource by the same `resource.<TYPE>` key.
- `printStatus()` prints `turn.status` with the player name, victory points, and the counts of brick, lumber, ore, grain, and wool.
- Settlement options display applicable harbor information.
- Bank trading displays the applicable exchange rate after the
  player selects the offered resource.
- Domestic trading presents the trade offer to the receiving
  player and requires explicit acceptance before executing
  the transaction.
- Rejected trades leave both players' resource balances unchanged.
- Invalid consent inputs prompt the receiving player to enter
  another selection.

## Step 1-3: Analysis

### Method: `chooseLanguage()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | lines read | Cases | valid first time, 1 invalid then valid, 2 invalid then valid |
| Output | | Cases | `Messages` for chosen locale; error text printed per invalid line |

### Method: `readPlayers(Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | player count | Interval [3, 4] | 2, 3, 4, 5, non-numeric |
| Input | player name | Cases | normal, with spaces around it, empty |
| Output | list of players | Collection | 3 players, 4 players, colors in order |

### Method: `playTurn(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | menu choice | Cases | `1`, `2`, `3`, `4`, `5`, `6`, `7`, out-of-range number, non-numeric |
| Input | current player's VP | Interval | `WINNING_POINTS - 1`, `WINNING_POINTS` |
| Input | longest road after building | Interval | 4, 5 |
| Input | legal build list | Collection | empty, one site, several sites |
| Input | dice roll | Cases | 7, a number on a hex beside the current player's settlement, a number on no such hex |
| Output | | Cases | `true` + turn advanced; `false` + quit; `false` + game finished; stay on the menu after a build, a trade, a resolved 7, or an invalid choice |

### Method: `run()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | full input script | Cases | choose language -> 3 players -> twelve setup choices -> quit on first turn |
| Input | `random` used to shuffle the players | Cases | keeps the entered order, moves another player first |
| Output | console text | Cases | setup prompts, then the turn, in the chosen language |

### Method: `runSetup(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | setup progress | Interval [0, 2 rounds] | no pieces yet, after the first road, first choice of the reverse round, `isSetupFinished` |
| Input | piece placed in each pass | Cases | settlement, then road |
| Output | pieces placed | Collection | each player has 2 settlements and 2 roads |

### Method: `chooseSetupSettlement(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | listed choice | Interval [1, number of legal settlements] | 0, 1, last index, last index + 1, non-numeric |
| Output | settlement placed, or another prompt | Cases | chosen vertex placed and `turn.status` printed; `setup.invalid` and the list is shown again |

### Method: `chooseSetupRoad(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | listed choice | Interval [1, number of legal roads] | 0, 1, last index, last index + 1, non-numeric |
| Output | road placed, or another prompt | Cases | chosen edge placed and `turn.status` printed; `setup.invalid` and the list is shown again |

### Method: `handleBuild(Game game, Messages messages, String choice)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `choice` | Cases | `3`, `4`, `5`, `1`, `2`, `6`, `7`, other text |
| Output | whether the choice was a build | Boolean | `true` for `3`/`4`/`5`; `false` otherwise |

### Method: `chooseBuildRoad(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `legalRoads()` | Collection | empty, one road, several roads |
| Input | listed choice | Interval [1, list size] | 1, last index, invalid |
| Input | payment | Cases | player can pay 1 brick and 1 lumber, player cannot |
| Output | | Cases | road added and `turn.built`; `turn.cannot` and the road count unchanged |

### Method: `chooseBuildSettlement(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `legalSettlements()` | Collection | empty, one vertex, several vertices |
| Input | listed choice | Interval [1, list size] | 1, last index, invalid |
| Input | payment | Cases | player can pay brick, lumber, wool, and grain; player cannot |
| Output | | Cases | settlement added and `turn.built`; `turn.cannot` and the settlement count unchanged |

### Method: `chooseBuildCity(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `getSettlementLocations()` | Collection | empty, one settlement, several settlements |
| Input | listed choice | Interval [1, list size] | 1, last index, invalid |
| Input | payment | Cases | player can pay 3 ore and 2 grain; player cannot |
| Output | | Cases | city added and `turn.built`; `turn.cannot` and the city count unchanged |

### Method: `tryBuild(Messages messages, Player player, Runnable build)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | build result | Cases | returns normally, `IllegalArgumentException`, `IllegalStateException` |
| Output | console text | Cases | `turn.built` and `turn.status`; `turn.cannot` |

### Method: `handleTrade(Game game, Messages messages, String choice)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `choice` | Cases | `6`, `7`, `1`, `2`, `3`, other text |
| Output | whether the choice was a trade | Boolean | `true` for `6`/`7`; `false` otherwise |

### Method: `choosePlayerTrade(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | other players | Collection | 2 (a 3-player game), 3 (a 4-player game) |
| Input | listed player | Interval [1, other players] | 0, 1, last index, last index + 1, non-numeric |
| Input | give and receive resources | Enum | `BRICK` through `WOOL`, the first and last list entries |
| Input | each amount | Interval [1, that player's hand] | 0, 1, exact hand size, hand size + 1 |
| Input | each hand | Cases | both can pay, giver is one short, receiver has none of the requested card |
| Output | both hands and the bank | Cases | the amounts swap and the bank is unchanged; `turn.cannot` and both hands stay unchanged |

### Method: `chooseBankTrade(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | offered cards | Interval; the rate is 4 | 3, 4 |
| Input | bank stock of the request | Interval [0, 19] | 0, 1 |
| Input | bank stock of the offer | Interval; room for 4 more, up to 19 | 15, 19 |
| Input | offered and requested resources | Enum | `LUMBER` offered, `GRAIN` requested |
| Output | the hand and the bank | Cases | 4 given and 1 received; `turn.cannot` and both unchanged |

### Method: `tryTrade(Messages messages, Player player, Runnable trade)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | trade result | Cases | returns normally, `IllegalArgumentException`, `IllegalStateException` |
| Output | console text | Cases | `turn.traded` and `turn.status`; `turn.cannot` |

### Method: `readOtherPlayer(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | other players | Collection | 2, 3 |
| Input | line read | Interval [1, list size] | 0, 1, last index, last index + 1 |
| Output | chosen player | Cases | the player at that index; `setup.invalid` once per rejected line |

### Method: `readResource(Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | line read | Interval [1, 5] | 0, 1, 5, 6, non-numeric |
| Output | resource | Enum | `BRICK` for `1`, `WOOL` for `5`; `setup.invalid` once per rejected line |

### Method: `readListedResource(Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | language | Cases | English, Japanese |
| Output | option lines | Cases | `1. Brick` through `5. Wool`; `1. レンガ` through `5. 羊毛` |

### Method: `readPositiveAmount(Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | line read | Interval [1, ...) | 0, 1, non-numeric then a positive number |
| Output | amount | Cases | the entered number; `setup.invalid` once per rejected line |

### Method: `resolveRobber(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | dice total | Cases | 7, any other total |
| Output | before the turn menu | Cases | discard, then move the robber, then steal; a non-seven roll does none of these |

### Method: `discardExtraCards(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | each hand size | Interval | 7, 8 |
| Input | `getDiscardCount` | Cases | 0, half the hand rounded down |
| Output | hands and bank | Cases | a hand of 7 is unchanged and is not prompted; a hand of 8 loses 4 cards and the bank receives those cards |

### Method: `discardOneCard(Game game, Messages messages, Player player)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | chosen resource | Cases | a resource the player holds, a resource the player does not hold |
| Output | one card, or another prompt | Cases | that card returns to the bank; `setup.invalid` and the hand stays unchanged |

### Method: `chooseRobberHex(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | listed hexes | Collection | every board hex except the current robber hex |
| Input | listed choice | Interval [1, list size] | 0, 1, last index, last index + 1, non-numeric |
| Output | robber location | Cases | the chosen hex has the robber and the previous hex does not; `setup.invalid` once per rejected line |
| Output | option text | Cases | `Terrain number @(q,r)`; the desert as `Desert @(q,r)` |

### Method: `stealFromNeighbor(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | eligible opponents | Collection | none, one, both other players |
| Input | victim's hand | Cases | one resource type, the last type in `ResourceType` order when several are held |
| Output | one stolen card, or no prompt | Cases | the current player gains that card and the victim loses it; an empty list skips the prompt |

### Method: `chooseBuyDevelopmentCard(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | current player's hand | Cases | can pay 1 ore, 1 grain, 1 wool; cannot pay |
| Output | console and state | Cases | `turn.boughtCard` and `turn.status`, the player owns 1 card; `turn.cannot`, the player owns no card |

### Method: `printVertices(Game game, Messages messages, List<Vertex> sites)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `sites` | Collection | empty, one vertex, several vertices |
| Output | option lines | Cases | no lines; `1. ...`; numbers `1` through the list size |

### Method: `printEdges(Game game, Messages messages, List<Edge> sites)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `sites` | Collection | empty, one edge, several edges |
| Output | option lines | Cases | no lines; `1. ...`; numbers `1` through the list size |

### Method: `describeVertex(Game game, Vertex vertex)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | hexes at the vertex | Collection | 1, 3 |
| Input | terrain | Cases | a numbered terrain, the desert |
| Input | language | Cases | English, Japanese |
| Input | other listed corners | Collection | none touching the same hexes, one touching the same hexes |
| Output | description | Cases | `Terrain number @cells`; those phrases joined by `, ` before `@cells`; `Desert` without a number |

### Method: `describeEdge(Game game, Edge edge)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | two endpoints | Collection | both described |
| Output | description | Cases | endpoint hexes, ` \| `, endpoint hexes, then ` @` and the two cells beside the edge |

### Method: `printStatus(Messages messages, Player player)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | victory points | Interval | 0, 1, `WINNING_POINTS` |
| Input | each resource count | Interval | 0, 1 |
| Output | `turn.status` | Cases | name, points, and brick, lumber, ore, grain, wool in that order |

### Method: `readListedChoice(Messages messages, int optionCount)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | line read | Interval [1, optionCount] | 0, 1, `optionCount`, `optionCount + 1`, non-numeric then valid |
| Output | chosen index | Cases | the entered number; `setup.invalid` once per rejected line |

## Step 4: Test Cases

### Method under test: `GameLoop(...)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 1  | All arguments valid | A `GameLoop` object is created without exception | :white_check_mark: |

### Method under test: `chooseLanguage()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 2  | input `"1"` | Output contains the prompt, `1. English` and `2. 日本語`; returns `Messages` with locale `en` | :white_check_mark: |
| Test Case 3  | input `"2"` | Returns `Messages` with locale `ja` | :white_check_mark: |
| Test Case 4  | input `"abc\n2"` | `language.invalid` printed once; returns locale `ja` | :white_check_mark: |
| Test Case 5  | input `"0\n3\n1"` (two invalid lines) | `language.invalid` printed twice; returns locale `en` | :white_check_mark: |

### Method under test: `readPlayers(Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 6  | input `"3\nA\nB\nC"` (minimum) | Returns 3 players `A, B, C` with colors `RED, BLUE, ORANGE` | :white_check_mark: |
| Test Case 7  | input `"4\nA\nB\nC\nD"` (maximum) | Returns 4 players; `D` is `WHITE` | :white_check_mark: |
| Test Case 8  | input `"2\n3\nA\nB\nC"` (below minimum) | `players.countInvalid` printed once; returns 3 players | :white_check_mark: |
| Test Case 9  | input `"5\n3\nA\nB\nC"` (above maximum) | `players.countInvalid` printed once; returns 3 players | :white_check_mark: |
| Test Case 10 | input `"abc\n3\nA\nB\nC"` (non-numeric) | `players.countInvalid` printed once; returns 3 players | :white_check_mark: |
| Test Case 11 | input `"3\n\nA\nB\nC"` (empty name) | `players.nameEmpty` printed once; names are `A, B, C` | :white_check_mark: |
| Test Case 12 | input `"3\n  A  \nB\nC"` (spaces around name) | First player's name is `A` | :white_check_mark: |

### Method under test: `playTurn(Game game, Messages messages)`
All cases: game with players `A, B, C`, already in `PLAYING`, current player `A`, dice returns 8.

|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 13 | input `"1"` | Output contains `A`'s turn and roll `8`; returns `true`; current player is `B` | :white_check_mark: |
| Test Case 14 | input `"2"` | `game.goodbye` printed; returns `false`; current player is still `A` | :white_check_mark: |
| Test Case 15 | input `"9\n1"` (out-of-range choice) | `turn.invalid` printed once; returns `true`; current player is `B` | :white_check_mark: |
| Test Case 16 | input `"abc\n1"` (non-numeric choice) | `turn.invalid` printed once; returns `true`; current player is `B` | :white_check_mark: |
| Test Case 17 | `A` has `WINNING_POINTS - 1` VP; input `"1"` | Returns `true`; phase is `PLAYING`; current player is `B` | :white_check_mark: |
| Test Case 18 | `A` has `WINNING_POINTS` VP; input `"1"` | No winner printed; returns `true`; phase is `PLAYING`; current player is `B` | :white_check_mark: |
| Test Case 51 | Same board as Test Case 40 after setup with every choice `1`; `A` has 1 lumber and a settlement beside `FORESTS 4`; the dice roll `4`; input `"1"` | `turn.status` shows `A` with 2 lumber before the menu | :white_check_mark: |
| Test Case 94 | `A` has 4 roads in one chain and 1 brick, 1 lumber; input `"3"`, then the edge extending the chain | `game.longestRoadWinner` printed with `A` and `5`; returns `false`; phase is `FINISHED`; winner is `A` | :white_check_mark: |
| Test Case 95 | `A` has 3 roads in one chain and 1 brick, 1 lumber; input `"3"`, the extending edge, then `"1"` | No winner printed; returns `true`; current player is `B` | :white_check_mark: |

### Method under test: `run()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 19 | input `"2\n3\nA\nB\nC"` then twelve `1`s (one per setup settlement or road) then `"2"` | Output shows the `ja` player prompts, the settlement prompt, a turn line in `ja`, then `game.goodbye` in `ja`; `run()` returns normally. Turn order is shuffled, so the first turn is not always `A` | :white_check_mark: |
| Test Case 52 | Players entered as `A`, `B`, `C`; `random.nextInt` always returns `0`, so the shuffled list is `B`, `C`, `A`; twelve `1`s then `2` | The first settlement prompt is for `B` | :white_check_mark: |

### Method under test: `runSetup(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 20 | Three players, no pieces yet; twelve `1`s | Each player has 2 settlements and 2 roads, then the game enters `PLAYING` | implemented in Test Case 19 |
| Test Case 21 | The game's player list is `A`, `B`, `C`; every setup choice is `1` | Settlement prompts come in the order `A`, `B`, `C`, `C`, `B`, `A`: after the first round, the last player in the list places next | :white_check_mark: |

### Method under test: `chooseSetupSettlement(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 22 | Legal settlement list is non-empty; input `1` | `setup.settlement` and the numbered options are printed; the first vertex is placed; `turn.status` is printed | implemented in Test Case 19 |
| Test Case 23 | Legal settlement list has more than one vertex; input is the last index | That vertex is placed | :white_check_mark: |
| Test Case 24 | Input `0`, then a number past the list, then `abc`, then `1` | `setup.invalid` is printed three times; the first vertex is placed | :white_check_mark: |

### Method under test: `chooseSetupRoad(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 25 | A settlement was just placed; input `1` | `setup.road` is printed; the first legal road is placed and touches that settlement | implemented in Test Case 19 |
| Test Case 26 | Input is non-numeric, then `1` | `setup.invalid` is printed once; the first legal road is placed | :white_check_mark: |

### Method under test: `handleBuild(Game game, Messages messages, String choice)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 27 | No player has any pieces; menu input is `3`, then `4`, then `5`, then `1` | `turn.invalid` is never printed; `turn.cannot` is printed three times; the turn advances | :white_check_mark: |
| Test Case 28 | Menu input is `9` | `turn.invalid` is printed; no build prompt is shown | implemented in Test Case 15 |

### Method under test: `chooseBuildRoad(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 29 | `legalRoads()` is empty; input `3` then `1` | `turn.cannot` is printed; no road option is read; ending the turn still advances | :white_check_mark: |
| Test Case 30 | Same board as Test Case 40 after setup with every choice `1`; `A` has a legal road and is given 1 brick and 1 lumber; input `3` then `1` then `1` | The first listed road is added, `turn.built` and then `turn.status` are printed, and the turn advances only after the last `1` | :white_check_mark: |
| Test Case 31 | A legal road exists, and the player cannot pay; input `3` then `1` | `turn.cannot` is printed; the road count is unchanged | :white_check_mark: |

### Method under test: `chooseBuildSettlement(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 32 | `legalSettlements()` is empty; input `4` then `2` | `turn.cannot` is printed; the game quits on `2` | :white_check_mark: |
| Test Case 33 | Same board as Test Case 40 after setup; `A`'s roads are extended until a legal vertex exists, and `A` is given 1 brick, lumber, wool, and grain; input `4`, then `1`, then `2` | The first listed vertex gets a settlement and `turn.built` is printed | :white_check_mark: |
| Test Case 34 | A legal vertex exists, and the player cannot pay; input `4` then `1` | `turn.cannot` is printed; the settlement count is unchanged | :white_check_mark: |

### Method under test: `chooseBuildCity(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 35 | The current player has no settlements; input `5` then `2` | `turn.cannot` is printed; the game quits on `2` | :white_check_mark: |
| Test Case 36 | The player has a settlement and can pay; input `5` then `1` | That settlement becomes a city and `turn.built` is printed | :white_check_mark: |
| Test Case 37 | The player has a settlement and cannot pay; input `5` then `1` | `turn.cannot` is printed; the city count is unchanged | :white_check_mark: |

### Method under test: `tryBuild(Messages messages, Player player, Runnable build)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 38 | The build returns normally | `turn.built` and then `turn.status` are printed | implemented in Test Case 30 |
| Test Case 39 | The build throws `IllegalStateException` or `IllegalArgumentException` | `turn.cannot` is printed and `turn.built` is not | implemented in Test Case 31 |

### Method under test: `handleTrade(Game game, Messages messages, String choice)`
Players `A`, `B`, `C` are in `PLAYING`, and `A` is the current player. Resource numbers are `1` brick, `2` lumber, `3` ore, `4` grain, `5` wool. A fresh bank holds 19 of each resource.

|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 53 | `A` has no cards. Input is `6`, player `1`, wool `5`, amount `1`, brick `1`, amount `1`, then `7`, lumber `2`, grain `4`, then `1` | `turn.invalid` is never printed; `turn.cannot` is printed twice; the turn advances to `B` | :white_check_mark: |
| Test Case 54 | Menu input is `9` | `turn.invalid` is printed; no trade prompt is shown | implemented in Test Case 15 |

### Method under test: `choosePlayerTrade(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 55 | `A` has 2 wool and `B` has 1 brick. Input is `6`, player `1` (`B`), wool `5`, amount `2`, brick `1`, amount `1`, then `1` | `A` has 0 wool and 1 brick. `B` has 2 wool and 0 brick. The bank still holds 19 wool and 19 brick. `turn.traded` and `turn.status` are printed, and the turn advances only after the last `1` | :white_check_mark: |
| Test Case 56 | `A` has 2 wool and `C` has 1 brick. Input is `6`, player `2` (`C`, the last other player), wool `5`, amount `2`, brick `1`, amount `1`, then `2` | `A` has 0 wool and 1 brick. `C` has 2 wool and 0 brick. The game quits on `2` | :white_check_mark: |
| Test Case 57 | Four players `A`, `B`, `C`, `D`; `D` has 1 brick and `A` has 2 wool. Input chooses player `3` (`D`) | `D` receives the 2 wool and gives 1 brick | :white_check_mark: |
| Test Case 58 | `A` has 1 wool and offers 2; `B` has 1 brick. Input is `6`, `1`, `5`, `2`, `1`, `1` | `turn.cannot` is printed. `A` still has 1 wool and `B` still has 1 brick | :white_check_mark: |
| Test Case 59 | `A` has 2 wool and `B` has 0 brick. Input asks `B` for 1 brick | `turn.cannot` is printed. Both hands stay unchanged | :white_check_mark: |
| Test Case 60 | Input for the player list is `0`, then `abc`, then `1`, followed by the rest of Test Case 55 | `setup.invalid` is printed twice; the trade with `B` completes | :white_check_mark: |

### Method under test: `chooseBankTrade(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 61 | `A` has 4 lumber. The bank is given away 4 lumber first, so it holds 15 lumber and 19 grain. Input is `7`, lumber `2`, grain `4`, then `1` | `A` has 0 lumber and 1 grain. The bank has 19 lumber and 18 grain. `turn.traded` is printed | :white_check_mark: |
| Test Case 62 | `A` has 3 lumber. The bank holds 15 lumber and has grain. Input is `7`, `2`, `4` | `turn.cannot` is printed. `A` still has 3 lumber and the bank is unchanged | :white_check_mark: |
| Test Case 63 | `A` has 4 lumber. The bank has 0 grain and room for lumber. Input is `7`, `2`, `4` | `turn.cannot` is printed. `A` still has 4 lumber and the bank still has 0 grain | :white_check_mark: |
| Test Case 64 | `A` has 4 lumber. The bank still holds 19 lumber and has grain. Input is `7`, `2`, `4` | `turn.cannot` is printed. `A` still has 4 lumber and the bank still holds 19 lumber | :white_check_mark: |

### Method under test: `tryTrade(Messages messages, Player player, Runnable trade)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 65 | The trade returns normally | `turn.traded` and then `turn.status` are printed | covered by Test Case 55 |
| Test Case 66 | The trade throws `IllegalStateException` | `turn.cannot` is printed and `turn.traded` is not | covered by Test Case 58 |

### Method under test: `readOtherPlayer(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 67 | Three players; input `1` | `B`, the first other player, is the receiver | covered by Test Case 55 |
| Test Case 68 | Four players; input `3` | `D`, the last other player, is the receiver | covered by Test Case 57 |

### Method under test: `readResource(Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 69 | Input `5`, then later `1` | The offered resource is wool and the requested resource is brick | covered by Test Case 55 |
| Test Case 70 | Input `0`, then `6`, then `abc`, then `2` | `setup.invalid` is printed three times; the resource is lumber | :white_check_mark: |

### Method under test: `readListedResource(Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 131 | English; `A` has no cards. Input is `7`, `2`, `4`, then `1` | The resource options are `1. Brick`, `2. Lumber`, `3. Ore`, `4. Grain`, `5. Wool` | :white_check_mark: |
| Test Case 132 | Japanese; `A` has no cards. Input is `7`, `2`, `4`, then `1` | The resource options are `1. レンガ`, `2. 木材`, `3. 鉱石`, `4. 穀物`, `5. 羊毛` | :white_check_mark: |

### Method under test: `readPositiveAmount(Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 71 | Input `0`, then `-1`, then `abc`, then `2` | `setup.invalid` is printed three times; the amount used is 2 | :white_check_mark: |
| Test Case 72 | Input `1` | The amount used is 1 | :white_check_mark: |

### Method under test: `resolveRobber(Game game, Messages messages)`
The roll is 7 unless a case says otherwise. The robber starts on the desert. Hex `1` is the first listed hex that does not hold the robber. Cards a player holds were taken from the bank first, so the bank has room to receive a discard.

|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 73 | The roll is 8. `A` has 8 lumber. Input is `1` | `A` still has 8 lumber. The robber is still on the desert. No discard prompt is shown | :white_check_mark: |
| Test Case 74 | `A` has 7 lumber. `B` and `C` have none. Input is hex `1`, then `1` | `A` still has 7 lumber. The robber is on the chosen hex and no longer on the desert. No card is stolen, and the turn advances | :white_check_mark: |

### Method under test: `discardExtraCards(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 75 | `A` has 8 lumber, so the bank holds 11. `B` and `C` have none. Input is lumber `2` four times, then hex `1`, then `1` | `A` has 4 lumber. The bank has 15 lumber. `B` and `C` are not prompted to discard | :white_check_mark: |
| Test Case 76 | `A` has 7 cards | `A` is not prompted, and the hand and the bank stay unchanged | covered by Test Case 74 |

### Method under test: `discardOneCard(Game game, Messages messages, Player player)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 77 | `A` has 8 lumber and no brick. The first discard line is brick `1`, then lumber `2` four times | `setup.invalid` is printed once. `A` has 4 lumber and the bank received those 4 | :white_check_mark: |

### Method under test: `chooseRobberHex(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 78 | Hands are small enough that nobody discards. Input for the hex list is `0`, then `abc`, then a number past the list, then `1` | `setup.invalid` is printed three times. The robber moves to the first listed hex | :white_check_mark: |
| Test Case 79 | Input is hex `1` | The chosen hex has the robber and the desert does not | covered by Test Case 74 |
| Test Case 129 | Same board as Test Case 40 after setup with every choice `1`; the dice roll 7; input `1` for the hex | The first hex option line is `1. Forest 3 @(-2,0)`; hex `(-2,1)`, also `Forest 3`, is listed as `2. Forest 3 @(-2,1)` | :white_check_mark: |
| Test Case 130 | Same board as Test Case 129, but the robber was first moved to hex `(-2,0)`; the dice roll 7 | The desert is listed as `Desert @(2,-1)`, with no number | :white_check_mark: |

### Method under test: `stealFromNeighbor(Game game, Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 80 | `B` has a settlement on the chosen hex and holds 1 brick and 1 wool. Input chooses `B`, and the game's `random.nextInt` returns `n - 1` | `A` gains 1 wool. `B` has 1 brick and 0 wool | :white_check_mark: |
| Test Case 81 | `B` has a settlement on the chosen hex and holds no cards | No steal prompt is shown. `B` still has no cards | :white_check_mark: |
| Test Case 82 | `B` and `C` both have a settlement on the chosen hex and each holds 1 wool. Input chooses player `2` (`C`) | `C` has 0 wool. `A` has 1 wool. `B` still has 1 wool | :white_check_mark: |

### Method under test: `chooseBuyDevelopmentCard(Game game, Messages messages)`
The game is built with `keepOrderRandom()`, so the top development card is `MONOPOLY`. Cards a player holds were taken from the bank first.

|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 83 | `A` has 1 ore, 1 grain, and 1 wool. Input is `8`, then `1` | `turn.boughtCard` and `turn.status` are printed without revealing the purchased card type. `A` owns 1 development card and has 0 ore, grain, and wool. The turn advances to `B` | :white_check_mark: |
| Test Case 84 | `A` has no cards. Input is `8`, then `1` | `turn.cannot` is printed. `A` owns no development cards. The turn advances to `B` | :white_check_mark: |

### Method under test: `printVertices(Game game, Messages messages, List<Vertex> sites)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 40 | Setup starts on a board built from a `Random` whose `nextInt` always returns `0` | The first option line starts with `1. Forest 3, Hills 4, Hills 5`, the description of the first legal vertex | :white_check_mark: |
| Test Case 41 | The settlement list has several vertices | Option numbers run from `1` through the list size, one `setup.option` line each | :white_check_mark: |

### Method under test: `printEdges(Game game, Messages messages, List<Edge> sites)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 42 | Same board as Test Case 40; `A` places the first listed settlement | The first road option line starts with `1. Forest 3, Hills 4 \| Forest 3, Hills 4, Hills 5`, the description of the first legal road | :white_check_mark: |
| Test Case 43 | The road list has several edges | Option numbers run from `1` through the list size | :white_check_mark: |

### Method under test: `describeVertex(Game game, Vertex vertex)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 44 | Same board as Test Case 40; the third listed vertex touches one hex | Terrain description is exactly `3. Forest 3`, excluding the location and any harbor information | :white_check_mark: |
| Test Case 45 | The vertex touches three hexes | The three `Terrain number` phrases are joined by `, ` | implemented in Test Case 40 |
| Test Case 125 | Same board as Test Case 40; the language is Japanese | The first option line starts with `1. 森林 3, 丘陵 4, 丘陵 5` | :white_check_mark: |
| Test Case 126 | Same board as Test Case 40; the third and fourth listed vertices both touch only `Forest 3` and a general harbor | Every option line is different; the third is `3. Forest 3 @(-3,0)(-2,-1)(-2,0) [Harbor 3:1]` and the fourth is `4. Forest 3 @(-3,0)(-3,1)(-2,0) [Harbor 3:1]` | :white_check_mark: |
| Test Case 127 | Same board as Test Case 40; the 51st listed vertex touches only the desert | The option line is `51. Desert @(2,-1)(3,-2)(3,-1)`, with no number | :white_check_mark: |

### Method under test: `describeEdge(Game game, Edge edge)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 46 | The edge has two endpoints | The option text contains both endpoint descriptions separated by ` \| ` | implemented in Test Case 42 |
| Test Case 128 | Same board as Test Case 40; `A` places the first listed settlement | The first road option line is `1. Forest 3, Hills 4 \| Forest 3, Hills 4, Hills 5 @(-2,0)(-1,-1)`, ending with the two cells beside the road | :white_check_mark: |

### Method under test: `printStatus(Messages messages, Player player)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 47 | Player `A` has 0 of each resource and 0 victory points; a turn begins | `turn.status` shows `A`, `0` points, and `0` for brick, lumber, ore, grain, and wool | :white_check_mark: |
| Test Case 48 | Player `A` has `WINNING_POINTS` and at least one of each resource | `turn.status` shows those points and resource counts before the menu | :white_check_mark: |

### Method under test: `readListedChoice(Messages messages, int optionCount)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 49 | `optionCount` is at least 1; input `1` | The first listed spot is used | implemented in Test Case 22 |
| Test Case 50 | Input is `0`, then `optionCount + 1`, then a non-numeric line, then `1` | `setup.invalid` is printed three times; the first spot is used | implemented in Test Case 24 |

### Method under test: `printVertices(Game game, Messages messages, List<Vertex> sites)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 85 | Listed vertex belongs to a general harbor | Vertex description includes general 3:1 harbor | :white_check_mark: |
| Test Case 86 | Listed vertex belongs to a resource-specific harbor | Vertex description ends with `[Lumber Harbor 2:1]` | :white_check_mark: |
| Test Case 87 | Listed vertex does not belong to a harbor | Vertex description does not include harbor information | :white_check_mark: |
| Test Case 133 | Same as Test Case 86, but the language is Japanese | Vertex description ends with `[木材 港 2:1]` | :white_check_mark: |

### Method under test: `chooseBankTrade(Game game, Messages messages)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 88 | Player owns a general harbor and offers lumber | Displays exchange rate of 3:1 | :white_check_mark: |
| Test Case 89 | Player owns a lumber harbor and offers lumber | Displays exchange rate of 2:1 | :white_check_mark: |
| Test Case 90 | Player has no accessible harbor and offers lumber | Displays exchange rate of 4:1 | :white_check_mark: |

### Method under test: `choosePlayerTrade(Game game, Messages messages)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 91 | Receiving player accepts a valid trade offer | Resources are exchanged and `turn.traded` is printed | :white_check_mark: |
| Test Case 92 | Receiving player rejects a valid trade offer | Both hands remain unchanged and rejection message is printed | :white_check_mark: |
| Test Case 93 | Receiving player enters an invalid consent choice before accepting | Invalid choice message is printed; trade executes only after acceptance | :white_check_mark: |