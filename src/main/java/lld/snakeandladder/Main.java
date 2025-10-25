package lld.snakeandladder;


import java.util.*;
import java.util.random.RandomGenerator;

class Dice {
    private final int faces;
    private final int numberOfDice;
    private final int max;
    private final RandomGenerator randomGenerator;

    public Dice(RandomGenerator random, int faces, int numberOfDice) {
        this.faces = faces;
        this.numberOfDice = numberOfDice;
        this.max = faces * numberOfDice;
        this.randomGenerator = random;
    }

    public int roll() {
        // “If you roll 2 dice, do all sums have equal probability? How will you fix it?”
        //→ This is a nice opportunity to show deeper thinking (by simulating each die separately).
        return this.randomGenerator.nextInt(numberOfDice, max + 1);
    }
}

enum BoardObjectEnum {
    SNAKE,
    LADDER
}

abstract class BoardObject {
    int source;
    int destination;
    BoardObjectEnum objectType;

    public BoardObject(int source, int destination, BoardObjectEnum objectType) {
        this.source = source;
        this.destination = destination;
        this.objectType = objectType;
    }

    public int getSource() {
        return source;
    }

    public int getDestination() {
        return destination;
    }

    public BoardObjectEnum getObjectType() {
        return objectType;
    }
}

class Ladder extends BoardObject {
    Ladder(int source, int destination) {
        super(source, destination, BoardObjectEnum.LADDER);
    }
}

class Snake extends BoardObject {
    Snake(int source, int destination) {
        super(source, destination, BoardObjectEnum.SNAKE);
    }
}

class Player {
    private final String name;
    private int position;

    Player(String name, int initialPosition) {
        this.name = name;
        this.position = initialPosition;
    }

    public void updatePosition(int newPos) {
        this.position = newPos;
    }

    public String getName() {
        return name;
    }

    public int getPosition() {
        return position;
    }
}

class Board {
    private final int row;
    private final int col;
    private final int total;
    private Map<Integer, BoardObject> boardObjectMap;

    public Board(int row, int col, List<BoardObject> boardObjectList) {
        this.row = row;
        this.col = col;
        total = row * col;
        populateMap(boardObjectList);
    }

    private void populateMap(List<BoardObject> boardObjectList) {
        boardObjectMap = new HashMap<>();
        boardObjectList.forEach(boardObject -> boardObjectMap.compute(boardObject.getSource(), (key, val) -> {
            if (val != null) {
                throw new RuntimeException("Invalid configuration for the board");
            }
            return boardObject;
        }));
    }

    public int getMax() {
        return total;
    }

    public void makeMove(Player player, int numberOfMove) {
        int newPosition = player.getPosition() + numberOfMove;
        if (newPosition > total) {
            return;
        }
        Optional<BoardObject> isObjectExist = getObstacle(newPosition);
        if (isObjectExist.isPresent()) {
            player.updatePosition(isObjectExist.get().getDestination());
        } else {
            player.updatePosition(newPosition);
        }
    }

    private Optional<BoardObject> getObstacle(int newPosition) {
        if (boardObjectMap.containsKey(newPosition)) {
            return Optional.of(boardObjectMap.get(newPosition));
        }
        return Optional.empty();
    }
}

interface WinningStrategy {
    boolean isWinner(Board board, Player player);
}

class DefaultWinningStrategy implements WinningStrategy {
    @Override
    public boolean isWinner(Board board, Player player) {
        return board.getMax() == player.getPosition();
    }
}

enum GameStatus {
    INITIATED,
    IN_PROCESS,
    COMPLETED
}

interface GameSubject {
    void addObserver(GameObserver observer);

    void removeObserver(GameObserver observer);

    void notifyPlayerMove(Player player, int move, int newPos);

    void notifyPlayerWin(Player player);

    void notifyGameStart();

    void notifyGameEnd();
}

interface GameObserver {
    void onPlayerMove(Player player, int move, int newPos);

    void onPlayerWin(Player player);

    void onGameStart();

    void onGameEnd();
}


abstract class GamePlay implements GameSubject {

    Board board;
    Dice dice;
    Queue<Player> playerQueue;
    WinningStrategy winningStrategy;
    GameStatus gameStatus;
    List<GameObserver> gameObservers;

