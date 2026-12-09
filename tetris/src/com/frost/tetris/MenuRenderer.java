package com.frost.tetris;

import javax.microedition.lcdui.Font;
import javax.microedition.lcdui.Graphics;

public class MenuRenderer {

    private final TetrisCanvas canvas;

    public MenuRenderer(TetrisCanvas canvas) {
        this.canvas = canvas;
    }

    public void drawMainMenu(Graphics g) {
        drawFancyBox(g, 20, 20, 200, 60, "TETRIS");

        String[] options = new String[canvas.hasGameInProgress ? 6 : 5];
        if (canvas.hasGameInProgress) {
            options[0] = "Continue";
            options[1] = "New Game";
            options[2] = "Settings";
            options[3] = "Help";
            options[4] = "About";
            options[5] = "Exit";
        } else {
            options[0] = "New Game";
            options[1] = "Settings";
            options[2] = "Help";
            options[3] = "About";
            options[4] = "Exit";
        }

        for (int i = 0; i < options.length; i++) {
            int color = i == canvas.selectedIndex ? 0xFFFFFF : 0x888888;
            drawMenuItem(
                g,
                options[i],
                100 + i * 35,
                color,
                i == canvas.selectedIndex
            );
        }
    }

    public void drawSettings(Graphics g) {
        drawFancyBox(g, 20, 20, 200, 60, "SETTINGS");
        String[] options = {
            "Music: " + (canvas.sound.isMusicEnabled() ? "ON" : "OFF"),
            "Grid: " + (canvas.showGrid ? "ON" : "OFF"),
            "Map: " + (canvas.showGhost ? "ON" : "OFF"),
            "Back",
        };
        for (int i = 0; i < options.length; i++) {
            int color = i == canvas.settingsIndex ? 0xFFFFFF : 0x888888;
            drawMenuItem(
                g,
                options[i],
                100 + i * 35,
                color,
                i == canvas.settingsIndex
            );
        }
    }

    public void drawHelp(Graphics g) {
        drawFancyBox(g, 20, 30, 200, 60, "HELP");
        g.setColor(0xAAAAAA);
        Font f = Font.getFont(
            Font.FACE_PROPORTIONAL,
            Font.STYLE_PLAIN,
            Font.SIZE_SMALL
        );
        g.setFont(f);
        g.drawString("4/6: Move", 120, 110, Graphics.TOP | Graphics.HCENTER);
        g.drawString("8: Rotate", 120, 130, Graphics.TOP | Graphics.HCENTER);
        g.drawString("2: Soft Drop", 120, 150, Graphics.TOP | Graphics.HCENTER);
        g.drawString("5: Hard Drop", 120, 170, Graphics.TOP | Graphics.HCENTER);
        g.drawString(
            "7: Pause Game",
            120,
            190,
            Graphics.TOP | Graphics.HCENTER
        );
        g.drawString(
            "Fill rows to clear!",
            120,
            220,
            Graphics.TOP | Graphics.HCENTER
        );
        drawMenuItem(g, "Back", 260, 0xFFFFFF, true);
    }

    public void drawAbout(Graphics g) {
        drawFancyBox(g, 20, 30, 200, 60, "ABOUT");
        g.setColor(0xAAAAAA);
        Font f = Font.getFont(
            Font.FACE_PROPORTIONAL,
            Font.STYLE_PLAIN,
            Font.SIZE_SMALL
        );
        g.setFont(f);
        g.drawString("Tetris 1.0", 120, 110, Graphics.TOP | Graphics.HCENTER);
        g.drawString(
            "Classic block puzzle",
            120,
            130,
            Graphics.TOP | Graphics.HCENTER
        );
        g.drawString(
            "rebuilt for LG KF300.",
            120,
            145,
            Graphics.TOP | Graphics.HCENTER
        );
        g.drawString(
            "Built with J2ME",
            120,
            175,
            Graphics.TOP | Graphics.HCENTER
        );
        g.drawString(
            "by frostEdson",
            120,
            195,
            Graphics.TOP | Graphics.HCENTER
        );
        drawMenuItem(g, "Back", 260, 0xFFFFFF, true);
    }

