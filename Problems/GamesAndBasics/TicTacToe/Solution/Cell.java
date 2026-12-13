// One cell of the board: where it is, and the symbol on it (null while it is empty).
class Cell {
    final int row;
    final int col;
    Symbol symbol;

    Cell(int row, int col) {
        this.row = row;
        this.col = col;
    }

    boolean isEmpty() {
        return symbol == null;
    }

    @Override
    public String toString() {
        return "(" + row + "," + col + ")";
    }
}
