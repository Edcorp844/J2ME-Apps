package com.frost.xbible.ui;

import javax.microedition.lcdui.Graphics;

public class UIButton {

    private String label;
    private boolean selected;

    public UIButton(String label) {
        this.label = label;
        this.selected = false;
    }

    public void setLabel(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public void setSelected(boolean s) {
        this.selected = s;
    }

    public boolean isSelected() {
        return selected;
    }

    /**
     * Draws this button inside the given rect.
     * Uses a rounded pill shape, matching Apple Watch menu cells.
     */
    public void draw(Graphics g, int x, int y, int w, int h) {
        if (selected) {
            // Filled white pill with black text
            g.setColor(Theme.TEXT_PRIMARY);
            g.fillRoundRect(x, y, w, h, Theme.RADIUS, Theme.RADIUS);
            g.setColor(Theme.BACKGROUND);
        } else {
            // Dark surface with subtle rounded border
            g.setColor(Theme.SURFACE_LIGHT);
            g.fillRoundRect(x, y, w, h, Theme.RADIUS, Theme.RADIUS);
            g.setColor(Theme.TEXT_SECONDARY);
        }

        g.setFont(Theme.FONT_BODY);
        int textY = y + (h - g.getFont().getHeight()) / 2;
        g.drawString(label, x + w / 2, textY, Graphics.TOP | Graphics.HCENTER);
    }
}
