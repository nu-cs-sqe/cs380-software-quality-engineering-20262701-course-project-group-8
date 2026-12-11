# BVA Analysis: `Edge`

## Design Under Test

```java
public final class Edge {
    public Edge(Vertex first, Vertex second)
    public List<Vertex> getEndpoints()
    public boolean touches(Vertex vertex)
    public Vertex otherEnd(Vertex vertex)
    public boolean equals(Object obj)
    public int hashCode()
}
```

- `Edge` is the road slot between two vertices. Endpoints must be distinct. Callers never pass `null`, so there is no null check (Clean Code ch. 7). Input order does not matter; endpoints are stored in `Vertex.compareTo` order.
- `getEndpoints()` returns the two vertices, lower coordinate first. The list is unmodifiable.
- `equals` / `hashCode` use both endpoints and ignore construction order.
- `touches(Vertex vertex)` returns true when `vertex` is one of the two endpoints.
- `otherEnd(Vertex vertex)` returns the endpoint that is not `vertex`. A vertex that is not an endpoint throws `IllegalArgumentException`.
- `Game` used to read `getEndpoints()` to answer these questions itself. The logic now lives in `Edge`, which owns the data (Clean Code ch. 6, Feature Envy).

## Step 4: Test Cases

### Method under test: `Edge(Vertex, Vertex)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 1 | Removed: callers never pass `null` | — | — |
| Test Case 2 | Removed: callers never pass `null` | — | — |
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

### Method under test: `touches(Vertex vertex)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 9 | `vertex` is the lower endpoint | `true` |:white_check_mark:|
| Test Case 10 | `vertex` is the higher endpoint | `true` |:white_check_mark:|
| Test Case 11 | `vertex` is not an endpoint | `false` |:white_check_mark:|

### Method under test: `otherEnd(Vertex vertex)`

| | State of the System | Expected output | Implemented? |
|---|---|---|---|
| Test Case 12 | `vertex` is the lower endpoint | The higher endpoint |:white_check_mark:|
| Test Case 13 | `vertex` is the higher endpoint | The lower endpoint |:white_check_mark:|
| Test Case 14 | `vertex` is not an endpoint | `IllegalArgumentException` |:white_check_mark:|
