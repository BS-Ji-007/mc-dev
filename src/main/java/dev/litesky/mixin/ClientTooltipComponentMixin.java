package dev.litesky.mixin;

import dev.litesky.ContentsLine;
import dev.litesky.ContentsTooltip;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ClientTooltipComponent.class)
public interface ClientTooltipComponentMixin {
	// Turns LiteSky's placeholder tooltip line into the drawn "Contents" panel. Display only.
	@Inject(
			method = "create(Lnet/minecraft/util/FormattedCharSequence;)Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipComponent;",
			at = @At("HEAD"),
			cancellable = true
	)
	private static void litesky$contents(FormattedCharSequence text, CallbackInfoReturnable<ClientTooltipComponent> info) {
		if (text instanceof ContentsLine line) {
			info.setReturnValue(new ContentsTooltip(line));
		}
	}
}