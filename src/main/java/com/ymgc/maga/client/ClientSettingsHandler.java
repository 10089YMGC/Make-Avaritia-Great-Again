package com.ymgc.maga.client;

import com.ymgc.maga.config.SettingsManager;
import com.ymgc.maga.network.MagaNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class ClientSettingsHandler implements IMessageHandler<MagaNetwork.MessageSettingsS2C, IMessage> {

    @Override
    public IMessage onMessage(MagaNetwork.MessageSettingsS2C message, MessageContext ctx) {
        Minecraft minecraft = Minecraft.getMinecraft();
        minecraft.addScheduledTask(() -> {
            EntityPlayer player = minecraft.player;
            if (player == null) {
                return;
            }
            SettingsManager.applyClient(player, message.getSettings());
            if (minecraft.currentScreen instanceof GuiGearConfig) {
                ((GuiGearConfig) minecraft.currentScreen).refresh();
            }
        });
        return null;
    }
}
