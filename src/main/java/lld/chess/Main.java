package lld.chess;

import java.util.*;

enum PieceColor {
    WHITE,
    BLACK
}

enum PieceType {
    HORSE,
    ELEPHANT,
    PAWN,
    KING,
    QUEEN,
    CAMEL
}

interface PieceMovementStrategy {
    boolean isMoveValid(Board board, Coordinate src, Coordinate dest);
}

class KingMoveStrategy implements PieceMovementStrategy {

    @Override
    public boolean isMoveValid(Board board, Coordinate src, Coordinate dest) {
        return false;
    }
}

class QueenMoveStrategy implements PieceMovementStrategy {

    @Override
    public boolean isMoveValid(Board board, Coordinate src, Coordinate dest) {
        return false;
    }
}

class HorseMoveStrategy implements PieceMovementStrategy {

    @Override
    public boolean isMoveValid(Board board, Coordinate src, Coordinate dest) {
        return false;
    }
}

class ElephantMoveStrategy implements PieceMovementStrategy {

    @Override
    public boolean isMoveValid(Board board, Coordinate src, Coordinate dest) {
        return false;
    }
}

class CamelMoveStrategy implements PieceMovementStrategy {

    @Override
    public boolean isMoveValid(Board board, Coordinate src, Coordinate dest) {
        return false;
    }
}

class PawnMoveStrategy implements PieceMovementStrategy {

    int[][] whiteStraight = new int[][]{{1, 0}};
    int[][] blackStraight = new int[][]{{-1, 0}};

    int[][] whiteDiagonal = new int[][]{{1, -1}, {1, 1}};
    int[][] blackDiagonal = new int[][]{{-1, -1}, {-1, 1}};

    @Override
    public boolean isMoveValid(Board board, Coordinate src, Coordinate dest) {
        ChessPiece pawn = board.getPiece(src);
        int[][] straight = whiteStraight;
        int[][] diagonal = whiteDiagonal;
        if (PieceColor.BLACK == pawn.getPieceColor()) {
            straight = blackStraight;
            diagonal = blackDiagonal;
        }

        for (int[] pos : straight) {
            int newX = pos[0] + src.row;
            int newY = pos[1] + src.column;

            if (newX == dest.row && newY == dest.column) {
                return board.getPiece(dest) == null;
            }
        }

        for (int[] pos : diagonal) {
            int newX = pos[0] + src.row;
            int newY = pos[1] + src.column;

            if (newX == dest.row && newY == dest.column) {
                return board.getPiece(dest) != null;
            }
        }
        return false;
    }
}

class PieceMoveStrategyFactory {
    private static Map<PieceType, PieceMovementStrategy> map = new HashMap<>();

    static {
        map.put(PieceType.CAMEL, new CamelMoveStrategy());
        map.put(PieceType.HORSE, new HorseMoveStrategy());
        map.put(PieceType.PAWN, new PawnMoveStrategy());
        map.put(PieceType.QUEEN, new QueenMoveStrategy());
        map.put(PieceType.ELEPHANT, new ElephantMoveStrategy());
        map.put(PieceType.KING, new KingMoveStrategy());
    }

    public static void addRegisterStrategy(PieceType pieceType, PieceMovementStrategy movementStrategy) {
        map.put(pieceType, movementStrategy);
    }

    public static PieceMovementStrategy getStrategy(PieceType pieceType) {
        return map.get(pieceType);
    }
}

class ChessPiece {
    PieceType pieceType;
    PieceColor pieceColor;
    PieceMovementStrategy pieceMovementStrategy;

    public ChessPiece(PieceType pieceType, PieceColor pieceColor) {
        this.pieceType = pieceType;
        this.pieceColor = pieceColor;
        pieceMovementStrategy = PieceMoveStrategyFactory.getStrategy(pieceType);
    }

    public PieceType getPieceType() {
        return pieceType;
    }

    public PieceColor getPieceColor() {
        return pieceColor;
    }

    public PieceMovementStrategy getPieceMovementStrategy() {
        return pieceMovementStrategy;
    }
}


class PieceFactory {
    public static ChessPiece getChessPiece(PieceType pieceType, PieceColor pieceColor) {
        return new ChessPiece(pieceType, pieceColor);
    }
}


