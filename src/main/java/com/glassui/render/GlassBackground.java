package com.glassui.render;

import net.minecraft.client.gui.DrawContext;

/** Фоны: чёрный с мягкими плавающими свечениями (меню) и затемнение (в игре). */
public final class GlassBackground {
    private GlassBackground() {}

    public static void menu(DrawContext c, int w, int h) {
        c.fill(0, 0, w, h, 0xFF000000);
        double t = System.currentTimeMillis() / 1000.0;
        int R = (int) (Math.min(w, h) * 0.55);
        orb(c, (int) (w * 0.25 + Math.sin(t * 0.35) * w * 0.06), (int) (h * 0.30 + Math.cos(t * 0.27) * h * 0.06), R, 0x7A5CFF);
        orb(c, (int) (w * 0.78 + Math.cos(t * 0.31) * w * 0.05), (int) (h * 0.35 + Math.sin(t * 0.22) * h * 0.07), (int) (R * 0.9), 0x1FB6FF);
        orb(c, (int) (w * 0.55 + Math.sin(t * 0.25) * w * 0.07), (int) (h * 0.85 + Math.cos(t * 0.30) * h * 0.05), (int) (R * 0.8), 0xFF4FA3);
    }

    public static void inGame(DrawContext c, int w, int h) {
        c.fillGradient(0, 0, w, h, 0xC0060610, 0xE0000000);
    }

    private static void orb(DrawContext c, int cx, int cy, int R, int rgb) {
        final int rings = 7;
        int color = (9 << 24) | (rgb & 0xFFFFFF);
        for (int k = 0; k < rings; k++) {
            int r = R * (rings - k) / rings;
            for (int dy = -r; dy < r; dy += 3) {
                double mid = dy + 1.5;
                int half = (int) Math.sqrt(Math.max(0.0, (double) r * r - mid * mid));
                if (half <= 0) continue;
                c.fill(cx - half, cy + dy, cx + half, cy + dy + 3, color);
            }
        }
    }
}
