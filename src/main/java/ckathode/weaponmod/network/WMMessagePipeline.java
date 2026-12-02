package ckathode.weaponmod.network;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WMUtil;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandler;
import io.netty.channel.ChannelHandlerContext;
import java.util.EnumMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.INetHandler;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.network.FMLEmbeddedChannel;
import net.minecraftforge.fml.common.network.FMLIndexedMessageToMessageCodec;
import net.minecraftforge.fml.common.network.FMLOutboundHandler;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.relauncher.Side;

@ChannelHandler.Sharable
public class WMMessagePipeline extends FMLIndexedMessageToMessageCodec<WMMessage> {

    private EnumMap<Side, FMLEmbeddedChannel> channels;

    @Override
    public void encodeInto(ChannelHandlerContext ctx, WMMessage msg, ByteBuf buf) {
        try {
            msg.encodeInto(ctx, new PacketBuffer(buf));
        } catch (Throwable t) {
            BalkonsWeaponMod.modLog.warn("Error encoding packet", t);
            throw t;
        }
    }

    @Override
    public void decodeInto(ChannelHandlerContext ctx, ByteBuf buf, WMMessage msg) {
        final Side effectiveSide = FMLCommonHandler.instance().getEffectiveSide();
        if (!msg.shouldHandle(effectiveSide)) return;
        try {
            msg.decodeInto(ctx, new PacketBuffer(buf));
        } catch (Throwable t) {
            BalkonsWeaponMod.modLog.warn("Error decoding packet", t);
            throw t;
        }
        switch (effectiveSide) {
        case CLIENT: {
            final EntityPlayer player = WMUtil.Client.getLocalPlayer();
            msg.handleClientSide(player);
            break;
        }
        case SERVER: {
            final INetHandler netHandler = ctx.channel().attr(NetworkRegistry.NET_HANDLER).get();
            if (netHandler instanceof NetHandlerPlayServer) {
                final EntityPlayer player = ((NetHandlerPlayServer) netHandler).playerEntity;
                msg.handleServerSide(player);
            }
            break;
        }
        }
    }

    public void initialize() {
        channels = NetworkRegistry.INSTANCE.newChannel("WeaponMod", this);
    }

    public void sendToAll(final WMMessage message) {
        channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALL);
        channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }

    public void sendTo(final WMMessage message, final EntityPlayerMP player) {
        channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.PLAYER);
        channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(player);
        channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }

    public void sendToAllAround(final WMMessage message, final NetworkRegistry.TargetPoint point) {
        channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.ALLAROUNDPOINT);
        channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(point);
        channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }

    public void sendToDimension(final WMMessage message, final int dimensionId) {
        channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.DIMENSION);
        channels.get(Side.SERVER).attr(FMLOutboundHandler.FML_MESSAGETARGETARGS).set(dimensionId);
        channels.get(Side.SERVER).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }

    public void sendToServer(final WMMessage message) {
        channels.get(Side.CLIENT).attr(FMLOutboundHandler.FML_MESSAGETARGET).set(FMLOutboundHandler.OutboundTarget.TOSERVER);
        channels.get(Side.CLIENT).writeAndFlush(message).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }

}
