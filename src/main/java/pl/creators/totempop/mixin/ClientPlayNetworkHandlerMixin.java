package pl.creators.totempop.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.creators.totempop.TotemSounds;

@Mixin(ClientPlayNetworkHandler.class)
public class ClientPlayNetworkHandlerMixin {

    @Inject(method = "onEntityStatus", at = @At("HEAD"))
    private void creatorsTotemPop$head(EntityStatusS2CPacket packet, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!mc.isOnThread() || mc.world == null || mc.player == null) return;
        // 35 = użycie totemu
        if (packet.getStatus() == 35 && packet.getEntity(mc.world) == mc.player) {
            TotemSounds.ownPop = true;
        }
    }

    @Inject(method = "onEntityStatus", at = @At("RETURN"))
    private void creatorsTotemPop$tail(EntityStatusS2CPacket packet, CallbackInfo ci) {
        TotemSounds.ownPop = false;
    }
}
