package com.glassui.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

/** Рисование «жидкого стекла»: скруглённые полупрозрачные панели с бликами, рамкой и объёмом. */
public final class Glass {
    private Glass() {}

    public static int mulAlpha(int color, float k) {
        int a = (int) (((color >>> 24) & 255) * k);
        a = Math.max(0, Math.min(255, a));
        return (a << 24) | (color & 0xFFFFFF);
    }

    private static int ch(int c1, int c2, int shift, float t) {
        int a = (c1 >>> shift) & 255;
        int b = (c2 >>> shift) & 255;
        return Math.round(a + (b - a) * t) & 255;
    }

    public static int lerp(int c1, int c2, float t) {
        return (ch(c1, c2, 24, t) << 24) | (ch(c1, c2, 16, t) << 16) | (ch(c1, c2, 8, t) << 8) | ch(c1, c2, 0, t);
    }

    /** Отступ строки i от края для скруглённого прямоугольника высотой h и радиусом r. */
    static int inset(int i, int h, int r) {
        r = Math.min(r, h / 2);
        int d = Math.min(i, h - 1 - i);
        if (d >= r) return 0;
        double dy = r - d - 0.5;
        double dx = Math.sqrt(Math.max(0.0, (double) r * r - dy * dy));
        return (int) Math.round(r - dx);
    }

    public static void fillRounded(DrawContext c, int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        for (int i = 0; i < r; i++) {
            int in = inset(i, h, r);
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            int j = h - 1 - i;
            c.fill(x + in, y + j, x + w - in, y + j + 1, color);
        }
        if (h - 2 * r > 0) {
            c.fill(x, y + r, x + w, y + h - r, color);
        }
    }

    /** Стеклянная панель. hot — наведение/выбор, enabled — активность, op — общая прозрачность. */
    public static void pane(DrawContext c, int x, int y, int w, int h, int r, boolean hot, boolean enabled, float op) {
        if (w < 4 || h < 4) return;
        r = Math.max(1, Math.min(r, Math.min(w, h) / 2));

        if (hot && enabled) {
            fillRounded(c, x - 2, y - 2, w + 4, h + 4, r + 2, mulAlpha(0x2A6FC3FF, op));
            fillRounded(c, x - 1, y - 1, w + 2, h + 2, r + 1, mulAlpha(0x30A0DAFF, op));
        }
        // мягкая тень
        fillRounded(c, x - 1, y + 1, w + 2, h + 3, r + 1, mulAlpha(0x14000000, op));
        fillRounded(c, x, y + 2, w, h, r, mulAlpha(0x1E000000, op));

        int topBody = enabled ? (hot ? 0x70F4F8FF : 0x42EAF2FF) : 0x30B0B0B0;
        int botBody = enabled ? (hot ? 0x38A8D4FF : 0x16A0C4FF) : 0x14808080;
        int borderTop = enabled ? (hot ? 0xEEFFFFFF : 0xB0FFFFFF) : 0x50FFFFFF;
        int borderBot = enabled ? (hot ? 0x90BFE6FF : 0x55BFE6FF) : 0x28FFFFFF;

        int ih = h - 2;
        int ir = Math.max(1, r - 1);
        for (int i = 0; i < h; i++) {
            float t = h > 1 ? i / (float) (h - 1) : 0f;
            int o = inset(i, h, r);
            int bc = mulAlpha(lerp(borderTop, borderBot, t), op);
            if (i == 0 || i == h - 1) {
                c.fill(x + o, y + i, x + w - o, y + i + 1, bc);
                continue;
            }
            int in = inset(i - 1, ih, ir) + 1;
            if (in <= o) in = o + 1;
            if (x + in >= x + w - in) {
                c.fill(x + o, y + i, x + w - o, y + i + 1, bc);
                continue;
            }
            c.fill(x + o, y + i, x + in, y + i + 1, bc);
            c.fill(x + w - in, y + i, x + w - o, y + i + 1, bc);
            c.fill(x + in, y + i, x + w - in, y + i + 1, mulAlpha(lerp(topBody, botBody, t), op));
        }

        if (w - 2 * r > 2) {
            // нижнее внутреннее свечение — эффект объёма «шарика»
            int gy1 = y + h * 58 / 100;
            int gy2 = y + h - 2;
            if (gy2 > gy1) {
                c.fillGradient(x + r, gy1, x + w - r, gy2, mulAlpha(0x0087D0FF, op), mulAlpha(0x3C9AE0FF, op));
            }
            // верхний глянцевый блик
            int hy2 = Math.max(y + 4, y + h * 46 / 100);
            c.fillGradient(x + r, y + 2, x + w - r, hy2, mulAlpha(0x80FFFFFF, op), mulAlpha(0x06FFFFFF, op));
        }
    }

    /** Текст по центру точки (cx, cy), при нехватке места сжимается. */
    public static void centeredLabel(DrawContext c, Text text, int cx, int cy, int maxW, int color) {
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        int tw = tr.getWidth(text);
        float s = (tw > maxW && maxW > 0) ? (float) maxW / tw : 1f;
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate((float) cx, (float) cy, 0f);
        m.scale(s, s, 1f);
        c.drawTextWithShadow(tr, text, -tw / 2, -4, color);
        m.pop();
    }
}
