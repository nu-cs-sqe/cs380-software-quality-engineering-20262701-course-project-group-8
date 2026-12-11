# BVA Analysis: `TradeActions`

## Design Under Test

​```java
public class TradeActions {
    public TradeActions(List<Player> players)

    public void trade(Player giver, ResourceType give,
        int giveAmount, Player receiver,
        ResourceType receive, int receiveAmount)

    public void tradeWithBank(Player player,
        ResourceType offer, ResourceType request, Bank bank,
        List<Harbor> harbors)
}
​```

- `TradeActions` manages domestic and maritime resource exchanges.
- Both participants in a domestic trade must belong to the game.
- Both offered and requested resource amounts must be positive.
- A player cannot trade with themselves.
- Both participants must have sufficient resources before an exchange.
- Bank trading uses the standard 4:1 exchange rate unless an
  applicable harbor provides a better rate.
- Invalid trades must leave all resource balances unchanged.

## Step 1-3: Analysis

### Method: `trade()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| A | Giver membership | Discrete | Member, non-member |
| B | Receiver membership | Discrete | Member, non-member |
| C | Offered amount | Range | -1, 0, 1 |
| D | Requested amount | Range | -1, 0, 1 |
| E | Giver resource count relative to offered amount | Range | amount - 1, amount, amount + 1 |
| F | Receiver resource count relative to requested amount | Range | amount - 1, amount, amount + 1 |
| G | Trading participants | Discrete | Same player, different players |

### Method: `tradeWithBank()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| A | Player membership | Discrete | Member, non-member |
| B | Player's offered resource count | Range | 3, 4, 5 |
| C | Bank's requested resource count | Range | 0, 1, 2 |
| D | Bank's offered resource count | Range | 14, 15, 16 |
| E | Offered and requested resource types | Discrete | Same type, different types |

## Step 4: Test Cases

### Method under test: `trade()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | Giver belongs to the game; receiver does not belong to the game; both have sufficient resources | IllegalArgumentException; both hands remain unchanged | :white_check_mark: |
| Test Case 2 | Requested amount is 0 | IllegalArgumentException; both hands remain unchanged | :white_check_mark: |
| Test Case 3 | Requested amount is -1 | IllegalArgumentException; both hands remain unchanged | :white_check_mark: |
| Test Case 4 | Giver and receiver are the same player | IllegalArgumentException; player's hand remains unchanged | :white_check_mark: |
| Test Case 5 | Giver does not belong to the game | IllegalArgumentException; both hands remain unchanged | :white_check_mark: |
| Test Case 6 | Offered amount is 0 | IllegalArgumentException; both hands remain unchanged | :white_check_mark: |
| Test Case 7 | Offered amount is -1 | IllegalArgumentException; both hands remain unchanged | :white_check_mark: |
| Test Case 8 | Giver has one fewer resource than offered amount | IllegalStateException; both hands remain unchanged | :white_check_mark: |
| Test Case 9 | Receiver has one fewer resource than requested amount | IllegalStateException; both hands remain unchanged | :white_check_mark: |
| Test Case 10 | Both players have exactly the required resources | Resources are exchanged successfully | :white_check_mark: |
| Test Case 11 | Giver has one more resource than offered amount | Trade succeeds; giver retains one offered resource | :white_check_mark: |
| Test Case 12 | Receiver has one more resource than requested amount | Trade succeeds; receiver retains one requested resource | :white_check_mark: |
| Test Case 25 | Giver belongs to the game; receiver does not belong to the game | IllegalArgumentException with message "Error: Receiver must be a player in this game"; both hands remain unchanged | :white_check_mark: |

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 13 | Player does not belong to the game; otherwise valid trade | IllegalArgumentException; hand and bank remain unchanged | :arrows_counterclockwise: |
| Test Case 14 | Player has 3 LUMBER; bank has 15 LUMBER and 1 GRAIN | IllegalStateException; hand and bank remain unchanged | :arrows_counterclockwise: |
| Test Case 15 | Player has 4 LUMBER and 0 GRAIN; bank has 15 LUMBER and 1 GRAIN | Player has 0 LUMBER and 1 GRAIN; bank has 19 LUMBER and 0 GRAIN | :arrows_counterclockwise: |
| Test Case 16 | Player has 5 LUMBER and 0 GRAIN; bank has 14 LUMBER and 2 GRAIN | Player has 1 LUMBER and 1 GRAIN; bank has 18 LUMBER and 1 GRAIN | :arrows_counterclockwise: |
| Test Case 17 | Player has 4 LUMBER; bank has 15 LUMBER and 0 GRAIN | IllegalStateException; hand and bank remain unchanged | :arrows_counterclockwise: |
| Test Case 18 | Player has 4 LUMBER; bank has 16 LUMBER and 1 GRAIN | IllegalStateException; hand and bank remain unchanged | :arrows_counterclockwise: |
| Test Case 19 | Player offers LUMBER and requests LUMBER; player has 4 LUMBER and bank has 15 LUMBER | IllegalArgumentException; hand and bank remain unchanged | :arrows_counterclockwise: |
| Test Case 20 | Player owns a general harbor and has 3 offered resources | Exchanges 3 resources for 1 requested resource | :white_check_mark: |
| Test Case 21 | Player owns a general harbor and has 2 offered resources | IllegalStateException; balances remain unchanged | :white_check_mark: |
| Test Case 22 | Player owns a matching resource-specific harbor and has 2 offered resources | Exchanges 2 resources for 1 requested resource | :white_check_mark: |
| Test Case 23 | Player owns a matching resource-specific harbor and has 1 offered resource | IllegalStateException; balances remain unchanged | :white_check_mark: |
| Test Case 24 | Player owns a nonmatching resource-specific harbor and has 3 offered resources | IllegalStateException; balances remain unchanged | :white_check_mark: |