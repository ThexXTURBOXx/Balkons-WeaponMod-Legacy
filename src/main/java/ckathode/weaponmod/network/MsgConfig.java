package ckathode.weaponmod.network;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WMUtil;
import io.netty.buffer.ByteBuf;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.network.NetworkEvent;

public class MsgConfig implements WMMessage<MsgConfig> {

    private static final Map<String, Consumer<Map<String, Object>>> CLIENT_HANDLERS = new ConcurrentHashMap<>();
    private static final Map<String, Supplier<?>> SERVER_CONFIGS = new ConcurrentHashMap<>();

    private String modId;
    private Map<String, Object> config = new LinkedHashMap<>();

    public static synchronized void registerClientSideHandler(String modId, Consumer<Map<String, Object>> handler) {
        if (modId == null || modId.isEmpty()) throw new IllegalArgumentException("Mod ID must not be empty");
        if (handler == null) throw new IllegalArgumentException("Client-side config handler must not be null");
        if (CLIENT_HANDLERS.putIfAbsent(modId, handler) != null)
            throw new IllegalStateException("A client-side config handler is already registered for " + modId);
    }

    public static synchronized void registerConfig(String modId, Supplier<?> serverConfigSupplier,
                                                   Consumer<Map<String, Object>> clientSideHandler) {
        if (modId == null || modId.isEmpty()) throw new IllegalArgumentException("Mod ID must not be empty");
        if (serverConfigSupplier == null) throw new IllegalArgumentException("Config supplier must not be null");
        if (clientSideHandler == null)
            throw new IllegalArgumentException("Client-side config handler must not be null");
        if (SERVER_CONFIGS.containsKey(modId) || CLIENT_HANDLERS.containsKey(modId))
            throw new IllegalStateException("A config is already registered for " + modId);

        SERVER_CONFIGS.put(modId, serverConfigSupplier);
        Consumer<Map<String, Object>> previousHandler = CLIENT_HANDLERS.putIfAbsent(modId, clientSideHandler);
        if (previousHandler != null) {
            SERVER_CONFIGS.remove(modId, serverConfigSupplier);
            throw new IllegalStateException("A client-side config handler is already registered for " + modId);
        }
    }

    public static void syncRegisteredConfigs(WMMessagePipeline pipeline, ServerPlayerEntity player) {
        List<Map.Entry<String, Supplier<?>>> configs = new ArrayList<>(SERVER_CONFIGS.entrySet());
        for (Map.Entry<String, Supplier<?>> entry : configs) {
            Object config = entry.getValue().get();
            if (config == null) {
                throw new IllegalStateException("Config supplier returned null for " + entry.getKey());
            }
            pipeline.sendTo(new MsgConfig(entry.getKey(), config), player);
        }
    }

    public static void clearClientSideConfigs() {
        RuntimeException failure = null;
        for (Consumer<Map<String, Object>> handler : CLIENT_HANDLERS.values()) {
            try {
                handler.accept(null);
            } catch (RuntimeException e) {
                if (failure == null) failure = e;
                else failure.addSuppressed(e);
            }
        }
        if (failure != null) throw failure;
        BalkonsWeaponMod.modLog.info("Cleared synced config");
    }

    public MsgConfig() {
        // Needed for WMMessagePipeline instantiation
    }

    public MsgConfig(String modId, Object config) {
        if (modId == null || modId.isEmpty()) throw new IllegalArgumentException("Mod ID must not be empty");
        if (config == null) throw new IllegalArgumentException("Config must not be null");
        this.modId = modId;

        for (Class<?> type = config.getClass(); type != null && type != Object.class; type = type.getSuperclass()) {
            for (Field field : type.getDeclaredFields()) {
                if (!field.isAnnotationPresent(Synced.class)) continue;

                try {
                    field.setAccessible(true);
                    this.config.put(field.getName(), field.get(config));
                } catch (IllegalAccessException e) {
                    throw new IllegalStateException("Could not access synced configuration field " +
                                                    field.getName(), e);
                }
            }
        }
    }

    @Override
    public void decode(ByteBuf buf) {
        PacketBuffer pb = new PacketBuffer(buf);
        modId = pb.readString(32767);
        config = WMUtil.readObject(pb);
    }

    @Override
    public void encode(ByteBuf buf) {
        PacketBuffer pb = new PacketBuffer(buf);
        pb.writeString(modId, 32767);
        WMUtil.writeObject(pb, config);
    }

    @Override
    public boolean shouldHandle(LogicalSide effectiveSide) {
        return effectiveSide == LogicalSide.CLIENT;
    }

    @Override
    public void handleClientSide(MsgConfig msg, Supplier<NetworkEvent.Context> ctx) {
        Consumer<Map<String, Object>> handler = CLIENT_HANDLERS.get(modId);
        if (handler == null)
            throw new IllegalStateException("No client-side config handler has been registered for " + modId);
        handler.accept(config);
        BalkonsWeaponMod.modLog.info("Applied synced configs from {}", modId);
    }

    @Override
    public void handleServerSide(MsgConfig msg, Supplier<NetworkEvent.Context> ctx) {
    }

    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Synced {
    }

}
