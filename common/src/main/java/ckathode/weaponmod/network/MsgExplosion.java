package ckathode.weaponmod.network;

import ckathode.weaponmod.AdvancedExplosion;
import ckathode.weaponmod.BalkonsWeaponMod;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public record MsgExplosion(double x, double y, double z, float size, List<BlockPos> blocks,
                           boolean smallParticles, boolean bigParticles) implements CustomPacketPayload {

    public static final Type<MsgExplosion> EXPLOSION_PACKET_TYPE = new Type<>(BalkonsWeaponMod.id("explosion"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MsgExplosion> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeDouble(msg.x);
                buf.writeDouble(msg.y);
                buf.writeDouble(msg.z);
                buf.writeFloat(msg.size);
                buf.writeBoolean(msg.smallParticles);
                buf.writeBoolean(msg.bigParticles);
                buf.writeInt(msg.blocks.size());
                for (BlockPos pos : msg.blocks) {
                    int dx = pos.getX() - (int) msg.x;
                    int dy = pos.getY() - (int) msg.y;
                    int dz = pos.getZ() - (int) msg.z;
                    buf.writeByte(dx);
                    buf.writeByte(dy);
                    buf.writeByte(dz);
                }
            }, buf -> {
                double x = buf.readDouble();
                double y = buf.readDouble();
                double z = buf.readDouble();
                float size = buf.readFloat();
                boolean smallParticles = buf.readBoolean();
                boolean bigParticles = buf.readBoolean();
                int len = buf.readInt();
                List<BlockPos> blocks = new ArrayList<>(len);
                for (int i = 0; i < len; ++i) {
                    int ix = buf.readByte() + (int) x;
                    int iy = buf.readByte() + (int) y;
                    int iz = buf.readByte() + (int) z;
                    blocks.add(new BlockPos(ix, iy, iz));
                }
                return new MsgExplosion(x, y, z, size, blocks, smallParticles, bigParticles);
            }
    );

    public MsgExplosion(AdvancedExplosion explosion, boolean smallparts, boolean bigparts) {
        this(explosion.explosionX, explosion.explosionY, explosion.explosionZ, explosion.explosionSize,
                explosion.getToBlow(), smallparts, bigparts);
    }

    @NotNull
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return EXPLOSION_PACKET_TYPE;
    }

    public static void handleClientSide(MsgExplosion msg, NetworkManager.PacketContext ctx) {
        if (ctx.getEnvironment() != Env.CLIENT) return;

        ctx.queue(() -> {
            Level level = ctx.getPlayer().level();
            AdvancedExplosion expl = new AdvancedExplosion(level, null, msg.x, msg.y, msg.z, msg.size,
                    false, Explosion.BlockInteraction.DESTROY);
            expl.setAffectedBlockPositions(msg.blocks);
            expl.doParticleExplosion(msg.smallParticles, msg.bigParticles);
        });
    }

}
