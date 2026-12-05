package com.ymgc.maga.client;

import com.ymgc.maga.network.MagaNetwork;
import morph.avaritia.init.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ClientTeleport {

    private static final double RANGE = 160.0D;

    private ClientTeleport() {
    }

    public static boolean tryTeleportToLook() {
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayerSP player = minecraft.player;
        if (player == null) {
            return false;
        }
        boolean helmet = player.getItemStackFromSlot(EntityEquipmentSlot.HEAD).getItem() == ModItems.infinity_helmet;
        if (!helmet && !player.capabilities.isCreativeMode) {
            player.sendStatusMessage(new TextComponentTranslation("gui.maga.need_helmet"), true);
            return false;
        }
        RayTraceResult hit = player.rayTrace(RANGE, 1.0F);
        if (hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK) {
            player.sendStatusMessage(new TextComponentTranslation("gui.maga.no_target"), true);
            return false;
        }
        BlockPos target = hit.getBlockPos().offset(hit.sideHit);
        MagaNetwork.CHANNEL.sendToServer(new MagaNetwork.MessageTeleportC2S(
                player.dimension,
                target.getX() + 0.5D,
                target.getY(),
                target.getZ() + 0.5D));
        return true;
    }
}
