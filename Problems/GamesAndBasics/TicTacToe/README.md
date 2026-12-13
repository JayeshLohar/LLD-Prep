---
id: "01"
title: Tic-Tac-Toe (N×N)
category: GamesAndBasics
patterns: []
also_covers: [Time complexity, Counters instead of scanning, Early draw detection, Input validation, Undo]
difficulty: Easy
status: done          # todo | in-progress | done | revised
---

# 01. Tic-Tac-Toe (N×N)

**Patterns:** to be decided.

## Problem statement
Design a Tic-Tac-Toe game for two players on an N × N board. Players take turns placing their mark. The first player to fill a whole row, column or diagonal wins. If nobody can win any more, the game is a draw. A move that is not allowed is refused, and the same player plays again.

## Functional requirements
- Create a game with a board of size N × N (N is at least 3) and two players, each with a name and a different symbol (`X` or `O`). `X` moves first.
- `move(row, col)` plays one turn for the player whose turn it is. It returns `true` if the move was played, and `false` if it was refused (the cell is outside the board or taken, or the game is over). A refused move changes nothing, and the same player plays again.
- After every move, check for a win (a full row, column or diagonal), then for a draw.
- The game is a draw when nobody can win any more. The board does not have to be full.
- The last move can be undone (only that one move).
- The caller can read the status (`IN_PROGRESS`, `WON`, `DRAW`), the winner and the board.

## Non-functional requirements
- **Fast:** deciding whether a move wins, or whether the game is a draw, takes O(1) time, however big N is.
- **Extensible:** a new winning rule is one new class, and `Game` does not change.
- **Readable flow:** `Game.move` reads in the same order as the rules of the game.
- **Small:** plain Java, one class per file (except an interface and its implementations), no libraries, no input handling inside the game.

## The key idea: two numbers per line
The slow way is to scan the whole row, column and diagonals after every move, which costs O(N) per move.

The fast way: keep a running total for every line. There are only **2N + 2 lines** (N rows, N columns, 2 diagonals), so the board keeps:

- `rowSum[N]`, `colSum[N]` and `diagSum[2]` (the main diagonal and the anti-diagonal): **+1 for every `X` and -1 for every `O`** on the line.
- `rowCount[N]`, `colCount[N]` and `diagCount[2]`: how many marks are on the line.

These numbers answer every question in O(1):

| Question | Answer from the numbers |
|---|---|
| Is the line won? | `\|sum\| == N` (all `X` gives +N, all `O` gives -N) |
| Can anyone still win this line? | No, if `\|sum\| != count`: both symbols are on it (a "dead" line) |
| Is the game a draw? | Yes, when every line is dead. The board does not have to be full |

![Counters per line](Diagrams/CounterTrick.png)

