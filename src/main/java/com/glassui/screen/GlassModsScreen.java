package com.glassui.screen;

import com.glassui.render.Glass;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Простой список установленных модов в стеклянном стиле. */
public class GlassModsScreen extends Screen {
    private static final int ROW_H = 26;

    private final Screen parent;
    private final List<ModContainer> mods = new ArrayList<>();
    private double scroll;

    public GlassModsScreen(Screen parent) {
        super(Text.literal("Моды"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        mods.clear();
        for (ModContainer mod : FabricLoader.getInstance().getAllMods()) {
            if (mod.getContainingMod().isPresent()) continue;
            if (mod.getMetadata().getId().equals("java")) continue;
            mods.add(mod);
        }
        addDrawableChild(ButtonWidget.builder(Text.literal("Назад"), b -> close())
                .dimensions(width / 2 - 100, height - 38, 200, 28).build());
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        scroll -= verticalAmount * 20;
        return true;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);

        ctx.drawCenteredTextWithShadow(textRenderer, Text.literal("Моды (" + mods.size() + ")"), width / 2, 22, 0xFFFFFFFF);

        int left = width / 2 - 150;
        int right = width / 2 + 150;
        int top = 48;
        int bottom = height - 50;

        Glass.pane(ctx, left - 8, top - 6, 316, bottom - top + 12, 16, false, true, 0.6f);

        double maxScroll = Math.max(0, mods.size() * ROW_H - (bottom - top));
        scroll = Math.max(0, Math.min(maxScroll, scroll));

        ctx.enableScissor(left, top, right, bottom);
        for (int i = 0; i < mods.size(); i++) {
            int y = top + i * ROW_H - (int) scroll;
            if (y + ROW_H < top || y > bottom) continue;
            boolean hover = mouseX >= left && mouseX < right && mouseY >= y && mouseY < y + ROW_H - 4
                    && mouseY >= top && mouseY < bottom;
            Glass.pane(ctx, left, y, 300, ROW_H - 4, 10, hover, true, 0.9f);

            ModContainer mod = mods.get(i);
            int ty = y + (ROW_H - 4 - 8) / 2;
            ctx.drawTextWithShadow(textRenderer, mod.getMetadata().getName(), left + 12, ty, 0xFFFFFFFF);
            String version = mod.getMetadata().getVersion().getFriendlyString();
            ctx.drawTextWithShadow(textRenderer, version, right - 12 - textRenderer.getWidth(version), ty, 0xFFB8C8E0);
        }
        ctx.disableScissor();
    }
}
