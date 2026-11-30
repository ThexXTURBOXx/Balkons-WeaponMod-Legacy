package ckathode.weaponmod.network;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WMUtil;
import ckathode.weaponmod.WMUtil.EffectiveSide;
import io.netty.buffer.ByteBuf;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import me.shedaniel.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public class MsgConfig implements WMMessage<MsgConfig> {

    private static final Map<String, Consumer<Map<String, Object>>> CLIENT_HANDLERS = new ConcurrentHashMap<>();
    private static final Map<String, Supplier<?>> SERVER_CONFIGS = new ConcurrentHashMap<>();

    private static final Set<UUID> PENDING_CONFIG_SYNC = ConcurrentHashMap.newKeySet();

    private String modId;
    private Map<String, Object> config = new LinkedHashMap<>();

    public static synchronized void registerConfig(String modId, Supplier<?> serverConfigSupplier,
                                                   Consumer<Map<String, Object>> clientSideHandler) {
        if (modId == null || modId.isEmpty()) throw new IllegalArgumentException("Mod ID must not be empty");
        if (serverConfigSupplier == null) throw new IllegalArgumentException("Config supplier must not be null");
        if (clientSideHandler == null)
            throw new IllegalArgumentException("Client-side config handler must not be null");
        if (SERVER_CONFIGS.containsKey(modId) || CLIENT_HANDLERS.containsKey(modId))
            throw new IllegalStateException("A config is already registered for " + modId);
        Consumer<Map<String, Object>> previousHandler = CLIENT_HANDLERS.putIfAbsent(modId, clientSideHandler);
        if (previousHandler != null)
            throw new IllegalStateException("A client-side config handler is already registered for " + modId);
        SERVER_CONFIGS.put(modId, serverConfigSupplier);
    }

    public static void queueSyncRegisteredConfigs(ServerPlayer player) {
        PENDING_CONFIG_SYNC.add(player.getUUID());
    }

    private static boolean syncConfigsIfReady(ServerPlayer player) {
        if (!WMMessagePipeline.CHANNEL.canPlayerReceive(player, MsgConfig.class))
            return false;

        List<Map.Entry<String, Supplier<?>>> configs = new ArrayList<>(SERVER_CONFIGS.entrySet());
        for (Map.Entry<String, Supplier<?>> entry : configs) {
            Object config = entry.getValue().get();
            if (config == null)
                throw new IllegalStateException("Config supplier returned null for " + entry.getKey());
            WMMessagePipeline.sendTo(new MsgConfig(entry.getKey(), config), player);
        }
        BalkonsWeaponMod.LOGGER.info("Synced configs to {}", player.getScoreboardName());
        return true;
    }

    public static void syncPendingConfigs(MinecraftServer server) {
        Iterator<UUID> iterator = PENDING_CONFIG_SYNC.iterator();
        while (iterator.hasNext()) {
            ServerPlayer player = server.getPlayerList().getPlayer(iterator.next());
            if (player == null || syncConfigsIfReady(player)) iterator.remove();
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
        BalkonsWeaponMod.LOGGER.info("Cleared synced config");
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
                    throw new IllegalStateException(
                            "Could not access synced configuration field " + field.getName(), e);
                }
            }
        }
    }

    @Override
    public void decode(ByteBuf buf) {
        FriendlyByteBuf fbb = new FriendlyByteBuf(buf);
        modId = fbb.readUtf(32767);
        config = WMUtil.readObject(fbb);
    }

    @Override
    public void encode(ByteBuf buf) {
        FriendlyByteBuf fbb = new FriendlyByteBuf(buf);
        fbb.writeUtf(modId, 32767);
        WMUtil.writeObject(fbb, config);
    }

    @Override
    public boolean shouldHandle(EffectiveSide effectiveSide) {
        return effectiveSide == EffectiveSide.CLIENT;
    }

    @Override
    public void handleClientSide(MsgConfig msg, Supplier<NetworkManager.PacketContext> ctx) {
        ctx.get().queue(() -> {
            Consumer<Map<String, Object>> handler = CLIENT_HANDLERS.get(modId);
            if (handler == null)
                throw new IllegalStateException("No client-side config handler has been registered for " + modId);
            handler.accept(config);
            BalkonsWeaponMod.LOGGER.info("Applied synced configs from {}", modId);
        });
    }

    @Override
    public void handleServerSide(MsgConfig msg, Supplier<NetworkManager.PacketContext> ctx) {
    }

    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Synced {
    }

}
