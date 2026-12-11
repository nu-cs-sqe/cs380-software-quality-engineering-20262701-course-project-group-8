# BVA Analysis: `DevelopmentCardActions`

## Design Under Test

```java
public class DevelopmentCardActions {
    public DevelopmentCardActions(GameRules rules, Bank bank)
    public DevelopmentCard buyDevelopmentCard(ResourceHand hand, int currentTurn)
    public void playYearOfPlenty(DevelopmentCard card, int currentTurn, ResourceHand hand,
                                 ResourceType first, ResourceType second)
    public int playMonopoly(DevelopmentCard card, int currentTurn, ResourceHand hand,
                            List<ResourceHand> otherHands, ResourceType type)
    public void playKnight(DevelopmentCard card, int currentTurn, Board board, Hex target)
    public int countVictoryPoints(List<DevelopmentCard> cards)
}
```

- `null` arguments -> `NullPointerException`.
- Buying costs 1 ORE, 1 GRAIN, 1 WOOL (from `GameRules`). The payment goes back to the Bank through `GameRules.payCost` and the top card is drawn with `turnPurchased = currentTurn`. `Game.buyDevelopmentCard` uses this method for the current player.
- `currentTurn` < 0 when buying -> `IllegalArgumentException`.
- Buying fails without changing anything if the hand cannot afford it (`Hand cannot afford DEVELOPMENT_CARD`), the deck is empty (`Error: No development cards left`, `Bank.NO_DEVELOPMENT_CARDS_MESSAGE`), or the bank cannot hold the payment (`Error: Bank cannot receive payment`) -> `IllegalStateException`.
- Playing a card of the wrong type -> `IllegalArgumentException`.
- Playing a card that cannot be played this turn -> `IllegalStateException`.
- A failed play changes nothing: no resources move and the card is not marked as played.
- Year of Plenty: take any 2 resources from the Bank (they may be the same type).
- Monopoly: take every card of `type` from each other hand and return the total taken. `otherHands` must not contain `hand` -> `IllegalArgumentException`.
- Knight: move the robber on `board` to `target` and mark the card as played. Moving the robber to the hex it is already on, or to a hex that is not on `board` -> `IllegalArgumentException` (from `Board.moveRobber`). Stealing a card from a player next to `target` is done separately with `ResourceHand.removeRandom`, because choosing the victim needs the board geometry.
- Victory Point: the card is never played (`DevelopmentCard.canBePlayed` is always false for it). Each `VICTORY_POINT` card in `cards` is worth 1 point, and other card types are worth 0. The Bank holds 5 Victory Point cards, so the count is at most 5. A `null` element in `cards` -> `NullPointerException`.

## Step 1-3: Analysis

### Method: `DevelopmentCardActions(GameRules rules, Bank bank)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `rules` | Pointer | `null`, non-null |
| Input | `bank` | Pointer | `null`, non-null |
| Output | new object, or exception | Cases | created, `NullPointerException` |

### Method: `buyDevelopmentCard(ResourceHand hand, int currentTurn)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `hand` | Pointer | `null`, non-null |
| Input | `currentTurn` | Interval [0, ∞) | -1, 0 |
| Input | hand resources | Cases | one short of the cost, exactly the cost, more than the cost |
| Input | deck size | Interval [0, 25] | 0, 1 |
| Input | bank stock of a cost resource | Interval [0, 19] | 18, 19 |
| Output | | Cases | card returned, `NullPointerException`, `IllegalArgumentException`, `IllegalStateException` |

### Method: `playYearOfPlenty(DevelopmentCard card, int currentTurn, ResourceHand hand, ResourceType first, ResourceType second)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `card`, `hand`, `first`, `second` | Pointer | `null`, non-null |
| Input | `card` type | Cases | `YEAR_OF_PLENTY`, other |
| Input | card playable | Boolean | playable, not playable (same turn as purchase) |
| Input | `first`, `second` | Cases | same type, different types |
| Input | Bank count of the requested type | Interval [needed, 19] | needed - 1, needed |
| Output | | Cases | hand +2, `NullPointerException`, `IllegalArgumentException`, `IllegalStateException` |

