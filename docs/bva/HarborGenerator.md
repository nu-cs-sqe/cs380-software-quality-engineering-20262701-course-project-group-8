# BVA Analysis: `HarborGenerator`

## Design Under Test

- Harbors must be placed on coastal edges.
- A coastal edge borders exactly one land hex.
- An interior edge borders two land hexes.
- A standard board contains nine harbors.
- Four harbors are general harbors.
- Five harbors are resource-specific harbors.
- Harbors must not share endpoints.

## Step 1-3: Analysis

### Method: `coastalEdges()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| A | Number of shared land hexes | Discrete | 1, 2 |
| B | Edge location | Discrete | Coastal, interior |

## Step 4: Test Cases

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | Standard 19-hex board contains coastal and interior edges | Returns exactly 30 coastal edges and excludes interior edges | :white_check_mark: |
| Test Case 2 | Harbors are generated on a standard board | Exactly 9 harbors are generated | :white_check_mark: |
| Test Case 3 | Harbors are generated on a standard board | Every harbor is located on a coastal edge | :white_check_mark: |
| Test Case 4 | Harbors are generated on a standard board | No two harbors share an endpoint | :white_check_mark: |
| Test Case 5 | Harbors are generated on a standard board | 4 general harbors and 1 harbor for each resource type | :white_check_mark: |