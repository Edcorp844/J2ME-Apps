package com.frost.xbible;

import javax.microedition.lcdui.Canvas;
import javax.microedition.lcdui.Graphics;

import com.frost.xbible.ui.Theme;

public class XBibleCanvas extends Canvas implements Runnable {

    private final XBibleMIDlet midlet;
    private Thread thread;
    private volatile boolean running = true;

    private static final int STATE_BOOK_SELECT = 0;
    private static final int STATE_CHAPTER_SELECT = 1;
    private static final int STATE_READER = 2;
    private int currentState = STATE_BOOK_SELECT;

    private String[] books = {
        "GEN", "EXO", "LEV", "NUM", "DEU", "JOS", "JDG", "RUT", "1SA", "2SA",
        "1KI", "2KI", "1CH", "2CH", "EZR", "NEH", "EST", "JOB", "PSA", "PRO",
        "ECC", "SNG", "ISA", "JER", "LAM", "EZK", "DAN", "HOS", "JOL", "AMO",
        "OBA", "JON", "MIC", "NAM", "HAB", "ZEP", "HAG", "ZEC", "MAL", "MAT",
        "MRK", "LUK", "JHN", "ACT", "ROM", "1CO", "2CO", "GAL", "EPH", "PHP",
        "COL", "1TH", "2TH", "1TI", "2TI", "TIT", "PHM", "HEB", "JAS", "1PE",
        "2PE", "1JN", "2JN", "3JN", "JUD", "REV"
    };

    private int[] bookChapterCounts = {
        50, 40, 27, 36, 34, 24, 21, 4, 31, 24, 22, 25, 29, 36, 10, 13, 10, 42,
        150, 31, 12, 8, 66, 52, 5, 48, 12, 14, 3, 9, 1, 4, 7, 3, 3, 3, 2, 14,
        4, 28, 16, 24, 21, 28, 16, 16, 13, 6, 6, 4, 4, 5, 3, 6, 4, 3, 1, 13,
        5, 5, 3, 5, 1, 1, 1, 22
    };

    private BookSelectorView bookView;
    private ChapterSelectorView chapterView;
    private ReaderView readerView;
    private MenuView menuView;

    public XBibleCanvas(XBibleMIDlet midlet) {
        this.midlet = midlet;
        setFullScreenMode(true);
        bookView = new BookSelectorView(books);
        menuView = new MenuView();
        thread = new Thread(this);
        thread.start();
    }

    public void run() {
        while (running) {
            if (currentState == STATE_READER && readerView != null) {
                readerView.updatePhysics(getWidth(), getHeight());
            }
            repaint();
            serviceRepaints();
            try { Thread.sleep(16); } catch (Exception e) {}
        }
    }

    protected void paint(Graphics g) {
        g.setColor(Theme.BACKGROUND);
        g.fillRect(0, 0, getWidth(), getHeight());

        switch (currentState) {
            case STATE_BOOK_SELECT: bookView.draw(g, getWidth(), getHeight()); break;
            case STATE_CHAPTER_SELECT: chapterView.draw(g, getWidth(), getHeight()); break;
            case STATE_READER: readerView.draw(g, getWidth(), getHeight()); break;
        }

        menuView.draw(g, getWidth(), getHeight());
    }

    protected void keyPressed(int keyCode) {
        int action = getGameAction(keyCode);

        // If menu is open, route all input to it
        if (menuView.active) {
            if (action == UP) menuView.moveUp();
            else if (action == DOWN) menuView.moveDown();
            else if (action == FIRE || keyCode == KEY_NUM5) {
                if (menuView.getSelectedOption().equals("Toggle Theme")) {
                    Theme.toggleTheme();
                }
                menuView.hide();
            } else if (keyCode == KEY_NUM6 || keyCode == -7) {
                menuView.hide();
            }
            return;
        }

        // Physical Back Button
        if (keyCode == KEY_NUM6 || keyCode == -7) {
            if (currentState == STATE_READER) { currentState = STATE_CHAPTER_SELECT; return; }
            else if (currentState == STATE_CHAPTER_SELECT) { currentState = STATE_BOOK_SELECT; return; }
            else if (currentState == STATE_BOOK_SELECT) { midlet.exitApp(); return; }
        }

        if (currentState == STATE_BOOK_SELECT) {
            if (action == UP) bookView.moveUp();
            else if (action == DOWN) bookView.moveDown();
            else if (action == LEFT) bookView.moveLeft();
            else if (action == RIGHT) bookView.moveRight();
            else if (action == FIRE || keyCode == KEY_NUM5) {
                if (bookView.isMenuFocused()) {
                    menuView.show();
                } else if (bookView.isSearchFocused()) {
                    // TODO: Search
                } else {
                    int bookIndex = bookView.getSelectedIndex();
                    chapterView = new ChapterSelectorView(books[bookIndex], bookChapterCounts[bookIndex]);
                    currentState = STATE_CHAPTER_SELECT;
                }
            }
        }
        else if (currentState == STATE_CHAPTER_SELECT) {
            if (action == UP) chapterView.moveUp();
            else if (action == DOWN) chapterView.moveDown();
            else if (action == LEFT) {
                if (chapterView.moveLeft()) currentState = STATE_BOOK_SELECT;
            }
            else if (action == RIGHT) chapterView.moveRight();
            else if (action == FIRE || keyCode == KEY_NUM5) {
                if (chapterView.isBackFocused()) {
                    currentState = STATE_BOOK_SELECT;
                } else {
                    int bookIndex = bookView.getSelectedIndex();
                    int chapter = chapterView.getSelectedChapter();
                    readerView = new ReaderView(books[bookIndex], chapter);
                    currentState = STATE_READER;
                }
            }
        }
        else if (currentState == STATE_READER) {
            if (readerView.focusedIcon == -1) {
                if (action == UP) readerView.setUpPressed(true);
                else if (action == DOWN) readerView.setDownPressed(true);
                else if (action == FIRE || keyCode == KEY_NUM5) readerView.focusedIcon = 0;
            } else {
                if (action == DOWN) readerView.focusedIcon = -1;
                else if (action == FIRE || keyCode == KEY_NUM5) {
                    if (readerView.focusedIcon == 0) {
                        currentState = STATE_CHAPTER_SELECT;
                    }
                }
            }
        }
    }

    protected void keyReleased(int keyCode) {
        int action = getGameAction(keyCode);
        if (currentState == STATE_READER && readerView != null) {
            if (action == UP) { readerView.setUpPressed(false); readerView.snapTargetToBounds(getHeight()); }
            else if (action == DOWN) { readerView.setDownPressed(false); readerView.snapTargetToBounds(getHeight()); }
        }
    }
}