class Coordinate {
    int row;
    int column;

    public Coordinate(int row, int column) {
        this.row = row;
        this.column = column;
    }

    public int getRow() {
        return row;
    }

    public int getColumn() {
        return column;
    }
}

interface MoveProvider {
    Coordinate[] getMove();
}

class ManualMoveProvider implements MoveProvider {

    Scanner sc;

    ManualMoveProvider() {
        sc = new Scanner(System.in);
    }

    @Override
    public Coordinate[] getMove() {
        Coordinate c1 = new Coordinate(sc.nextInt(), sc.nextInt());
        Coordinate c2 = new Coordinate(sc.nextInt(), sc.nextInt());
        return new Coordinate[]{c1, c2};
    }
}

class AiMoveProvider implements MoveProvider {

    @Override
    public Coordinate[] getMove() {
        return new Coordinate[0];
    }
}


class Player {
    String name;
    PieceColor pieceColor;
    MoveProvider moveProvider;

    public Player(String name, MoveProvider moveProvider, PieceColor pieceColor) {
        this.name = name;
        this.moveProvider = moveProvider;
        this.pieceColor = pieceColor;
    }

    public String getName() {
        return name;
    }

    public PieceColor getPieceColor() {
        return pieceColor;
    }

    public MoveProvider getMoveProvider() {
        return moveProvider;
    }
}

interface BoardInitializationStrategy {
    void initialiseBoard(ChessPiece[][] board);
}

class RegularBoard implements BoardInitializationStrategy {

    @Override
    public void initialiseBoard(ChessPiece[][] chessBoard) {
        for (int i = 0; i < 8; i++) {
            chessBoard[1][i] = PieceFactory.getChessPiece(PieceType.PAWN, PieceColor.WHITE);
            chessBoard[6][i] = PieceFactory.getChessPiece(PieceType.PAWN, PieceColor.BLACK);
        }

        chessBoard[0][0] = PieceFactory.getChessPiece(PieceType.ELEPHANT, PieceColor.WHITE);
        chessBoard[0][1] = PieceFactory.getChessPiece(PieceType.HORSE, PieceColor.WHITE);
        chessBoard[0][2] = PieceFactory.getChessPiece(PieceType.CAMEL, PieceColor.WHITE);
        chessBoard[0][3] = PieceFactory.getChessPiece(PieceType.KING, PieceColor.WHITE);
        chessBoard[0][4] = PieceFactory.getChessPiece(PieceType.QUEEN, PieceColor.WHITE);
        chessBoard[0][5] = PieceFactory.getChessPiece(PieceType.CAMEL, PieceColor.WHITE);
        chessBoard[0][6] = PieceFactory.getChessPiece(PieceType.HORSE, PieceColor.WHITE);
        chessBoard[0][7] = PieceFactory.getChessPiece(PieceType.ELEPHANT, PieceColor.WHITE);


        chessBoard[7][0] = PieceFactory.getChessPiece(PieceType.ELEPHANT, PieceColor.BLACK);
        chessBoard[7][1] = PieceFactory.getChessPiece(PieceType.HORSE, PieceColor.BLACK);
        chessBoard[7][2] = PieceFactory.getChessPiece(PieceType.CAMEL, PieceColor.BLACK);
        chessBoard[7][3] = PieceFactory.getChessPiece(PieceType.KING, PieceColor.BLACK);
        chessBoard[7][4] = PieceFactory.getChessPiece(PieceType.QUEEN, PieceColor.BLACK);
        chessBoard[7][5] = PieceFactory.getChessPiece(PieceType.CAMEL, PieceColor.BLACK);
        chessBoard[7][6] = PieceFactory.getChessPiece(PieceType.HORSE, PieceColor.BLACK);
        chessBoard[7][7] = PieceFactory.getChessPiece(PieceType.ELEPHANT, PieceColor.BLACK);
    }
}

class Board {
    ChessPiece[][] chessBoard;
    int dimension;

    Board(int boardDimension, BoardInitializationStrategy strategy) {
        chessBoard = new ChessPiece[boardDimension][boardDimension];
        this.dimension = boardDimension;
        strategy.initialiseBoard(chessBoard);
    }

