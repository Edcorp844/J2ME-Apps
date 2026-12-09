package com.frost.xbible;

import java.io.InputStream;
import javax.microedition.lcdui.Graphics;
import net.sf.jazzlib.InflaterInputStream;

import com.frost.xbible.ui.Theme;
import com.frost.xbible.ui.UITextView;
import com.frost.xbible.ui.VectorRenderer;

public class ReaderView {
    private String bookName;
    private int chapter;
    private StringBuffer chapterText = new StringBuffer();
    private UITextView textView = new UITextView();
    private boolean isLoaded = false;
    private String errorMessage = "";

    private float scrollPos = 0;
    private float scrollVel = 0;
    private float targetScroll = 0;
    private final float SPRING_CONSTANT = 0.18f;
    private final float DAMPING = 0.72f;

    private boolean upPressed = false;
    private boolean downPressed = false;

    // Navigation Focus: 0 = Back Icon, -1 = Text
    public int focusedIcon = -1;

    public ReaderView(String bookName, int chapter) {
        this.bookName = bookName;
        this.chapter = chapter;
        loadChapter();
    }

    private void loadChapter() {
        isLoaded = false;
        chapterText = new StringBuffer();
        String targetChapterPrefix = chapter + ":";
        String nextChapterPrefix = (chapter + 1) + ":";

        try {
            InputStream is = getClass().getResourceAsStream("/bible/" + bookName + ".dat");
            if (is == null) {
                errorMessage = "Book missing: " + bookName;
                isLoaded = true;
                return;
            }
            InflaterInputStream iis = new InflaterInputStream(is);
            StringBuffer lineBuffer = new StringBuffer();
            boolean readingTarget = false;
            boolean done = false;
            int b;

            while ((b = iis.read()) != -1 && !done) {
                char c = (char) b;
                if (c == '\n') {
                    String line = lineBuffer.toString().trim();
                    lineBuffer.setLength(0);
                    if (line.length() > 0) {
                        if (line.startsWith(targetChapterPrefix)) readingTarget = true;
                        else if (readingTarget && line.startsWith(nextChapterPrefix)) done = true;

                        if (readingTarget && !done) {
                            int colonIdx = line.indexOf(':');
                            int spaceIdx = line.indexOf(' ');
                            if (colonIdx != -1 && spaceIdx != -1) {
                                String vNum = line.substring(colonIdx + 1, spaceIdx);
                                String vText = line.substring(spaceIdx + 1);
                                chapterText.append(vNum).append(". ").append(vText).append("\n\n");
                            } else {
                                chapterText.append(line).append("\n\n");
                            }
                        }
                    }
                } else {
                    lineBuffer.append(c);
                }
            }
            iis.close();
        } catch (Throwable t) {
            errorMessage = "Err: " + t.toString();
        }
        textView.setText(chapterText);
        isLoaded = true;
    }

    public void updatePhysics(int width, int height) {
        if (focusedIcon != -1) return;

        if (upPressed) targetScroll -= 18;
        else if (downPressed) targetScroll += 18;

        int maxScroll = textView.getTotalHeight() - height + 55;
        if (maxScroll < 0) maxScroll = 0;

        float drawScroll;
        if (targetScroll < 0) {
            float overshoot = -targetScroll;
            float rubber = (1.0f - (1.0f / ((overshoot * 0.55f) / height + 1.0f))) * height;
            drawScroll = -rubber;
        } else if (targetScroll > maxScroll) {
            float overshoot = targetScroll - maxScroll;
            float rubber = (1.0f - (1.0f / ((overshoot * 0.55f) / height + 1.0f))) * height;
            drawScroll = maxScroll + rubber;
        } else {
            drawScroll = targetScroll;
        }

        float disp = drawScroll - scrollPos;
        scrollVel += disp * SPRING_CONSTANT;
        scrollVel *= DAMPING;
        scrollPos += scrollVel;
        textView.scrollY = (int) scrollPos;
    }

    public void draw(Graphics g, int width, int height) {
        // 1. Draw Text
        g.setClip(0, 45, width, height - 45);
        textView.draw(g, 10, 45, width - 20, height - 55);
        g.setClip(0, 0, width, height);

        // 2. Draw Toolbar Background
        g.setColor(Theme.SURFACE);
        g.fillRect(0, 0, width, 40);

        // 3. Draw Title
        g.setFont(Theme.FONT_TITLE);
        int titleY = (40 - Theme.FONT_TITLE.getHeight()) / 2;
        g.setColor(Theme.TEXT_PRIMARY);
        g.drawString(bookName + " " + chapter, width / 2, titleY, Graphics.TOP | Graphics.HCENTER);

        // 4. Draw Back Icon with Accent Focus Box
        int iconSize = Theme.FONT_TITLE.getHeight() + 2;
        int iconY = (40 - iconSize) / 2;
        int boxPadding = 4;
        int boxSize = iconSize + (boxPadding * 2);
        int backX = 8;

        if (focusedIcon == 0) {
            g.setColor(Theme.ACCENT);
            g.drawRoundRect(backX - boxPadding, iconY - boxPadding, boxSize, boxSize, 6, 6);
            g.drawRoundRect(backX - boxPadding + 1, iconY - boxPadding + 1, boxSize - 2, boxSize - 2, 6, 6);
        }
        g.setColor(Theme.TEXT_PRIMARY);
        VectorRenderer.draw(g, "/icons/chevron-left.vec", backX, iconY, iconSize, iconSize);

        if (!isLoaded || errorMessage.length() > 0) {
            g.setColor(errorMessage.length() > 0 ? Theme.DANGER : Theme.TEXT_PRIMARY);
            g.setFont(Theme.FONT_BODY);
            g.drawString(isLoaded ? errorMessage : "Loading...", width / 2, height / 2, Graphics.TOP | Graphics.HCENTER);
            return;
        }

        // 5. Draw Scrollbar (Only when text is focused)
        if (focusedIcon == -1) {
            int totalH = textView.getTotalHeight();
            int visibleH = height - 55;
            if (totalH > visibleH) {
                int normalThumbH = (visibleH * visibleH) / totalH;
                if (normalThumbH < 20) normalThumbH = 20;
                float overshoot = 0;
                if (scrollPos < 0) overshoot = -scrollPos;
                else if (scrollPos > totalH - visibleH) overshoot = scrollPos - (totalH - visibleH);
                int thumbH = normalThumbH + (int)(overshoot * 0.5f);
                if (thumbH > visibleH) thumbH = visibleH;
                int maxScroll = totalH - visibleH;
                int thumbY = 45 + (int)((scrollPos * (visibleH - thumbH)) / maxScroll);
                g.setColor(Theme.SURFACE_LIGHT);
                g.fillRoundRect(width - 6, 45, 3, visibleH, 3, 3);
                g.setColor(Theme.TEXT_MUTED);
                if (thumbY < 45) thumbY = 45;
                if (thumbY + thumbH > 45 + visibleH) thumbY = 45 + visibleH - thumbH;
                g.fillRoundRect(width - 6, thumbY, 3, thumbH, 3, 3);
            }
        }
    }

    public void setUpPressed(boolean val) { upPressed = val; }
    public void setDownPressed(boolean val) { downPressed = val; }
    public void snapTargetToBounds(int height) {
        int maxScroll = textView.getTotalHeight() - height + 55;
        if (maxScroll < 0) maxScroll = 0;
        if (targetScroll < 0) targetScroll = 0;
        else if (targetScroll > maxScroll) targetScroll = maxScroll;
    }
}
