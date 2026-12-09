package com.frost.xbible;

import javax.microedition.lcdui.Graphics;
import com.frost.xbible.ui.Theme;
import com.frost.xbible.ui.VectorRenderer;

public class ChapterSelectorView {
    private int maxChapters;
    private int selectedChapter = 1;
    private int scrollY = 0;

    private final int COLS = 5;
    private final int ITEM_W = 42;
    private final int ITEM_H = 40;
    private final int START_Y = 60;

    private String bookName;

    // Navigation Focus: -1 = Grid, 0 = Back Icon
    public int focusedItem = -1;

    public ChapterSelectorView(String bookName, int maxChapters) {
        this.bookName = bookName;
        this.maxChapters = maxChapters;
    }

    public int getSelectedChapter() { return selectedChapter; }
    public boolean isBackFocused() { return focusedItem == 0; }

    public void draw(Graphics g, int width, int height) {
        // App Bar
        g.setColor(Theme.SURFACE);
        g.fillRect(0, 0, width, 40);

        int iconSize = Theme.FONT_TITLE.getHeight() + 2;
        int iconY = (40 - iconSize) / 2;
        int backX = 8;

        // Draw Back Icon with focus outline
        if (focusedItem == 0) {
            g.setColor(Theme.ACCENT);
            int padding = 4;
            g.drawRoundRect(backX - padding, iconY - padding, iconSize + (padding*2), iconSize + (padding*2), 6, 6);
            g.drawRoundRect(backX - padding + 1, iconY - padding + 1, iconSize + (padding*2) - 2, iconSize + (padding*2) - 2, 6, 6);
            g.setColor(Theme.TEXT_PRIMARY);
        } else {
            g.setColor(Theme.TEXT_PRIMARY);
        }
        VectorRenderer.draw(g, "/icons/chevron-left.vec", backX, iconY, iconSize, iconSize);

        // Title
        g.setFont(Theme.FONT_TITLE);
        int titleY = (40 - Theme.FONT_TITLE.getHeight()) / 2;
        g.setColor(Theme.TEXT_PRIMARY);
        g.drawString(bookName + " Chapters", width / 2, titleY, Graphics.TOP | Graphics.HCENTER);

        // Grid Layout
        int startX = (width - (COLS * ITEM_W)) / 2;

        for (int i = 1; i <= maxChapters; i++) {
            int col = (i - 1) % COLS;
            int row = (i - 1) / COLS;
            int x = startX + (col * ITEM_W);
            int y = START_Y + (row * ITEM_H) - scrollY;

            if (y > 40 && y < height) {
                if (i == selectedChapter && focusedItem == -1) {
                    // Focused Selection Box
                    g.setColor(Theme.ACCENT);
                    int boxPadding = 4;
                    g.drawRoundRect(
                        x + (ITEM_W - 24) / 2 - boxPadding,
                        y + (ITEM_H - 20) / 2 - boxPadding,
                        24 + (boxPadding * 2),
                        20 + (boxPadding * 2),
                        6, 6
                    );
                    g.drawRoundRect(
                        x + (ITEM_W - 24) / 2 - boxPadding + 1,
                        y + (ITEM_H - 20) / 2 - boxPadding + 1,
                        24 + (boxPadding * 2) - 2,
                        20 + (boxPadding * 2) - 2,
                        6, 6
                    );
                    g.setColor(Theme.TEXT_PRIMARY);
                } else if (i == selectedChapter) {
                    // Dimmed Selection Box (when back icon is focused)
                    g.setColor(Theme.TEXT_MUTED);
                    int boxPadding = 4;
                    g.drawRoundRect(
                        x + (ITEM_W - 24) / 2 - boxPadding,
                        y + (ITEM_H - 20) / 2 - boxPadding,
                        24 + (boxPadding * 2),
                        20 + (boxPadding * 2),
                        6, 6
                    );
                    g.setColor(Theme.TEXT_SECONDARY);
                } else {
                    g.setColor(Theme.TEXT_SECONDARY);
                }

                g.setFont(Theme.FONT_BODY);
                g.drawString("" + i, x + (ITEM_W / 2), y + 10, Graphics.TOP | Graphics.HCENTER);
            }
        }
    }

    public void moveUp() {
        if (focusedItem == -1) {
            // If we are at the top row, move focus to Back Icon
            if (selectedChapter <= COLS) {
                focusedItem = 0;
            } else {
                selectedChapter -= COLS;
                ensureVisible();
            }
        }
    }

    public void moveDown() {
        if (focusedItem == 0) {
            focusedItem = -1; // Move focus back to the grid
            return;
        }
        selectedChapter += COLS;
        if (selectedChapter > maxChapters) selectedChapter = maxChapters;
        ensureVisible();
    }

    public boolean moveLeft() {
        if (focusedItem == 0) return true; // If already on Back icon, go back
        if ((selectedChapter - 1) % COLS == 0) {
            return true; // Hit the left edge of the grid
        }
        selectedChapter--;
        ensureVisible();
        return false;
    }

    public void moveRight() {
        if (focusedItem == 0) {
            focusedItem = -1; // Drop focus into the grid
            return;
        }
        if (selectedChapter < maxChapters) {
            selectedChapter++;
            ensureVisible();
        }
    }

    private void ensureVisible() {
        int visibleHeight = 320 - START_Y - 20;
        int row = (selectedChapter - 1) / COLS;
        int itemY = row * ITEM_H;

        if (itemY + ITEM_H > scrollY + visibleHeight) {
            scrollY = (itemY + ITEM_H) - visibleHeight;
        } else if (itemY < scrollY) {
            scrollY = itemY;
        }

        if (scrollY < 0) scrollY = 0;
    }
}
