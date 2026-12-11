![Gradle Build](https://github.com/nu-cs-sqe/cs380-software-quality-engineering-20262701-course-project-group-8/actions/workflows/main.yml/badge.svg)

# Catan

## Contributors
- Sami Khan
- Stephi Lyou
- Jiadong Li

## Dependencies
- JDK 11
- JUnit 5.10
- Gradle 8.10
- EasyMock 5.4.0
- Checkstyle 10.21.1
- SpotBugs 6.0.25
- PITest 1.15.0
- JaCoCo

## How to Run
From the project root, run:

```
./gradlew run
```

On Windows, use `gradlew.bat run`. Add `-q --console=plain` to hide Gradle's progress output while you play.

## Exceptions
### Code Coverage
No exceptions. JaCoCo reports 100% cyclomatic coverage for the domain and localization classes. `Main` is excluded as the program entry point. View classes and enum classes are excluded by the coverage requirement. 

### Mutation Testing
No exceptions. PITest reports 100% mutation coverage (607/607) and 100% line coverage (1040/1040) for the mutated classes.

### Others
Our game's winning condition is solely based on the Longest Road Award. It does not take into account any other forms of victory points and other methods of winning. As discussed with the Professor, due to time constraints, Use Case 11 and 12 are not implemented. Information hiding is incomplete where the game and the console share one object. More detailed descriptions are listed below. 

- `Game.getBoard()`, `Game.getBank()`, and `Game.getPlayers()` return the game's own board, bank, and player list. A caller can change those objects after reading them. The console and the tests use those same objects, so the methods return them directly.
- `GameLoop` keeps the `Scanner` and `PrintStream` it is given. `Dice` and `Board` keep the injected `Random`. `Robber` keeps the game's board and bank. `DevelopmentCardActions` keeps the game's bank. Each of these classes works on the shared instance rather than a copy.
- `Player` keeps its resource hand private. `payCost`, `purchaseDevelopmentCard`, and `resourceHand` are package-private so `Game` and the integration test can pay, buy a card, and pass the hand to a card play without a public getter.

`Game` and `GameLoop` were not split, so each class still has more than one job.

- `Game` (475 lines) runs setup, building, trading, development-card purchase, the turn, and ending the game.
- `GameLoop` (494 lines) reads input, prints prompts, runs setup, the turn menu, building, trading, and the robber. The build actions are named `chooseBuildRoad`, `chooseBuildSettlement`, and `chooseBuildCity`. The class still owns every prompt.

A few rules were left as they are because existing tests depend on them.

- The game ends only when `buildRoad` calls `GameRules.roadWins` and the continuous road length reaches 5. Ten victory points and Largest Army do not end the game.
- `GameLoop` can buy a development card. It has no command that plays a knight, Year of Plenty, Monopoly, or Road Building card. Those plays are covered by `DevelopmentCardActionsTest` and the integration test.
