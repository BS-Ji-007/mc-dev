package dev.litesky.mixin;

import dev.litesky.tooltip.GraphicLine;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientTooltipComponent.class)
public interface ClientTooltipComponentMixin {
    // Draws a GraphicLine as its graphic instead of as text. Display only.
    @Inject(
            method = "create(Lnet/minecraft/util/FormattedCharSequence;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void litesky$graphicLine(FormattedCharSequence text, CallbackInfoReturnable<ClientTooltipComponent> info) {
        if (text instanceof GraphicLine line) {
            info.setReturnValue(line.create());
        }
    }
}