package com.example.memoryallocation;

import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.*;
import javafx.scene.Scene;
import javafx.scene.canvas.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import java.util.*;

public class MemoryAllocationApplication extends Application {
    // Simple default colors for memory segments
    static final Color[] PROC_COLORS = {
            Color.LIGHTBLUE, Color.LIGHTGREEN, Color.LIGHTSALMON,
            Color.LAVENDER, Color.LIGHTYELLOW, Color.LIGHTPINK, Color.LIGHTCYAN
    };

    MemoryManager manager;
    int   totalMemory;
    boolean initialized = false;
    int   colorIdx = 0;
    final Map<String, Color> procColors  = new LinkedHashMap<>();
    final List<int[]>        pendingHoles = new ArrayList<>();
    final List<Segment>      pendingSegs  = new ArrayList<>();
    Canvas   memCanvas;
    TextField fTotalMem, fHoleStart, fHoleSize, fProcName, fSegName, fSegSize;
    ComboBox<String> algoCombo, deallocCombo;
    TableView<String[]> tblAlloc, tblHoles, tblSegs;
    final ObservableList<String> holeItems = FXCollections.observableArrayList();
    final ObservableList<String> segItems  = FXCollections.observableArrayList();

    Button btnAddSeg, btnClrSeg, btnAlloc, btnDealloc;

    // Cards to control enable/disable
    VBox step1Card, step2Card, step3Card;

    @Override
    public void start(Stage stage) {
        stage.setTitle("Memory Allocation Simulator");

        BorderPane root = new BorderPane();
        root.setTop(titleBar());

        // Three columns: memory bar | tables | controls
        HBox body = new HBox(0,
                memoryBar(),
                centerTables(),
                controlPanel()
        );
        root.setCenter(body);

        stage.setScene(new Scene(root, 1400, 900));
        stage.setMinWidth(1100);
        stage.setMinHeight(700);
        stage.show();

        // Initially lock Step 1 and Step 2 until algorithm is chosen
        step1Card.setDisable(true);
        step2Card.setDisable(true);
        step3Card.setDisable(true);
    }