### Method: `playMonopoly(DevelopmentCard card, int currentTurn, ResourceHand hand, List<ResourceHand> otherHands, ResourceType type)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `card`, `hand`, `otherHands`, `type` | Pointer | `null`, non-null |
| Input | `card` type | Cases | `MONOPOLY`, other |
| Input | card playable | Boolean | playable, not playable (same turn as purchase) |
| Input | `otherHands` | Collection | empty, 1 hand, many hands, contains `hand` |
| Input | other hands' count of `type` | Interval [0, ∞) | 0, 1, many |
| Output | total taken | Interval [0, ∞) / exception | 0, 1, many, `NullPointerException`, `IllegalArgumentException`, `IllegalStateException` |

### Method: `playKnight(DevelopmentCard card, int currentTurn, Board board, Hex target)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `card` type | Cases | `KNIGHT`, other |
| Input | card playable | Boolean | playable, not playable (same turn as purchase), not playable (already played) |
| Input | `target` | Cases | hex that has the robber, other hex on `board`, hex not on `board` |
| Output | | Cases | robber moved and card played, `IllegalArgumentException`, `IllegalStateException` |

### Method: `countVictoryPoints(List<DevelopmentCard> cards)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `cards` | Pointer | `null`, non-null |
| Input | `cards` | Collection | empty, 1 card, many cards, contains a `null` element |
| Input | card types in `cards` | Cases | only `VICTORY_POINT`, no `VICTORY_POINT`, mixed |
| Input | number of `VICTORY_POINT` cards | Interval [0, 5] | 0, 1, 5 |
| Output | points | Interval [0, 5] / exception | 0, 1, many, 5, `NullPointerException` |

## Step 4: Test Cases

### Method under test: `DevelopmentCardActions(GameRules rules, Bank bank)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 1  | `rules = null` or `bank = null` | `NullPointerException` | :white_check_mark: |

### Method under test: `buyDevelopmentCard(ResourceHand hand, int currentTurn)` (unless a case says otherwise, the Bank first gives the hand its resources, so the Bank can accept the payment)
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 2  | `hand = null`, `currentTurn = 0` | `NullPointerException` | :white_check_mark: |
| Test Case 3  | Hand has 1 ORE, 1 GRAIN, 1 WOOL, `currentTurn = -1` | `IllegalArgumentException`, hand and deck unchanged | :white_check_mark: |
| Test Case 4  | Hand has 1 ORE, 1 GRAIN, 0 WOOL, `currentTurn = 0` | `IllegalStateException` with `Hand cannot afford DEVELOPMENT_CARD`, hand unchanged, deck still 25 | :white_check_mark: |
| Test Case 5  | Hand has 1 ORE, 1 GRAIN, 1 WOOL, `currentTurn = 0` | Returns a card with `turnPurchased = 0`; hand empty; Bank back to 19 of each; deck 24 | :white_check_mark: |
| Test Case 6  | Hand has 2 ORE, 2 GRAIN, 2 WOOL, `currentTurn = 0` | Hand left with 1 ORE, 1 GRAIN, 1 WOOL | :white_check_mark: |
| Test Case 7  | Deck has 1 card, hand has 1 ORE, 1 GRAIN, 1 WOOL | Returns a card, deck 0 | :white_check_mark: |
| Test Case 8  | Deck empty, hand has 1 ORE, 1 GRAIN, 1 WOOL | `IllegalStateException` with `Error: No development cards left`, hand unchanged | :white_check_mark: |
| Test Case 38 | Bank already holds 19 ORE. Hand has 1 ORE, 1 GRAIN, and 1 WOOL that were not taken from the bank. `currentTurn = 0` | `IllegalStateException` with `Error: Bank cannot receive payment`. Hand and deck unchanged | :white_check_mark: |

### Method under test: `playYearOfPlenty(DevelopmentCard card, int currentTurn, ResourceHand hand, ResourceType first, ResourceType second)` (card bought on turn 3, `currentTurn = 4`, full Bank, empty hand unless stated)
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 9  | Any one of `card`, `hand`, `first`, `second` is `null` | `NullPointerException` | :white_check_mark: |
| Test Case 10 | `card` is `MONOPOLY` | `IllegalArgumentException`, nothing changes | :white_check_mark: |
| Test Case 11 | `YEAR_OF_PLENTY`, `currentTurn = 3` | `IllegalStateException`, nothing changes, card not played | :white_check_mark: |
| Test Case 12 | `YEAR_OF_PLENTY`, `BRICK` + `ORE` | Hand 1 BRICK, 1 ORE; Bank 18 BRICK, 18 ORE; card played | :white_check_mark: |
| Test Case 13 | `YEAR_OF_PLENTY`, `BRICK` + `BRICK` | Hand 2 BRICK; Bank 17 BRICK; card played | :white_check_mark: |
| Test Case 14 | `YEAR_OF_PLENTY`, Bank has exactly 2 BRICK, `BRICK` + `BRICK` | Hand 2 BRICK; Bank 0 BRICK; card played | :white_check_mark: |
| Test Case 15 | `YEAR_OF_PLENTY`, Bank has 1 BRICK, `BRICK` + `BRICK` | `IllegalStateException`, nothing changes, card not played | :white_check_mark: |
| Test Case 16 | `YEAR_OF_PLENTY`, Bank has 0 ORE, `BRICK` + `ORE` | `IllegalStateException`, no BRICK given either, card not played | :white_check_mark: |

