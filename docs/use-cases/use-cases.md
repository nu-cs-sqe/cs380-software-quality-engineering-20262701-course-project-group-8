## Use Case Summary

| ID | Use Case | Implementation Status |
|---|---|---|
| UC-01 | Start New Catan Game | Implemented in console game loop |
| UC-02 | Select Language | Implemented in console game loop |
| UC-03 | Place Initial Settlements and Roads | Implemented |
| UC-04 | Roll Dice and Collect Resources | Implemented in the console game loop |
| UC-05 | Build Road | Implemented in the console game loop; a continuous road of 5 ends the game instead of awarding 2 points |
| UC-06 | Build Settlement | Implemented in the console game loop |
| UC-07 | Upgrade Settlement to City | Implemented in the console game loop |
| UC-08 | Handle a Roll of Seven and Move Robber | Implemented in the console game loop |
| UC-09 | Trade Resources | Implemented in the console game loop |
| UC-10 | Buy Development Card | Implemented in the console game loop |
| UC-11 | Play Development Card | Partial: domain implementation only |
| UC-12 | Earn Special Victory Point Awards | Partial: continuous road length is computed; the 2-point award, ties, and Largest Army are not |
| UC-13 | End Turn | Implemented in the console game loop; ending a turn does not check for 10 victory points |
| UC-14 | Win Game | Partial: the game ends when a player builds a continuous road of 5, not at 10 victory points |
| UC-15 | Quit Game | Implemented in console game loop |

# User Story: Initialize a New Catan Game

As a player of Catan, I want the game board to be automatically initialized and players to be assigned their starting resources, settlements, and roads, so that everyone can begin playing without manually setting up the board.

Acceptance Criteria:
1. The game must not start unless there are 3 to 4 players.
2. The system generates 19 terrain hexes: 4 forests, 3 hills, 3 mountains, 4 fields, 4 pastures, and 1 desert.
3. Terrain produces the corresponding resource: forest → lumber; hills → brick; mountains → ore; fields → grain; pastures → wool; desert → none.
4. Each non-desert hex has a number token from 2 through 12, excluding 7. The desert has no number token and initially holds the robber.
5. Each player receives a unique color and enters a nonblank name.
6. Each player places exactly 2 settlements and 2 roads during setup without paying resources.
7. Each setup road connects to the newly placed settlement.
8. Each settlement obeys the distance rule.
9. Each player receives starting resources from the productive terrain adjacent to their second settlement.
10. Initial turn order is randomized; setup proceeds in forward order and then reverse order.
11. The game enters the main gameplay phase only after all initial placements are complete.

## Use Case 1: Start New Catan Game

- Actor: Player
- Preconditions:
  - The Catan game loop has been launched.
  - Players are ready to join.
- Main Flow:
  1. The system prompts the player to select a language (UC-02).
  2. The system asks for the number of participants.
  3. A player enters a number between 3 and 4.
  4. The system prompts for each participant's name and assigns a unique color.
  5. The system generates the randomized 19-hex board and assigns number tokens to non-desert hexes.
  6. The system places the robber on the desert.
  7. The system initializes the bank with 19 of each resource and a shuffled deck of 25 development cards.
  8. The system determines the initial player order and enters the setup phase (UC-03).
  9. After successful setup, the system enters the playing phase and begins the first player's turn.
- Alternate Flows:
  - 3.a If the count is not numeric or outside 3–4, the system displays an error and asks again.
  - 4.a If a name is empty or whitespace-only, the system asks for that name again.
  - 8.a If setup is incomplete, the system must remain in the setup phase.
- Postconditions:
  - The board, bank, and players are initialized.
  - Each player has two settlements and two roads, two victory points, and the appropriate starting resources after successful setup.
- Implementation Notes:
  - `GameLoop.readPlayers` validates 3–4 players, trims names, and assigns colors in enumeration order (red, blue, orange, white).
  - `Game` validates that the number of players is between 3 and 4.
  - `GameLoop.run()` randomizes the initial player order before constructing the game.
  - `GameLoop.run()` invokes `runSetup()` after `startGame()` and before `completeSetup()`.
  - `Game.completeSetup()` rejects attempts to enter `PLAYING` before both setup rounds are finished.
  - `ui.Main.main()` initializes and launches the console game loop.
