# BVA Analysis: `RoadNetwork`

## Design Under Test

```java
final class RoadNetwork {
    RoadNetwork(List<Edge> roads, Predicate<Vertex> blocked)
    int longestLength()
}
```

- `RoadNetwork` is package-private. Only `Game` uses it.
- `RoadNetwork(List<Edge> roads, Predicate<Vertex> blocked)` stores a copy of one player's roads and a test for vertices that break a road. `Game` passes a test that is true where an opponent has a settlement or city.
- `longestLength()` returns the number of road segments in the longest continuous road. A segment is counted at most once, so branches do not add up and a closed loop counts every segment once. A blocked vertex breaks a road: a road may end at it but may not pass through it. The player's own buildings do not block. No roads gives 0.
- `Game.longestRoadLength(Player player)` still checks that the player is in the game, then delegates the path search to this class (Clean Code ch. 10, Single Responsibility Principle). The `Game` longest road tests (TC 137-147) still pass through `Game`.

## Step 1-3: Analysis

### Method: `longestLength()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | number of roads | Interval [0, 15] | 0, 1, 2 |
| Input | road shape | Cases | single chain, two separate roads, branch, closed loop, loop with a tail |
| Input | blocked vertex | Cases | none, inside a chain, at a chain end, on a closed loop |
| Output | longest continuous length | Interval [0, 15] | 0, 1, 2, 3, 4, 6, 7 |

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
| Test Case 8 | A chain of 4 roads, the middle vertex is blocked | 2 |:white_check_mark:|
| Test Case 9 | A chain of 4 roads, an end vertex is blocked | 4 |:white_check_mark:|
| Test Case 10 | A chain of 5 roads, blocked at the vertex after the second road | 3 |:white_check_mark:|
| Test Case 11 | 6 roads forming a closed loop, one loop vertex is blocked | 6 |:white_check_mark:|
