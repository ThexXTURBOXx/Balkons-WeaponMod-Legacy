package ckathode.weaponmod.network;

import ckathode.weaponmod.entity.EntityCannon;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.relauncher.Side;

public class MsgCannonFire extends WMMessage {

    private int cannonEntityID;

    public MsgCannonFire() {
        // Needed for WMMessagePipeline instantiation
    }

    public MsgCannonFire(EntityCannon entity) {
        cannonEntityID = entity.getEntityId();
    }

    @Override
    public void decodeInto(ChannelHandlerContext ctx, PacketBuffer buf) {
        cannonEntityID = buf.readInt();
    }

    @Override
    public void encodeInto(ChannelHandlerContext ctx, PacketBuffer buf) {
        buf.writeInt(cannonEntityID);
    }

    @Override
    public boolean shouldHandle(Side effectiveSide) {
        return effectiveSide.isServer();
    }

    @Override
    public void handleClientSide(EntityPlayer player) {
    }

    @Override
    public void handleServerSide(EntityPlayer player) {
        Entity entity = player.worldObj.getEntityByID(cannonEntityID);
        if (entity instanceof EntityCannon) {
            ((EntityCannon) entity).fireCannon();
        }
    }

}