- Related tests: `GameLoopTest`, `GameTest`, `GameSetupTest`, `BoardTest`, `BankTest`.

# User Story: Configure the Game Language

As a player, I want to select my preferred language so that game instructions and messages are understandable.

Acceptance Criteria:
1. The system displays the configured languages as numbered choices.
2. English and Japanese are available.
3. Invalid choices cause the system to display an error and allow another attempt.
4. Subsequent game-loop prompts and messages use the selected language.

## Use Case 2: Select Language

- Actor: Player
- Preconditions: The game loop has started; the language catalog is available.
- Main Flow:
  1. The system displays the available languages.
  2. The player enters the number of the preferred language.
  3. The system loads that language's messages.
  4. The system continues to player registration using those messages.
- Alternate Flows:
  - 2.a If the input is blank, nonnumeric, or outside the available choices, the system displays an error and accepts another choice.
- Postconditions: The selected language is used for subsequent console prompts.
- Implementation Notes: Implemented by `GameLoop`, `LanguageSelector`, `LanguageCatalog`, and `Messages`. The current console prompts, including setup, building, trading, harbors, development-card purchases, and the roll of 7, use the selected language.
- Related tests: `GameLoopTest`, `LanguageSelectorTest`, `LanguageCatalogTest`, `MessagesTest`.

# User Story: Place Starting Pieces

As a player, I want to choose legal starting settlement and road locations so that I can establish my position on the board.

Acceptance Criteria:
1. Setup has two rounds: forward player order followed by reverse order.
2. Each player places one settlement and one connected road per round for free.
3. A settlement must be on an unoccupied board vertex, with no building at any adjacent vertex.
4. A road must be on an unoccupied board edge touching the newly placed settlement.
5. Each settlement grants one victory point; only the second settlement grants starting resources.
6. Setup cannot finish until all players have completed both rounds.

## Use Case 3: Place Initial Settlements and Roads

- Actor: Current setup player
- Preconditions: Game phase is `SETUP`; the current setup player has a placement remaining.
- Main Flow:
  1. The system presents the legal settlement vertices.
  2. The player selects a vertex.
  3. The system validates and records the settlement and adds one victory point.
  4. During the second round, the system transfers one resource per adjacent productive hex from the bank to the player.
  5. The system presents legal road edges touching the settlement.
  6. The player selects an edge, and the system records the road.
  7. The system advances to the next setup player, reversing order after round one.
  8. After both rounds, the system enters `PLAYING`.
- Alternate Flows:
  - 2.a Invalid, occupied, or adjacent-to-building vertex: reject and request another selection.
  - 2.b Another settlement is attempted before the required road, or after both setup rounds are complete: reject the placement.
  - 6.a Road selected before a settlement, outside the board, already occupied, or not touching the new settlement: reject and request a legal edge.
  - 8.a If any required setup placement remains, reject completion and keep the game in `SETUP`.
- Postconditions: Every player has exactly two settlements, two roads, two victory points, and starting resources; normal turns may begin.
- Implementation Notes:
  - `Game` manages two setup rounds in forward and reverse player order.
  - `Game.placeSettlement()` validates the setup phase, placement completion, placement sequencing, board membership, occupancy, and the distance rule.
  - `Game.placeRoad()` requires a pending settlement and validates board membership, connectivity to that settlement, and road occupancy.
  - `Game.legalSetupSettlements()` and `Game.legalSetupRoads()` filter available placements by phase, setup completion, and the required piece type; road options also exclude occupied edges.
  - Setup placements are free. Each settlement grants one victory point. Only the second settlement grants one resource per adjacent productive hex, transferred from the bank. Desert hexes grant nothing.
  - `Game.completeSetup()` rejects premature completion and transitions to `PLAYING` only after both rounds have finished.
  - `GameLoop.runSetup()` presents numbered legal placement options, processes player selections, and completes both rounds before normal turns begin.
