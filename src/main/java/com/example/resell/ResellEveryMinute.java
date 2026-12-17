package com.example.resell;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class ResellEveryMinute implements ClientModInitializer {
    private static final int INTERVAL_TICKS = 20 * 10;
    private static int ticks = 0;
    private static boolean enabled = false;
    private static KeyBinding toggleKey;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.resell_every_minute.toggle",
                GLFW.GLFW_KEY_R,
                "category.resell_every_minute"
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                ticks = 0;
                if (client.player != null) {
                    client.player.sendMessage(Text.literal("Resell auto: " + (enabled ? "§aON" : "§cOFF")), true);
                }
            }
            if (!enabled || client.player == null || client.getNetworkHandler() == null) {
                ticks = 0;
                return;
            }
            if (++ticks >= INTERVAL_TICKS) {
                client.getNetworkHandler().sendChatCommand("ah resell");
                ticks = 0;
            }
        });
    }
}
