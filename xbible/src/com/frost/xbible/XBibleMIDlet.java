package com.frost.xbible;

import javax.microedition.lcdui.Display;
import javax.microedition.midlet.MIDlet;

public class XBibleMIDlet extends MIDlet {

    private XBibleCanvas canvas;

    protected void startApp() {
        Display display = Display.getDisplay(this);
        if (canvas == null) {
            canvas = new XBibleCanvas(this);
        }
        display.setCurrent(canvas);
    }

    protected void pauseApp() {}

    protected void destroyApp(boolean unconditional) {}

    public void exitApp() {
        destroyApp(true);
        notifyDestroyed();
    }
}
