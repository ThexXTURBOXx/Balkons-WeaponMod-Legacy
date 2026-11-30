package ckathode.weaponmod.network;

import ckathode.weaponmod.WMUtil.EffectiveSide;
import io.netty.buffer.ByteBuf;
import java.util.function.Supplier;
import me.shedaniel.architectury.networking.NetworkManager;

public interface WMMessage<T extends WMMessage<T>> {
    void encode(ByteBuf buf);

    void decode(ByteBuf buf);

    default boolean shouldHandle(EffectiveSide effectiveSide) {
        return true;
    }

    void handleClientSide(T msg, Supplier<NetworkManager.PacketContext> ctx);

    void handleServerSide(T msg, Supplier<NetworkManager.PacketContext> ctx);
}
