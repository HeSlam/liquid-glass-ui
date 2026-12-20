package com.glassui.mixin;

import com.glassui.render.Glass;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.PressableWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Все обычные кнопки игры становятся стеклянными «капсулами». */
@Mixin(PressableWidget.class)
public abstract class PressableWidgetMixin {
    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true)
    private void glass$renderWidget(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        PressableWidget self = (PressableWidget) (Object) this;
        int x = self.getX();
        int y = self.getY();
        int w = self.getWidth();
        int h = self.getHeight();
        boolean hot = (self.isHovered() || self.isFocused()) && self.active;

        Glass.pane(context, x, y, w, h, Math.min(h / 2, 15), hot, self.active, 1f);
        Glass.centeredLabel(context, self.getMessage(), x + w / 2, y + h / 2, w - 10,
                self.active ? 0xFFFFFFFF : 0xFFA0A0A0);
        ci.cancel();
    }
}
