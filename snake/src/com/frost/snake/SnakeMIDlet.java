package com.frost.snake;

import javax.microedition.lcdui.Command;
import javax.microedition.lcdui.CommandListener;
import javax.microedition.lcdui.Display;
import javax.microedition.lcdui.Displayable;
import javax.microedition.lcdui.List;
import javax.microedition.lcdui.TextBox;
import javax.microedition.midlet.MIDlet;

public class SnakeMIDlet extends MIDlet implements CommandListener {

    private Display display;
    private List menu;
    private SnakeCanvas canvas;
    private TextBox infoBox;

    private static final Command CMD_EXIT = new Command(
        "Exit",
        Command.EXIT,
        1
    );
    private static final Command CMD_BACK = new Command(
        "Back",
        Command.BACK,
        1
    );

    protected void startApp() {
        display = Display.getDisplay(this);
        if (menu == null) {
            buildMenu();
        }
        display.setCurrent(menu);
    }

    private void buildMenu() {
        menu = new List("Snake", List.IMPLICIT);
        menu.append("New Game", null);
        menu.append("High Scores", null);
        menu.append("Help", null);
        menu.append("About", null);
        menu.append("Exit", null);
        menu.addCommand(CMD_EXIT);
        menu.setCommandListener(this);
    }

    public void commandAction(Command c, Displayable d) {
        if (d == menu) {
            if (c == List.SELECT_COMMAND) {
                int idx = menu.getSelectedIndex();
                switch (idx) {
                    case 0:
                        startGame();
                        break;
                    case 1:
                        showHighScores();
                        break;
                    case 2:
                        showHelp();
                        break;
                    case 3:
                        showAbout();
                        break;
                    case 4:
                        exit();
                        break;
                }
            } else if (c == CMD_EXIT) {
                exit();
            }
        } else if (d == infoBox) {
            if (c == CMD_BACK) {
                display.setCurrent(menu);
            }
        }
    }

    private void startGame() {
        if (canvas == null) {
            canvas = new SnakeCanvas(this);
        }
        canvas.resetGame();
        display.setCurrent(canvas);
        canvas.startGame();
    }

    public void showMenu() {
        display.setCurrent(menu);
    }

    private void showHighScores() {
        // Placeholder; will read from RMS later
        showInfo(
            "High Scores",
            "Not implemented yet.\nBest this session: " +
                SnakeCanvas.getSessionHighScore()
        );
    }

    private void showHelp() {
        showInfo(
            "Help",
            "Controls:\n" +
                "2 = up\n" +
                "8 = down\n" +
                "4 = left\n" +
                "6 = right\n" +
                "5 = pause / resume\n\n" +
                "Eat the red food to grow.\n" +
                "Don't hit walls or yourself."
        );
    }

    private void showAbout() {
        showInfo(
            "About",
            "Snake 1.0.0\n" +
                "For LG KF300\n" +
                "Built with J2ME (MIDP 2.0)\n" +
                "by frostEdson"
        );
    }

    private void showInfo(String title, String text) {
        infoBox = new TextBox(title, text, 1024, 0);
        infoBox.addCommand(CMD_BACK);
        infoBox.setCommandListener(this);
        display.setCurrent(infoBox);
    }

    protected void pauseApp() {
        if (canvas != null) canvas.pauseGame();
    }

    protected void destroyApp(boolean unconditional) {}

    public void exit() {
        destroyApp(true);
        notifyDestroyed();
    }
}
