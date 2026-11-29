# BVA Analysis: `Edge`

## Design Under Test

```java
public final class Edge {
    public Edge(Vertex first, Vertex second)
    public List<Vertex> getEndpoints()
    public boolean equals(Object obj)
    public int hashCode()
}
```

- `Edge` is the road slot between two vertices. Endpoints must be non-null and distinct. Input order does not matter; endpoints are stored in `Vertex.compareTo` order.
- `getEndpoints()` returns the two vertices, lower coordinate first. The list is unmodifiable.
- `equals` / `hashCode` use both endpoints and ignore construction order.

## Step 4: Test Cases

### Method under test: `Edge(Vertex, Vertex)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | First endpoint is null | `NullPointerException` |:white_check_mark:|
| Test Case 2 | Second endpoint is null | `NullPointerException` |:white_check_mark:|
| Test Case 3 | Both endpoints are the same vertex | `IllegalArgumentException` |:white_check_mark:|
| Test Case 4 | Distinct endpoints, higher vertex passed first | Endpoints stored in coordinate order |:white_check_mark:|

### Method under test: `equals` / `hashCode`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 5 | Same endpoints, swapped construction order | Equal, same hash code |:white_check_mark:|
| Test Case 6 | One endpoint differs | Not equal |:white_check_mark:|
| Test Case 7 | Compared with null, a string, and itself | Not equal to null or a string; equal to itself |:white_check_mark:|

### Method under test: `getEndpoints()`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 8 | Caller clears the returned list | `UnsupportedOperationException` |:white_check_mark:|
