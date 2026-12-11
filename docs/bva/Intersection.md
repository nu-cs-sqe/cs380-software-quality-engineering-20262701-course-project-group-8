
# BVA Analysis: `Intersections`

## Design Under Test

```java
public class Intersections {
    public Intersections();
    public void addBuilding(Vertex vertex, Building building);
    public Building getBuilding(Vertex vertex);
    public void addRoad(Edge edge);
    public int getBuildingCount(Building building);
    public List<Vertex> getBuildingLocations(Building building);
    public int getRoadCount();
    public List<Edge> getRoadLocations();
}
```

- `Intersections()` constructs an empty collection of buildings and roads.
- `addBuilding(Vertex vertex, Building building)` rejects `null` vertices and buildings with `NullPointerException`. Rejects `Building.ROAD` with `IllegalArgumentException`. Associates a settlement or city with the specified vertex. If a building already exists at the vertex, the existing building is replaced.
- `getBuilding(Vertex vertex)` rejects `null` vertices with `NullPointerException`. Returns the building at the specified vertex, or `null` if no building exists.
- `addRoad(Edge edge)` rejects `null` edges with `NullPointerException`. Adds a road at the specified edge. Adding a duplicate edge does not increase the road count.
- `getBuildingCount(Building building)` rejects `null` buildings with `NullPointerException`. Rejects `Building.ROAD` with `IllegalArgumentException`. Returns the number of buildings of the specified type.
- `getBuildingLocations(Building building)` rejects `null` buildings with `NullPointerException`. Rejects `Building.ROAD` with `IllegalArgumentException`. Returns a defensive copy of the list of vertices occupied by buildings of the specified type, or an empty list if none exist.
- `getRoadCount()` returns the number of unique edges occupied by roads.
- `getRoadLocations()` returns a defensive copy of the list of edges occupied by roads, or an empty list if none exist.

### Current Project Assumptions

- Hex tile positions are represented by `HexCoordinate`.
- Settlements and cities occupy `Vertex` objects.
- Roads occupy `Edge` objects.
- Hex storage, adjacency, and board topology are managed by `Board`.
- Each player owns an independent `Intersections` instance.
- A vertex can contain at most one building.
- An edge can contain at most one road per `Intersections` instance.
- Upgrading a settlement to a city replaces the settlement at the corresponding vertex.
- Duplicate buildings and roads do not increase their respective counts.
- A player can legally own at most 4 cities, 5 settlements, and 15 roads.
- Building limits, board membership, placement legality, and ownership conflicts between players are enforced outside `Intersections`.
- The ordering of returned vertices and edges is unspecified.
- Modifying a returned list does not modify the internal state of `Intersections`.

## Step 1-3: Analysis

### Method: `Intersections()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | None | Cases | No arguments |
| Output | A new `Intersections` object | Cases | Empty building and road collections |
| Output | Instance independence | Cases | Changes to one instance do not affect another instance |

### Method: `addBuilding(Vertex vertex, Building building)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `vertex` | Pointer | `null`, non-null |
| Input | `building` | Pointer | `null`, non-null |
| Input | `building` | Enumeration | `CITY`, `SETTLEMENT`, `ROAD` |
| Input | Existing vertex occupancy | Cases | Unoccupied, occupied by the same building type, occupied by a different building type |
| Output | Entry in the vertex-building mapping | Cases | Building added, existing building replaced, duplicate does not increase count |
| Output | Exception | Cases | `NullPointerException`, `IllegalArgumentException` |

### Method: `getBuilding(Vertex vertex)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `vertex` | Pointer | `null`, non-null |
| Input | Vertex occupancy | Cases | Unoccupied, occupied by `CITY`, occupied by `SETTLEMENT` |
| Output | Building at the specified vertex | Cases | `null`, `CITY`, `SETTLEMENT` |
| Output | Exception | Cases | `NullPointerException` |

### Method: `addRoad(Edge edge)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `edge` | Pointer | `null`, non-null |
| Input | Edge occupancy | Cases | Unoccupied, already occupied |
| Output | Entry in the road collection | Cases | Road added, duplicate ignored |
| Output | Exception | Cases | `NullPointerException` |