    public void drawGameOver(Graphics g) {
        drawFancyBox(g, 20, 30, 200, 60, "GAME OVER");
        g.setColor(0xFFFFFF);
        Font f = Font.getFont(
            Font.FACE_PROPORTIONAL,
            Font.STYLE_PLAIN,
            Font.SIZE_MEDIUM
        );
        g.setFont(f);
        g.drawString(
            "Score: " + canvas.getScore(),
            120,
            110,
            Graphics.TOP | Graphics.HCENTER
        );
        g.drawString(
            "High:  " + canvas.getHighScore(),
            120,
            135,
            Graphics.TOP | Graphics.HCENTER
        );

        // Draw the two options with selection highlight
        int c1 = canvas.getGameOverIndex() == 0 ? 0xFFFFFF : 0x888888;
        int c2 = canvas.getGameOverIndex() == 1 ? 0xFFFFFF : 0x888888;

        drawMenuItem(g, "Play Again", 190, c1, canvas.getGameOverIndex() == 0);
        drawMenuItem(g, "Main Menu", 225, c2, canvas.getGameOverIndex() == 1);
    }

    public void drawMenuItem(
        Graphics g,
        String text,
        int y,
        int color,
        boolean highlight
    ) {
        int boxWidth = 160;
        int boxHeight = 26;
        int x = (canvas.getWidth() - boxWidth) / 2;
        int radius = 8;

        if (highlight) {
            g.setColor(0x444444);
            fillRoundRect(g, x, y, boxWidth, boxHeight, radius);
            g.setColor(0xFFFFFF);
            drawRoundRect(g, x, y, boxWidth, boxHeight, radius);
        } else {
            g.setColor(0x111111);
            fillRoundRect(g, x, y, boxWidth, boxHeight, radius);
            g.setColor(0x666666);
            drawRoundRect(g, x, y, boxWidth, boxHeight, radius);
        }

        Font f = Font.getFont(
            Font.FACE_PROPORTIONAL,
            Font.STYLE_BOLD,
            Font.SIZE_MEDIUM
        );
        g.setFont(f);
        g.setColor(color);

        int textY = y + (boxHeight - f.getHeight()) / 2;
        g.drawString(
            text,
            canvas.getWidth() / 2,
            textY,
            Graphics.TOP | Graphics.HCENTER
        );
    }

    public void drawFancyBox(
        Graphics g,
        int x,
        int y,
        int w,
        int h,
        String title
    ) {
        g.setColor(0x222222);
        g.fillRect(x, y, w, h);
        g.setColor(0x888888);
        g.drawRect(x, y, w, h);
        g.drawRect(x + 2, y + 2, w - 4, h - 4);

        int blockSize = 8;
        int totalWidth = 4 * blockSize;
        int blockX = x + (w - totalWidth) / 2;
        int blockY = y + 8;

        for (int i = 0; i < 4; i++) {
            int bx = blockX + Tetromino.blockX(0, 0, i) * blockSize;
            int by = blockY + Tetromino.blockY(0, 0, i) * blockSize;

            g.setColor(0xFFFFFF);
            g.fillRect(bx, by, blockSize, blockSize);
            g.setColor(0x444444);
            g.drawRect(bx, by, blockSize, blockSize);
        }

        Font f = Font.getFont(
            Font.FACE_PROPORTIONAL,
            Font.STYLE_BOLD,
            Font.SIZE_LARGE
        );
        g.setFont(f);
        g.setColor(0xFFFFFF);

        int textY = blockY + blockSize + 4;
        g.drawString(title, x + w / 2, textY, Graphics.TOP | Graphics.HCENTER);
    }

    private void fillRoundRect(Graphics g, int x, int y, int w, int h, int r) {
        g.fillRect(x + r, y, w - 2 * r, h);
        g.fillRect(x, y + r, w, h - 2 * r);
        g.fillArc(x, y, r * 2, r * 2, 180, 90);
        g.fillArc(x + w - r * 2, y, r * 2, r * 2, 270, 90);
        g.fillArc(x, y + h - r * 2, r * 2, r * 2, 90, 90);
        g.fillArc(x + w - r * 2, y + h - r * 2, r * 2, r * 2, 0, 90);
    }

    private void drawRoundRect(Graphics g, int x, int y, int w, int h, int r) {
        g.drawLine(x + r, y, x + w - r, y);
        g.drawLine(x + r, y + h, x + w - r, y + h);
        g.drawLine(x, y + r, x, y + h - r);
        g.drawLine(x + w, y + r, x + w, y + h - r);
        g.drawArc(x, y, r * 2, r * 2, 180, 90);
        g.drawArc(x + w - r * 2, y, r * 2, r * 2, 270, 90);
        g.drawArc(x, y + h - r * 2, r * 2, r * 2, 90, 90);
        g.drawArc(x + w - r * 2, y + h - r * 2, r * 2, r * 2, 0, 90);
    }
}
