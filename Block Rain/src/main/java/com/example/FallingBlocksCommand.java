package com.example;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public class FallingBlocksCommand {
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("falling_blocks")
            .then(Commands.literal("start")
                .executes(ctx -> {
                    FallingBlocksManager manager = FallingBlocksManager.getInstance();
                    manager.setActive(true);
                    ctx.getSource().sendSuccess(() -> Component.literal("§aFalling blocks activated!"), false);
                    return 1;
                })
            )
            .then(Commands.literal("stop")
                .executes(ctx -> {
                    FallingBlocksManager manager = FallingBlocksManager.getInstance();
                    manager.setActive(false);
                    ctx.getSource().sendSuccess(() -> Component.literal("§cFalling blocks deactivated!"), false);
                    return 1;
                })
            )
            .then(Commands.literal("speed")
                .then(Commands.argument("speed", FloatArgumentType.floatArg(0.01f, 1.0f))
                    .executes(ctx -> {
                        float speed = ctx.getArgument("speed", Float.class);
                        FallingBlocksManager manager = FallingBlocksManager.getInstance();
                        manager.setSpeed(speed);
                        ctx.getSource().sendSuccess(() -> Component.literal("§eSpeed set to: " + String.format("%.2f", speed)), false);
                        return 1;
                    })
                )
            )
            .then(Commands.literal("chance")
                .then(Commands.argument("chance", FloatArgumentType.floatArg(0f, 1.0f))
                    .executes(ctx -> {
                        float chance = ctx.getArgument("chance", Float.class);
                        FallingBlocksManager manager = FallingBlocksManager.getInstance();
                        manager.setSpawnChance(chance);
                        ctx.getSource().sendSuccess(() -> Component.literal("§eSpawn chance set to: " + String.format("%.2f", chance)), false);
                        return 1;
                    })
                )
            )
            .then(Commands.literal("uniform")
                .then(Commands.argument("state", BoolArgumentType.bool())
                    .executes(ctx -> {
                        boolean state = ctx.getArgument("state", Boolean.class);
                        FallingBlocksManager manager = FallingBlocksManager.getInstance();
                        manager.setUseUniform(state);
                        ctx.getSource().sendSuccess(() -> Component.literal("§eUniform spawn set to: " + (state ? "ON" : "OFF")), false);
                        return 1;
                    })
                )
            )
            .then(Commands.literal("blockmode")
                .then(Commands.argument("mode", StringArgumentType.word())
                    .executes(ctx -> {
                        String mode = ctx.getArgument("mode", String.class).toLowerCase();
                        FallingBlocksManager manager = FallingBlocksManager.getInstance();
                        if (mode.equals("falling") || mode.equals("entity")) {
                            manager.setBlocksFallAsFalling(true);
                            ctx.getSource().sendSuccess(() -> Component.literal("§eBlock mode: falling entities"), false);
                        } else if (mode.equals("item") || mode.equals("drop")) {
                            manager.setBlocksFallAsFalling(false);
                            ctx.getSource().sendSuccess(() -> Component.literal("§eBlock mode: item drops"), false);
                        } else {
                            ctx.getSource().sendFailure(Component.literal("Invalid mode. Use 'falling' or 'item'."));
                        }
                        return 1;
                    })
                )
            )
            .then(Commands.literal("whitelist")
                .then(Commands.literal("reset")
                    .executes(ctx -> {
                        FallingBlocksManager manager = FallingBlocksManager.getInstance();
                        manager.resetWhitelists();
                        ctx.getSource().sendSuccess(() -> Component.literal("§aWhitelist reset to all blocks, items and entities."), false);
                        return 1;
                    })
                )
                .then(Commands.literal("blocks")
                    .then(Commands.literal("add")
                        .then(Commands.argument("id", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                String id = ctx.getArgument("id", String.class);
                                FallingBlocksManager manager = FallingBlocksManager.getInstance();
                                manager.addBlockToWhitelist(id);
                                ctx.getSource().sendSuccess(() -> Component.literal("§aAdded block to whitelist: " + id), false);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("id", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                String id = ctx.getArgument("id", String.class);
                                FallingBlocksManager manager = FallingBlocksManager.getInstance();
                                manager.removeBlockFromWhitelist(id);
                                ctx.getSource().sendSuccess(() -> Component.literal("§cRemoved block from whitelist: " + id), false);
                                return 1;
                            })
                        )
                    )
                )
                .then(Commands.literal("items")
                    .then(Commands.literal("add")
                        .then(Commands.argument("id", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                String id = ctx.getArgument("id", String.class);
                                FallingBlocksManager manager = FallingBlocksManager.getInstance();
                                manager.addItemToWhitelist(id);
                                ctx.getSource().sendSuccess(() -> Component.literal("§aAdded item to whitelist: " + id), false);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("id", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                String id = ctx.getArgument("id", String.class);
                                FallingBlocksManager manager = FallingBlocksManager.getInstance();
                                manager.removeItemFromWhitelist(id);
                                ctx.getSource().sendSuccess(() -> Component.literal("§cRemoved item from whitelist: " + id), false);
                                return 1;
                            })
                        )
                    )
                )
                .then(Commands.literal("entities")
                    .then(Commands.literal("add")
                        .then(Commands.argument("id", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                String id = ctx.getArgument("id", String.class);
                                FallingBlocksManager manager = FallingBlocksManager.getInstance();
                                manager.addEntityToWhitelist(id);
                                ctx.getSource().sendSuccess(() -> Component.literal("§aAdded entity to whitelist: " + id), false);
                                return 1;
                            })
                        )
                    )
                    .then(Commands.literal("remove")
                        .then(Commands.argument("id", StringArgumentType.greedyString())
                            .executes(ctx -> {
                                String id = ctx.getArgument("id", String.class);
                                FallingBlocksManager manager = FallingBlocksManager.getInstance();
                                manager.removeEntityFromWhitelist(id);
                                ctx.getSource().sendSuccess(() -> Component.literal("§cRemoved entity from whitelist: " + id), false);
                                return 1;
                            })
                        )
                    )
                )
            )
            .then(Commands.literal("status")
                .executes(ctx -> {
                    FallingBlocksManager manager = FallingBlocksManager.getInstance();
                    String status = manager.isActive() ? "§aACTIVE" : "§cINACTIVE";
                    String speed = String.format("%.2f", manager.getSpeed());
                    ctx.getSource().sendSuccess(() -> Component.literal("§6Falling Blocks - Status: " + status + " §6| Speed: §e" + speed), false);
                    return 1;
                })
            )
        );
    }
}