### Method: `getBuildingCount(Building building)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `building` | Pointer | `null`, non-null |
| Input | `building` | Enumeration | `CITY`, `SETTLEMENT`, `ROAD` |
| Input | Number of cities | Interval (legal game states) [0, 4] | 0, 1, 3, 4 |
| Input | Number of settlements | Interval (legal game states) [0, 5] | 0, 1, 4, 5 |
| Output | Number of buildings of the specified type | Integer | 0, 1, multiple |
| Output | Exception | Cases | `NullPointerException`, `IllegalArgumentException` |

### Method: `getBuildingLocations(Building building)`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `building` | Pointer | `null`, non-null |
| Input | `building` | Enumeration | `CITY`, `SETTLEMENT`, `ROAD` |
| Input | Number of matching buildings | Integer | 0, 1, multiple |
| Output | Locations of buildings of the specified type | Cases | Empty `List<Vertex>`, singleton list, multiple vertices |
| Output | Exception | Cases | `NullPointerException`, `IllegalArgumentException` |
| Output | Internal representation | Cases | Modifying the returned list does not modify stored buildings |

### Method: `getRoadCount()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of unique roads | Interval (legal game states) [0, 15] | 0, 1, 14, 15 |
| Output | Number of roads | Integer | 0, 1, 14, 15 |

### Method: `getRoadLocations()`

| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | Number of unique roads | Integer | 0, 1, multiple |
| Output | Locations of roads | Cases | Empty `List<Edge>`, singleton list, multiple edges |
| Output | Internal representation | Cases | Modifying the returned list does not modify stored roads |

## Step 4: Test Cases

### Implementation Status

- :white_check_mark: Existing test case requiring no source changes.
- :arrows_counterclockwise: Existing test case requiring refactoring.
- :x: New test case not yet implemented.

Test Cases 6-12 have been retired because hex storage and adjacency
are now managed by `Board`. The legacy `Location`-based tests that reused
the IDs of Test Cases 14, 15, 17 and 18 have been removed together with
the `Location` class; those IDs now refer only to the road test cases below.

### Method under test: `Intersections()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 39 | A new `Intersections` object is constructed | Building and road collections are empty | :white_check_mark: |
| Test Case 40 | Two `Intersections` objects are constructed; a building and road are added to the first instance | Building and road collections of the second instance remain empty | :white_check_mark: |

### Method under test: `addBuilding(Vertex vertex, Building building)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | `vertex` is `null`, `building` is `CITY` | `NullPointerException` is thrown | :white_check_mark: |
| Test Case 2 | `vertex` is a valid `Vertex` object, `building` is `CITY` | City is added at the specified vertex without exception | :white_check_mark: |
| Test Case 3 | `vertex` is a valid `Vertex` object, `building` is `null` | `NullPointerException` is thrown | :white_check_mark: |
| Test Case 19 | `vertex` is a valid `Vertex` object, `building` is `SETTLEMENT` | Settlement is added at the specified vertex | :white_check_mark: |
| Test Case 20 | `vertex` is a valid `Vertex` object, `building` is `ROAD` | `IllegalArgumentException` is thrown | :white_check_mark: |
| Test Case 21 | Vertex contains a `SETTLEMENT`; a `CITY` is added at the same vertex | Settlement is replaced; settlement count is 0 and city count is 1 | :white_check_mark: |
| Test Case 22 | Vertex contains a `CITY`; another `CITY` is added at the same vertex | City count remains 1 | :white_check_mark: |

### Method under test: `getBuilding(Vertex vertex)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 4 | `vertex` is `null` | `NullPointerException` is thrown | :white_check_mark: |
| Test Case 5 | Vertex contains a `CITY` | `Building.CITY` is returned | :white_check_mark: |
| Test Case 23 | Vertex is valid and unoccupied | `null` is returned | :white_check_mark: |
| Test Case 41 | Vertex contains a `SETTLEMENT` | `Building.SETTLEMENT` is returned | :white_check_mark: |

