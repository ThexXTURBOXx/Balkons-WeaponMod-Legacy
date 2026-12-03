package ckathode.weaponmod.network;

import ckathode.weaponmod.AdvancedExplosion;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import me.shedaniel.architectury.networking.NetworkManager;
import me.shedaniel.architectury.utils.Env;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;

public class MsgExplosion implements WMMessage {

    private final double x;
    private final double y;
    private final double z;
    private final float size;
    private final List<BlockPos> blocks;
    private final boolean smallParticles;
    private final boolean bigParticles;

    public MsgExplosion(AdvancedExplosion explosion, boolean smallparts, boolean bigparts) {
        this(explosion.explosionX, explosion.explosionY, explosion.explosionZ, explosion.explosionSize,
                explosion.getToBlow(), smallparts, bigparts);
    }

    public MsgExplosion(double x, double y, double z, float size, List<BlockPos> blocks,
                        boolean smallParticles, boolean bigParticles) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.size = size;
        this.blocks = blocks;
        this.smallParticles = smallParticles;
        this.bigParticles = bigParticles;
    }

    public static MsgExplosion read(FriendlyByteBuf buf) {
        double x = buf.readDouble();
        double y = buf.readDouble();
        double z = buf.readDouble();
        float size = buf.readFloat();
        boolean smallParticles = buf.readBoolean();
        boolean bigParticles = buf.readBoolean();
        int sz = buf.readVarInt();
        List<BlockPos> blocks = new ArrayList<>(sz);
        for (int i = 0; i < size; ++i) {
            int ix = buf.readByte() + (int) x;
            int iy = buf.readByte() + (int) y;
            int iz = buf.readByte() + (int) z;
            blocks.add(new BlockPos(ix, iy, iz));
        }
        return new MsgExplosion(x, y, z, size, blocks, smallParticles, bigParticles);
    }

    public static void write(MsgExplosion msg, FriendlyByteBuf buf) {
        buf.writeDouble(msg.x);
        buf.writeDouble(msg.y);
        buf.writeDouble(msg.z);
        buf.writeFloat(msg.size);
        buf.writeBoolean(msg.smallParticles);
        buf.writeBoolean(msg.bigParticles);
        buf.writeVarInt(msg.blocks.size());
        for (BlockPos pos : msg.blocks) {
            int dx = pos.getX() - (int) msg.x;
            int dy = pos.getY() - (int) msg.y;
            int dz = pos.getZ() - (int) msg.z;
            buf.writeByte(dx);
            buf.writeByte(dy);
            buf.writeByte(dz);
        }
    }

    public static void handle(MsgExplosion msg, Supplier<NetworkManager.PacketContext> ctx) {
        if (ctx.get().getEnvironment() != Env.CLIENT) return;

        ctx.get().queue(() -> {
            Level level = ctx.get().getPlayer().level;
            AdvancedExplosion expl = new AdvancedExplosion(level, null, msg.x, msg.y, msg.z, msg.size,
                    false, Explosion.BlockInteraction.DESTROY);
            expl.setAffectedBlockPositions(msg.blocks);
            expl.doParticleExplosion(msg.smallParticles, msg.bigParticles);
        });
    }

}