### Method under test: `playMonopoly(DevelopmentCard card, int currentTurn, ResourceHand hand, List<ResourceHand> otherHands, ResourceType type)` (card bought on turn 3, `currentTurn = 4`, `type = WOOL`, empty hand unless stated)
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 17 | Any one of `card`, `hand`, `otherHands`, `type` is `null` | `NullPointerException` | :white_check_mark: |
| Test Case 18 | `card` is `YEAR_OF_PLENTY` | `IllegalArgumentException`, nothing moves | :white_check_mark: |
| Test Case 19 | `MONOPOLY`, `currentTurn = 3` | `IllegalStateException`, nothing moves, card not played | :white_check_mark: |
| Test Case 20 | `MONOPOLY`, `otherHands` contains `hand` | `IllegalArgumentException`, nothing moves, card not played | :white_check_mark: |
| Test Case 21 | `MONOPOLY`, `otherHands` empty | Returns 0, card played | :white_check_mark: |
| Test Case 22 | `MONOPOLY`, 1 other hand with 0 WOOL | Returns 0, hand unchanged, card played | :white_check_mark: |
| Test Case 23 | `MONOPOLY`, 1 other hand with 1 WOOL | Returns 1; other hand 0 WOOL; hand 1 WOOL; card played | :white_check_mark: |
| Test Case 24 | `MONOPOLY`, hand has 1 WOOL, 3 other hands with 0, 2, 5 WOOL and 1 BRICK each | Returns 7; other hands 0 WOOL and still 1 BRICK; hand 8 WOOL; card played | :white_check_mark: |

### Method under test: `playKnight(DevelopmentCard card, int currentTurn, Board board, Hex target)` (card bought on turn 3, `currentTurn = 4`, robber starts on the desert, `target` is a non-desert hex on `board` unless stated)
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 25 | `card` is `MONOPOLY` | `IllegalArgumentException`, robber still on the desert, card not played | :white_check_mark: |
| Test Case 26 | `KNIGHT`, `currentTurn = 3` | `IllegalStateException`, robber still on the desert, card not played | :white_check_mark: |
| Test Case 27 | `KNIGHT` already played on turn 4, played again on turn 5 | `IllegalStateException`, robber stays where the first play moved it | :white_check_mark: |
| Test Case 28 | `KNIGHT`, `target` is the desert (the robber's current hex) | `IllegalArgumentException`, robber still on the desert, card not played | :white_check_mark: |
| Test Case 29 | `KNIGHT`, `target` is a hex from a different `Board` | `IllegalArgumentException`, robber still on the desert, card not played | :white_check_mark: |
| Test Case 30 | `KNIGHT`, valid `target` | Robber on `target`, desert no longer has the robber, card played | :white_check_mark: |

### Method under test: `countVictoryPoints(List<DevelopmentCard> cards)` (every card bought on turn 3 unless stated)
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 31 | `cards = null` | `NullPointerException` | :white_check_mark: |
| Test Case 32 | `cards` is empty | Returns 0 | :white_check_mark: |
| Test Case 33 | `cards` has 1 `VICTORY_POINT` | Returns 1 | :white_check_mark: |
| Test Case 34 | `cards` has 1 `KNIGHT` and 1 `MONOPOLY`, no `VICTORY_POINT` | Returns 0 | :white_check_mark: |
| Test Case 35 | `cards` has 2 `VICTORY_POINT`, 1 `KNIGHT` already played on turn 4, and 1 `YEAR_OF_PLENTY` | Returns 2, the played `KNIGHT` adds nothing | :white_check_mark: |
| Test Case 36 | `cards` has all 5 `VICTORY_POINT` cards | Returns 5 | :white_check_mark: |
| Test Case 37 | `cards` has 1 `VICTORY_POINT` and 1 `null` element | `NullPointerException` | :x: |
