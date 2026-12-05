package com.ymgc.maga.network;

import com.ymgc.maga.Main;
import com.ymgc.maga.config.GearSettings;
import com.ymgc.maga.config.SettingsManager;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

public final class MagaNetwork {

    public static final SimpleNetworkWrapper CHANNEL = NetworkRegistry.INSTANCE.newSimpleChannel("maga");

    private MagaNetwork() {
    }

    public static void init() {
        CHANNEL.registerMessage(MessageSettingsC2S.Handler.class, MessageSettingsC2S.class, 0, Side.SERVER);
        CHANNEL.registerMessage(MessageTeleportC2S.Handler.class, MessageTeleportC2S.class, 1, Side.SERVER);
        if (FMLCommonHandler.instance().getSide().isClient()) {
            CHANNEL.registerMessage(com.ymgc.maga.client.ClientSettingsHandler.class, MessageSettingsS2C.class, 2, Side.CLIENT);
        } else {
            CHANNEL.registerMessage(MessageSettingsS2C.NoopHandler.class, MessageSettingsS2C.class, 2, Side.CLIENT);
        }
    }

    public static final class MessageSettingsC2S implements IMessage {
        private NBTTagCompound data = new NBTTagCompound();

        public MessageSettingsC2S() {
        }

        public MessageSettingsC2S(GearSettings settings) {
            settings.write(data);
        }

        public GearSettings getSettings() {
            GearSettings settings = new GearSettings();
            settings.read(data);
            settings.clamp();
            return settings;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            data = net.minecraftforge.fml.common.network.ByteBufUtils.readTag(buf);
        }

        @Override
        public void toBytes(ByteBuf buf) {
            net.minecraftforge.fml.common.network.ByteBufUtils.writeTag(buf, data);
        }

        public static final class Handler implements IMessageHandler<MessageSettingsC2S, IMessage> {
            @Override
            public IMessage onMessage(MessageSettingsC2S message, MessageContext ctx) {
                EntityPlayerMP player = ctx.getServerHandler().player;
                player.getServer().addScheduledTask(() -> {
                    GearSettings incoming = message.getSettings();
                    SettingsManager.set(player, incoming);
                    CHANNEL.sendTo(new MessageSettingsS2C(SettingsManager.get(player)), player);
                });
                return null;
            }
        }
    }

    public static final class MessageSettingsS2C implements IMessage {
        private NBTTagCompound data = new NBTTagCompound();

        public MessageSettingsS2C() {
        }

        public MessageSettingsS2C(GearSettings settings) {
            settings.write(data);
        }

        public GearSettings getSettings() {
            GearSettings settings = new GearSettings();
            settings.read(data);
            settings.clamp();
            return settings;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            data = net.minecraftforge.fml.common.network.ByteBufUtils.readTag(buf);
        }

        @Override
        public void toBytes(ByteBuf buf) {
            net.minecraftforge.fml.common.network.ByteBufUtils.writeTag(buf, data);
        }

        public static final class NoopHandler implements IMessageHandler<MessageSettingsS2C, IMessage> {
            @Override
            public IMessage onMessage(MessageSettingsS2C message, MessageContext ctx) {
                return null;
            }
        }
    }

    public static final class MessageTeleportC2S implements IMessage {
        private int dimension;
        private double x;
        private double y;
        private double z;

        public MessageTeleportC2S() {
        }

        public MessageTeleportC2S(int dimension, double x, double y, double z) {
            this.dimension = dimension;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        @Override
        public void fromBytes(ByteBuf buf) {
            dimension = buf.readInt();
            x = buf.readDouble();
            y = buf.readDouble();
            z = buf.readDouble();
        }

        @Override
        public void toBytes(ByteBuf buf) {
            buf.writeInt(dimension);
            buf.writeDouble(x);
            buf.writeDouble(y);
            buf.writeDouble(z);
        }

        public static final class Handler implements IMessageHandler<MessageTeleportC2S, IMessage> {
            @Override
            public IMessage onMessage(MessageTeleportC2S message, MessageContext ctx) {
                EntityPlayerMP player = ctx.getServerHandler().player;
                player.getServer().addScheduledTask(
                        () -> TeleportHelper.teleport(player, message.dimension, message.x, message.y, message.z));
                return null;
            }
        }
    }
}