- Related tests: `GameTest`, `GameSetupTest`, `GameLoopTest`, `BoardTest`, `PlayerTest`, `IntersectionsTest`.

# User Story: Collect Resources During Gameplay

As a player, I want dice rolls to generate resources for eligible buildings so that I can afford purchases and expand my position.

Acceptance Criteria:
1. The system rolls two six-sided dice once at the start of a turn.
2. Each productive hex matching the roll produces its terrain resource, unless blocked by the robber.
3. Each adjacent settlement receives one resource and each adjacent city receives two.
4. If the bank cannot satisfy all claims for a resource, no player receives that resource, except that a sole claimant receives what remains.
5. Rolling seven produces no resources and invokes the robber flow (UC-08).

## Use Case 4: Roll Dice and Collect Resources

- Actor: Current player
- Preconditions: Game phase is `PLAYING`; a new turn begins.
- Main Flow:
  1. The system announces the current player and rolls the dice.
  2. The system displays the total.
  3. For a non-seven roll, the system identifies matching, unblocked productive hexes and adjacent owners.
  4. The system calculates resource claims, checks bank availability, and distributes resources to eligible players.
  5. The current player proceeds to turn actions.
- Alternate Flows:
  - 3.a If seven is rolled, skip production and invoke UC-08.
  - 3.b Desert and robber-occupied hexes produce no resources.
  - 4.a Apply the bank shortage rule for the affected resource.
- Postconditions: Eligible players' hands and bank balances reflect the distribution.
- Implementation Notes: `GameLoop.playTurn` announces the current player, rolls two dice, displays the total, calls `Game.distributeResources`, prints the hand, and then opens the turn menu. Distribution pays lumber, brick, ore, grain, and wool. Desert hexes and robber-blocked hexes pay nothing. A settlement receives 1 card and a city receives 2. If the bank cannot cover every claim for one resource, nobody receives it, unless there is a single claimant, who receives whatever remains. A roll of 7 pays nothing and starts UC-08 before the turn menu. The prompts are `robber.discard`, `robber.hex`, and `robber.steal` in the selected language.
- Related tests: `DiceTest`, `GameTest`, `GameLoopTest`, `HexTest`, `BoardTest`, `BankTest`.

# User Story: Expand the Player's Position

As a player, I want to spend resources to build roads, settlements, and cities so that I can extend my network, collect more resources, and earn victory points.

Acceptance Criteria:
1. Purchases may occur during the current player's turn, after the dice/robber resolution.
2. A road costs 1 brick and 1 lumber; a settlement costs 1 brick, 1 lumber, 1 wool, and 1 grain; a city costs 3 ore and 2 grain.
3. The system validates the entire cost and placement before changing the player's hand, the bank, or the board.
4. Roads connect to the player's existing network and cannot occupy an occupied edge or continue through an opposing building.
5. New settlements obey the distance rule and connect to the player's road network.
6. A city replaces one of the current player's settlements.
7. A player has at most 15 roads, 5 settlements, and 4 cities in play; upgrading a settlement returns that settlement piece to the supply.
8. A settlement adds one victory point, a city adds one additional point, and a road adds no immediate point.

## Use Case 5: Build Road

- Actor: Current player
- Preconditions: Game phase is `PLAYING`; turn actions are available.
- Main Flow:
  1. The player selects Build Road.
  2. The system presents legal unoccupied edges connected to the player's network.
  3. The player selects an edge.
  4. The system validates placement, remaining pieces, and the required resources.
  5. The system transfers 1 brick and 1 lumber to the bank and records the road.
  6. The system reevaluates Longest Road eligibility (UC-12).
- Alternate Flows:
  - 3.a Invalid, occupied, or disconnected edge: reject the selection without changing state.
  - 4.a Insufficient resources or no road pieces remaining: reject the purchase without deducting resources.
