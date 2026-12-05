package com.ymgc.maga.client;

import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.gear.InfinityBow;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientAimBox {

    private static final int WHITE = 0xFFFFFFFF;
    private static final int SHADOW = 0xB0000000;
    private static final int GHOST = 0x38FFFFFF;

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.CROSSHAIRS) {
            return;
        }
        Minecraft minecraft = Minecraft.getMinecraft();
        EntityPlayerSP player = minecraft.player;
        if (player == null || minecraft.currentScreen != null) {
            return;
        }
        if (!InfinityBow.isHeld(player)) {
            return;
        }
        GearSettings settings = SettingsManager.get(player);
        if (settings.bowAimBox <= 0) {
            return;
        }

        ScaledResolution resolution = event.getResolution();
        int width = resolution.getScaledWidth();
        int height = resolution.getScaledHeight();
        int size = Math.max(8, height * settings.bowAimBox / 100);
        int half = size / 2;
        int left = width / 2 - half;
        int top = height / 2 - half;
        int right = left + size;
        int bottom = top + size;
        int len = Math.max(4, size / 4);

        Gui.drawRect(left, top, right, top + 1, GHOST);
        Gui.drawRect(left, bottom - 1, right, bottom, GHOST);
        Gui.drawRect(left, top, left + 1, bottom, GHOST);
        Gui.drawRect(right - 1, top, right, bottom, GHOST);

        drawCorners(left, top, right, bottom, len, 1, SHADOW);
        drawCorners(left, top, right, bottom, len, 0, WHITE);

        int midX = left + half;
        int midY = top + half;
        Gui.drawRect(midX, top, midX + 1, top + 4, WHITE);
        Gui.drawRect(midX, bottom - 4, midX + 1, bottom, WHITE);
        Gui.drawRect(left, midY, left + 4, midY + 1, WHITE);
        Gui.drawRect(right - 4, midY, right, midY + 1, WHITE);
    }

    private static void drawCorners(int left, int top, int right, int bottom, int len, int offset, int color) {
        Gui.drawRect(left + offset, top + offset, left + len + offset, top + 1 + offset, color);
        Gui.drawRect(left + offset, top + offset, left + 1 + offset, top + len + offset, color);
        Gui.drawRect(right - len + offset, top + offset, right + offset, top + 1 + offset, color);
        Gui.drawRect(right - 1 + offset, top + offset, right + offset, top + len + offset, color);
        Gui.drawRect(left + offset, bottom - 1 + offset, left + len + offset, bottom + offset, color);
        Gui.drawRect(left + offset, bottom - len + offset, left + 1 + offset, bottom + offset, color);
        Gui.drawRect(right - len + offset, bottom - 1 + offset, right + offset, bottom + offset, color);
        Gui.drawRect(right - 1 + offset, bottom - len + offset, right + offset, bottom + offset, color);
    }
}