### Method under test: `addRoad(Edge edge)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 36 | `edge` is `null` | `NullPointerException` is thrown | :white_check_mark: |
| Test Case 37 | `edge` is a valid, unoccupied `Edge` object | Road is added at the specified edge | :white_check_mark: |
| Test Case 38 | Edge already contains a road; the same edge is added again | Road count remains 1 | :white_check_mark: |

### Method under test: `getBuildingCount(Building building)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 13 | `building` is `null` | `NullPointerException` is thrown | :arrows_counterclockwise: |
| Test Case 24 | `building` is `ROAD` | `IllegalArgumentException` is thrown | :arrows_counterclockwise: |
| Test Case 25 | `building` is `CITY`, player has 0 cities | 0 is returned | :arrows_counterclockwise: |
| Test Case 26 | `building` is `CITY`, player has 1 city | 1 is returned | :arrows_counterclockwise: |
| Test Case 42 | `building` is `CITY`, player has 3 cities | 3 is returned | :arrows_counterclockwise: |
| Test Case 43 | `building` is `CITY`, player has 4 cities | 4 is returned | :arrows_counterclockwise: |
| Test Case 27 | `building` is `SETTLEMENT`, player has 0 settlements | 0 is returned | :arrows_counterclockwise: |
| Test Case 28 | `building` is `SETTLEMENT`, player has 1 settlement | 1 is returned | :arrows_counterclockwise: |
| Test Case 44 | `building` is `SETTLEMENT`, player has 4 settlements | 4 is returned | :arrows_counterclockwise: |
| Test Case 45 | `building` is `SETTLEMENT`, player has 5 settlements | 5 is returned | :arrows_counterclockwise: |
| Test Case 46 | Player has 1 city and 1 settlement at distinct vertices | Each building type has a count of 1 | :arrows_counterclockwise: |

### Method under test: `getBuildingLocations(Building building)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 16 | `building` is `null` | `NullPointerException` is thrown | :arrows_counterclockwise: |
| Test Case 29 | `building` is `ROAD` | `IllegalArgumentException` is thrown | :arrows_counterclockwise: |
| Test Case 30 | `building` is `CITY`, player has 0 cities | An empty `List<Vertex>` is returned | :arrows_counterclockwise: |
| Test Case 31 | `building` is `CITY`, player has 1 city | A list containing the city vertex is returned | :arrows_counterclockwise: |
| Test Case 47 | `building` is `CITY`, player has 2 cities | A list containing both city vertices is returned | :arrows_counterclockwise: |
| Test Case 32 | `building` is `SETTLEMENT`, player has 0 settlements | An empty `List<Vertex>` is returned | :arrows_counterclockwise: |
| Test Case 33 | `building` is `SETTLEMENT`, player has 1 settlement | A list containing the settlement vertex is returned | :arrows_counterclockwise: |
| Test Case 48 | `building` is `SETTLEMENT`, player has 2 settlements | A list containing both settlement vertices is returned | :arrows_counterclockwise: |
| Test Case 49 | Player has 1 city and 1 settlement; city locations are requested | Only the city vertex is returned | :arrows_counterclockwise: |
| Test Case 34 | Caller clears the returned list of building locations | Internal building collection remains unchanged | :arrows_counterclockwise: |

### Method under test: `getRoadCount()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 14 | Player has 0 roads | 0 is returned | :white_check_mark: |
| Test Case 15 | Player has 1 road | 1 is returned | :white_check_mark: |
| Test Case 50 | Player has 14 roads | 14 is returned | :white_check_mark: |
| Test Case 51 | Player has 15 roads | 15 is returned | :white_check_mark: |

### Method under test: `getRoadLocations()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 17 | Player has 0 roads | An empty `List<Edge>` is returned | :white_check_mark: |
| Test Case 18 | Player has 1 road | A list containing the road edge is returned | :white_check_mark: |
| Test Case 52 | Player has 2 roads | A list containing both road edges is returned | :white_check_mark: |
| Test Case 35 | Caller clears the returned list of road locations | Internal road collection remains unchanged | :white_check_mark: |
