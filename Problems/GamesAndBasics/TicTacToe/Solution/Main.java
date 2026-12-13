import java.util.Arrays;
import java.util.List;

// A short demo: each game is a list of moves {row, col}. A move that is refused (a taken cell, or a
// cell outside the board) does not use up the player's turn.
public class Main {
    private static final List<WinStrategy> RULES = Arrays.asList(
            new RowWinStrategy(), new ColumnWinStrategy(), new DiagonalWinStrategy());

    private static int ashaWins;
    private static int benWins;
    private static int draws;

    public static void main(String[] args) {
        System.out.println("=== Game 1: 3x3, a diagonal win (two moves are refused) ===");
        play(3, new int[][] {{1, 1}, {0, 0}, {0, 0}, {7, 7}, {0, 2}, {0, 1}, {2, 0}});

        System.out.println();
        System.out.println("=== Game 2: 3x3, nobody can win, so it ends early as a draw ===");
        play(3, new int[][] {{0, 0}, {0, 1}, {0, 2}, {1, 0}, {1, 1}, {2, 0}, {2, 1}, {2, 2}});

        System.out.println();
        System.out.println("=== Game 3: 4x4, Ben wins a column ===");
        play(4, new int[][] {{0, 0}, {0, 1}, {1, 0}, {1, 1}, {2, 2}, {2, 1}, {3, 3}, {3, 1}});

        System.out.println();
        System.out.println("=== Undo takes back only the last move ===");
        Game game = newGame(3);
        game.move(0, 0);
        game.move(1, 1);
        game.move(0, 1);
        game.undo();
        game.undo();
        System.out.print(game);
    }

    private static Game newGame(int size) {
        return new Game(size, new Player("Asha", Symbol.X), new Player("Ben", Symbol.O), RULES);
    }

    // Plays the moves, then prints the board and one message with this result and the total score.
    private static void play(int size, int[][] moves) {
        Game game = newGame(size);
        for (int[] move : moves) {
            game.move(move[0], move[1]);
        }
        System.out.print(game);

        String result;
        if (game.status() == GameStatus.DRAW) {
            draws++;
            result = "This game is a draw.";
        } else if (game.winner().name.equals("Asha")) {
            ashaWins++;
            result = "Asha wins this game.";
        } else {
            benWins++;
            result = "Ben wins this game.";
        }
        System.out.println(result + "  Total score: Asha " + ashaWins + ", Ben " + benWins + ", draws " + draws);
    }
}
