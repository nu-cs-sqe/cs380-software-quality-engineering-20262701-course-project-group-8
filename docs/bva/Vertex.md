# BVA Analysis: `Vertex`

## Design Under Test

```java
public final class Vertex implements Comparable<Vertex> {
    public Vertex(HexCoordinate first, HexCoordinate second, HexCoordinate third)
    public List<HexCoordinate> getCells()
    public int compareTo(Vertex other)
    public boolean equals(Object obj)
    public int hashCode()
}
```

- `Vertex` is one corner of the hex grid: the three axial cells that meet there. Cells may lie off the board. The three cells must be non-null and distinct. Input order does not matter; cells are stored sorted by `q`, then `r`.
- `getCells()` returns those three coordinates. The list is unmodifiable.
- `equals` / `hashCode` / `compareTo` use the sorted cells. Equal vertices compare as 0.

## Step 4: Test Cases

### Method under test: `Vertex(HexCoordinate, HexCoordinate, HexCoordinate)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | First cell is null | `NullPointerException` |:white_check_mark:|
| Test Case 2 | Second cell is null | `NullPointerException` |:white_check_mark:|
| Test Case 3 | Third cell is null | `NullPointerException` |:white_check_mark:|
| Test Case 4 | First and second cells are the same coordinate | `IllegalArgumentException` |:white_check_mark:|
| Test Case 5 | Second and third cells are the same coordinate | `IllegalArgumentException` |:white_check_mark:|
| Test Case 6 | Three distinct cells, passed out of order | Cells stored sorted by `q`, then `r` |:white_check_mark:|

### Method under test: `equals` / `hashCode` / `compareTo`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 7 | Same three cells, different construction order | Equal, same hash code, `compareTo` is 0 |:white_check_mark:|
| Test Case 8 | Different third cell | Not equal; `compareTo` is nonzero and antisymmetric |:white_check_mark:|
| Test Case 9 | Compared with null, a string, and itself | Not equal to null or a string; equal to itself |:white_check_mark:|

### Method under test: `getCells()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 10 | Caller clears the returned list | `UnsupportedOperationException` |:white_check_mark:|
