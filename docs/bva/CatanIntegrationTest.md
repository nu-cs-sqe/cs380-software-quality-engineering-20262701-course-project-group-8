# BVA Analysis: Catan integration thread tests

Thread testing follows one player-visible path across several features. Each test below is one thread. Objects are the real domain classes. No mocks or stubs.

## System features

- **F1:** Ability to generate and display the game board, consisting of 19 hexagonal terrain tiles, number tokens, harbors, and surrounding sea tiles.
- **F2:** Ability to create players, assign each player a unique color, and track their respective resources, settlements, cities, roads, development cards, and victory points throughout the game.
- **F3:** Ability to allow players to place their initial settlements and roads during the setup phase, following the placement rules and turn order of the game.
- **F4:** Ability to roll two dice at the beginning of each player's turn and distribute resources to eligible players based on the number rolled and the terrain tiles adjacent to their settlements and cities.
- **F5:** Ability to allow players to build roads, settlements, and cities by spending the required resources, while enforcing placement restrictions and connectivity rules.
- **F6:** Ability to allow players to purchase and play development cards, including Knight, Road Building, Year of Plenty, Monopoly, and Victory Point cards, according to the game's rules.
- **F7:** Ability to track the number of Knight cards played by each player and award the Largest Army bonus to the player who has played the most Knights, provided they have played at least three.
- **F8:** Ability to move the robber when a 7 is rolled or a Knight card is played, allowing players to block resource production on a selected terrain tile and steal a random resource from an eligible adjacent opponent.
- **F9:** Ability to detect when a player wins the game by reaching at least 10 victory points through settlements, cities, development cards, and special awards such as Longest Road and Largest Army.

## Threads

| Thread | Features | Path |
|---|---|---|
| Setup | F1, F2, F3, F9 | Generate the board, create players, place two settlements and two roads per player, pay starting resources from the second settlement, enter play, and win at 10 points |
| Turn | F2, F4, F5, F8, F9 | Roll, pay settlements from the bank, buy a road, roll a 7, discard, move the robber, steal one resource |
| Development | F6, F7, F8, F9 | Buy cards, refuse to play them on the buy turn, play Year of Plenty, Monopoly, and Knights, award Largest Army at 3, win at 10 |

## Step 1–3: Boundaries along each thread

### Setup thread

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Players at the table | Interval [3, 4] for the rules; Game itself accepts [2, 4] | 2, 3, 4, 5 |
| Input | Colors | Distinct enum values | 3 distinct, 4 distinct |
| Input | Board size | Integer | 19 hexes, 54 vertices, 72 edges |
| Input | Number tokens | Interval [2, 12] excluding 7; desert is 0 | 0, 2, 7, 12 |
| Input | Phase when scoring | Enum | `SETUP`, `PLAYING` |
| Input | Victory points | Interval ending at 10 | 9, 10 |
| Output | Setup pieces | Integer | 2 settlements and 2 roads per player |
| Output | Winner | Cases | Player in the game, player outside the game |

### Turn thread

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Dice total | Interval [2, 12]; 7 pays nothing | 2, 7, 12 |
| Input | Hand size for a 7 | Interval; discard starts above 7 | 7, 8 |
| Input | Robber destination | Cases | Hex the robber already occupies, a different hex |
| Input | Opponent hand for a steal | Integer | 1 resource |
| Input | Road cost on an empty hand | Cases | Cannot afford, can afford after the bank pays the cost |
| Output | Production | Cases | Player on the producing hex is paid; others are not; a blocked hex pays nothing |

### Development thread

| | Description | Category | Boundary values |
|---|---|---|---|
| Input | Turn a card is played | Integer; must be after the buy turn, and at most one card that turn | Buy turn, next turn with 0 played, same turn with 1 already played |
| Input | Year of Plenty vs bank stock | Integer | Bank has 1 of the asked resource, bank has enough for 2 |
| Input | Monopoly | Integer | Other hands hold some of the resource |
| Input | Knights played | Interval; Largest Army starts at 3 and must be strictly ahead | 2, 3, tie at 3 |
| Input | Victory points after the award | Interval ending at 10 | 8, 10 |
| Output | Victory Point card | Cases | Kept, cannot be played |

## Step 4: Test cases

### Thread under test: Setup (F1, F2, F3, F9)

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | 3 players, the minimum the rules allow. Board is generated. In setup order each player places a settlement and a connected road, then the order reverses for the second pair. The bank pays one resource per non-desert hex touching the second settlement. Scoring is attempted during setup, then play starts. The leader has 9 points, then 10. | 19 hexes, legal terrain and tokens, robber on the desert. Each player has a unique color, 2 settlements, and 2 roads. Bank stock dropped by the starting resources. `endGame` during setup is rejected. An outsider cannot win. At 9 points there is no winner. At 10 the game is finished and that player wins. | :x: |
| Test Case 2 | 4 players, the maximum. | Rules accept the table. Four unique colors. The same setup path finishes in `PLAYING`. | :x: |
| Test Case 3 | 2 players, one below the rules minimum. | Rules reject the table, so the thread does not start. | :x: |
| Test Case 4 | 5 players, one above both limits. | `Game` rejects the table, so the thread cannot be created. | :x: |

### Thread under test: Turn (F4, F5, F8, F9)

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 5 | A settlement sits on the hex whose token is 2. The dice roll 2. The hand cannot afford a road, then the bank supplies the road cost. | Only the player on that hex is paid. The road is paid for and placed on an edge of that settlement. | :x: |
| Test Case 6 | A settlement sits on the hex whose token is 12. The dice roll 12. | That player is paid one resource. The other player is not. | :x: |
| Test Case 7 | The dice roll 7. One player holds 8 resources. An opponent with one resource has a settlement on a hex beside the robber's destination. | No hex produces. A hand of 7 discards nothing; a hand of 8 discards 4, which return to the bank. The robber cannot stay on its current hex and blocks the hex it moves to. The opponent loses one resource and the current player gains it. | :x: |

### Thread under test: Development (F6, F7, F8, F9)

| | State of the system | Expected output | Implemented? |
|---|---|---|---|
| Test Case 8 | The bank sells cards on turn 0 until the buyer holds a Victory Point card, a Year of Plenty, a Monopoly, and 3 Knights. Other hands hold brick. | No card can be played on turn 0. A second card cannot be played on a turn that already played one. Year of Plenty fails when the bank has only one of the requested resource, then moves two resources when the bank has them. Monopoly takes every brick from the other hands. The robber moves for each Knight. 2 Knights do not earn Largest Army. 3 Knights do. A tie at 3 does not. A Victory Point card cannot be played. 8 points do not win; 10 do, and the game ends. | :x: |
