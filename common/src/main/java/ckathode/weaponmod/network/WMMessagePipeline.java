package ckathode.weaponmod.network;

import ckathode.weaponmod.BalkonsWeaponMod;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import me.shedaniel.architectury.networking.NetworkChannel;
import me.shedaniel.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public final class WMMessagePipeline {

    public static final NetworkChannel CHANNEL = NetworkChannel.create(BalkonsWeaponMod.id("main-v2"));

    public static <T extends WMMessage> void registerPacket(Class<T> messageType,
                                                            BiConsumer<T, FriendlyByteBuf> encoder,
                                                            Function<FriendlyByteBuf, T> decoder,
                                                            BiConsumer<T, Supplier<NetworkManager.PacketContext>> handler) {
        CHANNEL.register(messageType, encoder, decoder, handler);
    }

    public static void sendTo(@NotNull WMMessage message, @NotNull ServerPlayer player) {
        if (CHANNEL.canPlayerReceive(player, message.getClass())) {
            CHANNEL.sendToPlayer(player, message);
        }
    }

    public static void sendToAround(@NotNull WMMessage message,
                                    @NotNull ServerLevel level, double x, double y, double z,
                                    double radius, ResourceKey<Level> dimension) {
        for (ServerPlayer player : level.getServer().getPlayerList().getPlayers()) {
            if (player.level.dimension() == dimension) {
                double d = x - player.getX();
                double e = y - player.getY();
                double f = z - player.getZ();
                if (d * d + e * e + f * f < radius * radius) sendTo(message, player);
            }
        }
    }

    public static void sendToServer(@NotNull WMMessage message) {
        if (CHANNEL.canServerReceive(message.getClass())) {
            CHANNEL.sendToServer(message);
        }
    }

    public static void init() {
        registerPacket(MsgCannonFire.class,
                MsgCannonFire::write, MsgCannonFire::read, MsgCannonFire::handle);
        registerPacket(MsgExplosion.class,
                MsgExplosion::write, MsgExplosion::read, MsgExplosion::handle);
        registerPacket(MsgConfig.class,
                MsgConfig::write, MsgConfig::read, MsgConfig::handle);
    }

}
