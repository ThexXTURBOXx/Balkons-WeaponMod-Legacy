package ckathode.weaponmod;

import dev.architectury.injectables.annotations.ExpectPlatform;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

public class WMUtil {

    public static final RandomSource RANDOM = RandomSource.createNewThreadLocalInstance();

    private static final int MAX_DEPTH = 16;

    private static final Map<String, Encoder<?>> encoders = new HashMap<>();
    private static final Map<String, Decoder<?>> decoders = new HashMap<>();

    public static <T> void registerType(Class<T> clazz, Encoder<T> encoder, Decoder<T> decoder) {
        encoders.put(clazz.getName(), encoder);
        decoders.put(clazz.getName(), decoder);
    }

    public static <T> void writeObject(ByteBuf buf, T obj) {
        writeObject(buf, obj, 0);
    }

    @SuppressWarnings("unchecked")
    public static <T> T readObject(ByteBuf buf) {
        return (T) readObject(buf, 0);
    }

    @SuppressWarnings("unchecked")
    public static void writeObject(ByteBuf buf, Object obj, int depth) {
        if (depth > MAX_DEPTH) throw new IllegalArgumentException("Nesting too deep");

        if (obj == null) {
            EncoderType.NULL.write(buf);
        } else if (obj instanceof Boolean b) {
            EncoderType.BOOLEAN.write(buf);
            buf.writeBoolean(b);
        } else if (obj instanceof Integer i) {
            EncoderType.INT.write(buf);
            buf.writeInt(i);
        } else if (obj instanceof Float f) {
            EncoderType.FLOAT.write(buf);
            buf.writeFloat(f);
        } else if (obj instanceof Double d) {
            EncoderType.DOUBLE.write(buf);
            buf.writeDouble(d);
        } else if (obj instanceof Byte b) {
            EncoderType.BYTE.write(buf);
            buf.writeByte(b);
        } else if (obj instanceof Short s) {
            EncoderType.SHORT.write(buf);
            buf.writeShort(s);
        } else if (obj instanceof Character c) {
            EncoderType.CHAR.write(buf);
            buf.writeChar(c);
        } else if (obj instanceof Long l) {
            EncoderType.LONG.write(buf);
            buf.writeLong(l);
        } else if (obj instanceof String s) {
            EncoderType.STRING.write(buf);
            new FriendlyByteBuf(buf).writeUtf(s, 32767);
        } else if (obj instanceof Collection<?> c) {
            EncoderType.COLLECTION.write(buf);
            buf.writeInt(c.size());
            for (Object o : c) {
                writeObject(buf, o, depth + 1);
            }
        } else if (obj instanceof Map<?, ?> m) {
            EncoderType.MAP.write(buf);
            buf.writeInt(m.size());
            for (Map.Entry<?, ?> o : m.entrySet()) {
                writeObject(buf, o.getKey(), depth + 1);
                writeObject(buf, o.getValue(), depth + 1);
            }
        } else {
            Encoder<Object> e = (Encoder<Object>) encoders.get(obj.getClass().getName());
            if (e != null) {
                EncoderType.CUSTOM.write(buf);
                new FriendlyByteBuf(buf).writeUtf(obj.getClass().getName(), 32767);
                e.write(buf, obj, depth + 1);
            } else {
                throw new IllegalArgumentException("No encoder found for " + obj.getClass());
            }
        }
    }

    @SuppressWarnings("unchecked")
    public static Object readObject(ByteBuf buf, int depth) {
        if (depth > MAX_DEPTH) throw new IllegalArgumentException("Nesting too deep");

        EncoderType type = EncoderType.read(buf);
        if (type == null) {
            throw new IllegalArgumentException("No decoder found for null");
        }
        String className = null;
        switch (type) {
        case NULL:
            return null;
        case BOOLEAN:
            return buf.readBoolean();
        case INT:
            return buf.readInt();
        case FLOAT:
            return buf.readFloat();
        case DOUBLE:
            return buf.readDouble();
        case BYTE:
            return buf.readByte();
        case SHORT:
            return buf.readShort();
        case CHAR:
            return buf.readChar();
        case LONG:
            return buf.readLong();
        case STRING:
            return new FriendlyByteBuf(buf).readUtf(32767);
        case COLLECTION:
            Collection<Object> collection = new ArrayList<>(); // Enforce order - just in case...
            int sizeC = buf.readInt();
            for (int i = 0; i < sizeC; ++i)
                collection.add(readObject(buf, depth + 1));
            return collection;
        case MAP:
            Map<Object, Object> map = new LinkedHashMap<>(); // Enforce order - just in case...
            int sizeM = buf.readInt();
            for (int i = 0; i < sizeM; ++i) {
                Object key = readObject(buf, depth + 1);
                Object value = readObject(buf, depth + 1);
                map.put(key, value);
            }
            return map;
        case CUSTOM:
            className = new FriendlyByteBuf(buf).readUtf(32767);
            Decoder<Object> d = (Decoder<Object>) decoders.get(className);
            if (d != null)
                return d.read(buf, depth + 1);
        }

        throw new IllegalArgumentException("No decoder found for " + type.name() +
                                           (className != null ? " (" + className + ")" : ""));
    }

    public interface Encoder<T> {
        void write(ByteBuf buf, T object, int depth);
    }

    public interface Decoder<T> {
        T read(ByteBuf buf, int depth);
    }

    private enum EncoderType {
        NULL(0), BOOLEAN(1), INT(2), FLOAT(3), DOUBLE(4), BYTE(5), SHORT(6), CHAR(7), LONG(8), STRING(9),
        COLLECTION(10), MAP(11), CUSTOM(Byte.MAX_VALUE);

        private static final Map<Byte, EncoderType> BY_ID = new HashMap<>();
        private final byte id;

        static {
            for (EncoderType type : values())
                BY_ID.put(type.id(), type);
        }

        EncoderType(int id) {
            this((byte) id);
        }

        EncoderType(byte id) {
            this.id = id;
        }

        public byte id() {
            return id;
        }

        public void write(ByteBuf buf) {
            buf.writeByte(id());
        }

        public static EncoderType read(ByteBuf buf) {
            return BY_ID.get(buf.readByte());
        }
    }

    public enum EffectiveSide {
        CLIENT, SERVER;

        @ExpectPlatform
        public static EffectiveSide get() {
            throw new AssertionError();
        }
    }

    public static class Client {

        public static Player getLocalPlayer() {
            return Minecraft.getInstance().player;
        }

        public static Level getLocalLevel() {
            return Minecraft.getInstance().level;
        }

    }

}
