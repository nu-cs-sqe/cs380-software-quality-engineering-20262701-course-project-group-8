# BVA Analysis: `TradeActions`

## Design Under Test

​```java
public class TradeActions {
    public TradeActions(List<Player> players)

    public void trade(Player giver, ResourceType give,
        int giveAmount, Player receiver,
        ResourceType receive, int receiveAmount)

    public void tradeWithBank(Player player,
        ResourceType offer, ResourceType request, Bank bank)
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

### Method under test: `tradeWithBank()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 13 | Player does not belong to the game | IllegalArgumentException; hand and bank remain unchanged | :x: |
| Test Case 14 | Player has 3 offered resources | IllegalStateException; hand and bank remain unchanged | :x: |
| Test Case 15 | Player has exactly 4 offered resources | Player exchanges 4 resources for 1 requested resource | :x: |
| Test Case 16 | Player has 5 offered resources | Trade succeeds; player retains one offered resource | :x: |
| Test Case 17 | Bank has 0 requested resources | IllegalStateException; hand and bank remain unchanged | :x: |
| Test Case 18 | Bank has exactly 1 requested resource | Trade succeeds; bank has 0 requested resources | :x: |
| Test Case 19 | Bank has 2 requested resources | Trade succeeds; bank retains one requested resource | :x: |
| Test Case 20 | Bank holds 14 offered resources | Trade succeeds; bank holds 18 offered resources | :x: |
| Test Case 21 | Bank holds 15 offered resources | Trade succeeds; bank holds 19 offered resources | :x: |
| Test Case 22 | Bank holds 16 offered resources | IllegalStateException; hand and bank remain unchanged | :x: |
| Test Case 23 | Offered and requested resources are the same type | IllegalArgumentException; hand and bank remain unchanged | :x: |