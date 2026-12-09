package com.frost.tetris;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

public class TetrisCanvas extends Canvas implements Runnable, CommandListener {

    // UI States
    public static final int STATE_MENU = 0;
    public static final int STATE_SETTINGS = 1;
    public static final int STATE_HELP = 2;
    public static final int STATE_ABOUT = 3;
    public static final int STATE_PLAYING = 4;
    public static final int STATE_PAUSED = 5;
    public static final int STATE_GAMEOVER = 6;

    public int currentState = STATE_MENU;
    public int selectedIndex = 0;
    public int settingsIndex = 0;
    public int gameOverIndex = 0;
    public boolean hasGameInProgress = false;

    // Settings Options
    public boolean showGrid = false;
    public boolean showGhost = true;

    // Play field
    private static final int COLS = 16;
    private static final int ROWS = 20;
    private static final int CELL = 12;
    private static final int FIELD_X = 24;
    private static final int FIELD_Y = 50;

    public final TetrisMIDlet midlet;
    public final SoundManager sound;

    private Thread gameThread;
    private volatile boolean running;

    private int[][] board = new int[ROWS][COLS];
    private int curType, curRot, curX, curY;
    private int nextType;
    private int score,
        lines,
        level = 1;
    private int tickMs = 500;
    private int highScore = 0;

    // Lock Delay Variables
    private boolean isLanding = false;
    private long lockTimer = 0;
    private static final long LOCK_DELAY = 500;

    private int[] clearingRows = new int[4];
    private int clearingCount = 0;
    private int clearingTimer = 0;
    private static final int CLEAR_FLASH_MS = 400;

    private int seed;
    private MenuRenderer menuRenderer;

    // Smooth Movement Variables
    private int moveDirection = 0;
    private long nextRepeatTime = 0;
    private static final long DAS_DELAY = 180;
    private static final long DAS_REPEAT = 60;
    private long lastRotateTime = 0;
    private static final long ROTATE_DELAY = 200;

    private long gameOverTime = 0;

    private final Command cmdPause = new Command("Pause", Command.SCREEN, 1);

    public TetrisCanvas(final TetrisMIDlet midlet, SoundManager sound) {
        this.midlet = midlet;
        this.sound = sound;
        this.seed = (int) System.currentTimeMillis();
        this.menuRenderer = new MenuRenderer(this);
        setFullScreenMode(true);
        resetGame();

        addCommand(cmdPause);
        setCommandListener(this);

        running = true;
        gameThread = new Thread(this);
        gameThread.start();
    }

    public void showMainMenu() {
        currentState = STATE_MENU;
        selectedIndex = 0;
        if (hasGameInProgress) selectedIndex = 1;
        sound.stopMusic();
        removeCommand(cmdPause);
        repaint();
    }

