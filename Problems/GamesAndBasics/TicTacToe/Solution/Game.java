import java.util.List;

// Runs one game. Players take turns, and move(row, col) does one turn:
//   1. if the cell is outside the board or taken, say so and return false. The same player plays again
//   2. place the mark
//   3. did this move win? if not, can anyone still win? (if not, it is a draw)
//   4. otherwise, it is the other player's turn
public class Game {
    private final Board board;
    private final Player[] players;
    private final List<WinStrategy> winStrategies;
    private int turn = 0;
    private GameStatus status = GameStatus.IN_PROGRESS;
    private Player winner;
    private Command lastMove;          // the one move that undo() can take back

    public Game(int size, Player first, Player second, List<WinStrategy> winStrategies) {
        if (first.symbol == second.symbol) {
            throw new IllegalArgumentException("Players need different symbols");
        }
        this.board = new Board(size);
        this.players = new Player[] {first, second};
        this.winStrategies = winStrategies;
    }

    // True if the move was played. False if nothing changed, and the same player plays again.
    public boolean move(int row, int col) {
        if (status != GameStatus.IN_PROGRESS) {
            System.out.println("The game is over");
            return false;
        }
        Player player = players[turn];
        if (!board.isInside(row, col)) {                                       // 1. check
            System.out.println(player.name + ": (" + row + "," + col + ") is outside the board");
            return false;
        }
        Cell cell = board.cell(row, col);
        if (!cell.isEmpty()) {
            System.out.println(player.name + ": " + cell + " is already taken");
            return false;
        }

        lastMove = new MoveCommand(cell, player.symbol);
        lastMove.execute(board);                                               // 2. place
        System.out.println(player.name + " plays " + lastMove);

        if (WinStrategy.anyWins(winStrategies, board, cell)) {                 // 3. win? draw?
            status = GameStatus.WON;
            winner = player;
        } else if (board.isDraw()) {
            status = GameStatus.DRAW;
        } else {
            turn = 1 - turn;                                                   // 4. next player
        }
        return true;
    }

    // Takes back the last move (only one move, and only while the game is going on).
    public void undo() {
        if (status != GameStatus.IN_PROGRESS || lastMove == null) {
            System.out.println("Nothing to undo");
            return;
        }
        lastMove.undo(board);
        System.out.println("Undo: removed " + lastMove);
        lastMove = null;
        turn = 1 - turn;
    }

    public GameStatus status() {
        return status;
    }

    public Player winner() {
        return winner;
    }

    @Override
    public String toString() {
        return board.toString();
    }
}