- Postconditions: One road is added, the appropriate resources are paid, and the turn continues.
- Implementation Notes: `Game.buildRoad` checks the playing phase, `legalRoads()`, the 15-road limit, and the full cost before paying 1 brick and 1 lumber and recording the road. Menu choice 3 lists those edges and builds the selected one. A rejected build prints `turn.cannot` and leaves the hand unchanged. After the road is placed, `Game.longestRoadLength` measures that player's longest continuous route. A route of 5 or more calls `endGame`. The console then prints `game.longestRoadWinner` and stops. This does not award 2 victory points and does not compare the route with another player's road.
- Related tests: `GameTest`, `GameLoopTest`, `LongestRoadTest`, `GameRulesTest`, `PlayerTest`, `IntersectionsTest`.

## Use Case 6: Build Settlement

- Actor: Current player
- Preconditions: Game phase is `PLAYING`; turn actions are available.
- Main Flow:
  1. The player selects Build Settlement.
  2. The system presents unoccupied vertices satisfying distance and road-connection rules.
  3. The player chooses a vertex.
  4. The system validates placement, available pieces, and the required resources.
  5. The system transfers 1 brick, 1 lumber, 1 wool, and 1 grain to the bank.
  6. The system records the settlement and awards one victory point.
- Alternate Flows:
  - 3.a Occupied, adjacent-to-building, disconnected, or off-board vertex: reject without changing state.
  - 4.a Insufficient resources or pieces: reject without deducting resources.
- Postconditions: One settlement and one victory point are added; the turn continues.
- Implementation Notes: `Game.buildSettlement` checks the playing phase, `legalSettlements()`, the 5-settlement limit, and the full cost before paying and awarding 1 victory point. Menu choice 4 lists those vertices. A rejected build prints `turn.cannot` and leaves the hand unchanged.
- Related tests: `GameTest`, `GameLoopTest`, `GameRulesTest`, `PlayerTest`, `IntersectionsTest`.

## Use Case 7: Upgrade Settlement to City

- Actor: Current player
- Preconditions: Game phase is `PLAYING`; the player owns at least one settlement.
- Main Flow:
  1. The player selects Build City.
  2. The system presents the player's existing settlements.
  3. The player chooses one settlement.
  4. The system validates ownership, city piece availability, and resources.
  5. The system transfers 3 ore and 2 grain to the bank.
  6. The system replaces the settlement with a city at the same vertex, returns the settlement piece to the player's supply, and adds one victory point.
- Alternate Flows:
  - 3.a The selected vertex does not contain the player's settlement: reject without changing state.
  - 4.a Insufficient resources or cities remaining: reject without deducting resources.
- Postconditions: The player owns one fewer settlement and one more city, earns one additional victory point, and may collect two resources per adjacent productive hex on future matching rolls.
- Implementation Notes: `Game.buildCity` checks the playing phase, ownership of a settlement at the vertex, the 4-city limit, and the full cost before replacing that settlement with a city and awarding 1 victory point. Menu choice 5 lists the player's settlements. A later matching roll pays 2 for that city. A rejected upgrade prints `turn.cannot` and leaves the hand unchanged.
- Related tests: `GameTest`, `GameLoopTest`, `GameRulesTest`, `PlayerTest`, `IntersectionsTest`.

# User Story: Resolve the Robber

As a player, I want to resolve a roll of seven and move the robber so that the appropriate players discard resources and a hex's production is blocked.

Acceptance Criteria:
1. A roll of seven produces no resources.
2. Every player holding more than seven resources discards half, rounded down, to the bank.
3. The current player moves the robber to a different board hex.
4. If an eligible opponent adjacent to that hex holds resources, the current player steals one randomly selected resource from a chosen eligible opponent.
5. The robber blocks production on its current hex until moved again.

## Use Case 8: Handle a Roll of Seven and Move Robber

- Actor: Current player; affected players
- Preconditions: The current player rolled seven.
- Main Flow:
  1. The system skips resource production and calculates each player's discard requirement.
  2. Affected players choose resources to discard; the system returns them to the bank.
  3. The current player selects a different board hex.
  4. The system moves the robber to that hex.
  5. The current player selects an eligible opponent with resources, if one exists.
  6. The system randomly transfers one resource from that opponent to the current player.
  7. Normal turn actions resume.
