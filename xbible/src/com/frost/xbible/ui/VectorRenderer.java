package com.frost.xbible.ui;

import javax.microedition.lcdui.Graphics;
import java.io.DataInputStream;
import java.io.InputStream;

public class VectorRenderer {
    public static void draw(Graphics g, String resPath, int x, int y, int targetW, int targetH) {
        DataInputStream dis = null;
        try {
            InputStream is = VectorRenderer.class.getResourceAsStream(resPath);
            if (is == null) return;
            dis = new DataInputStream(is);

            while (dis.available() > 0) {
                int op = dis.readUnsignedByte();
                switch (op) {
                    case 1: // SetColor
                        g.setColor(dis.readInt());
                        break;
                    case 2: // FillRect
                        int rx = x + (dis.readUnsignedByte() * targetW) / 255;
                        int ry = y + (dis.readUnsignedByte() * targetH) / 255;
                        int rw = (dis.readUnsignedByte() * targetW) / 255;
                        int rh = (dis.readUnsignedByte() * targetH) / 255;
                        g.fillRect(rx, ry, rw, rh);
                        break;
                    case 3: // FillCircle
                        int cx = x + (dis.readUnsignedByte() * targetW) / 255;
                        int cy = y + (dis.readUnsignedByte() * targetH) / 255;
                        int r  = (dis.readUnsignedByte() * targetW) / 255;
                        g.fillArc(cx - r, cy - r, r * 2, r * 2, 0, 360);
                        break;
                    case 4: // FillTriangle
                        int x1 = x + (dis.readUnsignedByte() * targetW) / 255;
                        int y1 = y + (dis.readUnsignedByte() * targetH) / 255;
                        int x2 = x + (dis.readUnsignedByte() * targetW) / 255;
                        int y2 = y + (dis.readUnsignedByte() * targetH) / 255;
                        int x3 = x + (dis.readUnsignedByte() * targetW) / 255;
                        int y3 = y + (dis.readUnsignedByte() * targetH) / 255;
                        g.fillTriangle(x1, y1, x2, y2, x3, y3);
                        break;
                    case 5: // ThickLine (New!)
                        int lx1 = x + (dis.readUnsignedByte() * targetW) / 255;
                        int ly1 = y + (dis.readUnsignedByte() * targetH) / 255;
                        int lx2 = x + (dis.readUnsignedByte() * targetW) / 255;
                        int ly2 = y + (dis.readUnsignedByte() * targetH) / 255;
                        int lw  = (dis.readUnsignedByte() * targetW) / 255;
                        if (lw < 1) lw = 1;

                        // Draw a thick line by drawing parallel lines
                        for (int i = -lw/2; i <= lw/2; i++) {
                            g.drawLine(lx1 + i, ly1, lx2 + i, ly2);
                            g.drawLine(lx1, ly1 + i, lx2, ly2 + i);
                        }
                        break;
                }
            }
        } catch (Exception e) {
            // Fail silently
        } finally {
            try { if (dis != null) dis.close(); } catch (Exception ignored) {}
        }
    }
}
