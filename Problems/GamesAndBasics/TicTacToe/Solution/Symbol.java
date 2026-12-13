// The first player's symbol counts +1 and the second player's counts -1.
// This lets the board keep a running total for every line.
enum Symbol {
    X('X', 1),
    O('O', -1);

    final char mark;
    final int value;

    Symbol(char mark, int value) {
        this.mark = mark;
        this.value = value;
    }
}
