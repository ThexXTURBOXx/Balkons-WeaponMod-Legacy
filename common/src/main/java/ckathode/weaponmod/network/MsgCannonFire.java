package ckathode.weaponmod.network;

import ckathode.weaponmod.entity.EntityCannon;
import java.util.function.Supplier;
import me.shedaniel.architectury.networking.NetworkManager;
import me.shedaniel.architectury.utils.Env;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

public class MsgCannonFire implements WMMessage {

    private final int cannonEntityID;

    public MsgCannonFire(EntityCannon entity) {
        this(entity.getId());
    }

    public MsgCannonFire(int cannonEntityID) {
        this.cannonEntityID = cannonEntityID;
    }

    public static MsgCannonFire read(FriendlyByteBuf buf) {
        int cannonEntityID = buf.readInt();
        return new MsgCannonFire(cannonEntityID);
    }

    public static void write(MsgCannonFire msg, FriendlyByteBuf buf) {
        buf.writeInt(msg.cannonEntityID);
    }

    public static void handle(MsgCannonFire msg, Supplier<NetworkManager.PacketContext> ctx) {
        if (ctx.get().getEnvironment() != Env.SERVER) return;

        ctx.get().queue(() -> {
            Player player = ctx.get().getPlayer();
            if (player == null) return;

            Entity entity = player.level.getEntity(msg.cannonEntityID);
            if (entity instanceof EntityCannon) {
                ((EntityCannon) entity).fireCannon();
            }
        });
    }

}
