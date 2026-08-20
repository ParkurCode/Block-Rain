package com.example.client;

import com.example.FallingBlocksManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.List;

public class BlockRainControlScreen extends Screen {
    private final FallingBlocksManager manager = FallingBlocksManager.getInstance();

    public BlockRainControlScreen() {
        super(Component.literal("Block Rain Controls"));
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int panelWidth = 260;
        int panelX = centerX - panelWidth / 2;
        int startY = 46;
        int buttonWidth = 200;
        int buttonHeight = 20;
        int spacing = 4;

        this.addRenderableWidget(Button.builder(Component.literal("Toggle Active"), button -> {
            manager.setActive(!manager.isActive());
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§aBlock Rain active: " + manager.isActive()));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Start"), button -> {
            manager.setActive(true);
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§aFalling blocks activated!"));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY + (buttonHeight + spacing) * 1, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Stop"), button -> {
            manager.setActive(false);
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§cFalling blocks deactivated!"));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY + (buttonHeight + spacing) * 2, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Speed +0.10"), button -> {
            manager.setSpeed(manager.getSpeed() + 0.10f);
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§eSpeed: " + String.format("%.2f", manager.getSpeed())));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY + (buttonHeight + spacing) * 3, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Chance +0.10"), button -> {
            manager.setSpawnChance(Math.min(1.0f, manager.getSpawnChance() + 0.10f));
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§eChance: " + String.format("%.2f", manager.getSpawnChance())));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY + (buttonHeight + spacing) * 4, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Uniform: " + (manager.isUseUniform() ? "ON" : "OFF")), button -> {
            manager.setUseUniform(!manager.isUseUniform());
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§eUniform spawn: " + (manager.isUseUniform() ? "ON" : "OFF")));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY + (buttonHeight + spacing) * 5, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Blocks as Falling Entities"), button -> {
            manager.setBlocksFallAsFalling(true);
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§eBlock mode: falling entities"));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY + (buttonHeight + spacing) * 6, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Blocks as Item Drops"), button -> {
            manager.setBlocksFallAsFalling(false);
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§eBlock mode: item drops"));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY + (buttonHeight + spacing) * 7, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Reset Whitelist"), button -> {
            manager.resetWhitelists();
            Minecraft.getInstance().player.sendSystemMessage(Component.literal("§aWhitelist reset to all blocks, items and entities."));
        }).bounds(panelX + (panelWidth - buttonWidth) / 2, startY + (buttonHeight + spacing) * 8, buttonWidth, buttonHeight).build());

        this.addRenderableWidget(Button.builder(Component.literal("Close"), button -> this.onClose()).bounds(centerX - 50, this.height - 28, 100, 20).build());
    }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = 290;
        int panelHeight = 360;
        int panelX = this.width / 2 - panelWidth / 2;
        int panelY = 20;

        graphics.fillGradient(panelX, panelY, panelX + panelWidth, panelY + panelHeight, 0xC0101010, 0xB0101010);
        graphics.fill(panelX + 4, panelY + 4, panelX + panelWidth - 4, panelY + panelHeight - 4, 0x59000000);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float deltaTicks) {
        super.render(graphics, mouseX, mouseY, deltaTicks);
        graphics.drawCenteredString(this.font, this.title.getString(), this.width / 2, 30, 0xFFFFFF);

        List<String> itemPreview = manager.getWhitelistEntries(FallingBlocksManager.WhitelistCategory.ITEMS);
        int previewY = 236;
        graphics.drawString(this.font, "Blocks: " + manager.getWhitelistCount(FallingBlocksManager.WhitelistCategory.BLOCKS), 48, previewY, 0xFFFFFF);
        graphics.drawString(this.font, "Items: " + manager.getWhitelistCount(FallingBlocksManager.WhitelistCategory.ITEMS), 48, previewY + 12, 0xFFFFFF);
        graphics.drawString(this.font, "Entities: " + manager.getWhitelistCount(FallingBlocksManager.WhitelistCategory.ENTITIES), 48, previewY + 24, 0xFFFFFF);

        String sample = itemPreview.isEmpty() ? "(none)" : itemPreview.get(0);
        graphics.drawString(this.font, "Sample item: " + sample, 48, previewY + 40, 0xAAAAAA);
    }
}
