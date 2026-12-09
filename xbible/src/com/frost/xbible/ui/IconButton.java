package com.frost.xbible.ui;

import javax.microedition.lcdui.Graphics;

public class IconButton {
    public static final int TYPE_MENU = 0;
    public static final int TYPE_SEARCH = 1;
    public static final int TYPE_BOOKMARK = 2;

    private int type;

    public IconButton(int type) {
        this.type = type;
    }

    public void draw(Graphics g, int x, int y, int w, int h) {
        // Force the icon color to pure white
        g.setColor(Theme.TEXT_PRIMARY);

        // Calculate perfect square bounds for the icon
        int padding = 6;
        int size = Math.min(w - (padding * 2), h - (padding * 2));

        // Ensure the icon isn't too large
        if (size > 24) size = 24;

        int iconX = x + (w - size) / 2;
        int iconY = y + (h - size) / 2;

        switch (type) {
            case TYPE_MENU:     Icon.drawMenu(g, iconX, iconY, size, size); break;
            case TYPE_SEARCH:   Icon.drawSearch(g, iconX, iconY, size, size); break;
            case TYPE_BOOKMARK: Icon.drawBookmark(g, iconX, iconY, size, size); break;
        }
    }
}
