package com.glassui.mixin;

import com.glassui.render.Glass;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.AlwaysSelectedEntryListWidget;
import net.minecraft.client.gui.widget.EntryListWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Списки миров, серверов, ресурспаков: каждая строка — стеклянная карточка. */
@Mixin(EntryListWidget.class)
public abstract class EntryListWidgetMixin {

    @Inject(method = "renderEntry", at = @At("HEAD"), require = 0)
    private void glass$card(DrawContext context, int mouseX, int mouseY, float delta, int index,
                            int x, int y, int entryWidth, int entryHeight, CallbackInfo ci) {
        if (!((Object) this instanceof AlwaysSelectedEntryListWidget<?>)) {
            return;
        }
        EntryListWidget<?> self = (EntryListWidget<?>) (Object) this;
        boolean hover = mouseX >= x && mouseX < x + entryWidth && mouseY >= y && mouseY < y + entryHeight;
        boolean selected = self.getSelectedOrNull() != null && self.getSelectedOrNull() == self.getEntry(index);
        Glass.pane(context, x, y, entryWidth, entryHeight, Math.min(12, entryHeight / 2), hover || selected, true, 0.9f);
    }

    // убираем чёрно-белую ванильную подсветку выбранной строки (мы рисуем свою)
    @Inject(method = "drawSelectionHighlight", at = @At("HEAD"), cancellable = true, require = 0)
    private void glass$noSelection(CallbackInfo ci) {
        if ((Object) this instanceof AlwaysSelectedEntryListWidget<?>) {
            ci.cancel();
        }
    }

    // убираем тёмную текстуру фона списка и тёмные разделители
    @Inject(method = "drawMenuListBackground", at = @At("HEAD"), cancellable = true, require = 0)
    private void glass$noListBackground(CallbackInfo ci) {
        ci.cancel();
    }

    @Inject(method = "drawHeaderAndFooterSeparators", at = @At("HEAD"), cancellable = true, require = 0)
    private void glass$noSeparators(CallbackInfo ci) {
        ci.cancel();
    }
}
