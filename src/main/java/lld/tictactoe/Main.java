package lld.tictactoe;


import java.util.*;

enum Pieces {
    CROSS, CIRCLE
}

class Player {

    String name;
    Pieces pieces;

    public Player(String name, Pieces pieces) {
        this.name = name;
        this.pieces = pieces;
    }
}

interface MoveProvider {
    int[] getMove();
}

class UserMoveProvider implements MoveProvider {

    private final Scanner scanner = new Scanner(System.in);

    @Override
    public int[] getMove() {
        return new int[]{scanner.nextInt(), scanner.nextInt()};
    }
}

class Board {
    Pieces[][] board;
    int size;

    public int getSize() {
        return size;
    }

    Board(int size) {
        this.size = size;
        board = new Pieces[size][size];
    }

    public Pieces getPiece(int x, int y) {
        return board[x][y];
    }

    public boolean makeMove(Player player, int x, int y) {
        boolean isValid = isMoveValid(x, y);
        if (!isValid) {
            return false;
        }
        board[x][y] = player.pieces;
        return true;
    }

    private boolean isMoveValid(int x, int y) {
        if (x < 0 || y < 0 || x >= size || y >= size) {
            return false;
        }
        return board[x][y] == null;
    }
}

interface WinningStrategy {
    boolean apply(Player player, int x, int y);
}

class RowWinningStrategy implements WinningStrategy {

    private final Board board;

    RowWinningStrategy(Board board) {
        this.board = board;
    }

    public boolean apply(Player player, int x, int y) {
        for (int i = 0; i < board.size; i++) {
            if (board.getPiece(x, i) != player.pieces) {
                return false;
            }
        }
        return true;
    }
}

class ColumnWinningStrategy implements WinningStrategy {
    private final Board board;

    ColumnWinningStrategy(Board board) {
        this.board = board;
    }

    public boolean apply(Player player, int x, int y) {
        for (int i = 0; i < board.size; i++) {
            if (board.getPiece(i, y) != player.pieces) {
                return false;
            }
        }
        return true;
    }
}

class DiagonalWinningStrategy implements WinningStrategy {

    private final Board board;

    DiagonalWinningStrategy(Board board) {
        this.board = board;
    }

    @Override
    public boolean apply(Player player, int x, int y) {
        int size = board.size;
        int d1 = 0;
        int d2 = 0;
        if (size % 2 == 0 || x != y) {
            return false;
        }
        for (int i = 0; i < size; i++) {
            if (board.getPiece(i, i) == player.pieces) {
                d1++;
            }
            if (board.getPiece(i, size - 1 - i) == player.pieces) {
                d2++;
            }
        }

        return d1 == size || d2 == size;
    }
}

enum GameStatus {
    IN_PROCESS, COMPLETE
}

class Game {
    Board board;
    Deque<Player> playerList;
    List<WinningStrategy> winningStrategyList;
    GameStatus gameStatus;
    MoveProvider moveProvider;
    int currentPlayerIndex;
    int moveCount;

    public Game(Board board, List<WinningStrategy> winningStrategyList, Deque<Player> playerList, MoveProvider moveProvider) {
        this.board = board;
        this.playerList = playerList;
        this.winningStrategyList = winningStrategyList;
        this.currentPlayerIndex = 0;
        this.moveCount = board.getSize() * board.getSize();
        this.moveProvider = moveProvider;
        updateGameStatus(GameStatus.IN_PROCESS);
    }

    public Optional<Player> play() {
        while (moveCount > 0) {
            Player currentPlayer = playerList.getFirst();
            Optional<Player> player = processPlayerMove(currentPlayer, moveProvider);
            if (player.isPresent()) {
                updateGameStatus(GameStatus.COMPLETE);
                return player;
            }
            playerList.addLast(currentPlayer);
            moveCount--;
        }
        updateGameStatus(GameStatus.COMPLETE);
        return Optional.empty();
    }

    private Optional<Player> processPlayerMove(Player player, MoveProvider moveProvider) {
        int x;
        int y;
        while (true) {
            int[] move = moveProvider.getMove();
            x = move[0];
            y = move[1];
            boolean isMoveValid = board.makeMove(player, x, y);
            if (isMoveValid) {
                break;
            } else {
                System.out.println("Invalid Move. Please retry: " + player.name);
            }
        }
        boolean isWinner = checkWinner(player, x, y);
        if (isWinner) {
            return Optional.of(player);
        }
        return Optional.empty();
    }

    private void updateGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }

    private boolean checkWinner(Player player, int x, int y) {
        return winningStrategyList.stream().anyMatch(winningStrategy -> winningStrategy.apply(player, x, y));
    }
}

public class Main {
    public static void main(String[] args) {
        Board board = new Board(3);
        Deque<Player> playerList = new LinkedList<>();
        playerList.add(new Player("Anuj", Pieces.CIRCLE));
        playerList.add(new Player("Ajitesh", Pieces.CROSS));
        List<WinningStrategy> winningStrategyList = List.of(new ColumnWinningStrategy(board), new RowWinningStrategy(board), new DiagonalWinningStrategy(board));
        MoveProvider moveProvider = new UserMoveProvider();
        Game game = new Game(board, winningStrategyList, playerList, moveProvider);
        System.out.println(game.play());
    }
}