- Alternate Flows:
  - 2.a A player has seven or fewer resources: no discard required.
  - 2.b Incorrect discard amount or unavailable resources: reject and request a valid selection.
  - 3.a Target is outside the board or already contains the robber: request another hex.
  - 5.a No eligible opponent has resources: skip stealing.
- Postconditions: Required resources are discarded, the robber occupies its new hex, and any valid theft is resolved.
- Implementation Notes: On a roll of 7, `GameLoop` discards before moving the robber. A hand of 7 or fewer is not prompted. A larger hand discards half its cards, rounded down, one held resource at a time, and each card returns to the bank. A resource the player does not hold prints `setup.invalid` and does not count. The current player then chooses a hex other than the robber's current hex. Opponents with a building on the new hex and at least one card are listed; an empty list skips theft. The stolen card is chosen with the loop's `Random` in `ResourceType` order. Prompts use `robber.discard`, `robber.hex`, and `robber.steal`.
- Related tests: `GameLoopTest`, `GameRulesTest`, `BoardTest`, `HexTest`, `ResourceHandTest`.

# User Story: Trade Resources

As a player, I want to exchange resources with other players or the bank so that I can acquire the resources needed for purchases.

Acceptance Criteria:
1. Only the current player initiates a trade during the action phase.
2. A domestic trade requires mutual consent and sufficient resources from both parties.
3. Maritime trades use the standard 4:1 bank rate or an applicable harbor rate (3:1 or resource-specific 2:1).
4. Invalid or rejected trades leave all balances unchanged.

## Use Case 9: Trade Resources

- Actor: Current player; another player for domestic trades
- Preconditions: Game phase is `PLAYING`; turn actions are available.
- Main Flow:
  1. The current player selects a domestic or maritime trade.
  2. The player specifies the offered and requested resources.
  3. For a domestic trade, another player accepts the offer. For a maritime trade, the system validates the exchange rate and bank supply.
  4. The system validates available resources and performs the exchange.
  5. The system updates both balances and returns to the action phase.
- Alternate Flows:
  - 3.a The other player rejects the offer: cancel or revise the offer.
  - 3.b Invalid bank rate or insufficient bank supply: reject without changing balances.
  - 4.a Insufficient offered resources: reject without changing balances.
- Postconditions: A successful trade exchanges the specified resources; otherwise no state changes.
- Implementation Notes:
  - `Game` validates that trades are initiated by the current
    player during the `PLAYING` phase.
  - `TradeActions` validates trade participants, resource amounts,
    and resource availability before executing transactions.
  - `HarborGenerator` generates nine coastal harbors, including
    four general harbors and one harbor for each resource type.
  - `HarborTradeRates` determines the best applicable exchange
    rate based on the player's settlement and city locations.
    Standard bank trades use a 4:1 rate, general harbors provide
    a 3:1 rate, and matching resource-specific harbors provide
    a 2:1 rate.
  - `GameLoop` displays harbor information alongside settlement
    locations and displays the applicable bank exchange rate.
  - Domestic trades require acceptance from the receiving player
    before resources are exchanged.
  - Invalid and rejected trades leave resource balances unchanged.
  - Trade prompts and harbor descriptions support English and Japanese.
- Related tests: `GameTest`, `GameTradeTest`, `TradeActionsTest`,
  `HarborTradeRatesTest`, `HarborGeneratorTest`, `BoardTest`,
  `GameLoopTest`.

# User Story: Use Development Cards

As a player, I want to buy and play development cards so that I can gain strategic advantages and victory points.

Acceptance Criteria:
1. A development card costs 1 ore, 1 wool, and 1 grain.
2. The bank draws from its shuffled deck; a purchase fails if resources are insufficient or the deck is empty.
3. Non-victory-point development cards cannot be played on their purchase turn, cannot be replayed, and are limited to one per turn.
4. Knight moves the robber and permits eligible theft; Road Building grants up to two legal free roads; Year of Plenty grants two available bank resources; Monopoly collects all opponents' resources of one selected type.
5. Victory Point cards contribute to the owner's score without being played as action cards.

