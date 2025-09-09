import cs251.project2.*;

/**
 * Othello game implementation for CS 251.
 *
 * This class provides the full game logic for Othello/Reversi,
 * including handling user clicks, validating moves, flipping
 * pieces, checking for victory, and supporting a simple computer
 * opponent. The GUI interacts with this class through the
 * OthelloInterface methods.
 *
 * Usage: Run the main method to start the game with the GUI.
 * By default, the opponent is set to COMPUTER but can be changed
 * through configureOpponent().
 *
 * @author Lili Roehrig
 * @version Fall 2025
 */
public class Othello implements OthelloInterface {

    private Piece[][] board;
    private Piece currentPlayer;
    private String opponentType = "COMPUTER";

    /**
     * Starts the Othello game. Configures the opponent if provided
     * as a command-line argument, then launches the GUI.
     *
     * @param args optional command-line argument for opponent type
     */
    public static void main(String[] args) {
        Othello game = new Othello();

        if (args.length > 0) game.configureOpponent(args[0]);
        OthelloGUI.showGUI(game);
    }

    /**
     * Gets the size of the Othello board.
     *
     * @return the default board size
     */
    @Override
    public int getSize() {
        return OthelloInterface.DEFAULT_SIZE;
    }

    /**
     * Initializes the game state: clears the board, places the
     * starting four pieces, and sets the current player to DARK.
     */
    @Override
    public void initGame() {
        int n = getSize();
        board = new Piece[n][n];
        for (int r = 0; r < n; r++)
            for (int c = 0; c < n; c++)
                board[r][c] = Piece.EMPTY;

        int mid = n / 2;

        board[mid - 1][mid] = Piece.DARK;
        board[mid][mid - 1] = Piece.DARK;
        board[mid][mid] = Piece.LIGHT;
        board[mid - 1][mid - 1] = Piece.LIGHT;

        currentPlayer = Piece.DARK;
    }

