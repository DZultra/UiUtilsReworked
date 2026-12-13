package net.dzultra.ui_utils_reworked.util;

import net.dzultra.ui_utils_reworked.config.ModConfig;
import net.dzultra.ui_utils_reworked.keybinds.ModKeybinds;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractChestBoat;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.EnderChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Consumer;

// While the "Reach Containers" key is held: containers nearby are outlined through walls, and a right click opens the one
// in the line of sight within normal reach, whatever is in front of it. The server checks the distance, but not for walls.
// Covers container blocks and the entities with a chest or hopper (chest boats, minecarts). Game thread only.
public class ContainerReach {
    private static final double HIGHLIGHT_RANGE = 16;
    private static final GizmoStyle TARGETED = style(0xFFFFFF);
    private static final GizmoStyle IN_REACH = style(0x55FF55);
    private static final GizmoStyle OUT_OF_REACH = style(0xFFAA00);
    private static final GizmoStyle BLOCKED = style(0xFF3333);

    private ContainerReach() {
    }

    public static void register() {
        ClientTickEvents.END_CLIENT_TICK.register(ContainerReach::highlight);
    }

    public static boolean isActive() {
        return ModConfig.get().enabled && ModKeybinds.reachContainersKeybind.isDown();
    }

    // the container a right click should open instead of what the crosshair is on, or null to leave the click alone
    public static @Nullable HitResult target(Minecraft mc) {
        LocalPlayer player = mc.player;
        // from another camera (spectating an entity) the line of sight is not the player's
        if (!isActive() || player == null || mc.level == null || mc.getCameraEntity() != player) {
            return null;
        }
        HitResult target = nearestInSight(mc.level, player);
        // sneaking with an item skips a container block and uses the item on it, which would place blocks behind the wall
        boolean usesItem = player.isSecondaryUseActive() && !(player.getMainHandItem().isEmpty() && player.getOffhandItem().isEmpty());
        return target instanceof BlockHitResult && usesItem ? null : target;
    }

    // runs vanilla's right click on a container from target(...)
    public static void use(LocalPlayer player, HitResult target, Runnable vanillaUse) {
        Input input = player.input.keyPresses;
        boolean boat = target instanceof EntityHitResult hit && hit.getEntity() instanceof AbstractChestBoat;
        if (!boat || input.shift()) {
            vanillaUse.run();
            return;
        }
        // a chest boat only opens for a sneaking player, anyone else gets in
        player.input.keyPresses = new Input(input.forward(), input.backward(), input.left(), input.right(), input.jump(), true, input.sprint());
        try {
            vanillaUse.run();
        } finally {
            player.input.keyPresses = input;
        }
        // the server takes the sneaking over from the click and would keep it until the next key change
        player.connection.send(new ServerboundPlayerInputPacket(input));
    }

    // containers that can't be opened are left out, so they don't take the click from one behind them
    private static @Nullable HitResult nearestInSight(ClientLevel level, LocalPlayer player) {
        Vec3 from = player.getEyePosition();
        Vec3 view = player.getViewVector(1);
        double blockReach = player.blockInteractionRange();
        double entityReach = player.entityInteractionRange();
        HitResult[] nearest = new HitResult[1];

        // one block more, since the range is measured to the center of the container
        Vec3 blockEnd = from.add(view.scale(blockReach));
        forEachContainer(level, from, blockReach + 1, container -> {
            BlockHitResult hit = shape(container).clip(from, blockEnd, container.getBlockPos());
            if (hit != null && isNearer(hit, nearest[0], from) && !isBlocked(level, container)) {
                nearest[0] = hit;
            }
        });

        Vec3 entityEnd = from.add(view.scale(entityReach));
        for (Entity entity : containerEntities(level, player, entityReach)) {
            AABB box = entity.getBoundingBox().inflate(entity.getPickRadius());
            Vec3 location = box.contains(from) ? from : box.clip(from, entityEnd).orElse(null);
            if (location != null) {
                EntityHitResult hit = new EntityHitResult(entity, location);
                if (isNearer(hit, nearest[0], from)) {
                    nearest[0] = hit;
                }
            }
        }
        return nearest[0];
    }

    private static boolean isNearer(HitResult hit, @Nullable HitResult other, Vec3 from) {
        return other == null || hit.getLocation().distanceToSqr(from) < other.getLocation().distanceToSqr(from);
    }

