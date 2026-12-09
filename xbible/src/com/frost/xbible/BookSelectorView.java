package com.frost.xbible;

import javax.microedition.lcdui.Graphics;
import com.frost.xbible.ui.Theme;
import com.frost.xbible.ui.VectorRenderer;

public class BookSelectorView {
    private String[] books;
    private int selectedIndex = 0;
    private int scrollY = 0;

    private final int COLS = 4;
    private final int ITEM_W = 55;
    private final int ITEM_H = 40;
    private final int START_Y = 60;

    public int focusedItem = -1;

    public BookSelectorView(String[] books) {
        this.books = books;
    }

    public int getSelectedIndex() { return selectedIndex; }
    public boolean isMenuFocused() { return focusedItem == 0; }
    public boolean isSearchFocused() { return focusedItem == 1; }

    public void draw(Graphics g, int width, int height) {
        g.setColor(Theme.SURFACE);
        g.fillRect(0, 0, width, 40);

        g.setFont(Theme.FONT_TITLE);
        int titleY = (40 - Theme.FONT_TITLE.getHeight()) / 2;
        g.setColor(Theme.TEXT_PRIMARY);
        g.drawString("Select Book", width / 2, titleY, Graphics.TOP | Graphics.HCENTER);

        int iconSize = Theme.FONT_TITLE.getHeight() + 2;
        int iconY = (40 - iconSize) / 2;
        int menuX = 8;
        int searchX = width - iconSize - 8;

        // Menu Icon
        if (focusedItem == 0) {
            g.setColor(Theme.ACCENT);
            g.drawRoundRect(menuX - 4, iconY - 4, iconSize + 8, iconSize + 8, 6, 6);
            g.drawRoundRect(menuX - 3, iconY - 3, iconSize + 6, iconSize + 6, 6, 6);
        }
        g.setColor(Theme.TEXT_PRIMARY);
        VectorRenderer.draw(g, "/icons/menu.vec", menuX, iconY, iconSize, iconSize);

        // Search Icon
        if (focusedItem == 1) {
            g.setColor(Theme.ACCENT);
            g.drawRoundRect(searchX - 4, iconY - 4, iconSize + 8, iconSize + 8, 6, 6);
            g.drawRoundRect(searchX - 3, iconY - 3, iconSize + 6, iconSize + 6, 6, 6);
        }
        g.setColor(Theme.TEXT_PRIMARY);
        VectorRenderer.draw(g, "/icons/search.vec", searchX, iconY, iconSize, iconSize);

        int startX = (width - (COLS * ITEM_W)) / 2;
        for (int i = 0; i < books.length; i++) {
            int col = i % COLS;
            int row = i / COLS;
            int x = startX + (col * ITEM_W);
            int y = START_Y + (row * ITEM_H) - scrollY;

            if (y > 40 && y < height) {
                if (i == selectedIndex && focusedItem == -1) {
                    g.setColor(Theme.ACCENT);
                    g.drawRoundRect(x + (ITEM_W - 40) / 2 - 4, y + (ITEM_H - 20) / 2 - 4, 48, 28, 6, 6);
                    g.drawRoundRect(x + (ITEM_W - 40) / 2 - 3, y + (ITEM_H - 20) / 2 - 3, 46, 26, 6, 6);
                    g.setColor(Theme.TEXT_PRIMARY);
                } else if (i == selectedIndex) {
                    g.setColor(Theme.TEXT_MUTED);
                    g.drawRoundRect(x + (ITEM_W - 40) / 2 - 4, y + (ITEM_H - 20) / 2 - 4, 48, 28, 6, 6);
                    g.setColor(Theme.TEXT_SECONDARY);
                } else {
                    g.setColor(Theme.TEXT_SECONDARY);
                }
                g.setFont(Theme.FONT_BODY);
                g.drawString(books[i], x + (ITEM_W / 2), y + 10, Graphics.TOP | Graphics.HCENTER);
            }
        }
    }

    public void moveUp() {
        if (focusedItem == -1) {
            if (selectedIndex < COLS) focusedItem = 0;
            else { selectedIndex -= COLS; ensureVisible(); }
        }
    }

    public void moveDown() {
        if (focusedItem != -1) { focusedItem = -1; return; }
        selectedIndex += COLS;
        if (selectedIndex >= books.length) selectedIndex = books.length - 1;
        ensureVisible();
    }

    public void moveLeft() {
        if (focusedItem == 1) { focusedItem = 0; return; }
        if (focusedItem == 0) return;
        if (selectedIndex % COLS == 0) return;
        selectedIndex--;
        ensureVisible();
    }

    public void moveRight() {
        if (focusedItem == 0) { focusedItem = 1; return; }
        if (focusedItem == 1) return;
        if (selectedIndex < books.length - 1) {
            selectedIndex++;
            ensureVisible();
        }
    }

    private void ensureVisible() {
        int visibleHeight = 320 - START_Y - 20;
        int row = selectedIndex / COLS;
        int itemY = row * ITEM_H;
        if (itemY + ITEM_H > scrollY + visibleHeight) scrollY = (itemY + ITEM_H) - visibleHeight;
        else if (itemY < scrollY) scrollY = itemY;
        if (scrollY < 0) scrollY = 0;
    }
}
