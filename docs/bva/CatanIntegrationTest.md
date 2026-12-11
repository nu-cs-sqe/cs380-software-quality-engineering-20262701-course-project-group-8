# BVA Analysis: Catan integration tests

## System features

- **F1:** Ability to generate and display the game board, consisting of 19 hexagonal terrain tiles, number tokens, harbors, and surrounding sea tiles.
- **F2:** Ability to create players, assign each player a unique color, and track their respective resources, settlements, cities, roads, development cards, and victory points throughout the game.
- **F3:** Ability to allow players to place their initial settlements and roads during the setup phase, following the placement rules and turn order of the game.
- **F4:** Ability to roll two dice at the beginning of each player's turn and distribute resources to eligible players based on the number rolled and the terrain tiles adjacent to their settlements and cities.
- **F5:** Ability to build a road, a settlement, and a city on the current player's turn through `Game.buildRoad`, `Game.buildSettlement`, and `Game.buildCity`. A road costs 1 brick and 1 lumber and must touch the player's network. A settlement costs 1 brick, 1 lumber, 1 wool, and 1 grain and must sit on that player's road, clear of the distance rule. A city costs 3 ore and 2 grain and replaces one of that player's settlements. A short hand is rejected and nothing is placed. One added road does not end the game.
- **F6:** Ability to buy a development card, then play a Knight, Year of Plenty, or Monopoly with the rules already in the domain. A card cannot be played on the turn it was bought. `GameRules.canPlayDevelopmentCard` allows one play on a later turn. A victory-point card is kept and cannot be played. A Knight moves the robber and does not steal. Road Building is not included.
- **F7:** Ability to trade with another player or the bank on the current player's turn. A domestic trade is rejected when either hand is short. The bank rate is 4 without a harbor, 3 at a general harbor, and 2 at a matching harbor. Largest Army is not awarded.
- **F8:** Ability to resolve a roll of 7 with the existing robber rules. Nobody is paid. A hand of more than 7 discards half, rounded down. The robber must move to a different hex, blocks that hex, and steals one card from an opponent who has a building there and at least one card.
- **F9:** Ability to end the game when the current player builds a continuous road of at least 5. Ten stored victory points, Largest Army, and victory-point cards do not end the game.

## Step 1–3: Boundaries

### F1 Board

| | Description | Category | Boundary values |
|---|---|---|---|
| Output | Hex count | Integer | 19 |
| Output | Terrain counts | Integer | 4 forests, 3 hills, 3 mountains, 4 fields, 4 pastures, 1 desert |
| Output | Number tokens | Interval [2, 12] excluding 7; desert is 0 | 0, 2, 7, 12 |
| Output | Corners and roads | Integer | 54 vertices, 72 edges |

### F2 Players

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Colors | Distinct enum values | 4 distinct colors |
| Output | Starting totals | Integer | 0 resources, 0 settlements, 0 cities, 0 roads, 0 victory points |
| Output | After one of each is added | Integer | 1 |

### F3 Setup

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Players at the table | Interval [3, 4] | 2, 3, 4, 5 |
| Input | Phase | Enum | `SETUP`, `PLAYING` |
| Output | Pieces per player | Integer | 2 settlements and 2 roads |

### F4 Dice and production

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Dice total | Interval [2, 12]; 7 pays nothing | 2, 7, 12 |
| Output | Who is paid | Cases | Player on the hex, player not on the hex |

### F5 Building

After setup the current player already has 2 settlements and 2 roads. Each build is refused until the bank has supplied that cost. The city replaces the settlement just placed, so the player finishes with the setup settlements plus one city.

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Hand vs cost | Cases | Cannot afford, can afford |
| Input | Road cost | Integer | 1 brick and 1 lumber |
| Input | Settlement cost | Integer | 1 brick, 1 lumber, 1 wool, and 1 grain |
| Input | City cost | Integer | 3 ore and 2 grain |
| Output | Pieces after the city | Integer | 3 roads, 2 settlements, 1 city |

### F6 Development cards

Buying and the Knight, Year of Plenty, and Monopoly effects already exist. The one-card limit is `GameRules.canPlayDevelopmentCard`. The play methods do not keep that count, and they do not award points or steal a card.

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Turn a card is played | Integer | Buy turn, a later turn |
| Input | Cards already played this turn | Integer | 0, 1 |
| Input | Year of Plenty vs bank stock | Integer | Bank has 1, bank has 2 |
| Output | Knight | Cases | Robber moves, no card is stolen |
| Output | Victory Point card | Cases | Kept, cannot be played |

### F7 Trading

