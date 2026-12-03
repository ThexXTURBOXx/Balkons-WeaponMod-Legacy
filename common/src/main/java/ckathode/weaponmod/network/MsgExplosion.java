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
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record MsgExplosion(Vec3 center, float size, List<BlockPos> blocks,
                           boolean smallParticles, boolean bigParticles) implements CustomPacketPayload {

    public static final Type<MsgExplosion> EXPLOSION_PACKET_TYPE = new Type<>(BalkonsWeaponMod.id("explosion"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MsgExplosion> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeVec3(msg.center);
                buf.writeFloat(msg.size);
                buf.writeBoolean(msg.smallParticles);
                buf.writeBoolean(msg.bigParticles);
                buf.writeInt(msg.blocks.size());
                for (BlockPos pos : msg.blocks) {
                    int dx = pos.getX() - (int) msg.center.x;
                    int dy = pos.getY() - (int) msg.center.y;
                    int dz = pos.getZ() - (int) msg.center.z;
                    buf.writeByte(dx);
                    buf.writeByte(dy);
                    buf.writeByte(dz);
                }
            }, buf -> {
                Vec3 center = buf.readVec3();
                float size = buf.readFloat();
                boolean smallParticles = buf.readBoolean();
                boolean bigParticles = buf.readBoolean();
                int len = buf.readInt();
                List<BlockPos> blocks = new ArrayList<>(len);
                for (int i = 0; i < len; ++i) {
                    int ix = buf.readByte() + (int) center.x;
                    int iy = buf.readByte() + (int) center.y;
                    int iz = buf.readByte() + (int) center.z;
                    blocks.add(new BlockPos(ix, iy, iz));
                }
                return new MsgExplosion(center, size, blocks, smallParticles, bigParticles);
            }
    );

    public MsgExplosion(AdvancedExplosion explosion, boolean smallparts, boolean bigparts) {
        this(explosion.center, explosion.explosionSize, explosion.toBlow, smallparts, bigparts);
    }

    @NotNull
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return EXPLOSION_PACKET_TYPE;
    }

    public static void handle(MsgExplosion msg, NetworkManager.PacketContext ctx) {
        if (ctx.getEnvironment() != Env.CLIENT) return;

        ctx.queue(() -> {
            Level level = ctx.getPlayer().level();
            AdvancedExplosion.doParticleExplosion(level, msg.center, msg.blocks, msg.size, msg.smallParticles,
                    msg.bigParticles);
        });
    }

}
