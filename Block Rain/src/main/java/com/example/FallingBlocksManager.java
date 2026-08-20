package com.example;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

public class FallingBlocksManager {
    public enum WhitelistCategory {
        BLOCKS,
        ITEMS,
        ENTITIES
    }

    private static final FallingBlocksManager INSTANCE = new FallingBlocksManager();
    private boolean isActive = false;
    private float speed = 0.05f;
    private long lastSpawnTime = 0;
    private final long SPAWN_INTERVAL = 200;
    private final Random random = new Random();
    private static final int RENDER_DISTANCE = 128;
    private float spawnChance = 1.0f;
    private boolean useUniform = true;
    private boolean blocksFallAsFalling = true;

    private final Set<String> allowedBlocks = new LinkedHashSet<>();
    private final Set<String> allowedItems = new LinkedHashSet<>();
    private final Set<String> allowedEntities = new LinkedHashSet<>();

    private FallingBlocksManager() {
        resetWhitelists();
    }

    public static FallingBlocksManager getInstance() {
        return INSTANCE;
    }

    public void setActive(boolean active) {
        this.isActive = active;
    }

    public boolean isActive() {
        return isActive;
    }

    public void setSpeed(float speed) {
        this.speed = Math.max(0.01f, Math.min(speed, 1.0f));
    }

    public void setSpawnChance(float chance) {
        this.spawnChance = Math.max(0f, Math.min(chance, 1f));
    }

    public float getSpawnChance() {
        return spawnChance;
    }

    public void setUseUniform(boolean useUniform) {
        this.useUniform = useUniform;
    }

    public boolean isUseUniform() {
        return useUniform;
    }

    public void setBlocksFallAsFalling(boolean blocksFallAsFalling) {
        this.blocksFallAsFalling = blocksFallAsFalling;
    }

    public boolean isBlocksFallAsFalling() {
        return blocksFallAsFalling;
    }

    public float getSpeed() {
        return speed;
    }

    public void resetWhitelists() {
        allowedBlocks.clear();
        for (Block block : BuiltInRegistries.BLOCK) {
            allowedBlocks.add(BuiltInRegistries.BLOCK.getKey(block).toString());
        }

        allowedItems.clear();
        for (Item item : BuiltInRegistries.ITEM) {
            allowedItems.add(BuiltInRegistries.ITEM.getKey(item).toString());
        }

        allowedEntities.clear();
        for (EntityType<?> entityType : BuiltInRegistries.ENTITY_TYPE) {
            allowedEntities.add(BuiltInRegistries.ENTITY_TYPE.getKey(entityType).toString());
        }
    }

    public boolean isBlockAllowed(Block block) {
        if (block == null) {
            return false;
        }
        return isAllowed(allowedBlocks, BuiltInRegistries.BLOCK.getKey(block));
    }

    public boolean isItemAllowed(Item item) {
        if (item == null) {
            return false;
        }
        return isAllowed(allowedItems, BuiltInRegistries.ITEM.getKey(item));
    }

    public boolean isEntityAllowed(EntityType<?> entityType) {
        if (entityType == null) {
            return false;
        }
        return isAllowed(allowedEntities, BuiltInRegistries.ENTITY_TYPE.getKey(entityType));
    }

    public void addBlockToWhitelist(String id) {
        addToWhitelist(allowedBlocks, id);
    }

    public void addItemToWhitelist(String id) {
        addToWhitelist(allowedItems, id);
    }

    public void addEntityToWhitelist(String id) {
        addToWhitelist(allowedEntities, id);
    }

    public void removeBlockFromWhitelist(String id) {
        removeFromWhitelist(allowedBlocks, id);
    }

    public void removeItemFromWhitelist(String id) {
        removeFromWhitelist(allowedItems, id);
    }

    public void removeEntityFromWhitelist(String id) {
        removeFromWhitelist(allowedEntities, id);
    }

    public List<String> getWhitelistEntries(WhitelistCategory category) {
        Set<String> values = switch (category) {
            case BLOCKS -> allowedBlocks;
            case ITEMS -> allowedItems;
            case ENTITIES -> allowedEntities;
        };
        List<String> list = new ArrayList<>(values);
        Collections.sort(list);
        return list;
    }

    public int getWhitelistCount(WhitelistCategory category) {
        return getWhitelistEntries(category).size();
    }