    public ChessPiece getPiece(Coordinate source) {
        return chessBoard[source.getRow()][source.getColumn()];
    }

    public boolean isMoveValid(Player player, Coordinate source, Coordinate destination) {
        ChessPiece chessPiece = getPiece(source);
        if (chessPiece == null) {
            System.out.println("Invalid Move");
            return false;
        }
        if (player.getPieceColor() != chessPiece.pieceColor) {
            System.out.println("Invalid Move");
            return false;
        }
        return chessPiece.getPieceMovementStrategy().isMoveValid(this, source, destination);
    }

    public void updateBoard(Coordinate source, Coordinate destination) {
        chessBoard[destination.getRow()][destination.getColumn()] = chessBoard[source.getRow()][source.getColumn()];
        chessBoard[source.getRow()][source.getColumn()] = null;
    }
}

enum GameStatus {
    Initiated,
    InProgress,
    Completed
}

class Game {
    private Deque<Player> playerQueue;
    private Board board;
    private List<GameEndingStrategy> gameEndingStrategyList;
    private GameWinningStrategy gameWinningStrategy;
    private GameStatus gameStatus;

    public Game(Deque<Player> playerQueue, Board board, List<GameEndingStrategy> gameEndingStrategyList, CheckWinner checkWinner) {
        this.playerQueue = playerQueue;
        this.board = board;
        this.gameEndingStrategyList = gameEndingStrategyList;
        this.gameWinningStrategy = checkWinner;
        setGameStatus(GameStatus.Initiated);
    }

    private void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }

    public Optional<Player> play() {
        setGameStatus(GameStatus.InProgress);
        while (gameStatus != GameStatus.Completed) {
            Player player = playerQueue.poll();
            Coordinate[] move = player.getMoveProvider().getMove();
            boolean isMoveValid = board.isMoveValid(player, move[0], move[1]);
            if (!isMoveValid) {
                System.out.println("Please retry");
                playerQueue.addFirst(player);
            } else {
                board.updateBoard(move[0], move[1]);
                playerQueue.addLast(player);
            }
            Optional<GameEndingStrategy> isGameEnded = gameEndingStrategyList
                    .stream()
                    .filter(gameEndingStrategy -> gameEndingStrategy.isGameEnded(board, move[1]))
                    .findAny();
            if (isGameEnded.isPresent()) {
                setGameStatus(GameStatus.Completed);
                return Optional.empty();
            }
            if (gameWinningStrategy.isWinner(board, move[1])) {
                setGameStatus(GameStatus.Completed);
                return Optional.of(player);
            }
        }
        return Optional.empty();
    }
}

// CheckMate & Stalemate
interface GameEndingStrategy {
    boolean isGameEnded(Board board, Coordinate coordinate);
}

class StaleMate implements GameEndingStrategy {

    @Override
    public boolean isGameEnded(Board board, Coordinate coordinate) {
        return false;
    }
}

class CheckMate implements GameEndingStrategy {

    @Override
    public boolean isGameEnded(Board board, Coordinate coordinate) {
        return false;
    }
}

interface GameWinningStrategy {
    boolean isWinner(Board board, Coordinate coordinate);
}

class CheckWinner implements GameWinningStrategy {

    @Override
    public boolean isWinner(Board board, Coordinate coordinate) {
        return false;
    }
}

public class Main {
    public static void main(String[] args) {
        List<GameEndingStrategy> gameEndingStrategyList = new ArrayList<>();
        gameEndingStrategyList.add(new CheckMate());
        gameEndingStrategyList.add(new StaleMate());

        MoveProvider moveProvider = new ManualMoveProvider();
        Player p1 = new Player("Anuj", moveProvider, PieceColor.WHITE);
        Player p2 = new Player("Ajitesh", moveProvider, PieceColor.BLACK);

        Deque<Player> q = new LinkedList<>();
        q.add(p1);
        q.add(p2);

        Board board = new Board(8, new RegularBoard());
        Game game = new Game(q, board, gameEndingStrategyList, new CheckWinner());
        game.play();

    }
}
