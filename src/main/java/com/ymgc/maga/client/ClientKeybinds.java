package com.ymgc.maga.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;

@SideOnly(Side.CLIENT)
public class ClientKeybinds {

    public static final KeyBinding OPEN_CONFIG =
            new KeyBinding("key.maga.config", Keyboard.KEY_K, "key.categories.maga");
    public static final KeyBinding TELEPORT_LOOK =
            new KeyBinding("key.maga.teleport_look", Keyboard.KEY_G, "key.categories.maga");

    public static void register() {
        ClientRegistry.registerKeyBinding(OPEN_CONFIG);
        ClientRegistry.registerKeyBinding(TELEPORT_LOOK);
    }

    @SubscribeEvent
    public void onKeyInput(InputEvent.KeyInputEvent event) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.currentScreen != null || minecraft.player == null) {
            return;
        }
        if (OPEN_CONFIG.isPressed()) {
            minecraft.displayGuiScreen(new GuiGearConfig());
            return;
        }
        if (TELEPORT_LOOK.isPressed()) {
            ClientTeleport.tryTeleportToLook();
        }
    }
}
