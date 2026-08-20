package com.example;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

public class CommandRegistrar {
    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            FallingBlocksCommand.register(dispatcher);
        });
    }
}
