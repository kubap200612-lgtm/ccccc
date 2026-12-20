package pl.creators.totempop.mixin;

import net.minecraft.client.render.GameRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.creators.totempop.TotemPopAnimator;

@Mixin(GameRenderer.class)
public class GameRendererMixin {

    /** Pop totemu naszego gracza -> startujemy własną animację. */
    @Inject(method = "showFloatingItem", at = @At("HEAD"))
    private void creatorsTotemPop$onShow(ItemStack floatingItem, CallbackInfo ci) {
        TotemPopAnimator.start(floatingItem);
    }

    /** Wyłączamy vanillową animację - rysuje ją TotemPopAnimator. */
    @Inject(method = "renderFloatingItem", at = @At("HEAD"), cancellable = true, require = 0)
    private void creatorsTotemPop$cancelVanilla(CallbackInfo ci) {
        ci.cancel();
    }
}
