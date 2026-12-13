import java.util.List;

// One rule for winning. They all read the totals the Board already keeps, so each check is O(1).
// The interface and its three rules are kept together in this one file to make them easy to read.
public interface WinStrategy {
    // Did the move just placed at 'last' complete a line of this rule's kind?
    boolean hasWon(Board board, Cell last);

    // Does any of the rules say the move at 'last' won?
    static boolean anyWins(List<WinStrategy> rules, Board board, Cell last) {
        for (WinStrategy rule : rules) {
            if (rule.hasWon(board, last)) {
                return true;
            }
        }
        return false;
    }
}

// A row is won when its total reaches +N or -N.
class RowWinStrategy implements WinStrategy {
    @Override
    public boolean hasWon(Board board, Cell last) {
        return Math.abs(board.rowSum(last.row)) == board.size();
    }
}

class ColumnWinStrategy implements WinStrategy {
    @Override
    public boolean hasWon(Board board, Cell last) {
        return Math.abs(board.colSum(last.col)) == board.size();
    }
}

// Only looks at a diagonal if the move is on it.
class DiagonalWinStrategy implements WinStrategy {
    @Override
    public boolean hasWon(Board board, Cell last) {
        int n = board.size();
        boolean onMainDiagonal = last.row == last.col;
        boolean onAntiDiagonal = last.row + last.col == n - 1;
        return (onMainDiagonal && Math.abs(board.diagSum(0)) == n)
                || (onAntiDiagonal && Math.abs(board.diagSum(1)) == n);
    }
}
