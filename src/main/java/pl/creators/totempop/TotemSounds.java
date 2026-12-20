package pl.creators.totempop;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public final class TotemSounds {
    public static final int CUSTOM_SLOTS = 8;
    public static final String VANILLA_TOTEM = "minecraft:item.totem.use";

    public record SoundOption(String id, String fallbackLabel) {
        public String label() {
            if (id.startsWith("creators_totempop:")) {
                String key = id.substring("creators_totempop:".length());
                return TotemPopConfig.INSTANCE.customNames.getOrDefault(key, fallbackLabel);
            }
            return fallbackLabel;
        }
    }

    private static final List<SoundOption> VANILLA = List.of(
            new SoundOption(VANILLA_TOTEM, "Totem (vanilla)"),
            new SoundOption("minecraft:entity.wither.spawn", "Wither"),
            new SoundOption("minecraft:entity.ender_dragon.growl", "Smok - ryk"),
            new SoundOption("minecraft:entity.ender_dragon.death", "Smok - śmierć"),
            new SoundOption("minecraft:ui.toast.challenge_complete", "Wyzwanie ukończone"),
            new SoundOption("minecraft:entity.player.levelup", "Level up"),
            new SoundOption("minecraft:block.anvil.land", "Kowadło"),
            new SoundOption("minecraft:entity.lightning_bolt.thunder", "Piorun"),
            new SoundOption("minecraft:entity.generic.explode", "Wybuch"),
            new SoundOption("minecraft:block.bell.use", "Dzwon"),
            new SoundOption("minecraft:item.goat_horn.sound.0", "Róg kozy"),
            new SoundOption("minecraft:entity.warden.sonic_boom", "Warden - boom"),
            new SoundOption("minecraft:block.end_portal.spawn", "Portal Endu"),
            new SoundOption("minecraft:entity.elder_guardian.curse", "Strażnik - klątwa"),
            new SoundOption("minecraft:entity.firework_rocket.large_blast", "Fajerwerk"),
            new SoundOption("minecraft:block.beacon.activate", "Beacon")
    );

    private static final Random RNG = new Random();

    /** Ustawiane na czas obsługi pakietu popu totemu NASZEGO gracza. */
    public static boolean ownPop = false;

    private static SoundInstance current;
    private static long soundStartMs;

    private TotemSounds() {}

    /** Najpierw własne (z paczki zasobów), potem dźwięki z gry. */
    public static List<SoundOption> all() {
        List<SoundOption> list = new ArrayList<>();
        for (int i = 1; i <= CUSTOM_SLOTS; i++) {
            list.add(new SoundOption("creators_totempop:custom" + i, "Własny " + i));
        }
        list.addAll(VANILLA);
        return list;
    }

    public static boolean hasSelection() {
        return !TotemPopConfig.INSTANCE.enabledSounds.isEmpty();
    }

    /** Gra losowy z włączonych dźwięków (albo vanilla, gdy nic nie jest włączone). */
    public static void playPopSound() {
        List<String> on = TotemPopConfig.INSTANCE.enabledSounds;
        String id = on.isEmpty() ? VANILLA_TOTEM : on.get(RNG.nextInt(on.size()));
        play(id);
    }

    public static void play(String id) {
        MinecraftClient mc = MinecraftClient.getInstance();
        TotemPopConfig cfg = TotemPopConfig.INSTANCE;
        Identifier ident = Identifier.tryParse(id);
        if (ident == null) return;
        if (cfg.stopPrevious) stopCurrent();
        float vol = Math.max(0f, Math.min(1f, cfg.volume / 100f));
        SoundInstance inst = PositionedSoundInstance.master(SoundEvent.of(ident), 1.0f, vol);
        mc.getSoundManager().play(inst);
        current = inst;
        soundStartMs = Util.getMeasuringTimeMs();
    }

    public static void stopCurrent() {
        if (current != null) {
            MinecraftClient.getInstance().getSoundManager().stop(current);
            current = null;
        }
    }

    /** Wywoływane co tick: przy "Cała piosenka: OFF" ucina dźwięk po końcu animacji. */
    public static void tick() {
        if (current == null) return;
        if (!TotemPopConfig.INSTANCE.playFullSong
                && Util.getMeasuringTimeMs() - soundStartMs > TotemPopAnimator.durationMs()) {
            stopCurrent();
        }
    }
}
