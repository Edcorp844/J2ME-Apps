package com.frost.tetris;

import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;

public class TetrisMIDlet extends MIDlet {

    private TetrisCanvas canvas;
    private SoundManager sound;

    protected void startApp() {
        Display display = Display.getDisplay(this);

        if (sound == null) sound = new SoundManager();
        if (canvas == null) canvas = new TetrisCanvas(this, sound);

        display.setCurrent(canvas);
        canvas.showMainMenu(); // Opens menu, music stays OFF
    }

    protected void pauseApp() {
        if (canvas != null) canvas.pauseGame();
    }

    protected void destroyApp(boolean unconditional) {
        if (sound != null) sound.stop();
    }

    public void exitApp() {
        destroyApp(true);
        notifyDestroyed();
    }
}
