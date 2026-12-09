package com.frost.xbible.ui;

import java.util.Vector;
import javax.microedition.lcdui.Graphics;

public class UIRow {

    private Vector children = new Vector();
    private int spacing = Theme.PADDING;

    public UIRow(int spacing) {
        this.spacing = spacing;
    }

    public void add(UIButton b) {
        children.addElement(b);
    }

    public UIButton get(int i) {
        return (UIButton) children.elementAt(i);
    }

    public int size() {
        return children.size();
    }

    /**
     * Draws all children horizontally. Each child gets (availableWidth / count).
     */
    public void draw(Graphics g, int x, int y, int w, int h) {
        int count = children.size();
        if (count == 0) return;
        int cellW = (w - (count - 1) * spacing) / count;

        for (int i = 0; i < count; i++) {
            UIButton btn = (UIButton) children.elementAt(i);
            btn.draw(g, x + i * (cellW + spacing), y, cellW, h);
        }
    }

    public int getHeight() {
        return 40;
    }
}
