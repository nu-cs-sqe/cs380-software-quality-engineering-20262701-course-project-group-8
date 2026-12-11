# BVA Analysis: `RoadNetwork`

## Design Under Test

```java
final class RoadNetwork {
    RoadNetwork(List<Edge> roads)
    int longestLength()
}
```

- `RoadNetwork` is package-private. Only `Game` uses it.
- `RoadNetwork(List<Edge> roads)` stores a copy of one player's roads.
- `longestLength()` returns the number of road segments in the longest continuous road. A segment is counted at most once, so branches do not add up and a closed loop counts every segment once. Buildings on a vertex do not break a road. No roads gives 0.
- `Game.longestRoadLength(Player player)` still checks that the player is in the game, then delegates the path search to this class (Clean Code ch. 10, Single Responsibility Principle). The `Game` longest road tests (TC 137-147) still pass through `Game`.

## Step 1-3: Analysis

### Method: `longestLength()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | number of roads | Interval [0, 15] | 0, 1, 2 |
| Input | road shape | Cases | single chain, two separate roads, branch, closed loop, loop with a tail |
| Output | longest continuous length | Interval [0, 15] | 0, 1, 2, 3, 6, 7 |

## Step 4: Test Cases

### Method under test: `longestLength()`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 1 | No roads | 0 |:white_check_mark:|
| Test Case 2 | 1 road | 1 |:white_check_mark:|
| Test Case 3 | 2 roads sharing a vertex | 2 |:white_check_mark:|
| Test Case 4 | 2 roads that share no vertex | 1 |:white_check_mark:|
| Test Case 5 | A chain of 3 roads plus 1 road branching from the second vertex | 3 |:white_check_mark:|
| Test Case 6 | 6 roads forming a closed loop around one hex | 6 |:white_check_mark:|
| Test Case 7 | The 6-road loop plus 1 road leaving the loop | 7 |:white_check_mark:|
