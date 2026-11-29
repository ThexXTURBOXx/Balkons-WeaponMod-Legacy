package ckathode.weaponmod.network;

import ckathode.weaponmod.entity.EntityCannon;
import io.netty.buffer.ByteBuf;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.network.NetworkEvent;

public class MsgCannonFire implements WMMessage<MsgCannonFire> {
    private int cannonEntityID;

    public MsgCannonFire() {
        // Needed for WMMessagePipeline instantiation
    }

    public MsgCannonFire(EntityCannon entity) {
        cannonEntityID = entity.getEntityId();
    }

    @Override
    public void decode(ByteBuf buf) {
        cannonEntityID = buf.readInt();
    }

    @Override
    public void encode(ByteBuf buf) {
        buf.writeInt(cannonEntityID);
    }

    @Override
    public boolean shouldHandle(LogicalSide effectiveSide) {
        return effectiveSide == LogicalSide.SERVER;
    }

    @Override
    public void handleClientSide(MsgCannonFire msg, Supplier<NetworkEvent.Context> ctx) {
    }

    @Override
    public void handleServerSide(MsgCannonFire msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            Entity sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.world.getEntityByID(cannonEntityID);
            if (entity instanceof EntityCannon) {
                ((EntityCannon) entity).fireCannon();
            }
        });
    }

}
