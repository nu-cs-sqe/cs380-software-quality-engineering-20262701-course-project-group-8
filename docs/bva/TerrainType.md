# BVA Analysis: `TerrainType`

## Design Under Test

```java
public enum TerrainType {
    FORESTS, HILLS, MOUNTAINS, FIELDS, PASTURES, DESERTS;

    public boolean producesResource()
    public ResourceType getResource()
}
```

- `producesResource()` returns `true` for every terrain except `DESERTS`.
- `getResource()` returns the resource a terrain produces: `FORESTS` → `LUMBER`, `HILLS` → `BRICK`, `MOUNTAINS` → `ORE`, `FIELDS` → `GRAIN`, `PASTURES` → `WOOL`. `DESERTS` produces nothing, so it throws `IllegalStateException` instead of returning `null` (Clean Code ch. 7).
- `Game` uses these methods for setup starting resources and dice production. It replaces the private `Game.resourceOf()`, which returned `null` for the desert.

## Step 1-3: Analysis

### Method: `producesResource()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | terrain | Enum | a productive terrain, `DESERTS` |
| Output | produces a resource | Boolean | `true`, `false` |

### Method: `getResource()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | terrain | Enum | `FORESTS`, `HILLS`, `MOUNTAINS`, `FIELDS`, `PASTURES`, `DESERTS` |
| Output | resource, or an exception | Cases | `LUMBER`, `BRICK`, `ORE`, `GRAIN`, `WOOL`, `IllegalStateException` |

## Step 4: Test Cases

### Method under test: `producesResource()`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 1 | `FORESTS` | `true` | :white_check_mark: |
| Test Case 2 | `DESERTS` | `false` | :white_check_mark: |

### Method under test: `getResource()`
|             | State of the System | Expected output | Implemented? |
|-------------|---------------------|-----------------|--------------|
| Test Case 3 | `FORESTS` | `LUMBER` | :white_check_mark: |
| Test Case 4 | `HILLS` | `BRICK` | :white_check_mark: |
| Test Case 5 | `MOUNTAINS` | `ORE` | :white_check_mark: |
| Test Case 6 | `FIELDS` | `GRAIN` | :white_check_mark: |
| Test Case 7 | `PASTURES` | `WOOL` | :white_check_mark: |
| Test Case 8 | `DESERTS` | `IllegalStateException` | :white_check_mark: |
