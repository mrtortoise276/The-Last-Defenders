
package Ui;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Paint;
import javafx.scene.shape.Circle;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class BoardController implements GameSync.GameSyncListener {


    @FXML private GridPane boardGrid;
    @FXML private Button btnBackToLobby, btnRollDice, btnEndTurn;

    // Player panel labels
    @FXML private Label p1Name, p1Stats, p1Pos;
    @FXML private Label p2Name, p2Stats, p2Pos;
    @FXML private Label p3Name, p3Stats, p3Pos;
    @FXML private Label p4Name, p4Stats, p4Pos;
    @FXML private Label turnLabel, lastRollLabel;

    private final GameState state = GameState.get();
    private final GameSync sync = new LocalSync();

    // token nodes for players
    private final Map<Player, Circle> tokens = new HashMap<>();

    private static final int N = GameState.BOARD_SIZE;          // 12
    private static final int PERIM = GameState.PERIMETER;       // 44

    @FXML
    public void initialize() {
        // 1) Build outer-edge tiles (buttons with borders)
        for (int r = 0; r < N; r++) {
            for (int c = 0; c < N; c++) {
                StackPane cell = new StackPane();
                cell.setPrefSize(65, 65);
                cell.setStyle("-fx-border-color: black; -fx-background-color: #1b1b1b;");
                if (isEdge(r, c)) {
                    Button tile = new Button(tileLabelFor(r, c));
                    tile.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
                    tile.setStyle("-fx-background-color: " + tileColorFor(r, c) + "; -fx-border-color: black; -fx-font-size: 10;");
                    tile.setOnAction(e -> showTileInfo(tile.getText()));
                    cell.getChildren().add(tile);
                }
                StackPane.setAlignment(cell, Pos.CENTER);
                boardGrid.add(cell, c, r);
            }
        }

        // 2) Create tokens for players (colored circles) and place them
        for (Player p : state.players()) {
            Circle token = new Circle(10);
            token.setFill(Paint.valueOf(p.getColor()));
            tokens.put(p, token);
            placeToken(p); // initial
            // live movement
            p.posProperty().addListener((obs, o, nVal) -> placeToken(p));
        }

        // 3) Bind right panel to live player data
        bindPlayerPanel(0, p1Name, p1Stats, p1Pos);
        bindPlayerPanel(1, p2Name, p2Stats, p2Pos);
        bindPlayerPanel(2, p3Name, p3Stats, p3Pos);
        bindPlayerPanel(3, p4Name, p4Stats, p4Pos);

        // 4) Turn + roll labels
        updateHeader();
        state.currentIndexProperty().addListener((o, ov, nv) -> updateHeader());
        state.lastRollProperty().addListener((o, ov, nv) -> lastRollLabel.setText("Last Roll: " + nv));

        // 5) Buttons
        btnRollDice.setOnAction(e -> {
            int r = state.roll();
            sync.broadcast(state);
            // (optional) trigger tile effects here
        });

        btnEndTurn.setOnAction(e -> {
            state.endTurn();
            sync.broadcast(state);
        });

        btnBackToLobby.setOnAction(e -> goBackToLobby());

        // 6) "Real-time" subscription (Local); swap with network later
        sync.subscribe(this);
    }

    // GameSync listener
    @Override
    public void onUpdate(GameState state) {
        // In real networking, this would be called on updates from other clients
        updateHeader();
        // positions already bound via listeners; force ensure tokens in place
        for (Player p : state.players()) placeToken(p);
    }

    private void bindPlayerPanel(int idx, Label name, Label stats, Label pos) {
        Player p = state.players().get(idx);
        name.textProperty().bind(p.nameProperty());
        stats.textProperty().bind(p.hpProperty().asString().concat(" HP  |  ")
                .concat(p.moneyProperty().asString()).concat(" $  |  ")
                .concat(p.medProperty().asString()).concat(" med  |  ATK ")
                .concat(p.atkProperty().asString()));
        pos.textProperty().bind(p.posProperty().asString("Pos: %d / " + PERIM));
    }

    private void updateHeader() {
        turnLabel.setText("Turn: " + state.current().getName());
        lastRollLabel.setText("Last Roll: " + state.getLastRoll());
    }

    private boolean isEdge(int r, int c) {
        return r == 0 || c == 0 || r == N - 1 || c == N - 1;
    }

    private String tileLabelFor(int r, int c) {
        // simple rotation of types; you can map exactly to your GDD later
        String[] types = {"Territory", "Zombie", "Safe Haven", "Resource", "Scenario", "Special"};
        int idx = (r + c) % types.length;
        return types[idx];
    }

    private String tileColorFor(int r, int c) {
        // match label colors
        String type = tileLabelFor(r, c);
        switch (type) {
            case "Territory": return "lightgreen";
            case "Zombie": return "salmon";
            case "Safe Haven": return "lightblue";
            case "Resource": return "khaki";
            case "Scenario": return "orange";
            default: return "violet";
        }
    }

    private void showTileInfo(String type) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Tile Info");
        a.setHeaderText("You landed on: " + type);
        switch (type) {
            case "Zombie": a.setContentText("Fight zombies: roll + ATK vs threat."); break;
            case "Safe Haven": a.setContentText("Heal, trade, negotiate alliances."); break;
            case "Resource": a.setContentText("Collect supplies: ammo/food/medicine."); break;
            case "Scenario": a.setContentText("Random survival event (good/ill)."); break;
            case "Special": a.setContentText("Blessing/curse or event trigger."); break;
            default: a.setContentText("Claimable territory. Build Trap or Hospital."); break;
        }
        a.showAndWait();
    }

    private void placeToken(Player p) {
        // Remove token if already attached somewhere else
        Circle tk = tokens.get(p);
        if (tk.getParent() != null) {
            ((Pane) tk.getParent()).getChildren().remove(tk);
        }
        int pos = p.getPos();
        int[] rc = indexToRC(pos);
        // Place token into that cell (StackPane)
        Node cell = getNodeByRowColumnIndex(rc[0], rc[1], boardGrid);
        if (cell instanceof StackPane sp) {
            // Offset tokens so multiple players can sit on same cell
            int idx = state.players().indexOf(p);
            StackPane.setAlignment(tk, Pos.BOTTOM_CENTER);
            tk.setTranslateX((idx - 1.5) * 14);  // spread horizontally
            tk.setTranslateY(-6);                // lift slightly
            sp.getChildren().add(tk);
        }
    }

    // Map track index (0..PERIM-1) to edge cell (r,c) around 12x12
    private int[] indexToRC(int index) {
        int n = N;
        int side = n - 1; // 11
        if (index < side) {                // top row, left->right (0..10)
            return new int[]{0, index};
        } else if (index < side * 2) {     // right col, top->bottom
            int k = index - side;
            return new int[]{k, n - 1};
        } else if (index < side * 3) {     // bottom row, right->left
            int k = index - side * 2;
            return new int[]{n - 1, (n - 1) - k};
        } else {                            // left col, bottom->top
            int k = index - side * 3;
            return new int[]{(n - 1) - k, 0};
        }
    }

    private Node getNodeByRowColumnIndex(int row, int col, GridPane gridPane) {
        for (Node node : gridPane.getChildren()) {
            Integer r = GridPane.getRowIndex(node);
            Integer c = GridPane.getColumnIndex(node);
            int rr = r == null ? 0 : r;
            int cc = c == null ? 0 : c;
            if (rr == row && cc == col) return node;
        }
        return null;
    }

    private void goBackToLobby() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Ui/Lobby.fxml"));
            Stage stage = (Stage) btnBackToLobby.getScene().getWindow();
            stage.setScene(new Scene(loader.load(), 900, 600));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
