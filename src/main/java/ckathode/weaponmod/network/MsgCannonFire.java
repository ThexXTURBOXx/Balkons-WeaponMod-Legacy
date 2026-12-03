package ckathode.weaponmod.network;

import ckathode.weaponmod.entity.EntityCannon;
import java.util.function.Supplier;
import net.minecraft.entity.Entity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;

public class MsgCannonFire implements WMMessage {

    private final int cannonEntityID;

    public MsgCannonFire(EntityCannon entity) {
        this(entity.getEntityId());
    }

    public MsgCannonFire(int cannonEntityID) {
        this.cannonEntityID = cannonEntityID;
    }

    public static MsgCannonFire read(PacketBuffer buf) {
        int cannonEntityID = buf.readInt();
        return new MsgCannonFire(cannonEntityID);
    }

    public static void write(MsgCannonFire msg, PacketBuffer buf) {
        buf.writeInt(msg.cannonEntityID);
    }

    public static void handle(MsgCannonFire msg, Supplier<NetworkEvent.Context> ctx) {
        if (ctx.get().getDirection() != NetworkDirection.PLAY_TO_SERVER) return;

        ctx.get().enqueueWork(() -> {
            Entity sender = ctx.get().getSender();
            if (sender == null) return;

            Entity entity = sender.world.getEntityByID(msg.cannonEntityID);
            if (entity instanceof EntityCannon) {
                ((EntityCannon) entity).fireCannon();
            }
        });
        ctx.get().setPacketHandled(true);
    }

}
