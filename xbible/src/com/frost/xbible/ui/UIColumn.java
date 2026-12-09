package com.frost.xbible.ui;

import javax.microedition.lcdui.Graphics;
import java.util.Vector;

public class UIColumn {
    private Vector children = new Vector();
    private int spacing = Theme.PADDING_SMALL;

    public UIColumn(int spacing) {
        this.spacing = spacing;
    }

    public void add(UIButton b) { children.addElement(b); }
    public UIButton get(int i) { return (UIButton) children.elementAt(i); }
    public int size() { return children.size(); }

    // UPDATED: Now accepts selectedIndex to handle highlighting
    public void draw(Graphics g, int x, int y, int w, int h, int itemHeight, int scrollY, int selectedIndex) {

        for (int i = 0; i < children.size(); i++) {
            int itemY = y + (i * (itemHeight + spacing)) - scrollY;

            // Only draw visible items
            if (itemY + itemHeight < y) continue;
            if (itemY > y + h) break;

            UIButton btn = (UIButton) children.elementAt(i);

            // Set the highlight state based on the selected index
            btn.setSelected(i == selectedIndex);

            btn.draw(g, x, itemY, w, itemHeight);
        }
    }
}