## Use Case 10: Buy Development Card

- Actor: Current player
- Preconditions: Game phase is `PLAYING`; turn actions are available.
- Main Flow:
  1. The player selects Buy Development Card.
  2. The system checks that the deck is nonempty and the player can afford the purchase.
  3. The system transfers 1 ore, 1 wool, and 1 grain to the bank.
  4. The system draws a card, records its purchase turn, and adds it to the player's hand without revealing it to opponents.
- Alternate Flows:
  - 2.a Empty deck or insufficient resources: reject without charging the player.
- Postconditions: The deck has one fewer card and the player owns the purchased card.
- Implementation Notes:
  - `Game.buyDevelopmentCard` requires the `PLAYING` phase
    and a nonempty development card deck.
  - The current player pays 1 ore, 1 grain, and 1 wool
    before drawing a development card from the bank.
  - The purchased card records the current turn number
    and is added to the player's development card inventory.
  - An invalid game phase, empty deck, or insufficient
    resources results in an `IllegalStateException`
    without changing game state.
  - Menu choice 8 in `GameLoop` allows the current player
    to purchase a development card.
  - Successful purchases display `turn.boughtCard` and
    `turn.status` without revealing the purchased card type
    to opponents.
  - Failed purchases display `turn.cannot`.
  - Purchase confirmation messages support English and Japanese.
- Related tests: `GameTest`, `GameLoopTest`, `PlayerTest`,
  `DevelopmentCardTest`, `BankTest`.

## Use Case 11: Play Development Card

- Actor: Current player
- Preconditions: The player owns an eligible, unused non-victory-point card from an earlier turn and has not played another action card this turn.
- Main Flow:
  1. The player selects an eligible card.
  2. The system validates the card type, purchase turn, unused status, and per-turn limit.
  3. The player chooses the required targets or resources for the card effect.
  4. The system validates and resolves the effect:
     - Knight: move the robber and resolve theft as applicable; update Knight count.
     - Road Building: place up to two legal roads without paying resources.
     - Year of Plenty: take two resources of the player's choice from the bank.
     - Monopoly: take all resources of the selected type from opponents.
  5. The system marks the card played and updates applicable awards.
- Alternate Flows:
  - 2.a Card was purchased this turn, already played, is a Victory Point card, or another action card was played this turn: reject.
  - 3.a Illegal target or unavailable bank resources: request a legal selection.
  - 4.a Victory Point cards are counted toward victory rather than played as action cards.
- Postconditions: The selected effect occurs once and the card cannot be played again.
- Implementation Notes: `DevelopmentCard` enforces purchase-turn and replay restrictions. `GameRules.canPlayDevelopmentCard` checks the per-turn limit, but action methods do not themselves track or enforce that limit. `DevelopmentCardActions` implements Year of Plenty, Monopoly, and Knight robber movement. Players now hold bought cards (UC-10). Knight theft and tracking, Road Building, Victory Point scoring, and console integration remain incomplete.
- Related tests: `DevelopmentCardActionsTest`, `DevelopmentCardTest`, `GameRulesTest`.

# User Story: Earn Special Awards

As a player, I want my longest road and played Knights to be evaluated so that I receive the appropriate special victory point awards.

Acceptance Criteria:
1. Longest Road requires a continuous route of at least five roads; a challenger must exceed the current holder's length.
2. Largest Army requires at least three played Knights; a challenger must exceed the current holder's count.
3. Each award grants two victory points while held; transferring an award removes those points from the previous holder.
4. Reevaluate road ownership after a road is built or interrupted; apply the base-game tie rules.

## Use Case 12: Earn Special Victory Point Awards

- Actor: Current player; system
- Preconditions: A relevant road, settlement, or Knight action has occurred.
- Main Flow:
  1. The system recalculates eligible road lengths or played Knight counts.
  2. The system compares the result against the qualification threshold and current award holder.
  3. The system awards or transfers the corresponding card and adjusts the affected players' victory points.
  4. The system retains the current holder on a tie if that player remains eligible; if road interruption leaves no eligible unique holder and the previous holder is no longer tied for the longest qualifying road, set the award aside until a player qualifies under the base-game rules.
