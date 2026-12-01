package ckathode.weaponmod.network;

import ckathode.weaponmod.BalkonsWeaponMod;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.TypeAdapterFactory;
import cpw.mods.fml.relauncher.Side;
import io.netty.channel.ChannelHandlerContext;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.PacketBuffer;
import net.minecraftforge.common.config.Configuration;

public class MsgConfig extends WMMessage {

    private static final Map<String, Supplier<?>> CONFIG_SUPPLIER = new ConcurrentHashMap<>();
    private static final Map<String, Supplier<?>> CONFIG_CONSTRUCTORS = new ConcurrentHashMap<>();
    private static final Map<String, Consumer<?>> CLIENT_HANDLERS = new ConcurrentHashMap<>();

    private static final GsonBuilder GSON_BUILDER = new GsonBuilder()
            .disableHtmlEscaping()
            .enableComplexMapKeySerialization()
            .serializeNulls()
            .serializeSpecialFloatingPointValues();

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

    public static void syncAllRegisteredConfigs(EntityPlayerMP player) {
        List<Map.Entry<String, Supplier<?>>> configs = new ArrayList<>(CONFIG_SUPPLIER.entrySet());
        for (Map.Entry<String, Supplier<?>> entry : configs) {
            Object config = entry.getValue().get();
            if (config == null)
                throw new IllegalStateException("Config supplier returned null for " + entry.getKey());
            BalkonsWeaponMod.instance.messagePipeline.sendTo(new MsgConfig(entry.getKey(), config), player);
        }
        BalkonsWeaponMod.modLog.info("Synced configs to {}", player.getCommandSenderName());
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
        BalkonsWeaponMod.modLog.info("Cleared synced config");
    }

    public static void registerTypeAdapter(Type type, Object typeAdapter) {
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
                if (Modifier.isFinal(field.getModifiers()) || field.getType() == Configuration.class) continue;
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

    private String modId;
    private final Map<String, Object> config = new LinkedHashMap<>();
    private JsonObject syncedJson = new JsonObject();

    public MsgConfig() {
        // Needed for WMMessagePipeline instantiation
    }

    public MsgConfig(String modId, Object config) {
        if (modId == null || modId.isEmpty()) throw new IllegalArgumentException("Mod ID must not be empty");
        if (config == null) throw new IllegalArgumentException("Config must not be null");
        this.modId = modId;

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

    @Override
    public void decodeInto(ChannelHandlerContext ctx, PacketBuffer buf) {
        modId = buf.readStringFromBuffer(32767);
        syncedJson = new JsonParser().parse(buf.readStringFromBuffer(32767)).getAsJsonObject();
    }

    @Override
    public void encodeInto(ChannelHandlerContext ctx, PacketBuffer buf) {
        buf.writeStringToBuffer(modId);
        buf.writeStringToBuffer(GSON_BUILDER.create().toJson(config));
    }

    @Override
    public boolean shouldHandle(Side effectiveSide) {
        return effectiveSide.isClient();
    }

    @Override
    @SuppressWarnings("unchecked")
    public void handleClientSide(EntityPlayer player) {
        Supplier<Object> supplier = (Supplier<Object>) CONFIG_SUPPLIER.get(modId);
        if (supplier == null)
            throw new IllegalStateException("No config supplier has been registered for " + modId);

        Supplier<Object> constructor = (Supplier<Object>) CONFIG_CONSTRUCTORS.get(modId);
        if (constructor == null)
            throw new IllegalStateException("No client-side config constructor has been registered for " + modId);

        Consumer<Object> handler = (Consumer<Object>) CLIENT_HANDLERS.get(modId);
        if (handler == null)
            throw new IllegalStateException("No client-side config handler has been registered for " + modId);

        Object config = constructor.get();
        applyConfig(config, supplier.get(), syncedJson);
        handler.accept(config);
        BalkonsWeaponMod.modLog.info("Applied synced configs from {}", modId);
    }

    @Override
    public void handleServerSide(EntityPlayer player) {
    }

    @Target(ElementType.FIELD)
    @Retention(RetentionPolicy.RUNTIME)
    public @interface Synced {
    }

}
