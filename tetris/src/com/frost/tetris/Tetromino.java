package com.frost.tetris;

public class Tetromino {

    // Each piece is defined by 4 rotation states, each state is
    // 4 (x,y) offsets from the piece origin. Stored as int arrays
    // to avoid object allocation on the KF300.

    public static final int I = 0,
        O = 1,
        T = 2,
        S = 3,
        Z = 4,
        J = 5,
        L = 6;

    // shapes[type][rotation][block][axis]  axis: 0=x, 1=y
    private static final int[][][][] SHAPES = {
        // I
        {
            {
                { 0, 1 },
                { 1, 1 },
                { 2, 1 },
                { 3, 1 },
            },
            {
                { 2, 0 },
                { 2, 1 },
                { 2, 2 },
                { 2, 3 },
            },
            {
                { 0, 2 },
                { 1, 2 },
                { 2, 2 },
                { 3, 2 },
            },
            {
                { 1, 0 },
                { 1, 1 },
                { 1, 2 },
                { 1, 3 },
            },
        },
        // O
        {
            {
                { 1, 0 },
                { 2, 0 },
                { 1, 1 },
                { 2, 1 },
            },
            {
                { 1, 0 },
                { 2, 0 },
                { 1, 1 },
                { 2, 1 },
            },
            {
                { 1, 0 },
                { 2, 0 },
                { 1, 1 },
                { 2, 1 },
            },
            {
                { 1, 0 },
                { 2, 0 },
                { 1, 1 },
                { 2, 1 },
            },
        },
        // T
        {
            {
                { 1, 0 },
                { 0, 1 },
                { 1, 1 },
                { 2, 1 },
            },
            {
                { 1, 0 },
                { 1, 1 },
                { 2, 1 },
                { 1, 2 },
            },
            {
                { 0, 1 },
                { 1, 1 },
                { 2, 1 },
                { 1, 2 },
            },
            {
                { 1, 0 },
                { 0, 1 },
                { 1, 1 },
                { 1, 2 },
            },
        },
        // S
        {
            {
                { 1, 0 },
                { 2, 0 },
                { 0, 1 },
                { 1, 1 },
            },
            {
                { 1, 0 },
                { 1, 1 },
                { 2, 1 },
                { 2, 2 },
            },
            {
                { 1, 1 },
                { 2, 1 },
                { 0, 2 },
                { 1, 2 },
            },
            {
                { 0, 0 },
                { 0, 1 },
                { 1, 1 },
                { 1, 2 },
            },
        },
        // Z
        {
            {
                { 0, 0 },
                { 1, 0 },
                { 1, 1 },
                { 2, 1 },
            },
            {
                { 2, 0 },
                { 1, 1 },
                { 2, 1 },
                { 1, 2 },
            },
            {
                { 0, 1 },
                { 1, 1 },
                { 1, 2 },
                { 2, 2 },
            },
            {
                { 1, 0 },
                { 0, 1 },
                { 1, 1 },
                { 0, 2 },
            },
        },
        // J
        {
            {
                { 0, 0 },
                { 0, 1 },
                { 1, 1 },
                { 2, 1 },
            },
            {
                { 1, 0 },
                { 2, 0 },
                { 1, 1 },
                { 1, 2 },
            },
            {
                { 0, 1 },
                { 1, 1 },
                { 2, 1 },
                { 2, 2 },
            },
            {
                { 1, 0 },
                { 1, 1 },
                { 0, 2 },
                { 1, 2 },
            },
        },
        // L
        {
            {
                { 2, 0 },
                { 0, 1 },
                { 1, 1 },
                { 2, 1 },
            },
            {
                { 1, 0 },
                { 1, 1 },
                { 1, 2 },
                { 2, 2 },
            },
            {
                { 0, 1 },
                { 1, 1 },
                { 2, 1 },
                { 0, 2 },
            },
            {
                { 0, 0 },
                { 1, 0 },
                { 1, 1 },
                { 1, 2 },
            },
        },
    };

    public static int[][] blocks(int type, int rotation) {
        return SHAPES[type][rotation & 3];
    }

    public static int blockX(int type, int rotation, int i) {
        return SHAPES[type][rotation & 3][i][0];
    }

    public static int blockY(int type, int rotation, int i) {
        return SHAPES[type][rotation & 3][i][1];
    }
}
