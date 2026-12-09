package com.frost.tetris;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

public class TetrisCanvas extends Canvas implements Runnable {

    // Play field: 12 cols x 20 rows
    private static final int COLS = 12;
    private static final int ROWS = 20;
    private static final int CELL = 12; // 12x12 perfect square

    // Centering the 144px wide field on a 240px screen
    private static final int FIELD_X = (240 - COLS * CELL) / 2; // 48
    private static final int FIELD_Y = 50;

    private final TetrisMIDlet midlet;
    private final Command cmdMenu = new Command("Menu", Command.BACK, 1);

    private Thread gameThread;
    private volatile boolean running;
    private volatile boolean paused;

    private int[][] board = new int[ROWS][COLS];

    private int curType;
    private int curRot;
    private int curX, curY;

    private int nextType;

    private int score;
    private int lines;
    private int level = 1;
    private int tickMs = 500;

    private int[] clearingRows = new int[4];
    private int clearingCount = 0;
    private int clearingTimer = 0;
    private static final int CLEAR_FLASH_MS = 300;

    private int seed;

    public TetrisCanvas(final TetrisMIDlet midlet) {
        this.midlet = midlet;
        this.seed = (int) System.currentTimeMillis();
        setFullScreenMode(true);

        addCommand(cmdMenu);
        setCommandListener(
            new CommandListener() {
                public void commandAction(Command c, Displayable d) {
                    if (c == cmdMenu) {
                        pauseGame();
                        TetrisCanvas.this.midlet.showMenu();
                    }
                }
            }
        );

        resetGame();
    }

    public void resetGame() {
        for (int r = 0; r < ROWS; r++) for (int c = 0; c < COLS; c++) board[r][
            c
        ] = 0;
        score = 0;
        lines = 0;
        level = 1;
        tickMs = 500;
        clearingCount = 0;
        clearingTimer = 0;
        nextType = randomPiece();
        spawnPiece();
    }

