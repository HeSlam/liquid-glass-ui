package com.glassui.mixin;

import com.glassui.render.Glass;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.widget.SliderWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ползунки в настройках: стеклянная дорожка и «шарик»-бегунок. */
@Mixin(SliderWidget.class)
public abstract class SliderWidgetMixin {
    @Shadow
    protected double value;

    @Inject(method = "renderWidget", at = @At("HEAD"), cancellable = true, require = 0)
    private void glass$renderWidget(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        SliderWidget self = (SliderWidget) (Object) this;
        int x = self.getX();
        int y = self.getY();
        int w = self.getWidth();
        int h = self.getHeight();
        boolean hot = (self.isHovered() || self.isFocused()) && self.active;

        Glass.pane(context, x, y, w, h, Math.min(h / 2, 15), false, self.active, 0.8f);

        int knobW = 10;
        int kx = x + (int) (this.value * (w - knobW));
        int fillW = kx + knobW - (x + 3);
        if (fillW > 4) {
            Glass.fillRounded(context, x + 3, y + 3, fillW, h - 6, Math.max(2, (h - 6) / 2), 0x405AC8FF);
        }
        Glass.pane(context, kx, y, knobW, h, 5, hot, self.active, 1f);

        Glass.centeredLabel(context, self.getMessage(), x + w / 2, y + h / 2, w - 24,
                self.active ? 0xFFFFFFFF : 0xFFA0A0A0);
        ci.cancel();
    }
}
