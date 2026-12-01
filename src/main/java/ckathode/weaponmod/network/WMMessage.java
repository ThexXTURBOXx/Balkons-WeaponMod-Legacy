package ckathode.weaponmod.network;

import cpw.mods.fml.relauncher.Side;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;

public abstract class WMMessage {
    public abstract void encodeInto(ChannelHandlerContext ctx, PacketBuffer buffer);

    public abstract void decodeInto(ChannelHandlerContext ctx, PacketBuffer buffer);

    public boolean shouldHandle(Side effectiveSide) {
        return true;
    }

    public abstract void handleClientSide(EntityPlayer player);

    public abstract void handleServerSide(EntityPlayer player);
}
