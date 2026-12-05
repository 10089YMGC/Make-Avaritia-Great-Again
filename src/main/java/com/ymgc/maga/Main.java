package com.ymgc.maga;

import com.ymgc.maga.event.ArmorEvents;
import com.ymgc.maga.event.BowEvents;
import com.ymgc.maga.event.GearEvents;
import com.ymgc.maga.event.HoeEvents;
import com.ymgc.maga.event.PickaxeEvents;
import com.ymgc.maga.event.SwordEvents;
import com.ymgc.maga.entity.EntityMagaArrow;
import com.ymgc.maga.kill.DeathHelper;
import com.ymgc.maga.network.MagaNetwork;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod(modid = Tags.MOD_ID, name = Tags.MOD_NAME, version = Tags.VERSION, dependencies = "required-after:avaritia")
public class Main {

    public static final Logger LOGGER = LogManager.getLogger(Tags.MOD_NAME);

    public static Main instance;

    public Main() {
        instance = this;
    }

    private static boolean clientSide() {
        return FMLCommonHandler.instance().getSide().isClient();
    }

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        instance = this;
        MagaConfig.load(event.getSuggestedConfigurationFile());
        DeathHelper.report();
        MagaNetwork.init();
        EntityRegistry.registerModEntity(new ResourceLocation(Tags.MOD_ID, "maga_arrow"),
                EntityMagaArrow.class, "maga_arrow", 0, this, 64, 1, true);
        if (clientSide()) {
            com.ymgc.maga.client.ClientKeybinds.register();
            com.ymgc.maga.client.ClientRenderers.register();
        }
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new SwordEvents());
        MinecraftForge.EVENT_BUS.register(new ArmorEvents());
        MinecraftForge.EVENT_BUS.register(new BowEvents());
        MinecraftForge.EVENT_BUS.register(new PickaxeEvents());
        MinecraftForge.EVENT_BUS.register(new HoeEvents());
        MinecraftForge.EVENT_BUS.register(new GearEvents());
        if (clientSide()) {
            MinecraftForge.EVENT_BUS.register(new com.ymgc.maga.client.ClientGearEffects());
            MinecraftForge.EVENT_BUS.register(new com.ymgc.maga.client.ClientKeybinds());
            MinecraftForge.EVENT_BUS.register(new com.ymgc.maga.client.ClientTooltipEvents());
            MinecraftForge.EVENT_BUS.register(new com.ymgc.maga.client.ClientAimBox());
        }
    }
}
