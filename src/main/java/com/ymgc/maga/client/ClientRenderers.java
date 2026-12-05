package com.ymgc.maga.client;

import com.ymgc.maga.entity.EntityMagaArrow;
import morph.avaritia.client.render.entity.RenderHeavenArrow;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public final class ClientRenderers {

    private ClientRenderers() {
    }

    public static void register() {
        RenderingRegistry.registerEntityRenderingHandler(EntityMagaArrow.class,
                manager -> new RenderHeavenArrow(manager));
    }
}
