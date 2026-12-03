package ckathode.weaponmod.network;

import ckathode.weaponmod.BalkonsWeaponMod;
import io.netty.channel.ChannelHandler;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraft.world.dimension.DimensionType;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.fml.network.NetworkDirection;
import net.minecraftforge.fml.network.NetworkEvent;
import net.minecraftforge.fml.network.NetworkRegistry;
import net.minecraftforge.fml.network.PacketDistributor;
import net.minecraftforge.fml.network.simple.SimpleChannel;

@ChannelHandler.Sharable
public class WMMessagePipeline {

    private final String protocolVersion = Integer.toString(2);
    private final SimpleChannel channel = NetworkRegistry.ChannelBuilder
            .named(BalkonsWeaponMod.id("main"))
            .clientAcceptedVersions(protocolVersion::equals)
            .serverAcceptedVersions(protocolVersion::equals)
            .networkProtocolVersion(() -> protocolVersion)
            .simpleChannel();

    public <T extends WMMessage> void registerPacket(int id, Class<T> messageType,
                                                     BiConsumer<T, PacketBuffer> encoder,
                                                     Function<PacketBuffer, T> decoder,
                                                     BiConsumer<T, Supplier<NetworkEvent.Context>> handler) {
        this.channel.registerMessage(id, messageType, encoder, decoder, handler);
    }

    public <T extends WMMessage> void sendToAll(WMMessage message) {
        channel.send(PacketDistributor.ALL.noArg(), message);
    }

    public <T extends WMMessage> void sendTo(WMMessage message, ServerPlayerEntity player) {
        if (!(player instanceof FakePlayer)) {
            channel.sendTo(message, player.connection.netManager, NetworkDirection.PLAY_TO_CLIENT);
        }
    }

    public <T extends WMMessage> void sendToAllAround(WMMessage message,
                                                      PacketDistributor.TargetPoint point) {
        channel.send(PacketDistributor.NEAR.with(() -> point), message);
    }

    public <T extends WMMessage> void sendToDimension(WMMessage message, DimensionType dimension) {
        channel.send(PacketDistributor.DIMENSION.with(() -> dimension), message);
    }

    public <T extends WMMessage> void sendToServer(WMMessage message) {
        channel.sendToServer(message);
    }

}
