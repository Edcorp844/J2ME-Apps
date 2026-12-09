package com.frost.tetris;

import javax.microedition.media.Manager;

public class SoundManager implements Runnable {

    private boolean musicEnabled = true;
    private Thread musicThread;
    private volatile boolean running = true;
    private boolean isPlaying = false;

    public SoundManager() {
        musicThread = new Thread(this);
        musicThread.start();
    }

    public void toggleMusic() {
        musicEnabled = !musicEnabled;
        if (!musicEnabled) {
            stopMusic();
        } else if (isPlaying) {
            // If we turn it back on, and we are in game, restart
            // It will automatically restart in the loop
        }
    }

    public boolean isMusicEnabled() {
        return musicEnabled;
    }

    // Call this when Game Starts
    public void startMusic() {
        isPlaying = true;
    }

    // Call this when Game Pauses/Ends
    public void stopMusic() {
        isPlaying = false;
    }

    public void run() {
        while (running) {
            if (musicEnabled && isPlaying) {
                playBackgroundLoop();
            } else {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {}
            }
        }
    }

    private void playBackgroundLoop() {
        try {
            // --- Bar 1: A Minor (Home) ---
            Manager.playTone(57, 500, 25); // A3
            Manager.playTone(60, 500, 20); // C4
            Manager.playTone(64, 500, 18); // E4
            Thread.sleep(500);

            // --- Bar 2: F Major (Memory) ---
            Manager.playTone(53, 500, 25); // F3
            Manager.playTone(57, 500, 20); // A3
            Manager.playTone(60, 500, 18); // C4
            Thread.sleep(500);

            // --- Bar 3: D Minor (Drop) ---
            Manager.playTone(50, 500, 25); // D3
            Manager.playTone(53, 500, 20); // F3
            Manager.playTone(57, 500, 18); // A3
            Thread.sleep(50);

            // --- Bar 4: E Major (Longing) ---
            Manager.playTone(52, 500, 25); // E3
            Manager.playTone(56, 500, 20); // G#3
            Manager.playTone(59, 500, 18); // B3
            Thread.sleep(650); // Long pause

            // --- Bar 5: A Minor (Return) ---
            Manager.playTone(57, 500, 25); // A3
            Manager.playTone(60, 500, 20); // C4
            Manager.playTone(64, 500, 18); // E4
            Thread.sleep(350);

            // --- Bar 6: C Major (Fleeting Hope) ---
            Manager.playTone(48, 500, 25); // C3
            Manager.playTone(52, 500, 20); // E3
            Manager.playTone(55, 500, 18); // G3
            Thread.sleep(350);

            // --- Bar 7: F Major (Reflection) ---
            Manager.playTone(53, 500, 25); // F3
            Manager.playTone(57, 500, 20); // A3
            Manager.playTone(60, 500, 18); // C4
            Thread.sleep(350);

            // --- Bar 8: E Major -> A Minor (Final Resolution) ---
            Manager.playTone(52, 500, 25); // E3
            Manager.playTone(56, 500, 20); // G#3
            Manager.playTone(59, 500, 18); // B3
            Thread.sleep(500);

            // The final A Minor hit to close the loop
            Manager.playTone(57, 800, 30); // A3 (Loud, long)
            Manager.playTone(60, 800, 25); // C4
            Manager.playTone(64, 800, 20); // E4
            Thread.sleep(350);

            // --- Bar 6: C Major (Fleeting Hope) ---
            Manager.playTone(48, 500, 25); // C3
            Manager.playTone(52, 500, 20); // E3
            Manager.playTone(55, 500, 18); // G3
            Thread.sleep(350);

            // --- Bar 7: F Major (Reflection) ---
            Manager.playTone(53, 500, 25); // F3
            Manager.playTone(57, 500, 20); // A3
            Manager.playTone(60, 500, 18); // C4
            Thread.sleep(350);

            // --- Bar 8: E Major -> A Minor (Final Resolution) ---
            Manager.playTone(52, 500, 25); // E3
            Manager.playTone(56, 500, 20); // G#3
            Manager.playTone(59, 500, 18); // B3
            Thread.sleep(500);

            // The final A Minor hit to close the loop
            Manager.playTone(57, 800, 30); // A3 (Loud, long)
            Manager.playTone(60, 800, 25); // C4
            Manager.playTone(64, 800, 20); // E4
            Thread.sleep(350);

            Manager.playTone(52, 500, 25); // E3
            Manager.playTone(56, 500, 20); // G#3
            Manager.playTone(59, 500, 18); // B3
            Thread.sleep(650);

            Manager.playTone(57, 500, 25); // A3
            Manager.playTone(60, 500, 20); // C4
            Manager.playTone(64, 500, 18); // E4
            Thread.sleep(500);

            // --- Bar 2: F Major (Memory) ---
            Manager.playTone(53, 500, 25); // F3
            Manager.playTone(57, 500, 20); // A3
            Manager.playTone(60, 500, 18); // C4
            Thread.sleep(500);

            // --- Bar 8: E Major -> A Minor (Final Resolution) ---
            Manager.playTone(52, 500, 25); // E3
            Manager.playTone(56, 500, 20); // G#3
            Manager.playTone(59, 500, 18); // B3
            Thread.sleep(500);

            // The final A Minor hit to close the loop
            Manager.playTone(57, 800, 30); // A3 (Loud, long)
            Manager.playTone(60, 800, 25); // C4
            Manager.playTone(64, 800, 20); // E4
            Thread.sleep(350);

            Manager.playTone(52, 500, 25); // E3
            Manager.playTone(56, 500, 20); // G#3
            Manager.playTone(59, 500, 18); // B3
            Thread.sleep(650);

            // --- Bar 7: F Major (Reflection) ---
            Manager.playTone(53, 500, 25); // F3
            Manager.playTone(57, 500, 20); // A3
            Manager.playTone(60, 500, 18); // C4
            Thread.sleep(350);

            // --- Bar 8: E Major -> A Minor (Final Resolution) ---
            Manager.playTone(52, 500, 25); // E3
            Manager.playTone(56, 500, 20); // G#3
            Manager.playTone(59, 500, 18); // B3
            Thread.sleep(500);

            // The final A Minor hit to close the loop
            Manager.playTone(57, 800, 30); // A3 (Loud, long)
            Manager.playTone(60, 800, 25); // C4
            Manager.playTone(64, 800, 20); // E4
            Thread.sleep(350);

            // --- Bar 6: C Major (Fleeting Hope) ---
            Manager.playTone(48, 500, 25); // C3
            Manager.playTone(52, 500, 20); // E3
            Manager.playTone(55, 500, 18); // G3
            Thread.sleep(350);
        } catch (Exception e) {
            try {
                Thread.sleep(1500);
            } catch (Exception ex) {}
        }
    }

    public void playLineClear() {
        if (!musicEnabled) return;
        try {
            Manager.playTone(72, 80, 80); // C5
            Manager.playTone(76, 80, 80); // E5
            Manager.playTone(79, 150, 80); // G5
        } catch (Exception e) {}
    }

    public void stop() {
        running = false;
        isPlaying = false;
    }
}
