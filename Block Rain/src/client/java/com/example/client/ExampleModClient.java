package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public class ExampleModClient implements ClientModInitializer {
    private static KeyMapping blockRainMenuKey;

    @Override
    public void onInitializeClient() {
        blockRainMenuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.blockrain.open_menu",
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_RIGHT_SHIFT,
            "key.category.blockrain"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) {
                return;
            }

            if (blockRainMenuKey.consumeClick()) {
                boolean canUseMenu = client.player.hasPermissions(2)
                    || client.player.isCreative()
                    || client.player.getServer() == null;

                if (!canUseMenu) {
                    client.player.sendSystemMessage(Component.literal("§cOnly server operators can use Block Rain controls."));
                    return;
                }

                client.setScreen(new BlockRainControlScreen());
            }
        });
    }
}