- Alternate Flows:
  - 2.a Qualification threshold not met: no new award.
  - 2.b A challenger ties the current holder: no transfer if the holder remains eligible.
- Postconditions: Award ownership and associated points reflect the game state.
- Implementation Notes: `Game.longestRoadLength` walks one player's own roads and returns the longest continuous route. `Game.buildRoad` ends the game when that length reaches 5. An opponent's settlement does not break the route. `GameRules` still only answers whether one length or knight count beats a holder. Award ownership, the 2 victory points, tie handling, and Largest Army are not implemented.
- Related tests: `LongestRoadTest`, `GameRulesTest`.

# User Story: Manage Turns and Game Completion

As a player, I want the game to advance between players, recognize the winner, and allow quitting so that gameplay has a clear beginning and end.

Acceptance Criteria:
1. The system announces each player's turn and dice result.
2. An invalid menu choice does not advance the turn.
3. Ending a turn advances to the next player if the current player has not won; after the last player, order wraps to the first player.
4. A player with at least ten victory points during their own turn wins.
5. The system announces the winner and stops gameplay.
6. The player may quit from the turn menu without declaring a winner.

## Use Case 13: End Turn

- Actor: Current player
- Preconditions: Game phase is `PLAYING`; the turn menu is available.
- Main Flow:
  1. The player enters `1` (End turn).
  2. The system checks whether the current player's victory points meet the winning threshold.
  3. If the player has fewer than ten points, the system advances to the next player in order.
  4. The next turn begins; after the last player, the first player becomes current.
- Alternate Flows:
  - 1.a Invalid or unsupported menu input: display an error and show the menu again without advancing.
  - 2.a The player has at least ten points: invoke UC-14 instead of advancing.
- Postconditions: The next player is current or the game is finished.
- Implementation Notes: Menu choice 1 calls `Game.advanceTurn`, which moves to the next player and wraps after the last player. It does not check victory points. A player with 10 points stays in `PLAYING`, and the turn advances. An invalid menu choice prints `turn.invalid` and does not advance.
- Related tests: `GameLoopTest`, `GameTest`, `GameRulesTest`.

## Use Case 14: Win Game

- Actor: Current player; system
- Preconditions: Game phase is `PLAYING`; the current player has at least ten victory points, including applicable awards and Victory Point cards.
- Main Flow:
  1. The system evaluates the current player's score.
  2. The system records the current player as the winner.
  3. The system changes the phase to `FINISHED` and displays the player's name and victory point total.
  4. The game loop terminates without starting another turn.
- Alternate Flows:
  - 1.a Fewer than ten points: gameplay continues.
  - 1.b The threshold is reached outside the player's own turn: do not declare that player the winner until their turn.
- Postconditions: The winner is recorded, the phase is `FINISHED`, and no further turns are played.
- Implementation Notes: The console does not declare a winner from the stored victory-point total. Settlements and cities still add to that total, but End turn does not read it. `Game.buildRoad` ends the game when the current player's longest continuous road reaches 5. `GameLoop` then prints `game.longestRoadWinner` with that length and stops. Longest Road is not a separate award of 2 points. Largest Army and victory-point cards are not included. `Game.endGame` records a participant as the winner and does not check the score itself.
- Related tests: `GameLoopTest`, `LongestRoadTest`, `GameTest`, `GameRulesTest`.

## Use Case 15: Quit Game

- Actor: Current player
- Preconditions: The turn menu is available.
- Main Flow:
  1. The player enters `2` (Quit).
  2. The system displays a goodbye message in the selected language.
  3. The game loop terminates.
- Alternate Flows:
  - 1.a Invalid or unsupported selection: display an error and allow another selection.
- Postconditions: No additional turns are played and no winner is declared by the quit action.
- Implementation Notes: Implemented in `GameLoop.playTurn`. Quitting does not currently change the domain phase to `FINISHED` or advance the current player; persistence/resume is not implemented.
- Related tests: `GameLoopTest`.
