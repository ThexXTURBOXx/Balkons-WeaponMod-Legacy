package ckathode.weaponmod.network;

import ckathode.weaponmod.BalkonsWeaponMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapterFactory;
import dev.architectury.networking.NetworkManager;
import dev.architectury.utils.Env;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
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
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.NotNull;

public class MsgConfig implements CustomPacketPayload {

    private static final Map<String, Supplier<?>> CONFIG_SUPPLIER = new ConcurrentHashMap<>();
    private static final Map<String, Supplier<?>> CONFIG_CONSTRUCTORS = new ConcurrentHashMap<>();
    private static final Map<String, Consumer<?>> CLIENT_HANDLERS = new ConcurrentHashMap<>();

    private static final GsonBuilder GSON_BUILDER = new GsonBuilder()
            .disableHtmlEscaping()
            .enableComplexMapKeySerialization()
            .serializeNulls()
            .serializeSpecialFloatingPointValues();

    private static final Set<UUID> PENDING_CONFIG_SYNC = ConcurrentHashMap.newKeySet();

    public static synchronized <T> void registerConfig(String modId, Supplier<T> configSupplier,
                                                       Supplier<T> configConstructor, Consumer<T> clientSideHandler) {
        if (modId == null || modId.isEmpty())
            throw new IllegalArgumentException("Mod ID must not be empty");
        if (configSupplier == null)
            throw new IllegalArgumentException("Config supplier must not be null");
        if (configConstructor == null)
            throw new IllegalArgumentException("Config constructor must not be null");
        if (clientSideHandler == null)
            throw new IllegalArgumentException("Client-side config handler must not be null");
        if (CONFIG_SUPPLIER.containsKey(modId))
            throw new IllegalStateException("A config is already registered for " + modId);

        CONFIG_SUPPLIER.put(modId, configSupplier);
        CONFIG_CONSTRUCTORS.put(modId, configConstructor);
        CLIENT_HANDLERS.put(modId, clientSideHandler);
    }

    public static void queueSyncAllRegisteredConfigs(ServerPlayer player) {
        PENDING_CONFIG_SYNC.add(player.getUUID());
    }

    public static boolean syncAllRegisteredConfigsIfReady(ServerPlayer player) {
        if (!NetworkManager.canPlayerReceive(player, CONFIG_PACKET_TYPE))
            return false;

        List<Map.Entry<String, Supplier<?>>> configs = new ArrayList<>(CONFIG_SUPPLIER.entrySet());
        for (Map.Entry<String, Supplier<?>> entry : configs) {
            Object config = entry.getValue().get();
            if (config == null)
                throw new IllegalStateException("Config supplier returned null for " + entry.getKey());
            WMMessagePipeline.sendTo(new MsgConfig(entry.getKey(), config), player);
        }
        BalkonsWeaponMod.LOGGER.info("Synced configs to {}", player.getScoreboardName());
        return true;
    }

    public static void syncAllPendingConfigs(MinecraftServer server) {
        Iterator<UUID> iterator = PENDING_CONFIG_SYNC.iterator();
        while (iterator.hasNext()) {
            ServerPlayer player = server.getPlayerList().getPlayer(iterator.next());
            if (player == null || syncAllRegisteredConfigsIfReady(player)) iterator.remove();
        }
    }

    public static void clearClientSideConfigs() {
        RuntimeException failure = null;
        for (Consumer<?> handler : CLIENT_HANDLERS.values()) {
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

    public static void registerTypeAdapter(java.lang.reflect.Type type, Object typeAdapter) {
        GSON_BUILDER.registerTypeAdapter(type, typeAdapter);
    }

    public static void registerTypeAdapterFactory(TypeAdapterFactory factory) {
        GSON_BUILDER.registerTypeAdapterFactory(factory);
    }

    public static void registerTypeHierarchyAdapter(Class<?> baseType, Object typeAdapter) {
        GSON_BUILDER.registerTypeHierarchyAdapter(baseType, typeAdapter);
    }

    private static <T> void applyConfig(T newConfig, T client, JsonObject synced) {
        if (client == null) throw new IllegalArgumentException("Client config must not be null");
        if (synced == null) throw new IllegalArgumentException("Synced config must not be null");

        Gson gson = GSON_BUILDER.create();
        try {
            for (Field field : newConfig.getClass().getDeclaredFields()) {
                if (Modifier.isFinal(field.getModifiers()) || field.getType() == newConfig.getClass())
                    continue;
                field.setAccessible(true);
                field.set(newConfig, field.get(client));
            }

            for (Field field : newConfig.getClass().getDeclaredFields()) {
                if (!field.isAnnotationPresent(Synced.class) || !synced.has(field.getName())) continue;
                field.setAccessible(true);
                Object value = gson.fromJson(synced.get(field.getName()), field.getGenericType());
                field.set(newConfig, value);
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Could not apply synced configuration", e);
        }
    }

    public static final Type<MsgConfig> CONFIG_PACKET_TYPE = new Type<>(BalkonsWeaponMod.id("config"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MsgConfig> STREAM_CODEC = StreamCodec.of(
            (buf, msg) -> {
                buf.writeUtf(msg.modId, 32767);
                buf.writeUtf(GSON_BUILDER.create().toJson(msg.config), 32767);
            }, buf -> {
                String modId = buf.readUtf(32767);
                JsonObject syncedJson = JsonParser.parseString(buf.readUtf(32767)).getAsJsonObject();
                return new MsgConfig(modId, syncedJson);
            }
    );

    private final String modId;
    private final Map<String, Object> config = new LinkedHashMap<>();
    private final JsonObject syncedJson;

    // Client constructor
    public MsgConfig(String modId, JsonObject syncedJson) {
        this.modId = modId;
        this.syncedJson = syncedJson;
    }

    public MsgConfig(String modId, Object config) {
        if (modId == null || modId.isEmpty()) throw new IllegalArgumentException("Mod ID must not be empty");
        if (config == null) throw new IllegalArgumentException("Config must not be null");
        this.modId = modId;
        this.syncedJson = null;

        for (Field field : config.getClass().getDeclaredFields()) {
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

    @NotNull
    @Override
    public Type<? extends CustomPacketPayload> type() {
        return CONFIG_PACKET_TYPE;
    }

    @SuppressWarnings("unchecked")
    public static void handleClientSide(MsgConfig msg, NetworkManager.PacketContext ctx) {
        if (ctx.getEnvironment() != Env.CLIENT) return;

        ctx.queue(() -> {
            Supplier<Object> supplier = (Supplier<Object>) CONFIG_SUPPLIER.get(msg.modId);
            if (supplier == null)
                throw new IllegalStateException("No config supplier has been registered for " + msg.modId);

            Supplier<Object> constructor = (Supplier<Object>) CONFIG_CONSTRUCTORS.get(msg.modId);
            if (constructor == null)
                throw new IllegalStateException("No client-side config constructor has been registered for " + msg.modId);

            Consumer<Object> handler = (Consumer<Object>) CLIENT_HANDLERS.get(msg.modId);
            if (handler == null)
                throw new IllegalStateException("No client-side config handler has been registered for " + msg.modId);

            Object config = constructor.get();
            applyConfig(config, supplier.get(), msg.syncedJson);
            handler.accept(config);
            BalkonsWeaponMod.LOGGER.info("Applied synced configs from {}", msg.modId);
        });
    }

    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Synced {
    }

}
