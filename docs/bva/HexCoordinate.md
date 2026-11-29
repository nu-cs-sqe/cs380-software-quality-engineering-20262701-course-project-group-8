# BVA Analysis: `HexCoordinate`

## Design Under Test

```java
public final class HexCoordinate {
    public HexCoordinate(int q, int r)
    public int getQ()
    public int getR()
    public int getS()
    public static List<HexCoordinate> ring(int radius)
    public boolean equals(Object obj)
    public int hashCode()
    public String toString()
}
```

- `HexCoordinate(int q, int r)` stores an axial hex coordinate. Any integer pair is accepted; the cube component is derived as `s = -q - r`, so `q + r + s = 0` always holds.
- `getQ()` / `getR()` return the stored axial components.
- `getS()` returns the derived cube component `-q - r`.
- `ring(int radius)` returns every axial coordinate whose cube distance from the origin is at most `radius` (inclusive). Rejects a negative radius with `IllegalArgumentException`. The returned list is unmodifiable. Size is `3 * radius * (radius + 1) + 1` (radius 0 → 1, radius 1 → 7, radius 2 → 19 for standard Catan).
- `equals` / `hashCode` compare only `q` and `r`.
- `toString()` is a readable debug form; no separate behavioral contract beyond including `q` and `r`.

### Current Project Assumptions
- The base Catan board uses `ring(2)` (19 tiles).
- `HexCoordinate` is the tile position type

## Step 1-3: Analysis

### Method: `HexCoordinate(int q, int r)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `q` | Integer | negative, 0, positive (e.g. -2, 0, 2) |
| Input | `r` | Integer | negative, 0, positive (e.g. -2, 0, 2) |
| Output | a new `HexCoordinate` | Cases | object created with stored `q`, `r` |

### Method: `getQ()` / `getR()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | constructed coordinate | Integer | -2, 0, 2 |
| Output | stored axial component | Cases | same value passed to constructor |

### Method: `getS()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `(q, r)` | Integer pair | `(0,0)`, `(1,-1)`, `(2,-1)`, `(-2,2)` |
| Output | `s = -q - r` | Cases | 0, 0, -1, 0 respectively; always `q + r + s == 0` |

### Method: `ring(int radius)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `radius` | Interval [0, ∞) | -1, 0, 1, 2 |
| Output | unmodifiable list of coordinates, or exception | Cases | size 1 / 7 / 19, unique, within radius, `IllegalArgumentException` |
| Output | list modification | Cases | `add` rejected with `UnsupportedOperationException` |

### Method: `equals(Object obj)` / `hashCode()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | `obj` | Pointer / type | same instance, equal `(q,r)`, different `(q,r)`, `null`, other type |
| Output | equality / hash consistency | Cases | `true`/`false`; equal objects share hash |

### Method: `toString()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | coordinate | Cases | e.g. `(0,0)`, `(1,-1)` |
| Output | string containing `q` and `r` | Cases | non-null string with both values |

## Step 4: Test Cases

### Method under test: `HexCoordinate(int q, int r)` / `getQ()` / `getR()`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 1 | `q = 0`, `r = 0` | Object created; `getQ()` is 0, `getR()` is 0 | :x: |
| Test Case 2 | `q = -2`, `r = 2` | Object created; `getQ()` is -2, `getR()` is 2 | :x: |
| Test Case 3 | `q = 2`, `r = -1` | Object created; `getQ()` is 2, `getR()` is -1 | :x: |

### Method under test: `getS()`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 4 | coordinate `(0, 0)` | `getS()` is 0; `q + r + s == 0` | implemented in Test Case 6 |
| Test Case 5 | coordinate `(1, -1)` | `getS()` is 0; `q + r + s == 0` | :x: |
| Test Case 6 | every coordinate from `ring(2)` | each satisfies `q + r + s == 0` | :white_check_mark: |

### Method under test: `ring(int radius)`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 7 | `radius = -1` | `IllegalArgumentException` | :white_check_mark: |
| Test Case 8 | `radius = 0` | list size 1 containing `(0, 0)` | :x: |
| Test Case 9 | `radius = 1` | list size 7; all unique; cube distance ≤ 1 | :x: |
| Test Case 10 | `radius = 2` | list size 19; all unique | :white_check_mark: |
| Test Case 11 | `radius = 2` | contains `(0, 0)`; every coordinate has cube distance ≤ 2 | :white_check_mark: |
| Test Case 12 | `radius = 2`; caller invokes `list.add(...)` | `UnsupportedOperationException` | :x: |

### Method under test: `equals(Object obj)` / `hashCode()`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 13 | two coordinates both `(1, -1)` | `equals` true; equal `hashCode` | :white_check_mark: |
| Test Case 14 | `(1, -1)` vs `(0, 1)` | `equals` false | :white_check_mark: |
| Test Case 15 | coordinate vs `null` | `equals` false | :x: |
| Test Case 16 | coordinate vs a non-`HexCoordinate` object | `equals` false | :x: |
| Test Case 17 | same instance compared to itself | `equals` true | :x: |

### Method under test: `toString()`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 18 | coordinate `(1, -1)` | non-null string containing `1` and `-1` | :x: |