    public GamePlay(Board board, Dice dice, Queue<Player> playerQueue, WinningStrategy winningStrategy) {
        this.board = board;
        this.dice = dice;
        this.playerQueue = playerQueue;
        this.winningStrategy = winningStrategy;
        gameObservers = new ArrayList<>();
        setGameStatus(GameStatus.INITIATED);
    }

    public void setGameStatus(GameStatus gameStatus) {
        this.gameStatus = gameStatus;
    }

    public GameStatus getGameStatus() {
        return gameStatus;
    }

    @Override
    public void addObserver(GameObserver observer) {
        gameObservers.add(observer);
    }

    @Override
    public void removeObserver(GameObserver observer) {
        gameObservers.remove(observer);
    }


    @Override
    public void notifyPlayerMove(Player player, int move, int newPos) {
        gameObservers.forEach(gameObserver -> gameObserver.onPlayerMove(player, move, newPos));
    }

    @Override
    public void notifyPlayerWin(Player player) {
        gameObservers.forEach(gameObserver -> gameObserver.onPlayerWin(player));
    }

    @Override
    public void notifyGameStart() {
        gameObservers.forEach(gameObserver -> gameObserver.onGameStart());
    }

    @Override
    public void notifyGameEnd() {
        gameObservers.forEach(gameObserver -> gameObserver.onGameEnd());
    }

    public abstract Player play();
}

class SinglePlayerWinner extends GamePlay {

    public SinglePlayerWinner(Board board, Dice dice, Queue<Player> playerQueue, WinningStrategy winningStrategy) {
        super(board, dice, playerQueue, winningStrategy);
    }

    @Override
    public Player play() {
        setGameStatus(GameStatus.IN_PROCESS);
        notifyGameStart();
        while (gameStatus != GameStatus.COMPLETED) {
            Player player = playerQueue.poll();
            int move = dice.roll();
            notifyPlayerMove(player, move, player.getPosition());
            board.makeMove(player, move);
            boolean checkWinner = winningStrategy.isWinner(board, player);
            if (checkWinner) {
                setGameStatus(GameStatus.COMPLETED);
                notifyPlayerWin(player);
                return player;
            } else {
                playerQueue.add(player);
            }
        }
        notifyGameEnd();
        return null;
    }
}

class MultiPlayerWinner extends GamePlay {

    public MultiPlayerWinner(Board board, Dice dice, Queue<Player> playerQueue, WinningStrategy winningStrategy) {
        super(board, dice, playerQueue, winningStrategy);
    }

    @Override
    public Player play() {
        setGameStatus(GameStatus.IN_PROCESS);
        notifyGameStart();
        while (playerQueue.size() > 1) {
            Player player = playerQueue.poll();
            int move = dice.roll();
            notifyPlayerMove(player, player.getPosition(), move);
            board.makeMove(player, move);
            boolean checkWinner = winningStrategy.isWinner(board, player);
            if (checkWinner) {
                notifyPlayerWin(player);
            } else {
                playerQueue.add(player);
            }
        }
        notifyGameEnd();
        setGameStatus(GameStatus.COMPLETED);
        return playerQueue.poll();
    }
}

class WebUi implements GameObserver {

    @Override
    public void onPlayerMove(Player player, int move, int newPos) {
        System.out.println("Player: " + player.getName() + " moved: " + move + " to new position: " + newPos);
    }

    @Override
    public void onPlayerWin(Player player) {
        System.out.println("Player win: " + player.getName());
    }

    @Override
    public void onGameStart() {
        System.out.println("Game Started");
    }

    @Override
    public void onGameEnd() {
        System.out.println("Game ended");
    }
}

public class Main {
    public static void main(String[] args) {
        BoardObject snake = new Snake(50, 20);
        BoardObject ladder = new Ladder(5, 10);
        List<BoardObject> boardObjectList = List.of(snake, ladder);

        Dice dice = new Dice(new Random(), 6, 1);

        Player p1 = new Player("Anuj", 1);
        Player p2 = new Player("Ajitesh", 1);
        Player p3 = new Player("Ayesha", 1);
        Queue<Player> playerQueue = new LinkedList<>();
        playerQueue.add(p1);
        playerQueue.add(p2);
        playerQueue.add(p3);

        Board board = new Board(10, 10, boardObjectList);

        WinningStrategy winningStrategy = new DefaultWinningStrategy();

        GamePlay game = new SinglePlayerWinner(board, dice, playerQueue, winningStrategy);
        game.addObserver(new WebUi());
        game.play();
    }
}
