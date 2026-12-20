package pl.creators.totempop.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.creators.totempop.TotemSounds;

@Mixin(ClientWorld.class)
public class ClientWorldMixin {

    /** Podmiana dźwięku popu (tylko nasz totem, tylko gdy coś jest wybrane w menu). */
    @Inject(method = "playSoundClient(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZ)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void creatorsTotemPop$replaceSound(double x, double y, double z, SoundEvent sound, SoundCategory category,
                                               float volume, float pitch, boolean useDistance, CallbackInfo ci) {
        Object totem = SoundEvents.ITEM_TOTEM_USE;
        boolean isTotem = totem == sound || (totem instanceof RegistryEntry<?> e && e.value() == sound);
        if (TotemSounds.ownPop && isTotem && TotemSounds.hasSelection()) {
            ci.cancel();
            TotemSounds.playPopSound();
        }
    }
}
