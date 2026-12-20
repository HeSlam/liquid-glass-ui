package com.glassui.mixin;

import com.glassui.render.GlassBackground;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Фон всех меню: чёрный с свечениями вне мира, тёмная вуаль в игре (Esc, настройки и т.д.). */
@Mixin(Screen.class)
public abstract class ScreenMixin {
    @Inject(method = "renderBackground", at = @At("HEAD"), cancellable = true)
    private void glass$renderBackground(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        if ((Object) this instanceof HandledScreen<?>) {
            return; // инвентари оставляем ванильными
        }
        Screen self = (Screen) (Object) this;
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world != null) {
            GlassBackground.inGame(context, self.width, self.height);
        } else {
            GlassBackground.menu(context, self.width, self.height);
        }
        ci.cancel();
    }
}
