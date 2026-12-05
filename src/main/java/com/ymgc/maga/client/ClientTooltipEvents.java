package com.ymgc.maga.client;

import com.ymgc.maga.sword.InfinitySword;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.List;

@SideOnly(Side.CLIENT)
public class ClientTooltipEvents {

    @SubscribeEvent
    public void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!InfinitySword.isSword(stack)) {
            return;
        }
        List<String> tooltip = event.getToolTip();
        tooltip.add(I18n.translateToLocal("tooltip.maga.infinity_sword.sweep"));
    }
}
