package com.ymgc.maga.network;

import com.ymgc.maga.Main;
import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.gear.InfinityArmor;
import morph.avaritia.init.ModItems;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketPlayerAbilities;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.ITeleporter;

public final class TeleportHelper {

    private static final int MAX_DISTANCE = 4096;

    private TeleportHelper() {
    }

    public static boolean canTeleport(EntityPlayerMP player) {
        if (player == null || player.capabilities.isCreativeMode) {
            return true;
        }
        return player.getItemStackFromSlot(net.minecraft.inventory.EntityEquipmentSlot.HEAD).getItem()
                == ModItems.infinity_helmet;
    }

    public static boolean teleport(EntityPlayerMP player, int dimension, double x, double y, double z) {
        if (player == null) {
            return false;
        }
        if (!canTeleport(player)) {
            return false;
        }
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            return false;
        }
        x = clampCoord(x);
        z = clampCoord(z);
        y = Math.max(-256.0D, Math.min(4096.0D, y));

        MinecraftServer server = player.getServer();
        if (server == null) {
            return false;
        }

        try {
            if (player.dimension != dimension) {
                WorldServer target = server.getWorld(dimension);
                if (target == null) {
                    return false;
                }
                final double fx = x;
                final double fy = y;
                final double fz = z;
                player.changeDimension(dimension, new ITeleporter() {
                    @Override
                    public void placeEntity(World world, Entity entity, float yaw) {
                        entity.setLocationAndAngles(fx, fy, fz, entity.rotationYaw, entity.rotationPitch);
                    }
                });
                if (player.world.provider.getDimension() != dimension) {
                    return false;
                }
            }
            player.setPositionAndUpdate(x, y, z);
            player.connection.sendPacket(new SPacketPlayerAbilities(player.capabilities));
            player.fallDistance = 0.0F;
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    public static boolean teleportToLook(EntityPlayerMP player) {
        if (player == null) {
            return false;
        }
        BlockPos.MutableBlockPos cursor = new BlockPos.MutableBlockPos();
        double eyeX = player.posX;
        double eyeY = player.posY + (double) player.getEyeHeight();
        double eyeZ = player.posZ;
        double dirX = -Math.sin(Math.toRadians(player.rotationYaw)) * Math.cos(Math.toRadians(player.rotationPitch));
        double dirY = -Math.sin(Math.toRadians(player.rotationPitch));
        double dirZ = Math.cos(Math.toRadians(player.rotationYaw)) * Math.cos(Math.toRadians(player.rotationPitch));

        for (double distance = 1.0D; distance <= 128.0D; distance += 0.5D) {
            int bx = (int) Math.floor(eyeX + dirX * distance);
            int by = (int) Math.floor(eyeY + dirY * distance);
            int bz = (int) Math.floor(eyeZ + dirZ * distance);
            cursor.setPos(bx, by, bz);
            if (!player.world.isAirBlock(cursor)) {
                return teleport(player, player.dimension, bx + 0.5D, by + 1.0D, bz + 0.5D);
            }
        }
        return false;
    }

    private static double clampCoord(double value) {
        return Math.max(-MAX_DISTANCE * 8.0D, Math.min(MAX_DISTANCE * 8.0D, value));
    }

    public static boolean isWearingHelmet(EntityPlayerMP player) {
        return player != null && player.getItemStackFromSlot(
                net.minecraft.inventory.EntityEquipmentSlot.HEAD).getItem() == ModItems.infinity_helmet;
    }

    @SuppressWarnings("unused")
    private static boolean isFull(EntityPlayerMP player) {
        return InfinityArmor.isWearingFullSet(player) && SettingsManager.get(player) != null;
    }
}
