package com.frost.xbible.ui;

import javax.microedition.lcdui.Graphics;

public class Icon {

    // A clean, balanced Hamburger Menu
    public static void drawMenu(Graphics g, int x, int y, int w, int h) {
        int barHeight = Math.max(2, h / 8); // Thinner, more elegant bars
        int gap = (h - (barHeight * 3)) / 2;

        g.fillRoundRect(x, y, w, barHeight, barHeight, barHeight);
        g.fillRoundRect(x, y + barHeight + gap, w, barHeight, barHeight, barHeight);
        g.fillRoundRect(x, y + (barHeight + gap) * 2, w, barHeight, barHeight, barHeight);
    }

    // A perfect Magnifying Glass
    public static void drawSearch(Graphics g, int x, int y, int w, int h) {
        int ringSize = (w * 3) / 4; // Circle takes up 75% of width
        int radius = ringSize / 2;
        int cx = x + radius;
        int cy = y + radius;

        // 1. Draw the outer circle
        g.fillArc(cx - radius, cy - radius, ringSize, ringSize, 0, 360);

        // 2. Carve out the center to make a ring
        int innerSize = ringSize - 4; // 2px thick stroke
        int innerRadius = innerSize / 2;
        g.setColor(Theme.SURFACE); // Match toolbar background
        g.fillArc(cx - innerRadius, cy - innerRadius, innerSize, innerSize, 0, 360);

        // 3. Draw the handle
        g.setColor(Theme.TEXT_PRIMARY); // Reset to white
        int handleStartX = cx + radius - 1;
        int handleStartY = cy + radius - 1;

        // Thick diagonal line
        g.drawLine(handleStartX, handleStartY, handleStartX + 5, handleStartY + 5);
        g.drawLine(handleStartX + 1, handleStartY, handleStartX + 6, handleStartY + 5);
        g.drawLine(handleStartX, handleStartY + 1, handleStartX + 5, handleStartY + 6);
    }

    // A classic Bookmark Ribbon
    public static void drawBookmark(Graphics g, int x, int y, int w, int h) {
        int foldHeight = h / 3;
        int mainHeight = h - foldHeight;

        // Draw the rectangular body
        g.fillRect(x, y, w, mainHeight);

        // Draw the V-cut at the bottom
        g.fillTriangle(
            x, y + mainHeight,
            x + w, y + mainHeight,
            x + (w / 2), y + h
        );
    }
}