    public void startGame() {
        running = true;
        paused = false;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void pauseGame() {
        paused = true;
    }

    public void run() {
        while (running) {
            long start = System.currentTimeMillis();
            if (!paused) {
                tick();
                repaint();
                serviceRepaints();
            }
            long elapsed = System.currentTimeMillis() - start;
            long sleep = tickMs - elapsed;
            if (sleep > 0) {
                try {
                    Thread.sleep(sleep);
                } catch (InterruptedException e) {}
            }
        }
    }

    private int randomPiece() {
        seed = seed * 1103515245 + 12345;
        return ((seed >>> 16) & 0x7fff) % 7;
    }

    private void spawnPiece() {
        curType = nextType;
        nextType = randomPiece();
        curRot = 0;
        // Spawn near the middle of the 12-col field
        curX = COLS / 2 - 2;
        curY = 0;

        if (!canPlace(curType, curRot, curX, curY)) {
            running = false;
            paused = false;
        }
    }

    private boolean canPlace(int type, int rot, int ox, int oy) {
        for (int i = 0; i < 4; i++) {
            int bx = ox + Tetromino.blockX(type, rot, i);
            int by = oy + Tetromino.blockY(type, rot, i);
            if (bx < 0 || bx >= COLS || by < 0 || by >= ROWS) return false;
            if (board[by][bx] != 0) return false;
        }
        return true;
    }

    private void lockPiece() {
        for (int i = 0; i < 4; i++) {
            int bx = curX + Tetromino.blockX(curType, curRot, i);
            int by = curY + Tetromino.blockY(curType, curRot, i);
            if (by >= 0 && by < ROWS && bx >= 0 && bx < COLS) {
                board[by][bx] = 1;
            }
        }
        findClearingRows();
        if (clearingCount == 0) {
            spawnPiece();
        }
    }

    private void findClearingRows() {
        clearingCount = 0;
        for (int r = 0; r < ROWS; r++) {
            boolean full = true;
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] == 0) {
                    full = false;
                    break;
                }
            }
            if (full) {
                clearingRows[clearingCount++] = r;
                if (clearingCount >= 4) break;
            }
        }
        if (clearingCount > 0) {
            clearingTimer = CLEAR_FLASH_MS;
        }
    }

    private void finishClear() {
        for (int i = clearingCount - 1; i >= 0; i--) {
            int row = clearingRows[i];
            for (int r = row; r > 0; r--) {
                for (int c = 0; c < COLS; c++) {
                    board[r][c] = board[r - 1][c];
                }
            }
            for (int c = 0; c < COLS; c++) board[0][c] = 0;
        }

        int base = 0;
        switch (clearingCount) {
            case 1:
                base = 100;
                break;
            case 2:
                base = 300;
                break;
            case 3:
                base = 500;
                break;
            case 4:
                base = 800;
                break;
        }
        score += base * level;
        lines += clearingCount;
        level = 1 + lines / 10;
        tickMs = Math.max(100, 500 - (level - 1) * 40);

        clearingCount = 0;
        clearingTimer = 0;
        spawnPiece();
    }

    private void tick() {
        if (clearingCount > 0) {
            clearingTimer -= tickMs;
            if (clearingTimer <= 0) {
                finishClear();
            }
            return;
        }
        if (canPlace(curType, curRot, curX, curY + 1)) {
            curY++;
        } else {
            lockPiece();
        }
    }

    private void move(int dx) {
        if (canPlace(curType, curRot, curX + dx, curY)) {
            curX += dx;
        }
    }

    private void rotate() {
        int newRot = (curRot + 1) & 3;
        if (canPlace(curType, newRot, curX, curY)) {
            curRot = newRot;
        } else if (canPlace(curType, newRot, curX - 1, curY)) {
            curRot = newRot;
            curX -= 1;
        } else if (canPlace(curType, newRot, curX + 1, curY)) {
            curRot = newRot;
            curX += 1;
        }
    }

    private void softDrop() {
        if (canPlace(curType, curRot, curX, curY + 1)) {
            curY++;
        }
    }

    private void hardDrop() {
        while (canPlace(curType, curRot, curX, curY + 1)) {
            curY++;
        }
        lockPiece();
    }

    protected void paint(Graphics g) {
        g.setColor(0x000000);
        g.fillRect(0, 0, getWidth(), getHeight());

        Font f = Font.getFont(
            Font.FACE_PROPORTIONAL,
            Font.STYLE_PLAIN,
            Font.SIZE_SMALL
        );
        g.setFont(f);
        g.setColor(0xFFFFFF);
        g.drawString("Score: " + score, 5, 5, Graphics.TOP | Graphics.LEFT);
        g.drawString("Lvl: " + level, 5, 20, Graphics.TOP | Graphics.LEFT);
        g.drawString("Lines: " + lines, 130, 5, Graphics.TOP | Graphics.LEFT);

        // Field border
        g.setColor(0x444444);
        g.drawRect(FIELD_X - 1, FIELD_Y - 1, COLS * CELL + 1, ROWS * CELL + 1);

        // Draw Board
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] != 0) {
                    boolean flashing = false;
                    if (clearingCount > 0) {
                        for (int i = 0; i < clearingCount; i++) {
                            if (clearingRows[i] == r) {
                                flashing = true;
                                break;
                            }
                        }
                    }
                    drawBlock(
                        g,
                        FIELD_X + c * CELL,
                        FIELD_Y + r * CELL,
                        flashing
                    );
                }
            }
        }

        // Draw Current Piece
        if (running && !paused && clearingCount == 0) {
            for (int i = 0; i < 4; i++) {
                int bx = curX + Tetromino.blockX(curType, curRot, i);
                int by = curY + Tetromino.blockY(curType, curRot, i);
                if (by >= 0) {
                    drawBlock(
                        g,
                        FIELD_X + bx * CELL,
                        FIELD_Y + by * CELL,
                        false
                    );
                }
            }
        }

        // Draw Next Piece Preview
        g.setColor(0x444444);
        g.drawRect(180, 40, 55, 35); // Box on the right side
        for (int i = 0; i < 4; i++) {
            int bx = Tetromino.blockX(nextType, 0, i);
            int by = Tetromino.blockY(nextType, 0, i);
            // Draw smaller preview blocks (6x6)
            g.setColor(0xFFFFFF);
            g.fillRect(185 + bx * 6, 50 + by * 6, 6, 6);
            g.setColor(0x000000);
            g.drawRect(185 + bx * 6, 50 + by * 6, 6, 6);
        }

        if (paused) {
            drawCentered(g, "PAUSED", getWidth() / 2, getHeight() / 2);
        } else if (!running) {
            drawCentered(g, "GAME OVER", getWidth() / 2, getHeight() / 2 - 10);
            drawCentered(
                g,
                "press Menu to exit",
                getWidth() / 2,
                getHeight() / 2 + 10
            );
        }
    }

    // Helper to draw a single block with visible borders
    private void drawBlock(Graphics g, int x, int y, boolean red) {
        // Main color
        g.setColor(red ? 0xFF0000 : 0xFFFFFF);
        g.fillRect(x, y, CELL, CELL);

        // Grey border to show individual squares
        g.setColor(0x444444);
        g.drawRect(x, y, CELL, CELL);
    }

    private void drawCentered(Graphics g, String s, int cx, int cy) {
        Font f = g.getFont();
        int w = f.stringWidth(s);
        int h = f.getHeight();
        g.setColor(0x000000);
        g.fillRect(cx - w / 2 - 4, cy - 2, w + 8, h + 4);
        g.setColor(0xFFFFFF);
        g.drawString(s, cx, cy, Graphics.TOP | Graphics.HCENTER);
    }

    protected void keyPressed(int keyCode) {
        if (!running || paused || clearingCount > 0) return;
        int action = getGameAction(keyCode);
        switch (action) {
            case LEFT:
                move(-1);
                break;
            case RIGHT:
                move(1);
                break;
            case UP:
                rotate();
                break;
            case DOWN:
                softDrop();
                break;
            case FIRE:
                hardDrop();
                break;
            default:
                if (keyCode == KEY_NUM5) hardDrop();
                break;
        }
    }
}
