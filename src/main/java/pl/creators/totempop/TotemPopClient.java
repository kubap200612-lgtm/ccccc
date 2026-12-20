package pl.creators.totempop;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class TotemPopClient implements ClientModInitializer {
    public static KeyBinding openSettings;

    @Override
    public void onInitializeClient() {
        TotemPopConfig.load();

        openSettings = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.creators_totempop.settings",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_J,
                "category.creators_totempop"));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openSettings.wasPressed()) {
                if (client.currentScreen == null) client.setScreen(new TotemPopScreen(null));
            }
            TotemSounds.tick();
        });

        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            if (!(MinecraftClient.getInstance().currentScreen instanceof TotemPopScreen)) {
                TotemPopAnimator.render(drawContext);
            }
        });
    }
}