    /**
     * Produces a text-based version of the board, where each row
     * is followed by a newline. Useful for debugging.
     *
     * @return string representing the current board state
     */
    @Override
    public String getBoardString() {
        int n = getSize();
        StringBuilder boardString = new StringBuilder();

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++)
                boardString.append(board[r][c].toChar());
            boardString.append("\n");
        }
        return boardString.toString();
    }

    /**
     * Gets the piece of the current player.
     *
     * @return the current player (DARK or LIGHT)
     */
    @Override
    public Piece getCurrentPlayer() {
        return currentPlayer;
    }

    /**
     * Handles a click on the board. If the move is legal, it is
     * applied, flips are performed, and the current player is
     * switched. If playing against the computer, the bot move is
     * also performed immediately after.
     *
     * @param row the row index of the click
     * @param col the column index of the click
     * @return the result of the move (ongoing, win, or draw)
     */
    @Override
    public Result handleClickAt(int row, int col) {
        Result victoryState = Result.GAME_NOT_OVER;

        Piece selection = board[row][col];

        if (selection != Piece.EMPTY) {
            return victoryState;
        } else if (isLegal(row, col)) {
            board[row][col] = getCurrentPlayer();
            flipInDirection(row, col);
            victoryState = victoryCheck();
            currentPlayer = getOppositePlayer(currentPlayer);
        }

        if (opponentType.equals("COMPUTER") && currentPlayer == Piece.LIGHT && victoryState == Result.GAME_NOT_OVER) {

            int[] move = makeComputerMove();
            if (move != null) {

                int r = move[0];
                int c = move[1];
                board[r][c] = getCurrentPlayer();
                flipInDirection(r, c);
                victoryState = victoryCheck();
                currentPlayer = getOppositePlayer(currentPlayer);
            }
        }

        return victoryState;
    }

    private int[] makeComputerMove() {
        int n = getSize();
        int[] bestMove = null;
        int highestCount = 0;

        // Try every board position and pick the move that flips the most pieces
        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (isLegal(r, c)) {
                    int tempCount = countFlippedPieces(r, c);
                    if (tempCount > highestCount) {
                        highestCount = tempCount;
                        bestMove = new int[]{r, c};
                    }
                }
            }
        }
        return bestMove;
    }

    private int countFlippedPieces(int row, int col) {
        Piece oppositePlayer = getOppositePlayer(currentPlayer);
        int numFlipped = 0;

        // Check all 8 directions from the chosen square
        for (int rowOffset = -1; rowOffset < 2; rowOffset++) {
            for (int colOffset = -1; colOffset < 2; colOffset++) {
                if (rowOffset == 0 && colOffset == 0) continue;
                if (isLegalInDirection(row, col, rowOffset, colOffset)) {
                    int newRow = row + rowOffset;
                    int newCol = col + colOffset;
                    int newFlipped = 0;

                    // Count opponent pieces until we hit the current player's piece
                    while (inBounds(newRow, newCol)) {

                        if (board[newRow][newCol] == oppositePlayer) {
                            newFlipped ++;
                        } else if (board[newRow][newCol] == currentPlayer) {
                            numFlipped += newFlipped;
                            break;
                        }
                        newRow += rowOffset;
                        newCol += colOffset;
                    }
                }
            }
        }
        return numFlipped;
    }

    private void flipInDirection(int row, int col) {
        Piece oppositePlayer = getOppositePlayer(currentPlayer);

        // Flip pieces along all valid directions
        for (int rowOffset = -1; rowOffset < 2; rowOffset++) {
            for (int colOffset = -1; colOffset < 2; colOffset++) {
                if (rowOffset == 0 && colOffset == 0) continue;
                if (isLegalInDirection(row, col, rowOffset, colOffset)) {
                    int newRow = row + rowOffset;
                    int newCol = col + colOffset;

                    // Walk along this direction, flipping opponent pieces until reaching current player
                    while (inBounds(newRow, newCol)) {
                        if (board[newRow][newCol] == oppositePlayer) {
                            board[newRow][newCol] = currentPlayer;
                        } else if (board[newRow][newCol] == currentPlayer) {
                            break;
                        }
                        newRow += rowOffset;
                        newCol += colOffset;
                    }
                }
            }
        }
    }

    /**
     * Determines if a move is legal for the current player.
     *
     * @param row the row index
     * @param col the column index
     * @return true if legal, false otherwise
     */
    @Override
    public boolean isLegal(int row, int col) {

        Piece p = board[row][col];

        if (p != Piece.EMPTY) return false;

        for (int rowOffset = -1; rowOffset < 2; rowOffset++) {
            for (int colOffset = -1; colOffset < 2; colOffset++) {
                if (rowOffset == 0 && colOffset == 0) continue;
                if (isLegalInDirection(row, col, rowOffset, colOffset)) return true;
            }
        }
        return false;
    }

    // First adjacent square must contain the opponent
    private boolean isLegalInDirection(int row, int col, int rowOffset, int colOffset) {
        int newRow = row + rowOffset;
        int newCol = col + colOffset;
        Piece oppositePlayer = getOppositePlayer(currentPlayer);

        if (!(inBounds(newRow, newCol))) {
            return false;
        } else if (!(board[newRow][newCol] == oppositePlayer)) {
            return false;
        } else {
            // Keep scanning in this direction until we either:
            // - hit EMPTY (illegal), or
            // - hit current player's piece (legal)
            while (inBounds(newRow, newCol)) {
                if (board[newRow][newCol] == Piece.EMPTY) {
                    return false;
                }
                if (board[newRow][newCol] == currentPlayer) {
                    return true;
                }
                newRow += rowOffset;
                newCol += colOffset;
            }
        }
        return false;
    }

    private boolean inBounds(int row, int col) {
        return row >= 0 && row < getSize() && col >= 0 && col < getSize();
    }

    private Piece getOppositePlayer(Piece player) {
        return (player == Piece.DARK) ? Piece.LIGHT : Piece.DARK;
    }

    private Result victoryCheck() {
        int n = getSize();
        int darkCount = 0;
        int lightCount = 0;

        for (int r = 0; r < n; r++) {
            for (int c = 0; c < n; c++) {
                if (board[r][c] == Piece.DARK) {
                    darkCount++;
                } else if (board[r][c] == Piece.LIGHT) {
                    lightCount++;
                } else {
                    // If any empty square allows a legal move, the game is not over
                    if (isLegal(r, c)) {
                        return Result.GAME_NOT_OVER;
                    }
                }
            }
        }

        // No legal moves remain: decide winner by piece count
        if (darkCount > lightCount) return Result.DARK_WINS;
        else if (lightCount > darkCount) return Result.LIGHT_WINS;
        else return Result.DRAW;
    }

    /**
     * Configures the opponent type (COMPUTER or NONE).
     *
     * @param s the opponent type
     */
    @Override
    public void configureOpponent(String s) {
        if (s.equals("COMPUTER")) {
            opponentType = "COMPUTER";
        } else {
            opponentType = "NONE";
        }
    }
}