    public void tick(ServerLevel level) {
        if (!isActive) return;

        long currentTime = System.currentTimeMillis();
        if (currentTime - lastSpawnTime < SPAWN_INTERVAL) {
            return;
        }
        lastSpawnTime = currentTime;

        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (player.level() != level) continue;
            spawnRandomBlocksAroundPlayer(level, player);
        }
    }

    private void spawnRandomBlocksAroundPlayer(ServerLevel level, ServerPlayer player) {
        double playerX = player.getX();
        double playerY = player.getY();
        double playerZ = player.getZ();

        for (int i = 0; i < (1 + (int) (speed * 5)); i++) {
            if (random.nextFloat() > spawnChance) continue;

            if (!useUniform) {
                if (random.nextBoolean()) {
                    spawnFallingBlock(level, playerX, playerY, playerZ);
                } else {
                    spawnFallingMob(level, playerX, playerY, playerZ);
                }
            } else {
                int category = random.nextInt(3);
                if (category == 0) {
                    spawnFallingBlock(level, playerX, playerY, playerZ);
                } else if (category == 1) {
                    spawnFallingItem(level, playerX, playerY, playerZ);
                } else {
                    spawnFallingMob(level, playerX, playerY, playerZ);
                }
            }
        }
    }

    private void spawnFallingBlock(ServerLevel level, double centerX, double centerY, double centerZ) {
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = random.nextDouble() * RENDER_DISTANCE;

        double x = centerX + Math.cos(angle) * distance;
        double z = centerZ + Math.sin(angle) * distance;
        double y = centerY + 80 + random.nextDouble() * 60;

        Block block = pickRandomAllowedBlock();
        if (block == null) return;

        BlockState state = block.defaultBlockState();
        if (blocksFallAsFalling) {
            BlockPos pos = new BlockPos((int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
            FallingBlockEntity falling = FallingBlockEntity.fall(level, pos, state);
            if (falling != null) {
                double velX = (random.nextDouble() - 0.5) * 0.5;
                double velY = -Math.max(0.2, speed * 0.4);
                double velZ = (random.nextDouble() - 0.5) * 0.5;
                falling.setDeltaMovement(velX, velY, velZ);
            }
        } else {
            ItemStack itemStack = new ItemStack(block.asItem(), 1);
            ItemEntity itemEntity = new ItemEntity(level, x, y, z, itemStack);
            double velX = (random.nextDouble() - 0.5) * 0.5;
            double velY = -Math.max(0.2, speed * 0.4);
            double velZ = (random.nextDouble() - 0.5) * 0.5;
            itemEntity.setDeltaMovement(velX, velY, velZ);
            level.addFreshEntity(itemEntity);
        }
    }

    private void spawnFallingItem(ServerLevel level, double centerX, double centerY, double centerZ) {
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = random.nextDouble() * RENDER_DISTANCE;
        double x = centerX + Math.cos(angle) * distance;
        double z = centerZ + Math.sin(angle) * distance;
        double y = centerY + 80 + random.nextDouble() * 60;

        Item item = pickRandomAllowedItem();
        if (item == null) return;

        ItemStack stack = new ItemStack(item, 1);
        ItemEntity itemEntity = new ItemEntity(level, x, y, z, stack);
        double velX = (random.nextDouble() - 0.5) * 0.5;
        double velY = -Math.max(0.2, speed * 0.4);
        double velZ = (random.nextDouble() - 0.5) * 0.5;
        itemEntity.setDeltaMovement(velX, velY, velZ);
        level.addFreshEntity(itemEntity);
    }

    private void spawnFallingMob(ServerLevel level, double centerX, double centerY, double centerZ) {
        double angle = random.nextDouble() * Math.PI * 2;
        double distance = random.nextDouble() * RENDER_DISTANCE;

        double x = centerX + Math.cos(angle) * distance;
        double z = centerZ + Math.sin(angle) * distance;
        double y = centerY + 80 + random.nextDouble() * 60;

        EntityType<?> chosen = pickRandomAllowedEntity();
        if (chosen == null) return;

        Entity entity = chosen.create(level);
        if (!(entity instanceof LivingEntity mob)) return;

        mob.setPos(x, y, z);
        mob.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, Integer.MAX_VALUE, 0, false, false));

        double velX = (random.nextDouble() - 0.5) * 0.5;
        double velY = -Math.max(0.2, speed * 0.3);
        double velZ = (random.nextDouble() - 0.5) * 0.5;
        mob.setDeltaMovement(velX, velY, velZ);

        level.addFreshEntity(mob);
    }

    private Block pickRandomAllowedBlock() {
        List<Block> blocks = BuiltInRegistries.BLOCK.stream()
            .filter(this::isBlockAllowed)
            .collect(Collectors.toList());
        if (blocks.isEmpty()) {
            return null;
        }
        return blocks.get(random.nextInt(blocks.size()));
    }

    private Item pickRandomAllowedItem() {
        List<Item> items = BuiltInRegistries.ITEM.stream()
            .filter(this::isItemAllowed)
            .collect(Collectors.toList());
        if (items.isEmpty()) {
            return null;
        }
        return items.get(random.nextInt(items.size()));
    }

    private EntityType<?> pickRandomAllowedEntity() {
        List<EntityType<?>> entities = BuiltInRegistries.ENTITY_TYPE.stream()
            .filter(this::isEntityAllowed)
            .collect(Collectors.toList());
        if (entities.isEmpty()) {
            return null;
        }
        return entities.get(random.nextInt(entities.size()));
    }

    private boolean isAllowed(Set<String> whitelist, Object key) {
        if (key == null) {
            return false;
        }
        String value = key.toString();
        return whitelist.contains(value);
    }

    private void addToWhitelist(Set<String> whitelist, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        String normalized = normalizeId(value);
        if (normalized != null) {
            whitelist.add(normalized);
        }
    }

    private void removeFromWhitelist(Set<String> whitelist, String value) {
        if (value == null || value.isBlank()) {
            return;
        }
        String normalized = normalizeId(value);
        if (normalized != null) {
            whitelist.remove(normalized);
        }
    }

    private String normalizeId(String rawValue) {
        String trimmed = rawValue.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (lower.contains(":")) {
            return lower;
        }
        return "minecraft:" + lower;
    }
}
