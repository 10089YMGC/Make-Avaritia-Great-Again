package com.ymgc.maga.config;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class SettingsManager {

    private static final String TAG = "maga.settings";
    private static final Map<UUID, GearSettings> SERVER = new HashMap<>();
    private static final Map<UUID, GearSettings> CLIENT = new HashMap<>();

    private SettingsManager() {
    }

    public static GearSettings get(EntityPlayer player) {
        if (player == null) {
            return new GearSettings();
        }
        boolean client = player.world != null && player.world.isRemote;
        Map<UUID, GearSettings> map = client ? CLIENT : SERVER;
        UUID id = player.getUniqueID();
        GearSettings settings = map.get(id);
        if (settings == null) {
            settings = new GearSettings();
            if (!client) {
                load(player, settings);
            }
            map.put(id, settings);
        }
        return settings;
    }

    public static void applyClient(EntityPlayer player, GearSettings incoming) {
        if (player == null || incoming == null) {
            return;
        }
        GearSettings local = get(player);
        local.copyFrom(incoming);
        local.clamp();
    }

    public static void set(EntityPlayer player, GearSettings settings) {
        if (player == null || settings == null || player.world == null || player.world.isRemote) {
            return;
        }
        GearSettings local = get(player);
        local.copyFrom(settings);
        local.clamp();
        save(player, local);
    }

    public static void save(EntityPlayer player, GearSettings settings) {
        if (player == null || settings == null) {
            return;
        }
        NBTTagCompound tag = new NBTTagCompound();
        settings.write(tag);
        player.getEntityData().setTag(TAG, tag);
    }

    private static void load(EntityPlayer player, GearSettings settings) {
        try {
            NBTTagCompound data = player.getEntityData();
            if (data.hasKey(TAG)) {
                settings.read(data.getCompoundTag(TAG));
            }
        } catch (Throwable ignored) {
        }
        settings.clamp();
    }

    public static void forget(EntityPlayer player) {
        if (player == null) {
            return;
        }
        UUID id = player.getUniqueID();
        GearSettings settings = SERVER.get(id);
        if (settings != null) {
            save(player, settings);
        }
        SERVER.remove(id);
    }

    public static void copyForRespawn(EntityPlayer oldPlayer, EntityPlayer newPlayer) {
        if (oldPlayer == null || newPlayer == null) {
            return;
        }
        GearSettings settings = get(oldPlayer);
        SERVER.put(newPlayer.getUniqueID(), settings);
        save(newPlayer, settings);
    }
}
