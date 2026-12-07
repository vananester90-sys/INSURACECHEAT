package com.example.phantomstyle;

import android.content.Context;
import android.graphics.Color;

public final class Themes {
    public static final int BG = 0, PANEL = 1, ACCENT = 2, TEXT = 3, MUTED = 4, BTN = 5;
    public static final String[] NAMES = {"Mint", "Violet", "Crimson", "Ocean", "Light"};
    public static final int[][] T = {
        {Color.rgb(8, 10, 17), Color.rgb(22, 27, 40), Color.rgb(0, 214, 170), Color.WHITE, Color.rgb(150, 164, 184), Color.rgb(5, 15, 20)},
        {Color.rgb(12, 8, 22), Color.rgb(30, 22, 48), Color.rgb(168, 110, 255), Color.WHITE, Color.rgb(170, 160, 195), Color.rgb(15, 5, 30)},
        {Color.rgb(16, 8, 10), Color.rgb(38, 20, 24), Color.rgb(255, 70, 90), Color.WHITE, Color.rgb(190, 160, 165), Color.rgb(25, 5, 8)},
        {Color.rgb(6, 12, 24), Color.rgb(16, 30, 52), Color.rgb(50, 160, 255), Color.WHITE, Color.rgb(150, 170, 200), Color.rgb(3, 10, 22)},
        {Color.rgb(238, 241, 246), Color.WHITE, Color.rgb(0, 150, 120), Color.rgb(20, 26, 36), Color.rgb(100, 110, 125), Color.WHITE}
    };

    private Themes() {}

    public static int index(Context c) {
        return c.getSharedPreferences("settings", Context.MODE_PRIVATE).getInt("theme", 0) % T.length;
    }

    public static int[] get(Context c) {
        return T[index(c)];
    }

    public static void next(Context c) {
        c.getSharedPreferences("settings", Context.MODE_PRIVATE).edit()
            .putInt("theme", (index(c) + 1) % T.length).apply();
    }
}