    private HBox titleBar() {
        Label title = styled("Memory Allocation Simulator", 20, true);
        Label sub   = styled("Segmentation  |  First-Fit & Best-Fit", 12, false);
        VBox left = new VBox(2, title, sub);

        algoCombo = new ComboBox<>(FXCollections.observableArrayList("First-Fit", "Best-Fit"));
        algoCombo.setValue("First-Fit");

        // When algorithm is selected, enable Step 1
        algoCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            if (!initialized) {
                step1Card.setDisable(false);
            }
        });

        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);

        HBox bar = new HBox(10, left, gap,
                styled("Algorithm:", 12, false), algoCombo);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.setPadding(new Insets(12, 20, 12, 20));
        return bar;
    }

    private VBox memoryBar() {
        memCanvas = new Canvas(380, 820);
        drawCanvas();

        ScrollPane sp = new ScrollPane(memCanvas);
        sp.setFitToWidth(true);
        VBox.setVgrow(sp, Priority.ALWAYS);

        VBox panel = new VBox(8, styled("Memory Layout", 14, true), sp);
        panel.setPadding(new Insets(10, 8, 10, 10));
        panel.setMinWidth(420); panel.setPrefWidth(420);
        return panel;
    }

    private VBox centerTables() {
        tblAlloc = table("Process", "Segment", "Base (K)", "Size (K)", "End (K)");
        tblHoles = table("Hole #",  "Start (K)", "End (K)", "Size (K)");
        tblSegs  = table("Process", "Segment",   "Base (K)", "Size (K)");

        TabPane tabs = new TabPane(
                tab("Allocated Partitions", tblAlloc),
                tab("Free Holes",           tblHoles),
                tab("Segment Tables",       tblSegs)
        );
        tabs.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);
        VBox.setVgrow(tabs, Priority.ALWAYS);

        VBox box = new VBox(tabs);
        box.setPadding(new Insets(8, 6, 8, 6));
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private Tab tab(String name, javafx.scene.Node content) {
        return new Tab("  " + name + "  ", content);
    }

    private TableView<String[]> table(String... cols) {
        TableView<String[]> tv = new TableView<>();
        tv.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        tv.setPlaceholder(styled("No data yet", 12, false));
        for (int i = 0; i < cols.length; i++) {
            final int idx = i;
            TableColumn<String[], String> col = new TableColumn<>(cols[i]);
            col.setCellValueFactory(c ->
                    new SimpleStringProperty(
                            c.getValue() != null && idx < c.getValue().length
                                    ? c.getValue()[idx] : ""));
            tv.getColumns().add(col);
        }
        return tv;
    }

    private ScrollPane controlPanel() {
        VBox col = new VBox(10, step1(), step2(), step3());
        col.setPadding(new Insets(10, 10, 10, 6));

        ScrollPane sp = new ScrollPane(col);
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setPrefWidth(370); sp.setMinWidth(350);
        return sp;
    }

    private VBox step1() {
        step1Card = card("Step 1 — Setup Memory");
        fTotalMem  = field("1000");
        fHoleStart = field("0");
        fHoleSize  = field("200");
        GridPane grid = grid2col();
        grid.addRow(0, styled("Total Memory (K):", 12, false), fTotalMem);
        grid.addRow(1, styled("Hole Start (K):",   12, false), fHoleStart);
        grid.addRow(2, styled("Hole Size (K):",    12, false), fHoleSize);
        ListView<String> holeList = listView(holeItems, 70);
        Button addHole = btn("+ Add Hole");
        Button clrHole = btn("Clear");
        HBox holeBtns  = new HBox(6, addHole, clrHole);
        Button btnInit  = wideBtn("⚙  Initialize Memory");
        Button btnReset = wideBtn("⟳  Reset");
        HBox.setHgrow(btnInit,  Priority.ALWAYS);
        HBox.setHgrow(btnReset, Priority.ALWAYS);
        HBox initRow = new HBox(6, btnInit, btnReset);
        addHole.setOnAction(e -> {
            try {
                int hs = Integer.parseInt(fHoleStart.getText().trim());
                int hz = Integer.parseInt(fHoleSize.getText().trim());
                if (hz <= 0) throw new NumberFormatException();
                pendingHoles.add(new int[]{hs, hz});
                holeItems.add("Start=" + hs + "   Size=" + hz);
                fHoleStart.clear(); fHoleSize.clear();
            } catch (NumberFormatException ex) { err("Invalid hole values."); }
        });

        clrHole.setOnAction(e -> { pendingHoles.clear(); holeItems.clear(); });
        btnInit.setOnAction(e -> initMemory());
        btnReset.setOnAction(e -> {
            initialized = false; manager = null;
            pendingHoles.clear(); holeItems.clear();
            pendingSegs.clear();  segItems.clear();
            procColors.clear();   colorIdx = 0;
            fTotalMem.setText("1000"); fHoleStart.setText("0"); fHoleSize.setText("200");
            fProcName.setText("P1");   fSegName.setText("Code"); fSegSize.setText("50");
            algoCombo.setDisable(false);
            // Reset locks: Step 1 disabled again, Step 2 disabled, Step 3 disabled
            step1Card.setDisable(true);
            step2Card.setDisable(true);
            step3Card.setDisable(true);
            btnAddSeg.setDisable(true); btnClrSeg.setDisable(true);
            btnAlloc.setDisable(true);  btnDealloc.setDisable(true);
            deallocCombo.getItems().clear();
            tblAlloc.getItems().clear(); tblHoles.getItems().clear(); tblSegs.getItems().clear();
            drawCanvas();
        });

        step1Card.getChildren().addAll(
                grid,
                gap(4),
                styled("Pending holes:", 11, false),
                holeList, holeBtns,
                gap(6),
                initRow
        );
        return step1Card;
    }

    private void initMemory() {
        try {
            int ms = Integer.parseInt(fTotalMem.getText().trim());
            if (ms <= 0) throw new NumberFormatException();
            totalMemory = ms;
            AllocationStrategy strat = algoCombo.getValue().equals("First-Fit")
                    ? new FirstFitStrategy() : new BestFitStrategy();
            manager = new MemoryManager(ms, strat);
            for (int[] h : pendingHoles) manager.addInitialHole(h[0], h[1]);
            manager.finalizeSetup();
            initialized = true; colorIdx = 0; procColors.clear();
            algoCombo.setDisable(true);  // lock algorithm after init
            // After memory initialized, unlock Step 2 and Step 3
            step2Card.setDisable(false);
            step3Card.setDisable(false);
            btnAddSeg.setDisable(false); btnClrSeg.setDisable(false);
            btnAlloc.setDisable(false);  btnDealloc.setDisable(false);
            updateAll();
            info("Memory initialized!\n\nTotal: " + ms + " K\nAlgorithm: "
                    + algoCombo.getValue() + "\nHoles: " + pendingHoles.size());
        } catch (NumberFormatException ex) { err("Enter a valid positive integer for memory size."); }
    }

    private VBox step2() {
        step2Card = card("Step 2 — Add Process & Allocate");
        fProcName = field("P1");
        fSegName  = field("Code");
        fSegSize  = field("50");
        GridPane grid = grid2col();
        grid.addRow(0, styled("Process Name:",     12, false), fProcName);
        grid.addRow(1, styled("Segment Name:",     12, false), fSegName);
        grid.addRow(2, styled("Segment Size (K):", 12, false), fSegSize);
        ListView<String> segList = listView(segItems, 85);
        btnAddSeg = btn("+ Add Segment");
        btnClrSeg = btn("Clear All");
        btnAddSeg.setDisable(true); btnClrSeg.setDisable(true);
        HBox segBtns = new HBox(6, btnAddSeg, btnClrSeg);
        btnAlloc = wideBtn("▶  Allocate Process");
        btnAlloc.setDisable(true);
        btnAddSeg.setOnAction(e -> {
            try {
                String sn = fSegName.getText().trim();
                int sz = Integer.parseInt(fSegSize.getText().trim());
                if (sn.isEmpty() || sz <= 0) throw new NumberFormatException();
                pendingSegs.add(new Segment(sn, sz));
                segItems.add(sn + "  →  " + sz + " K");
                fSegName.clear(); fSegSize.clear();
            } catch (IllegalArgumentException ex) {
                err("Enter a valid segment name and positive size.");
            }
        });
        btnClrSeg.setOnAction(e -> { pendingSegs.clear(); segItems.clear(); });
        btnAlloc.setOnAction(e -> doAllocate());
        step2Card.getChildren().addAll(
                grid,
                gap(4),
                styled("Segments for this process:", 11, false),
                segList, segBtns,
                gap(6),
                btnAlloc
        );
        return step2Card;
    }

    private VBox step3() {
        step3Card = card("Step 3 — Deallocate Process");
        deallocCombo = new ComboBox<>();
        deallocCombo.setMaxWidth(Double.MAX_VALUE);
        btnDealloc = wideBtn("✕  Deallocate & Free Memory");
        btnDealloc.setDisable(true);
        btnDealloc.setOnAction(e -> {
            String name = deallocCombo.getValue();
            if (name == null || name.isEmpty()) { err("Select a process to deallocate."); return; }
            manager.deallocate(name);
            updateAll();
            info("Process '" + name + "' removed from memory.\nAdjacent holes have been merged.");
        });
        step3Card.getChildren().addAll(
                styled("Select process to remove:", 12, false),
                deallocCombo,
                gap(6),
                btnDealloc
        );
        return step3Card;
    }

    private void doAllocate() {
        if (!initialized)                            { err("Initialize memory first (Step 1)."); return; }
        String pn = fProcName.getText().trim();
        if (pn.isEmpty())                            { err("Enter a process name."); return; }
        if (pendingSegs.isEmpty())                   { err("Add at least one segment first."); return; }
        if (manager.getProcesses().containsKey(pn))  { err("Process '" + pn + "' already exists."); return; }
        Color col = PROC_COLORS[colorIdx % PROC_COLORS.length];
        colorIdx++;
        procColors.put(pn, col);
        Process proc = new Process(pn);
        for (Segment s : pendingSegs) proc.addSegment(s);
        boolean ok = manager.allocate(proc);
        if (ok) {
            int total = pendingSegs.stream().mapToInt(Segment::getSize).sum();
            fProcName.setText("P" + (manager.getProcesses().size() + 1));
            pendingSegs.clear(); segItems.clear();
            updateAll();
            info("Process '" + pn + "' allocated!\n\nSegments: "
                    + proc.getSegments().size() + "\nTotal size: " + total + " K");
        } else {
            procColors.remove(pn); colorIdx--;
            err("Process '" + pn + "' could not be allocated.\n"
                    + "One or more segments do not fit in any available hole.");
        }
    }

    private void updateAll() {
        drawCanvas();
        tblAlloc.getItems().clear();
        for (Map.Entry<String, Process> e : manager.getProcesses().entrySet())
            for (Segment s : e.getValue().getSegments())
                tblAlloc.getItems().add(new String[]{
                        e.getKey(), s.getName(), ""+s.getBase(), ""+s.getSize(), ""+s.getEnd()
                });
        tblHoles.getItems().clear();
        int hi = 1;
        for (Hole h : manager.getHoles())
            tblHoles.getItems().add(new String[]{
                    "Hole "+hi++, ""+h.getStart(), ""+h.getEnd(), ""+h.getSize()
            });
        tblSegs.getItems().clear();
        for (Map.Entry<String, Process> e : manager.getProcesses().entrySet())
            for (Segment s : e.getValue().getSegments())
                tblSegs.getItems().add(new String[]{
                        e.getKey(), s.getName(), ""+s.getBase(), ""+s.getSize()
                });
        String cur = deallocCombo.getValue();
        deallocCombo.getItems().setAll(manager.getProcesses().keySet());
        if (cur != null && deallocCombo.getItems().contains(cur))
            deallocCombo.setValue(cur);
        else if (!deallocCombo.getItems().isEmpty())
            deallocCombo.getSelectionModel().selectFirst();
    }

    private void drawCanvas() {
        GraphicsContext gc = memCanvas.getGraphicsContext2D();
        double W = memCanvas.getWidth(), H = memCanvas.getHeight();
        gc.setFill(Color.WHITE);
        gc.fillRect(0, 0, W, H);
        if (!initialized) {
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font("Segoe UI", 13));
            gc.setTextAlign(TextAlignment.CENTER);
            gc.fillText("Initialize memory to see the layout", W / 2, H / 2);
            gc.setTextAlign(TextAlignment.LEFT);
            return;
        }
        final double ADDR_W = 60, BAR_X = ADDR_W + 4;
        final double BAR_W  = W - BAR_X - 8;
        final double PAD_Y  = 20, BAR_H = H - PAD_Y * 2;
        List<DrawBlock> blocks = new ArrayList<>();
        for (int[] sb : manager.getSystemBlocks())
            blocks.add(new DrawBlock(sb[0], sb[1], "System", null));
        for (Hole h : manager.getHoles())
            blocks.add(new DrawBlock(h.getStart(), h.getSize(), "FREE (" + h.getSize() + " K)", null));
        for (Map.Entry<String, Process> e : manager.getProcesses().entrySet())
            for (Segment s : e.getValue().getSegments())
                blocks.add(new DrawBlock(s.getBase(), s.getSize(),
                        e.getKey() + " : " + s.getName() + " (" + s.getSize() + " K)",
                        procColors.getOrDefault(e.getKey(), Color.LIGHTBLUE)));
        blocks.sort(Comparator.comparingInt(b -> b.start));
        for (DrawBlock b : blocks) {
            double y  = PAD_Y + (double) b.start / totalMemory * BAR_H;
            double bh = Math.max(3, (double) b.size  / totalMemory * BAR_H);
            if (b.procColor == null && b.label.startsWith("FREE")) {
                gc.setFill(Color.LIGHTGRAY); gc.fillRect(BAR_X, y, BAR_W, bh);
            } else if (b.procColor == null) {
                gc.setFill(Color.GRAY); gc.fillRect(BAR_X, y, BAR_W, bh);
            } else {
                gc.setFill(b.procColor); gc.fillRect(BAR_X, y, BAR_W, bh);
            }
            gc.setStroke(Color.BLACK);
            gc.setLineWidth(0.7);
            gc.strokeRect(BAR_X, y, BAR_W, bh);
            gc.setFill(Color.BLACK);
            gc.setFont(Font.font("Consolas", 9));
            gc.setTextAlign(TextAlignment.RIGHT);
            gc.fillText("" + b.start, BAR_X - 4, y + 4);
            gc.setStroke(Color.BLACK); gc.setLineWidth(0.5);
            gc.strokeLine(BAR_X - 4, y, BAR_X - 1, y);
            if (bh >= 14) {
                gc.setFill(b.procColor == null ? Color.BLACK : Color.BLACK);
                gc.setFont(Font.font("Segoe UI", FontWeight.BOLD, 10));
                gc.setTextAlign(TextAlignment.CENTER);
                gc.fillText(b.label, BAR_X + BAR_W / 2, y + bh / 2 + 4);
            }
        }
        gc.setFill(Color.BLACK);
        gc.setFont(Font.font("Consolas", 9));
        gc.setTextAlign(TextAlignment.RIGHT);
        double endY = PAD_Y + BAR_H;
        gc.fillText("" + totalMemory, BAR_X - 4, endY + 4);
        gc.setStroke(Color.BLACK); gc.setLineWidth(0.5);
        gc.strokeLine(BAR_X - 4, endY, BAR_X - 1, endY);
        gc.setTextAlign(TextAlignment.LEFT);
    }

    private static class DrawBlock {
        int start, size; String label; Color procColor;
        DrawBlock(int s, int sz, String l, Color c) { start=s; size=sz; label=l; procColor=c; }
    }

    private VBox card(String title) {
        VBox v = new VBox(8, styled(title, 13, true));
        v.setPadding(new Insets(10, 12, 12, 12));
        return v;
    }

    private GridPane grid2col() {
        GridPane g = new GridPane();
        g.setHgap(8); g.setVgap(6);
        ColumnConstraints c0 = new ColumnConstraints(); c0.setHgrow(Priority.NEVER);
        ColumnConstraints c1 = new ColumnConstraints(); c1.setHgrow(Priority.ALWAYS);
        g.getColumnConstraints().addAll(c0, c1);
        return g;
    }

    private ListView<String> listView(ObservableList<String> items, double h) {
        ListView<String> lv = new ListView<>(items);
        lv.setPrefHeight(h); lv.setMaxHeight(h);
        return lv;
    }

    private Label styled(String txt, int size, boolean bold) {
        Label l = new Label(txt);
        l.setStyle("-fx-font-size:" + size + "px;" + (bold ? "-fx-font-weight:bold;" : ""));
        return l;
    }

    private TextField field(String def) {
        TextField tf = new TextField(def);
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }

    private Button btn(String text) {
        Button b = new Button(text);
        return b;
    }

    private Button wideBtn(String text) {
        Button b = btn(text);
        b.setMaxWidth(Double.MAX_VALUE);
        b.setStyle("-fx-font-size:13px;-fx-padding:8 0 8 0;");
        return b;
    }

    private Region gap(int h) {
        Region r = new Region(); r.setPrefHeight(h); return r;
    }

    private void info(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION, msg, ButtonType.OK);
        a.setTitle("Done"); a.setHeaderText(null); a.showAndWait();
    }

    private void err(String msg) {
        Alert a = new Alert(Alert.AlertType.ERROR, msg, ButtonType.OK);
        a.setTitle("Error"); a.setHeaderText(null); a.showAndWait();
    }

    public static void main(String[] args) { launch(args); }
}