    private static void highlight(Minecraft mc) {
        ClientLevel level = mc.level;
        LocalPlayer player = mc.player;
        // with the game frozen (/tick freeze) vanilla keeps the last gizmos and would only pile up new ones
        if (!isActive() || level == null || player == null || !level.tickRateManager().runsNormally()) {
            return;
        }
        HitResult target = target(mc);
        forEachContainer(level, player.getEyePosition(), HIGHLIGHT_RANGE, container -> {
            BlockPos pos = container.getBlockPos();
            VoxelShape shape = shape(container);
            if (shape.isEmpty()) {
                return;
            }
            boolean targeted = target instanceof BlockHitResult hit && hit.getBlockPos().equals(pos);
            GizmoStyle style = isBlocked(level, container) ? BLOCKED : style(targeted, player.isWithinBlockInteractionRange(pos, 0));
            Gizmos.cuboid(shape.bounds().move(pos), style).setAlwaysOnTop();
        });
        for (Entity entity : containerEntities(level, player, HIGHLIGHT_RANGE)) {
            boolean targeted = target instanceof EntityHitResult hit && hit.getEntity() == entity;
            GizmoStyle style = style(targeted, player.isWithinEntityInteractionRange(entity, 0));
            Gizmos.cuboid(entity.getBoundingBox(), style).setAlwaysOnTop();
        }
    }

    private static GizmoStyle style(boolean targeted, boolean inReach) {
        if (targeted) {
            return TARGETED;
        }
        return inReach ? IN_REACH : OUT_OF_REACH;
    }

    // The same checks the server does before opening. Containers locked with a key item can't be recognized, the server
    // doesn't tell the client about locks.
    private static boolean isBlocked(ClientLevel level, BlockEntity container) {
        BlockPos pos = container.getBlockPos();
        BlockState state = container.getBlockState();
        if (state.getBlock() instanceof ChestBlock chest) {
            // a solid block above or a sitting cat, on either half of a double chest
            return ChestBlock.getContainer(chest, state, level, pos, false) == null;
        }
        if (container instanceof EnderChestBlockEntity) {
            BlockPos above = pos.above();
            return level.getBlockState(above).isRedstoneConductor(level, above);
        }
        // no room for the lid
        return container instanceof ShulkerBoxBlockEntity shulkerBox && !ShulkerBoxBlock.canOpen(state, level, pos, shulkerBox);
    }

    // chest boats and minecarts with a chest or hopper, except the one the player sits in
    private static List<Entity> containerEntities(ClientLevel level, LocalPlayer player, double range) {
        AABB area = AABB.ofSize(player.getEyePosition(), range * 2, range * 2, range * 2);
        return level.getEntities(player, area, entity -> entity instanceof ContainerEntity && entity != player.getVehicle());
    }

    private static void forEachContainer(ClientLevel level, Vec3 center, double range, Consumer<BlockEntity> action) {
        int maxX = SectionPos.blockToSectionCoord(center.x + range);
        int maxZ = SectionPos.blockToSectionCoord(center.z + range);
        for (int x = SectionPos.blockToSectionCoord(center.x - range); x <= maxX; x++) {
            for (int z = SectionPos.blockToSectionCoord(center.z - range); z <= maxZ; z++) {
                LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
                if (chunk == null) {
                    continue;
                }
                for (BlockEntity blockEntity : chunk.getBlockEntities().values()) {
                    if (isContainer(blockEntity) && blockEntity.getBlockPos().closerToCenterThan(center, range)) {
                        action.accept(blockEntity);
                    }
                }
            }
        }
    }

    // chests, barrels, shulker boxes, hoppers, furnaces, dispensers, droppers, crafters and brewing stands share a base
    // class. Container itself would also match blocks without a gui, such as jukeboxes and decorated pots.
    private static boolean isContainer(BlockEntity blockEntity) {
        return blockEntity instanceof BaseContainerBlockEntity || blockEntity instanceof EnderChestBlockEntity;
    }

    private static VoxelShape shape(BlockEntity blockEntity) {
        return blockEntity.getBlockState().getShape(blockEntity.getLevel(), blockEntity.getBlockPos());
    }

    private static GizmoStyle style(int rgb) {
        return GizmoStyle.strokeAndFill(0xFF000000 | rgb, 2.5F, 0x30000000 | rgb);
    }
}
