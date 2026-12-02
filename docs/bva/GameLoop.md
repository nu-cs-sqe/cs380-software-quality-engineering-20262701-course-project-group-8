# BVA Analysis: `GameLoop`

## Design Under Test

```java
package ui;

public final class GameLoop {
    public GameLoop(Scanner in, PrintStream out, LanguageSelector selector,
                    Messages defaultMessages, Dice dice, GameRules rules)
    public Messages chooseLanguage()
    public List<Player> readPlayers(Messages messages)
    public boolean playTurn(Game game, Messages messages)
    public void run()
}
```

`GameLoop` holds the console flow of the game. `Main` only creates the objects and calls `run()`.
Input and output are passed in, so tests drive it with a `Scanner` over a fixed string and read a `ByteArrayOutputStream`.

Test setup:
- `selector` is created from `languages_two.properties` with test bundles `loop_en` / `loop_ja` in `src/test/resources/i18n/`
- `defaultMessages` is the `loop_en` bundle
- `dice` uses a stub `Random` so `roll()` always returns 8
- Players are named `A`, `B`, `C`, `D`

Rules:
- `chooseLanguage()` prints the prompt and the numbered language names, reads a line and calls `selector.select()`. On `IllegalArgumentException` it prints `language.invalid` and asks again.
- `readPlayers()` asks for a count in [`GameRules.MIN_PLAYERS`, `GameRules.MAX_PLAYERS`] = [3, 4]. Invalid count -> print `players.countInvalid`, ask again. Then asks each name; names are trimmed; empty name -> print `players.nameEmpty`, ask again. Colors are given in `PlayerColor` order.
- `playTurn()` prints whose turn it is, rolls the dice and prints the result, then shows the turn menu.
  - `1` (end turn): if the current player has ≥ `WINNING_POINTS` -> `endGame`, print `game.winner`, return `false`; otherwise `advanceTurn()` and return `true`.
  - `2` (quit): print `game.goodbye`, return `false`.
  - Anything else -> print `turn.invalid`, show the menu again.
- `run()` = `chooseLanguage` -> `readPlayers` -> `new Game` -> `startGame` -> `completeSetup` (setup placement comes in a later branch) -> call `playTurn` until it returns `false`.

## Step 1-3: Analysis

### Method: `chooseLanguage()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | lines read | Cases | valid first time, 1 invalid then valid, 2 invalid then valid |
| Output | | Cases | `Messages` for chosen locale; error text printed per invalid line |

### Method: `readPlayers(Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | player count | Interval [3, 4] | 2, 3, 4, 5, non-numeric |
| Input | player name | Cases | normal, with spaces around it, empty |
| Output | list of players | Collection | 3 players, 4 players, colors in order |

### Method: `playTurn(Game game, Messages messages)`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | menu choice | Cases | `1`, `2`, out-of-range number, non-numeric |
| Input | current player's VP | Interval | `WINNING_POINTS - 1`, `WINNING_POINTS` |
| Output | | Cases | `true` + turn advanced; `false` + quit; `false` + game finished |

### Method: `run()`
| | Description | Category | Boundary Values |
|---|---|---|---|
| Input | full input script | Cases | choose language -> 3 players -> quit on first turn |
| Output | console text | Cases | all steps shown in the chosen language |

## Step 4: Test Cases

### Method under test: `GameLoop(...)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 1  | All arguments valid | A `GameLoop` object is created without exception | :white_check_mark: |

### Method under test: `chooseLanguage()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 2  | input `"1"` | Output contains the prompt, `1. English` and `2. 日本語`; returns `Messages` with locale `en` | :white_check_mark: |
| Test Case 3  | input `"2"` | Returns `Messages` with locale `ja` | :white_check_mark: |
| Test Case 4  | input `"abc\n2"` | `language.invalid` printed once; returns locale `ja` | :white_check_mark: |
| Test Case 5  | input `"0\n3\n1"` (two invalid lines) | `language.invalid` printed twice; returns locale `en` | :white_check_mark: |

### Method under test: `readPlayers(Messages messages)`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 6  | input `"3\nA\nB\nC"` (minimum) | Returns 3 players `A, B, C` with colors `RED, BLUE, ORANGE` | :white_check_mark: |
| Test Case 7  | input `"4\nA\nB\nC\nD"` (maximum) | Returns 4 players; `D` is `WHITE` | :white_check_mark: |
| Test Case 8  | input `"2\n3\nA\nB\nC"` (below minimum) | `players.countInvalid` printed once; returns 3 players | :white_check_mark: |
| Test Case 9  | input `"5\n3\nA\nB\nC"` (above maximum) | `players.countInvalid` printed once; returns 3 players | :white_check_mark: |
| Test Case 10 | input `"abc\n3\nA\nB\nC"` (non-numeric) | `players.countInvalid` printed once; returns 3 players | :white_check_mark: |
| Test Case 11 | input `"3\n\nA\nB\nC"` (empty name) | `players.nameEmpty` printed once; names are `A, B, C` | :white_check_mark: |
| Test Case 12 | input `"3\n  A  \nB\nC"` (spaces around name) | First player's name is `A` | :white_check_mark: |

### Method under test: `playTurn(Game game, Messages messages)`
All cases: game with players `A, B, C`, already in `PLAYING`, current player `A`, dice returns 8.

|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 13 | input `"1"` | Output contains `A`'s turn and roll `8`; returns `true`; current player is `B` | :white_check_mark: |
| Test Case 14 | input `"2"` | `game.goodbye` printed; returns `false`; current player is still `A` | :white_check_mark: |
| Test Case 15 | input `"9\n1"` (out-of-range choice) | `turn.invalid` printed once; returns `true`; current player is `B` | :white_check_mark: |
| Test Case 16 | input `"abc\n1"` (non-numeric choice) | `turn.invalid` printed once; returns `true`; current player is `B` | :white_check_mark: |
| Test Case 17 | `A` has `WINNING_POINTS - 1` VP; input `"1"` | Returns `true`; phase is `PLAYING`; current player is `B` | :white_check_mark: |
| Test Case 18 | `A` has `WINNING_POINTS` VP; input `"1"` | `game.winner` printed; returns `false`; phase is `FINISHED`; winner is `A` | :white_check_mark: |

### Method under test: `run()`
|              | State of the System | Expected output | Implemented? |
|--------------|---------------------|-----------------|--------------|
| Test Case 19 | input `"2\n3\nA\nB\nC\n2"` | Output shows the `ja` player prompts, `A`'s turn in `ja`, then `game.goodbye` in `ja`; `run()` returns normally | :white_check_mark: |