`Game.trade` and `Game.tradeWithBank` apply these boundaries. The bank always exchanges exactly the player's rate for one card.

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Domestic hands | Cases | Giver is short, both hands can pay |
| Input | Cards held for a bank trade | Integer | One below the player's rate, the rate |
| Output | Balances | Cases | Unchanged, exchanged |

### F8 Robber

`Game.distributeResources` pays nothing on 7. `GameRules.getDiscardCount` is 0 at 7 cards and 4 at 8. `Robber` discards, moves, and steals.

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Hand size on a 7 | Interval; discard starts above 7 | 7, 8 |
| Input | Robber destination | Cases | Current hex, a different hex |
| Input | Opponent hand | Integer | 0, 1 |

### F9 Winning

The only win is a continuous road of at least 5, measured by `Game.longestRoadLength` when `Game.buildRoad` places a road. A route of 4 stays in `PLAYING`. Five roads that are not one continuous route stay in `PLAYING`. Stored victory points do not finish the game.

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Continuous road length | Interval ending at 5 | 4, 5 |
| Input | Road layout | Cases | One chain, separate chains that total 5 roads |
| Input | Stored victory points | Integer | 9, 10, with the phase still `PLAYING` |
| Input | Winner | Cases | Current player in the game, a player outside the game |

## Step 4: Test cases

### Feature under test: F1

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | A board is generated | 19 hexes with the standard terrain mix, tokens from 2 to 12 excluding 7, the robber on the desert, 54 vertices, and 72 edges | :white_check_mark: |

### Feature under test: F2

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 2 | Four players are created, then one player receives one resource, one settlement, one city, one road, one development card, and one victory point | Colors are unique. Every total starts at 0 and becomes 1 | :white_check_mark: |

### Feature under test: F3

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 3 | 2 players, then 3, then 4, then 5. The game of 3 starts setup. Each player places a settlement and a road, the order reverses for the second pair, and the bank pays the second settlement | 2 is rejected by the rules. 4 is accepted. 5 cannot create a game. Setup cannot end the game. Each of the 3 players finishes with 2 settlements, 2 roads, and the resources from the second settlement. Play then begins | :white_check_mark: |

### Feature under test: F4

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 4 | One player has a settlement on the 2 hex and the 12 hex. The dice roll 2, then 12, then 7 | Rolls of 2 and 12 pay that player only. A roll of 7 pays nobody | :white_check_mark: |

### Feature under test: F5

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 5 | After setup, the current player's hand is emptied. The bank then supplies each cost: 1 brick and 1 lumber, then 1 brick, 1 lumber, 1 wool, and 1 grain, then 3 ore and 2 grain | Each purchase is rejected until that cost is covered. The road is placed on an open end that can hold a settlement, the settlement is placed on that end, and the city replaces that settlement. The player finishes with 3 roads, 2 settlements, and 1 city, and the phase stays `PLAYING` | :white_check_mark: |

### Feature under test: F6

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 6 | The bank sells cards on turn 0 until the buyer holds a Knight, a Year of Plenty, a Monopoly, and a Victory Point card. Other resource hands hold brick | Nothing can be played on turn 0. On a later turn the first card is allowed, and `GameRules.canPlayDevelopmentCard` rejects a second card. Year of Plenty fails when the bank has one of the resource and succeeds when it has two. Monopoly takes every brick from the other hands. The Knight moves the robber and does not steal. The Victory Point card stays unplayed | :white_check_mark: |

### Feature under test: F7

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 7 | The current player offers 1 brick for 1 lumber while holding no brick. The bank then supplies that brick and the receiver's lumber. The player's bank rate for another resource is R | The short trade is rejected and both hands stay the same. The supplied trade gives the brick to the receiver and the lumber to the giver. Holding R - 1 cards is rejected by the bank. Holding R cards returns one requested resource | :white_check_mark: |

### Feature under test: F8

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 8 | The dice roll 7. One player holds 8 cards taken from the bank, and another holds 7. An opponent with a building on the destination hex holds one card. Another opponent on that hex holds none | A roll of 7 pays nothing. The hand of 7 discards nothing. The hand of 8 discards 4 back to the bank. The robber cannot stay on its current hex. After the move, that hex pays nothing, the opponent with one card loses it, and the opponent with no cards is not robbed | :white_check_mark: |

### Feature under test: F9

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 9 | A playing game. The current player builds a continuous route of 4, then extends it to 5. Another line gives that player 5 roads in separate chains. The same player is then given 10 victory points without a route of 5. An outsider is named the winner | A route of 4 leaves the phase `PLAYING`. A route of 5 sets the phase to `FINISHED` and that player is the winner. Five disconnected roads do not win. 10 victory points do not win. An outsider is rejected | :white_check_mark: |
