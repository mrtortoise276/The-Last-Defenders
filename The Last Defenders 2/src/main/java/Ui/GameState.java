package Ui;

import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Random;

public class GameState {
    private static final GameState INSTANCE = new GameState();
    public static GameState get() { return INSTANCE; }

    public static final int BOARD_SIZE = 12;
    public static final int PERIMETER = 4 * (BOARD_SIZE - 1); // 44

    private final ObservableList<Player> players = FXCollections.observableArrayList();
    private final IntegerProperty currentIndex = new SimpleIntegerProperty(0);
    private final IntegerProperty lastRoll = new SimpleIntegerProperty(0);

    private final Random rng = new Random();

    private GameState() {
        // Default 4 players
        players.addAll(
                new Player("Fahiz",  "#ff3b30"),
                new Player("Shohan",    "#34c759"),
                new Player("Fuad",  "#007aff"),
                new Player("Kaif",  "#ffcc00")
        );
    }

    public ObservableList<Player> players() { return players; }
    public int getCurrentIndex() { return currentIndex.get(); }
    public IntegerProperty currentIndexProperty() { return currentIndex; }
    public int getLastRoll() { return lastRoll.get(); }
    public IntegerProperty lastRollProperty() { return lastRoll; }

    public Player current() { return players.get(getCurrentIndex()); }

    public int roll() {
        int r = rng.nextInt(12) + 1;
        lastRoll.set(r);
        // move current player
        Player p = current();
        int newPos = (p.getPos() + r) % PERIMETER;
        p.setPos(newPos);
        return r;
    }

    public void endTurn() {
        currentIndex.set((getCurrentIndex() + 1) % players.size());
    }
}