![What a line's numbers tell us](Diagrams/LineStates.png)

A move changes only the lines through its cell: one row, one column, and a diagonal if the cell is on it. A cell is on the main diagonal when `row == col`, and on the anti-diagonal when `row + col == N - 1`. Undoing a move subtracts the same numbers again. The grid is a `Cell[][]`. A `Cell` holds a `Symbol`, or nothing while it is empty, and it shows as `-` on the printed board.

**Complexity:**
- Placing a mark, removing it, checking for a win and checking for a draw: **O(1)** time.
- Space: O(N²) for the grid, plus O(N) for the numbers.

## Game flow
`Game.move(row, col)` follows these steps:

1. **Check the move.** Is the cell inside the board? Is it empty? Is the game still going? If not, print why and return `false`. The same player plays again.
2. **Place the mark** by running a `MoveCommand`, which `Game` keeps as the last move.
3. **Check the result.** Did this move win (any win rule says so)? If not, is every line dead (a draw)?
4. **Next player,** unless the game is finished. Then return `true`.

`Game.undo()` undoes the last move and gives the turn back to that player. Only that one move can be undone, and only while the game is in progress.

The game does not read input. The caller decides the cell, for example `Main` from a list of moves, or a console that reads "row col" and calls `move` again whenever it returns `false`.

## Core entities
- **`Game`:** runs the flow above. It keeps whose turn it is, the status, the winner and the last move.
- **`Board`:** the grid and the numbers for each line. It answers `isInside`, `cell` and `isDraw`, and it can `place` and `remove` a mark.
- **`Cell`:** one square of the board: its row, its column, and the `Symbol` on it (or nothing).
- **`Player`:** a name and a `Symbol`.
- **`Symbol`:** `X` (+1) and `O` (-1). It carries the value used by the sums.
- **`WinStrategy`:** one rule for winning: `RowWinStrategy`, `ColumnWinStrategy`, `DiagonalWinStrategy`.
- **`Command`:** a move that can do and undo itself on a board. `MoveCommand` stores only the cell and the symbol.
- **`GameStatus`:** `IN_PROGRESS`, `WON`, `DRAW`.

## Class diagram
![Tic-Tac-Toe class diagram](Diagrams/ClassStructure.png)
- Blue are the main classes, orange are interfaces, green are the implementations (drawn under their interface) and grey are enums. `Game` owns the `Board`, which holds N × N `Cell`s, and has two `Player`s. `Game` asks every `WinStrategy` after a move and keeps the last move as a `Command`. `Cell`, `Player` and `Symbol` are plain holders of data, so their fields are visible in the package (`~`) and they have no getters.

How to read the arrows: see [UML arrows](../../../UmlArrows.md).

## Sequence diagram
One call to `move`:

![Tic-Tac-Toe sequence diagram](Diagrams/SequenceDiagram.png)

## Patterns used
To be added later, once we decide which patterns this problem should use.

## Code layout
Each interface and its implementations are kept together in one file to make them easy to read: `WinStrategy.java` and `Command.java`. A Java file can hold only one `public` top-level type, so the implementations are package-private (no `public`). That works because everything is in the same package.

The trade-offs: the compiler lint `javac -Xlint:all` warns "auxiliary class ... should not be accessed from outside its own source file", the classes cannot be used outside the package, and an IDE does not find them by file name. In a larger project, use one file per class.

`Cell`, `Player` and `Symbol` are small data holders with final fields (except `Cell.symbol`) and no getters. Fields are package-private, which is fine inside one small package.

## API / key methods
- `new Game(int size, Player first, Player second, List<WinStrategy> winStrategies)`: sets up a game. The first player is `X`. It rejects two players with the same symbol.
- `Game.move(int row, int col)`: plays one turn. Returns `true` if played, `false` if refused.
- `Game.undo()`: takes back the last move, or prints "Nothing to undo".
- `Game.status()`, `Game.winner()` and `Game.toString()` (the board): read the result.
- `WinStrategy.hasWon(Board, Cell)`: true if the move just placed completed a line of this rule's kind. `WinStrategy.anyWins(rules, board, cell)` asks every rule.
- `Board.isInside(row, col)` and `Board.cell(row, col)`: check a position and get its cell.
- `Board.place(cell, symbol)` and `Board.remove(cell)`: add or take off a mark, and keep the numbers right. `remove` reads the symbol from the cell.
- `Board.isDraw()`: true when every line is dead.
- `Command.execute(Board)` and `Command.undo(Board)`: do or undo a move on the board they are given.

## Edge cases
- **Move outside the board:** `Board.isInside` finds it. `move` prints the reason and returns `false`. The turn does not pass.
- **Move on a taken cell:** the same, found with `Cell.isEmpty`. `isInside` is checked first, because `cell(row, col)` only works inside the board.
- **Move after the game is over:** refused with "The game is over", and `false`.
- **Win and draw on the same move:** the win check runs first, so a last move that wins is a win.
- **Early draw:** `isDraw()` becomes true as soon as every line has both symbols, even if the board still has empty cells. In the demo, game 2 ends as a draw with one cell still empty.
- **Full board, nobody won:** every line holds both symbols, so every line is dead and it is a draw. No separate "is the board full" check is needed.
- **Undo twice in a row:** the second one prints "Nothing to undo", because only the last move is kept.
- **Undo after the game is over:** refused with "Nothing to undo".
- **Undo after a dead line:** removing a mark can make a dead line alive again, so `Board.remove` also lowers the dead-line count when that happens.
- **Centre cell on an odd board:** it is on both diagonals, so both change.
- **Board too small:** `new Board(2)` throws, because a 2 × 2 game is decided by the first move.
- **Same symbol for both players:** `Game` throws in its constructor.

## Concurrency considerations
- One game is played by one thread at a time, so `Game` and `Board` are not thread-safe on purpose.
- For an online game, make `move` and `undo` `synchronized` (or use a lock per game), so two actions cannot arrive at once, and check that the move comes from the player whose turn it is.
- Many games at the same time are fine: each game has its own `Board` and numbers. The win rules keep no state, so one list of rules can be shared between games.

## Trade-offs
- **Numbers per line vs scanning:** the sums make every win check O(1) at the price of `2N + 2` sums and counts to keep right. For a fixed 3 × 3 board a scan is just as good. The numbers matter for large N, and they also give the draw check for free.
- **Sum and count, not only the sum:** the sum alone cannot tell a line with both symbols (`X O -` has sum 0) from an empty line (sum 0). The count lets `abs(sum) != count` find a dead line.
- **Early draw:** ending a hopeless game early saves moves, and costs one extra counter (`deadLines`). With undo, a dead line can come back to life, so that counter goes down as well as up.
- **One undo:** keeping only the last move is one field and no stacks. Many undos or redo would need a list of moves.
- **A move stores only a cell and a symbol:** the board is passed in when the move runs or is undone, so the move does not hold a reference to it.
- **Win rules as separate classes:** each rule is tiny and easy to test, and a new rule does not touch `Game`. For a fixed game, one method on `Board` would also do.
- **`move` returns a boolean:** the caller gets a clear answer, and no exception is needed for a normal mistake. The reason is printed by `Game`, which keeps the demo short. A real app would return the reason or let the caller decide what to show.
- **The game does not read input:** it works the same with a console, a test or a network. The score across games is two counters in `Main`, not a class.
- **Plain data holders:** `Cell`, `Player` and `Symbol` have no getters. That is less code, and the fields are only visible in the package. A larger project would use private fields and getters.

## Follow-up questions
- How would you add a computer player? (Something that looks at the board and picks a cell, then the caller passes it to `move`. `Game` does not change.)
- How would you allow several undos, and redo? (Keep a list of moves instead of one `lastMove`, and a second list for redo.)
- How would you change the rule to "K in a row" on an N × N board? (The line totals no longer apply as they are. Check the lines through the last move for K in a row, which is O(K) per move.)
- How would you support more than two players? (Give each player its own counter per line, or a `Map` from player to total.)
- How would you play on a console? (Read "row col", call `move`, and ask again while it returns `false`.)
- How would you save and load a game? (Save the list of moves, and replay them.)
- How would you play over a network? (A lock per game, and check whose turn it is for each move.)

## Also covers
- **Time complexity:** O(1) per move instead of O(N), and why only the lines through the last move matter.
- **Counters instead of scanning:** a running summary of each line, so you never rescan.
- **Early draw detection:** a line with both symbols is dead, and the game is over when every line is dead.
- **Input validation:** check the move first, say why it is refused, and let the same player try again.
- **Undo:** keeping just the last move, and giving the turn back.

## Run it
From the `Solution` folder:
```
javac *.java
java Main
```

`Main` plays a few games from lists of moves and prints each result with the total score. Output:
```
=== Game 1: 3x3, a diagonal win (two moves are refused) ===
Asha plays X at (1,1)
Ben plays O at (0,0)
Asha: (0,0) is already taken
Asha: (7,7) is outside the board
Asha plays X at (0,2)
Ben plays O at (0,1)
Asha plays X at (2,0)
O O X
- X -
X - -
Asha wins this game.  Total score: Asha 1, Ben 0, draws 0

=== Game 2: 3x3, nobody can win, so it ends early as a draw ===
Asha plays X at (0,0)
Ben plays O at (0,1)
Asha plays X at (0,2)
Ben plays O at (1,0)
Asha plays X at (1,1)
Ben plays O at (2,0)
Asha plays X at (2,1)
Ben plays O at (2,2)
X O X
O X -
O X O
This game is a draw.  Total score: Asha 1, Ben 0, draws 1

=== Game 3: 4x4, Ben wins a column ===
Asha plays X at (0,0)
Ben plays O at (0,1)
Asha plays X at (1,0)
Ben plays O at (1,1)
Asha plays X at (2,2)
Ben plays O at (2,1)
Asha plays X at (3,3)
Ben plays O at (3,1)
X O - -
X O - -
- O X -
- O - X
Ben wins this game.  Total score: Asha 1, Ben 1, draws 1

=== Undo takes back only the last move ===
Asha plays X at (0,0)
Ben plays O at (1,1)
Asha plays X at (0,1)
Undo: removed X at (0,1)
Nothing to undo
X - -
- O -
- - -
```
