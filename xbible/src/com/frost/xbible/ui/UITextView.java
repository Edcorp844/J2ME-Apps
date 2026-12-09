package com.frost.xbible.ui;

import javax.microedition.lcdui.Graphics;

public class UITextView {

    private StringBuffer text = new StringBuffer();
    public int scrollY = 0;
    private int totalHeight = 0;
    private int lineHeight;

    public UITextView() {
        lineHeight = Theme.FONT_BODY.getHeight() + 2;
    }

    public int getTotalHeight() {
        return totalHeight;
    }

    public void setText(StringBuffer t) {
        this.text = t;
        this.scrollY = 0;
        this.totalHeight = 0;
    }

    public void scrollBy(int dy, int screenHeight) {
        scrollY += dy;

        // Prevent scrolling past the top
        if (scrollY < 0) {
            scrollY = 0;
        }

        // Prevent scrolling past the bottom (with the 45px offset for the toolbar)
        int maxScroll = totalHeight - screenHeight + 45;
        if (maxScroll < 0) maxScroll = 0;

        if (scrollY > maxScroll) {
            scrollY = maxScroll;
        }
    }

    public void draw(Graphics g, int x, int y, int w, int h) {
        g.setFont(Theme.FONT_BODY);

        String s = text.toString();
        int len = s.length();

        int currentY = y - scrollY;
        int tempY = 0;
        int lineStart = 0;
        int maxWidth = w;

        for (int i = 0; i <= len; i++) {
            if (i == len || s.charAt(i) == '\n') {
                String line = s.substring(lineStart, i);
                int lineLen = line.length();

                if (lineLen > 0) {
                    int pipeIdx = line.indexOf('|');
                    String numPart = "";
                    String textPart = line;

                    if (pipeIdx != -1) {
                        numPart = line.substring(0, pipeIdx);
                        textPart = line.substring(pipeIdx + 1);
                    }

                    int wordStart = 0;
                    String fullLine = numPart + " " + textPart;
                    int fullLineLen = fullLine.length();

                    for (int j = 0; j <= fullLineLen; j++) {
                        if (j == fullLineLen || fullLine.charAt(j) == ' ') {
                            String testLine = fullLine.substring(0, j);
                            if (Theme.FONT_BODY.stringWidth(testLine) > maxWidth) {
                                // Draw only if it's inside the visible bounds
                                if (currentY + lineHeight > y && currentY < y + h) {
                                    drawColoredLine(g, fullLine.substring(0, wordStart), numPart, x, currentY);
                                }
                                currentY += lineHeight;
                                tempY += lineHeight;

                                fullLine = fullLine.substring(wordStart);
                                fullLineLen = fullLine.length();
                                j = 0;
                                wordStart = 0;
                                numPart = "";
                            } else {
                                if (j < fullLineLen) wordStart = j + 1;
                            }
                        }
                    }

                    if (fullLineLen > 0) {
                        if (currentY + lineHeight > y && currentY < y + h) {
                            drawColoredLine(g, fullLine, numPart, x, currentY);
                        }
                        currentY += lineHeight;
                        tempY += lineHeight;
                    }
                } else {
                    currentY += lineHeight;
                    tempY += lineHeight;
                }

                lineStart = i + 1;
            }
        }

        totalHeight = tempY;
    }

    private void drawColoredLine(Graphics g, String lineToDraw, String numPart, int x, int y) {
        if (numPart.length() > 0 && lineToDraw.startsWith(numPart)) {
            g.setColor(Theme.TEXT_MUTED);
            g.drawString(numPart, x, y, Graphics.TOP | Graphics.LEFT);

            int numWidth = Theme.FONT_BODY.stringWidth(numPart);
            g.setColor(Theme.TEXT_SECONDARY);
            g.drawString(lineToDraw.substring(numPart.length()), x + numWidth, y, Graphics.TOP | Graphics.LEFT);
        } else {
            g.setColor(Theme.TEXT_SECONDARY);
            g.drawString(lineToDraw, x, y, Graphics.TOP | Graphics.LEFT);
        }
    }
}
