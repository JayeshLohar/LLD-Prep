// A move turned into an object that knows how to do itself and how to undo itself on a board.
// The interface and its implementation are kept together in this one file.
public interface Command {
    void execute(Board board);

    void undo(Board board);
}

// Only the cell and the symbol. The board is passed in when it is needed.
class MoveCommand implements Command {
    private final Cell cell;
    private final Symbol symbol;

    MoveCommand(Cell cell, Symbol symbol) {
        this.cell = cell;
        this.symbol = symbol;
    }

    @Override
    public void execute(Board board) {
        board.place(cell, symbol);
    }

    @Override
    public void undo(Board board) {
        board.remove(cell);
    }

    @Override
    public String toString() {
        return symbol.mark + " at " + cell;
    }
}
