package com.frost.xbible;

import javax.microedition.lcdui.Graphics;
import com.frost.xbible.ui.Theme;

public class MenuView {
    private String[] options = {"Toggle Theme", "Close"};
    private int selectedIndex = 0;
    public boolean active = false;

    public void show() {
        active = true;
        selectedIndex = 0;
    }

    public void hide() {
        active = false;
    }

    public String getSelectedOption() {
        return options[selectedIndex];
    }

    public void moveUp() {
        selectedIndex--;
        if (selectedIndex < 0) selectedIndex = options.length - 1;
    }

    public void moveDown() {
        selectedIndex++;
        if (selectedIndex >= options.length) selectedIndex = 0;
    }

    public void draw(Graphics g, int width, int height) {
        if (!active) return;

        // Dark translucent background (pattern dots)
        g.setColor(0x000000);
        for (int x = 0; x < width; x += 2) {
            for (int y = 0; y < height; y += 2) {
                g.fillRect(x, y, 1, 1);
            }
        }

        int boxW = 180;
        int boxH = 120;
        int boxX = (width - boxW) / 2;
        int boxY = (height - boxH) / 2;

        g.setColor(Theme.SURFACE);
        g.fillRoundRect(boxX, boxY, boxW, boxH, 16, 16);
        g.setColor(Theme.TEXT_MUTED);
        g.drawRoundRect(boxX, boxY, boxW, boxH, 16, 16);

        int itemH = 40;
        int startY = boxY + 20;

        for (int i = 0; i < options.length; i++) {
            int y = startY + (i * itemH);
            if (i == selectedIndex) {
                g.setColor(Theme.TEXT_PRIMARY);
                g.fillRoundRect(boxX + 10, y, boxW - 20, itemH - 5, 8, 8);
                g.setColor(Theme.BACKGROUND);
            } else {
                g.setColor(Theme.TEXT_SECONDARY);
            }
            g.setFont(Theme.FONT_BODY);
            g.drawString(options[i], width / 2, y + 8, Graphics.TOP | Graphics.HCENTER);
        }
    }
}