    public void resetGame() {
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) board[r][c] = 0;
        }
        score = 0;
        lines = 0;
        level = 1;
        tickMs = 500;
        clearingCount = 0;
        clearingTimer = 0;
        nextType = randomPiece();
        spawnPiece();
        hasGameInProgress = false;
        moveDirection = 0;
        isLanding = false;
    }

    public void startGame() {
        resetGame();
        currentState = STATE_PLAYING;
        sound.startMusic();
        addCommand(cmdPause);
        repaint();
    }

    public void pauseGame() {
        if (currentState == STATE_PLAYING) {
            currentState = STATE_PAUSED;
            hasGameInProgress = true;
            sound.stopMusic();
            repaint();
        }
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdPause) pauseGame();
    }

    public void run() {
        while (running) {
            long start = System.currentTimeMillis();
            if (currentState == STATE_PLAYING) {
                tick();
                handleSmoothMovement();
            }
            repaint();
            serviceRepaints();

            long elapsed = System.currentTimeMillis() - start;
            long sleep = tickMs - elapsed;
            if (sleep > 0) {
                try {
                    Thread.sleep(sleep);
                } catch (InterruptedException e) {}
            }
        }
    }

    // --- GAME LOGIC ---
    public int getScore() {
        return score;
    }

    public int getHighScore() {
        return highScore;
    }

    public int getLevel() {
        return level;
    }

    public int getLines() {
        return lines;
    }

    public int getNextType() {
        return nextType;
    }

    public int getGameOverIndex() {
        return gameOverIndex;
    }

    private int randomPiece() {
        seed = seed * 1103515245 + 12345;
        return ((seed >>> 16) & 0x7fff) % 7;
    }

    private void spawnPiece() {
        moveDirection = 0;
        isLanding = false;
        curType = nextType;
        nextType = randomPiece();
        curRot = 0;
        curX = COLS / 2 - 2;
        curY = 0;

        if (!canPlace(curType, curRot, curX, curY)) {
            currentState = STATE_GAMEOVER;
            gameOverIndex = 0;
            hasGameInProgress = false;
            if (score > highScore) highScore = score;
            sound.stopMusic();
            removeCommand(cmdPause);
            gameOverTime = System.currentTimeMillis();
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
            if (by >= 0 && by < ROWS && bx >= 0 && bx < COLS) board[by][bx] = 1;
        }
        isLanding = false;
        findClearingRows();
        if (clearingCount == 0) spawnPiece();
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
        if (clearingCount > 0) clearingTimer = CLEAR_FLASH_MS;
    }

    private void finishClear() {
        if (clearingCount > 0 && sound != null) sound.playLineClear();
        for (int i = clearingCount - 1; i >= 0; i--) {
            int row = clearingRows[i];
            for (int r = row; r > 0; r--) {
                for (int c = 0; c < COLS; c++) board[r][c] = board[r - 1][c];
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
        if (score > highScore) highScore = score;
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
            if (clearingTimer <= 0) finishClear();
            return;
        }

        if (!canPlace(curType, curRot, curX, curY + 1)) {
            if (!isLanding) {
                isLanding = true;
                lockTimer = System.currentTimeMillis();
            } else {
                if (
                    System.currentTimeMillis() - lockTimer > LOCK_DELAY
                ) lockPiece();
            }
        } else {
            isLanding = false;
            curY++;
        }
    }

    private void handleSmoothMovement() {
        if (currentState != STATE_PLAYING || clearingCount > 0) return;
        if (moveDirection != 0) {
            long now = System.currentTimeMillis();
            if (now >= nextRepeatTime) {
                move(moveDirection);
                nextRepeatTime = now + DAS_REPEAT;
            }
        }
    }

    private void move(int dx) {
        if (canPlace(curType, curRot, curX + dx, curY)) {
            curX += dx;
            if (isLanding) lockTimer = System.currentTimeMillis();
        }
    }

    private void rotate() {
        int newRot = (curRot + 1) & 3;
        if (canPlace(curType, newRot, curX, curY)) {
            curRot = newRot;
            if (isLanding) lockTimer = System.currentTimeMillis();
        } else if (canPlace(curType, newRot, curX - 1, curY)) {
            curRot = newRot;
            curX -= 1;
            if (isLanding) lockTimer = System.currentTimeMillis();
        } else if (canPlace(curType, newRot, curX + 1, curY)) {
            curRot = newRot;
            curX += 1;
            if (isLanding) lockTimer = System.currentTimeMillis();
        }
    }

    private void softDrop() {
        if (canPlace(curType, curRot, curX, curY + 1)) {
            curY++;
            isLanding = false;
        }
    }

    private void hardDrop() {
        while (canPlace(curType, curRot, curX, curY + 1)) curY++;
        lockPiece();
        moveDirection = 0;
    }

    // --- RENDERING ---
    protected void paint(Graphics g) {
        g.setColor(0x000000);
        g.fillRect(0, 0, getWidth(), getHeight());

        switch (currentState) {
            case STATE_MENU:
                menuRenderer.drawMainMenu(g);
                break;
            case STATE_SETTINGS:
                menuRenderer.drawSettings(g);
                break;
            case STATE_HELP:
                menuRenderer.drawHelp(g);
                break;
            case STATE_ABOUT:
                menuRenderer.drawAbout(g);
                break;
            case STATE_GAMEOVER:
                menuRenderer.drawGameOver(g);
                break;
            case STATE_PAUSED:
            case STATE_PLAYING:
                drawGame(g);
                break;
        }
    }

    private void drawGame(Graphics g) {
        Font f = Font.getFont(
            Font.FACE_PROPORTIONAL,
            Font.STYLE_PLAIN,
            Font.SIZE_SMALL
        );
        g.setFont(f);
        g.setColor(0xFFFFFF);
        g.drawString("Sco: " + score, 5, 5, Graphics.TOP | Graphics.LEFT);
        g.drawString("Lvl: " + level, 100, 5, Graphics.TOP | Graphics.HCENTER);
        g.drawString("Lns: " + lines, 235, 5, Graphics.TOP | Graphics.RIGHT);

        g.setColor(0x444444);
        g.drawRect(185, 20, 50, 25);
        for (int i = 0; i < 4; i++) {
            int bx = Tetromino.blockX(nextType, 0, i);
            int by = Tetromino.blockY(nextType, 0, i);
            g.setColor(0xFFFFFF);
            g.fillRect(192 + bx * 5, 25 + by * 5, 5, 5);
            g.setColor(0x000000);
            g.drawRect(192 + bx * 5, 25 + by * 5, 5, 5);
        }

        g.setColor(0x444444);
        g.drawRect(FIELD_X - 1, FIELD_Y - 1, COLS * CELL + 1, ROWS * CELL + 1);

        // 1. Draw Grid Lines (if enabled)
        if (showGrid) {
            g.setColor(0x222222); // Very dark grey
            for (int r = 1; r < ROWS; r++) {
                g.drawLine(
                    FIELD_X,
                    FIELD_Y + r * CELL,
                    FIELD_X + COLS * CELL - 1,
                    FIELD_Y + r * CELL
                );
            }
            for (int c = 1; c < COLS; c++) {
                g.drawLine(
                    FIELD_X + c * CELL,
                    FIELD_Y,
                    FIELD_X + c * CELL,
                    FIELD_Y + ROWS * CELL - 1
                );
            }
        }

        // 2. Draw Locked Board Blocks
        for (int r = 0; r < ROWS; r++) {
            for (int c = 0; c < COLS; c++) {
                if (board[r][c] != 0) {
                    boolean isClearingRow = false;
                    if (clearingCount > 0) {
                        for (int i = 0; i < clearingCount; i++) {
                            if (clearingRows[i] == r) {
                                isClearingRow = true;
                                break;
                            }
                        }
                    }
                    if (isClearingRow) {
                        int progress = CLEAR_FLASH_MS - clearingTimer;
                        for (int p = 0; p < 4; p++) {
                            int rndX = (c * 7 + p * 13) % CELL;
                            int rndY = (c * 11 + p * 17) % CELL;
                            int dropY = (rndY + progress / 1) % CELL;
                            if (progress < 300 + p * 20) {
                                g.setColor(p % 2 == 0 ? 0xFFFFFF : 0xAAAAAA);
                                g.fillRect(
                                    FIELD_X + c * CELL + rndX,
                                    FIELD_Y + r * CELL + dropY,
                                    2,
                                    2
                                );
                            }
                        }
                    } else {
                        drawBlock(g, FIELD_X + c * CELL, FIELD_Y + r * CELL);
                    }
                }
            }
        }

        if (currentState == STATE_PLAYING && clearingCount == 0) {
            // 3. Draw Ghost Piece (The Map)
            if (showGhost) {
                int ghostY = curY;
                while (canPlace(curType, curRot, curX, ghostY + 1)) {
                    ghostY++;
                }
                if (ghostY > curY) {
                    // If grid is on, ghost is white. If grid is off, ghost is dark grey.
                    g.setColor(showGrid ? 0xFFFFFF : 0x555555);
                    for (int i = 0; i < 4; i++) {
                        int bx = curX + Tetromino.blockX(curType, curRot, i);
                        int by = ghostY + Tetromino.blockY(curType, curRot, i);
                        if (by >= 0) {
                            g.drawRect(
                                FIELD_X + bx * CELL,
                                FIELD_Y + by * CELL,
                                CELL,
                                CELL
                            );
                        }
                    }
                }
            }

            // 4. Draw Active Piece
            for (int i = 0; i < 4; i++) {
                int bx = curX + Tetromino.blockX(curType, curRot, i);
                int by = curY + Tetromino.blockY(curType, curRot, i);
                if (by >= 0) drawBlock(
                    g,
                    FIELD_X + bx * CELL,
                    FIELD_Y + by * CELL
                );
            }
        }

        if (currentState == STATE_PAUSED) {
            menuRenderer.drawFancyBox(g, 40, 120, 160, 50, "PAUSED");
            menuRenderer.drawMenuItem(g, "Resume", 180, 0xFFFFFF, true);
            menuRenderer.drawMenuItem(g, "Quit to Menu", 225, 0x888888, false);
        }
    }

    public void drawBlock(Graphics g, int x, int y) {
        g.setColor(0xFFFFFF);
        g.fillRect(x, y, CELL, CELL);
        g.setColor(0x444444);
        g.drawRect(x, y, CELL, CELL);
    }

    // --- INPUT ---
    protected void keyPressed(int keyCode) {
        int action = getGameAction(keyCode);

        if (currentState == STATE_MENU) {
            int max = hasGameInProgress ? 5 : 4;
            if (action == UP) {
                selectedIndex--;
                if (selectedIndex < 0) selectedIndex = max;
                repaint();
            } else if (action == DOWN) {
                selectedIndex++;
                if (selectedIndex > max) selectedIndex = 0;
                repaint();
            } else if (action == FIRE || keyCode == KEY_NUM5) {
                if (hasGameInProgress) {
                    if (selectedIndex == 0) {
                        currentState = STATE_PLAYING;
                        sound.startMusic();
                        addCommand(cmdPause);
                    } else if (selectedIndex == 1) {
                        startGame();
                    } else if (selectedIndex == 2) {
                        currentState = STATE_SETTINGS;
                        settingsIndex = 0;
                        repaint();
                    } else if (selectedIndex == 3) {
                        currentState = STATE_HELP;
                        repaint();
                    } else if (selectedIndex == 4) {
                        currentState = STATE_ABOUT;
                        repaint();
                    } else if (selectedIndex == 5) {
                        midlet.exitApp();
                    }
                } else {
                    if (selectedIndex == 0) {
                        startGame();
                    } else if (selectedIndex == 1) {
                        currentState = STATE_SETTINGS;
                        settingsIndex = 0;
                        repaint();
                    } else if (selectedIndex == 2) {
                        currentState = STATE_HELP;
                        repaint();
                    } else if (selectedIndex == 3) {
                        currentState = STATE_ABOUT;
                        repaint();
                    } else if (selectedIndex == 4) {
                        midlet.exitApp();
                    }
                }
            }
        } else if (currentState == STATE_SETTINGS) {
            // 4 Settings options now: Music, Grid, Map, Back
            if (action == UP) {
                settingsIndex--;
                if (settingsIndex < 0) settingsIndex = 3;
                repaint();
            } else if (action == DOWN) {
                settingsIndex++;
                if (settingsIndex > 3) settingsIndex = 0;
                repaint();
            } else if (action == FIRE || keyCode == KEY_NUM5) {
                if (settingsIndex == 0) sound.toggleMusic();
                else if (settingsIndex == 1) showGrid = !showGrid;
                else if (settingsIndex == 2) showGhost = !showGhost;
                else if (settingsIndex == 3) currentState = STATE_MENU;
                repaint();
            } else if (action == RIGHT || keyCode == KEY_NUM6) {
                currentState = STATE_MENU;
                repaint();
            }
        } else if (currentState == STATE_HELP || currentState == STATE_ABOUT) {
            if (
                action == FIRE ||
                keyCode == KEY_NUM5 ||
                action == RIGHT ||
                keyCode == KEY_NUM6
            ) {
                currentState = STATE_MENU;
                repaint();
            }
        } else if (currentState == STATE_GAMEOVER) {
            if (System.currentTimeMillis() - gameOverTime < 400) return;

            if (action == UP) {
                gameOverIndex--;
                if (gameOverIndex < 0) gameOverIndex = 1;
                repaint();
            } else if (action == DOWN) {
                gameOverIndex++;
                if (gameOverIndex > 1) gameOverIndex = 0;
                repaint();
            } else if (action == FIRE || keyCode == KEY_NUM5) {
                if (gameOverIndex == 0) startGame();
                else showMainMenu();
            }
        } else if (currentState == STATE_PLAYING) {
            if (clearingCount > 0) return;
            long now = System.currentTimeMillis();

            if (action == LEFT) {
                if (moveDirection != -1) {
                    move(-1);
                    moveDirection = -1;
                    nextRepeatTime = now + DAS_DELAY;
                }
            } else if (action == RIGHT) {
                if (moveDirection != 1) {
                    move(1);
                    moveDirection = 1;
                    nextRepeatTime = now + DAS_DELAY;
                }
            } else if (action == UP) {
                if (now - lastRotateTime > ROTATE_DELAY) {
                    rotate();
                    lastRotateTime = now;
                }
            } else if (action == DOWN) {
                softDrop();
            } else if (action == FIRE || keyCode == KEY_NUM5) {
                hardDrop();
            } else if (keyCode == KEY_NUM7) {
                pauseGame();
            }
        } else if (currentState == STATE_PAUSED) {
            if (action == FIRE || keyCode == KEY_NUM5 || action == UP) {
                currentState = STATE_PLAYING;
                sound.startMusic();
                repaint();
            } else if (
                action == DOWN ||
                keyCode == KEY_NUM2 ||
                action == RIGHT ||
                keyCode == KEY_NUM6
            ) {
                showMainMenu();
            }
        }
    }

    protected void keyReleased(int keyCode) {
        int action = getGameAction(keyCode);
        if (action == LEFT && moveDirection == -1) moveDirection = 0;
        else if (action == RIGHT && moveDirection == 1) moveDirection = 0;
    }
}
