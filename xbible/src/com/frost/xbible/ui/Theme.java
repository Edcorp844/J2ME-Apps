package com.frost.xbible.ui;

import javax.microedition.lcdui.Font;

public class Theme {
    public static int BACKGROUND    = 0x000000;
    public static int SURFACE       = 0x111111;
    public static int SURFACE_LIGHT = 0x1C1C1E;
    public static int TEXT_PRIMARY  = 0xFFFFFF;
    public static int TEXT_SECONDARY= 0xDDDDDD;
    public static int TEXT_MUTED    = 0x8E8E93;

    //public static final int ACCENT        = 0xFF3B30;//0x0A84FF;
     public static int ACCENT        = 0xFF3B30;
    public static final int DANGER        = 0xFF453A;

    public static final int PADDING_SMALL = 4;
    public static final int PADDING       = 8;
    public static final int PADDING_LARGE = 16;

    public static final int RADIUS_SMALL  = 6;
    public static final int RADIUS        = 12;
    public static final int RADIUS_LARGE  = 18;

    public static final Font FONT_TITLE   = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_BOLD, Font.SIZE_MEDIUM);
    public static final Font FONT_BODY    = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL);
    public static final Font FONT_CAPTION = Font.getFont(Font.FACE_PROPORTIONAL, Font.STYLE_PLAIN, Font.SIZE_SMALL);

    public static boolean isDark = true;

    public static void toggleTheme() {
        isDark = !isDark;
        if (isDark) setDarkMode();
        else setLightMode();
    }

    public static void setDarkMode() {
        ACCENT = 0xFF453A;
        BACKGROUND    = 0x000000;
        SURFACE       = 0x111111;
        SURFACE_LIGHT = 0x1C1C1E;
        TEXT_PRIMARY  = 0xFFFFFF;
        TEXT_SECONDARY= 0xDDDDDD;
        TEXT_MUTED    = 0x8E8E93;
        isDark = true;
    }

    public static void setLightMode() {
            ACCENT = 0xFF3B30;
        BACKGROUND    = 0xFFFFFF;
        SURFACE       = 0xF2F2F7;
        SURFACE_LIGHT = 0xE5E5EA;
        TEXT_PRIMARY  = 0x000000;
        TEXT_SECONDARY= 0x3C3C43;
        TEXT_MUTED    = 0x8E8E93;
        isDark = false;
    }
}
