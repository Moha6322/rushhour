# Rush Hour 2-player

Human (hero car A, exits right) plays against a machine (hero car B, exits left) that picks a uniformly random legal move.

## Build, test, run, JavaDoc

    mvn test
    mvn compile exec:java
    mvn javadoc:javadoc

The board database is rushhour.db (SQLite, created on first run). The game log is rushhour.log.

## Level file format

First line: rows and columns. Then one vehicle per line: id, position (column letter + row number), length, H or V, role (HERO_A, HERO_B, NEUTRAL). See levels.txt.

## Commands

Play: `move <id> <delta>` (positive = right/down, negative = left/up), `moves`, `quit`.
Editor: `add <id> <pos> <len> <H|V> <role>`, `remove <id>`, `show`, `save <name>`, `play`, `back`.
To win, slide your hero car out through its edge: A needs a clear row to the right edge, B to the left edge.

## Design patterns

- Strategy: MoveStrategy / RandomMoveStrategy (the machine's way of choosing moves)
- Repository: BoardRepository (all SQL in one class)
- Factory: BoardParser and DefaultBoards create boards
- Builder: BoardEditor builds a valid Board step by step
- Immutable value objects: Board, Vehicle, Position, Move
