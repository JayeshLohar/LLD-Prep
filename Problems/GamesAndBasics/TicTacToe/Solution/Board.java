// The N x N grid of cells.
//
// Instead of scanning lines, it keeps two numbers for every line (N rows, N columns, 2 diagonals):
//   sum   = +1 for every X on the line, -1 for every O
//   count = how many marks are on the line
//
// What the numbers tell us, all in O(1):
//   |sum| == N          the line is full of one symbol, so that player has won
//   |sum| != count      both symbols are on the line, so nobody can win it any more ("dead")
//   every line is dead  nobody can win at all, so the game is a draw
public class Board {
    private final int size;
    private final Cell[][] cells;
    private final int[] rowSum;
    private final int[] colSum;
    private final int[] diagSum = new int[2];       // 0: main diagonal, 1: anti-diagonal
    private final int[] rowCount;
    private final int[] colCount;
    private final int[] diagCount = new int[2];
    private int deadLines;

    public Board(int size) {
        if (size < 3) {
            throw new IllegalArgumentException("Board must be at least 3 x 3");
        }
        this.size = size;
        this.cells = new Cell[size][size];
        for (int r = 0; r < size; r++) {
            for (int c = 0; c < size; c++) {
                cells[r][c] = new Cell(r, c);
            }
        }
        this.rowSum = new int[size];
        this.colSum = new int[size];
        this.rowCount = new int[size];
        this.colCount = new int[size];
    }

    public int size() {
        return size;
    }

    public boolean isInside(int row, int col) {
        return row >= 0 && row < size && col >= 0 && col < size;
    }

    // Only call this for a cell that is inside the board.
    public Cell cell(int row, int col) {
        return cells[row][col];
    }

    // The caller checks that the cell is empty first.
    public void place(Cell cell, Symbol symbol) {
        cell.symbol = symbol;
        update(cell, symbol.value, 1);
    }

    // Takes a mark back off (used by undo, and by a bot trying a move). The numbers go back as they were.
    public void remove(Cell cell) {
        Symbol symbol = cell.symbol;
        cell.symbol = null;
        update(cell, -symbol.value, -1);
    }

    // Updates the row, the column and, if the cell is on them, the diagonals.
    private void update(Cell cell, int valueChange, int countChange) {
        change(rowSum, rowCount, cell.row, valueChange, countChange);
        change(colSum, colCount, cell.col, valueChange, countChange);
        if (cell.row == cell.col) {
            change(diagSum, diagCount, 0, valueChange, countChange);
        }
        if (cell.row + cell.col == size - 1) {
            change(diagSum, diagCount, 1, valueChange, countChange);
        }
    }

    private void change(int[] sum, int[] count, int line, int valueChange, int countChange) {
        boolean wasDead = Math.abs(sum[line]) != count[line];
        sum[line] += valueChange;
        count[line] += countChange;
        boolean dead = Math.abs(sum[line]) != count[line];
        if (!wasDead && dead) {
            deadLines++;
        } else if (wasDead && !dead) {
            deadLines--;                 // only happens after an undo
        }
    }

    public int rowSum(int row) {
        return rowSum[row];
    }

    public int colSum(int col) {
        return colSum[col];
    }

    public int diagSum(int diagonal) {
        return diagSum[diagonal];
    }

    // True when no line can be completed by either player. A full board with no winner is also a draw.
    public boolean isDraw() {
        return deadLines == 2 * size + 2;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        for (Cell[] row : cells) {
            for (int c = 0; c < size; c++) {
                sb.append(row[c].symbol == null ? '-' : row[c].symbol.mark);
                if (c < size - 1) {
                    sb.append(' ');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
