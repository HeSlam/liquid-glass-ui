package com.glassui.screen;

import com.glassui.render.Glass;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;

/** Главное меню: чёрный фон, «Здравствуйте, ник» и стеклянные кнопки. */
public class GlassTitleScreen extends Screen {
    private int greetingCenterY;

    public GlassTitleScreen() {
        super(Text.literal("Главное меню"));
    }

    @Override
    protected void init() {
        int bw = Math.min(260, width - 40);
        int bh = 30;
        int gap = 10;
        int count = 5;
        int total = count * bh + (count - 1) * gap;
        int x = (width - bw) / 2;
        int y = height / 2 - total / 2 + 36;
        y = Math.min(y, height - 12 - total);
        y = Math.max(y, 60);
        greetingCenterY = Math.max(32, y - 50);

        addButton(x, y, bw, bh, "Одиночная игра", b -> client.setScreen(new SelectWorldScreen(this)));
        addButton(x, y + (bh + gap), bw, bh, "Сетевая игра", b -> client.setScreen(new MultiplayerScreen(this)));
        addButton(x, y + 2 * (bh + gap), bw, bh, "Моды", b -> client.setScreen(new GlassModsScreen(this)));
        addButton(x, y + 3 * (bh + gap), bw, bh, "Настройки", b -> client.setScreen(new OptionsScreen(this, client.options)));
        addButton(x, y + 4 * (bh + gap), bw, bh, "Выход", b -> client.scheduleStop());
    }

    private void addButton(int x, int y, int w, int h, String label, ButtonWidget.PressAction action) {
        addDrawableChild(ButtonWidget.builder(Text.literal(label), action).dimensions(x, y, w, h).build());
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        String name = client.getSession().getUsername();
        Text greet = Text.literal("Здравствуйте, " + name);
        int tw = textRenderer.getWidth(greet);
        float s = Math.min(2.4f, (width - 80f) / Math.max(1, tw));
        int pw = (int) (tw * s) + 56;
        int ph = (int) (8 * s) + 34;

        double t = System.currentTimeMillis() / 1000.0;
        int cy = greetingCenterY + (int) Math.round(Math.sin(t * 1.4) * 2);

        Glass.pane(ctx, (width - pw) / 2, cy - ph / 2, pw, ph, ph / 2, false, true, 1f);

        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(width / 2f, cy - 4f * s, 0f);
        m.scale(s, s, 1f);
        ctx.drawCenteredTextWithShadow(textRenderer, greet, 0, 0, 0xFFFFFFFF);
        m.pop();

        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Liquid Glass UI"), width / 2, height - 12, 0x80FFFFFF);
    }
}
