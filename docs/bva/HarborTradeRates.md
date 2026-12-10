# BVA Analysis: `HarborTradeRates`

## Design Under Test

- Players without applicable harbors trade at a 4:1 rate.
- General harbors provide a 3:1 rate.
- Resource-specific harbors provide a 2:1 rate for matching resources.
- Harbor access requires a settlement or city at either endpoint.
- The best applicable exchange rate is selected.

## Step 1-3: Analysis

| | Description | Category | Boundary Values |
|---|---|---|---|
| A | Number of accessible harbors | Range | 0, 1, multiple |
| B | Harbor type | Discrete | General, resource-specific |
| C | Building at harbor endpoint | Discrete | None, settlement, city |
| D | Offered resource matches harbor type | Discrete | Match, mismatch |

## Step 4: Test Cases

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | Player owns a settlement at a general harbor | Returns 3 | :white_check_mark |
| Test Case 2 | Board has no harbors | Returns 4 | :white_check_mark: |
| Test Case 3 | Player has no buildings at any harbor | Returns 4 | :white_check_mark: |
| Test Case 4 | Player owns a city at the second endpoint of a general harbor | Returns 3 | :white_check_mark: |
| Test Case 5 | Player owns a lumber harbor and offers LUMBER | Returns 2 | :white_check_mark: |
| Test Case 6 | Player owns a lumber harbor and offers BRICK | Returns 4 | :white_check_mark: |
| Test Case 7 | Player owns general and lumber harbors and offers LUMBER | Returns 2 | :white_check_mark: |
| Test Case 8 | Player owns general and lumber harbors and offers BRICK | Returns 3 | :white_check_mark: |