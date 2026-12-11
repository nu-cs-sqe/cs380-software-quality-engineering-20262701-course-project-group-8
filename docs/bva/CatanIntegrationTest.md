# BVA Analysis: Catan integration tests

## System features

- **F1:** Ability to generate and display the game board, consisting of 19 hexagonal terrain tiles, number tokens, harbors, and surrounding sea tiles.
- **F2:** Ability to create players, assign each player a unique color, and track their respective resources, settlements, cities, roads, development cards, and victory points throughout the game.
- **F3:** Ability to allow players to place their initial settlements and roads during the setup phase, following the placement rules and turn order of the game.
- **F4:** Ability to roll two dice at the beginning of each player's turn and distribute resources to eligible players based on the number rolled and the terrain tiles adjacent to their settlements and cities.
- **F5:** Ability to allow players to build roads, settlements, and cities by spending the required resources, while enforcing placement restrictions and connectivity rules.
- **F6:** Ability to allow players to purchase and play development cards, including Knight, Road Building, Year of Plenty, Monopoly, and Victory Point cards, according to the game's rules.
- **F7:** Ability to track the number of Knight cards played by each player and award the Largest Army bonus to the player who has played the most Knights, provided they have played at least three.
- **F8:** Ability to move the robber when a 7 is rolled or a Knight card is played, allowing players to block resource production on a selected terrain tile and steal a random resource from an eligible adjacent opponent.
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

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Hand vs cost | Cases | Cannot afford, can afford |
| Output | Pieces placed | Integer | 1 road, 2 settlements, 1 city |

### F6 Development cards

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Turn a card is played | Integer | Buy turn, a later turn, a turn that already played one card |
| Input | Year of Plenty vs bank stock | Integer | Bank has 1, bank has enough for 2 |
| Output | Victory Point card | Cases | Kept, cannot be played |

### F7 Largest Army

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Knights played | Interval; the award starts at 3 and must be strictly ahead | 2, 3, tie at 3 |

### F8 Robber

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Hand size on a 7 | Interval; discard starts above 7 | 7, 8 |
| Input | Robber destination | Cases | Current hex, a different hex |
| Input | Opponent hand | Integer | 1 resource |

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
| Test Case 5 | A hand cannot afford a road, a settlement, or a city. The bank then supplies each cost | Each purchase is rejected until the cost is covered, then the road, settlement, and city are placed. The road touches the settlement. The player finishes with 2 settlements and 1 city | :white_check_mark: |

### Feature under test: F6

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 6 | The bank sells cards on turn 0 until the buyer holds a Knight, a Year of Plenty, a Monopoly, and a Victory Point card. Other hands hold brick | Nothing can be played on turn 0, and a second card cannot be played on a turn that already played one. Year of Plenty fails when the bank has one of the resource and succeeds when it has two. Monopoly takes every brick. The Knight is played. The Victory Point card cannot be played | :x: |

### Feature under test: F7

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 7 | One player plays Knights one per turn | 2 Knights do not earn Largest Army. 3 Knights do. A tie at 3 does not | :x: |

### Feature under test: F8

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 8 | The dice roll 7 while a player holds 8 resources. An opponent on the destination hex holds one resource. A Knight is then played | A roll of 7 pays nothing. A hand of 7 discards nothing; a hand of 8 discards 4 back to the bank. The robber cannot stay put, blocks the hex it moves to, and the opponent's resource is stolen. The Knight moves the robber again | :x: |

### Feature under test: F9

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 9 | A playing game. The current player builds a continuous route of 4, then extends it to 5. Another line gives that player 5 roads in separate chains. The same player is then given 10 victory points without a route of 5. An outsider is named the winner | A route of 4 leaves the phase `PLAYING`. A route of 5 sets the phase to `FINISHED` and that player is the winner. Five disconnected roads do not win. 10 victory points do not win. An outsider is rejected | :x: |
