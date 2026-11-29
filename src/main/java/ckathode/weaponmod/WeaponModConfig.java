package ckathode.weaponmod;

import ckathode.weaponmod.network.MsgConfig.Synced;
import io.netty.buffer.ByteBuf;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public class WeaponModConfig {

    private final ForgeConfigSpec.Builder builder;

    @Synced
    public BoolSetting cannonDoesBlockDamage;
    @Synced
    public BoolSetting dynamiteDoesBlockDamage;
    @Synced
    public BoolSetting mortarDoesBlockDamage;
    @Synced
    public BoolSetting canThrowKnife;
    @Synced
    public BoolSetting canThrowSpear;
    @Synced
    public BoolSetting allCanPickup;
    public BoolSetting guiOverlayReloaded;
    public BoolSetting itemModelForEntity;
    public BoolSetting legacyCannonModel;
    public BoolSetting enableLootTables;
    public BoolSetting zombiesSpawnWithWeapons;
    @Synced
    public BoolSetting keepMusketBayonetEnchantments;
    @Synced
    private Map<String, BoolSetting> enableSettings;
    @Synced
    private Map<String, IntSetting> reloadTimeSettings;
    @Synced
    private Map<String, FloatSetting> meleeDamageSettings;
    @Synced
    private Map<String, FloatSetting> projectileDamageSettings;
    @Synced
    private Map<String, FloatSetting> meleeAttackSpeedSettings;
    @Synced
    private Map<String, FloatSetting> meleeKnockbackSettings;
    @Synced
    private Map<String, FloatSetting> meleeReachSettings;
    @Synced
    private Map<String, FloatSetting> projectileSpeedSettings;
    @Synced
    private Map<String, FloatSetting> projectileInaccuracySettings;
    @Synced
    private Map<String, FloatSetting> explosionSizeSettings;
    @Synced
    private Map<String, IntSetting> weaponCooldownSettings;
    @Synced
    private Map<String, IntSetting> fireDurationSettings;

    public WeaponModConfig() {
        builder = new ForgeConfigSpec.Builder();
        enableSettings = new LinkedHashMap<>();
        reloadTimeSettings = new LinkedHashMap<>();
        meleeDamageSettings = new LinkedHashMap<>();
        projectileDamageSettings = new LinkedHashMap<>();
        meleeAttackSpeedSettings = new LinkedHashMap<>();
        meleeKnockbackSettings = new LinkedHashMap<>();
        meleeReachSettings = new LinkedHashMap<>();
        projectileSpeedSettings = new LinkedHashMap<>();
        projectileInaccuracySettings = new LinkedHashMap<>();
        explosionSizeSettings = new LinkedHashMap<>();
        weaponCooldownSettings = new LinkedHashMap<>();
        fireDurationSettings = new LinkedHashMap<>();
    }

    public WeaponModConfig(final WeaponModConfig client, final Map<String, Object> synced) {
        if (client == null) throw new IllegalArgumentException("Client config must not be null");
        if (synced == null) throw new IllegalArgumentException("Synced config must not be null");
        builder = null;

        try {
            for (Field field : WeaponModConfig.class.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isFinal(field.getModifiers())) continue;
                field.setAccessible(true);
                Object value = field.get(client);
                if (value instanceof Map) value = new LinkedHashMap<>((Map<?, ?>) value);
                field.set(this, value);
            }

            for (Field field : WeaponModConfig.class.getDeclaredFields()) {
                if (!field.isAnnotationPresent(Synced.class) || !synced.containsKey(field.getName())) continue;
                field.setAccessible(true);
                field.set(this, synced.get(field.getName()));
            }
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Could not apply synced configuration", e);
        }
    }

    public void loadConfig(ModLoadingContext context) {
        builder.comment("Enable or disable certain weapons (only disables their recipes; they are still obtainable "
                        + "through Creative mode!)")
                .push("enable");
        defineAllBools(enableSettings);
        builder.pop();

        builder.comment("The reload durations of the reloadable weapons")
                .push("reloadtime");
        defineAllInts(reloadTimeSettings);
        builder.pop();

        builder.comment("Multipliers for melee weapons. The final damage is " +
                        "(weapon base damage + tool-material damage) multiplied by this value.")
                .push("melee-damage");
        defineAllFloats(meleeDamageSettings);
        builder.pop();

        builder.comment("Base or extra projectile damage. The formula differs by weapon. " +
                        "Check each property's description for the exact formula.")
                .push("projectile-damage");
        defineAllFloats(projectileDamageSettings);
        builder.pop();

        builder.comment("Multipliers for melee attack speed; values above 1 attack faster.")
                .push("melee-attack-speed");
        defineAllFloats(meleeAttackSpeedSettings);
        builder.pop();

        builder.comment("Multipliers for melee knockback.")
                .push("melee-knockback");
        defineAllFloats(meleeKnockbackSettings);
        builder.pop();

        builder.comment("Extended melee reach in blocks.")
                .push("melee-reach");
        defineAllFloats(meleeReachSettings);
        builder.pop();

        builder.comment("Projectile launch speed.")
                .push("projectile-speed");
        defineAllFloats(projectileSpeedSettings);
        builder.pop();

        builder.comment("Projectile spread or deviation.")
                .push("projectile-inaccuracy");
        defineAllFloats(projectileInaccuracySettings);
        builder.pop();

        builder.comment("Explosion radii for explosive weapons.")
                .push("explosion-size");
        defineAllFloats(explosionSizeSettings);
        builder.pop();

        builder.comment("Cooldown durations in ticks.")
                .push("weapon-cooldown");
        defineAllInts(weaponCooldownSettings);
        builder.pop();

        builder.comment("Base fire durations in ticks.")
                .push("fire-duration");
        defineAllInts(fireDurationSettings);
        builder.pop();

        builder.comment("Miscellaneous mod settings")
                .push("settings");
        cannonDoesBlockDamage = new BoolSetting("cannon-block-damage", true)
                .define(builder);
        dynamiteDoesBlockDamage = new BoolSetting("dynamite-block-damage", true)
                .define(builder);
        mortarDoesBlockDamage = new BoolSetting("mortar-block-damage", true)
                .define(builder);
        canThrowKnife = new BoolSetting("can-throw-knife", true)
                .define(builder);
        canThrowSpear = new BoolSetting("can-throw-spear", true)
                .define(builder);
        allCanPickup = new BoolSetting("pickup-all", true,
                "Change this to 'false' to allow only the thrower/shooter of the projectile to " +
                "pick the item up. If set to 'true' everyone can pick the item up.")
                .define(builder);
        guiOverlayReloaded = new BoolSetting("reload-progress", true,
                "Show reload progress in hotbar.")
                .define(builder);
        itemModelForEntity = new BoolSetting("render-entity-model", true,
                "Item model for entity (knife, spear, etc).")
                .define(builder);
        legacyCannonModel = new BoolSetting("legacy-cannon-model", false,
                "Changes the cannon to the legacy model from older versions of BWM!")
                .define(builder);
        enableLootTables = new BoolSetting("enable-loot-tables", true,
                "Weapons can sometimes be found in loot chests.")
                .define(builder);
        zombiesSpawnWithWeapons = new BoolSetting("zombies-spawn-with-weapons", true,
                "Zombies sometimes hold this mod's weapons when they spawn.")
                .define(builder);
        keepMusketBayonetEnchantments = new BoolSetting("keep-musket-bayonet-enchantments", false,
                "Keep applicable enchantments and NBT data when a musket or its bayonet breaks.")
                .define(builder);
        builder.pop();

        context.registerConfig(ModConfig.Type.COMMON, builder.build());
    }

    static {
        WMUtil.registerType(IntSetting.class,
                (buffer, entry, depth) -> {
                    WMUtil.writeObject(buffer, entry.settingName, depth);
                    WMUtil.writeObject(buffer, entry.value, depth);
                    WMUtil.writeObject(buffer, entry.comment, depth);
                },
                (buffer, depth) -> new IntSetting(
                        readDescription(buffer, depth),
                        readIntValue(buffer, depth),
                        readDescription(buffer, depth)));
        WMUtil.registerType(BoolSetting.class,
                (buffer, entry, depth) -> {
                    WMUtil.writeObject(buffer, entry.settingName, depth);
                    WMUtil.writeObject(buffer, entry.value, depth);
                    WMUtil.writeObject(buffer, entry.comment, depth);
                },
                (buffer, depth) -> new BoolSetting(
                        readDescription(buffer, depth),
                        readBooleanValue(buffer, depth),
                        readDescription(buffer, depth)));
        WMUtil.registerType(FloatSetting.class,
                (buffer, entry, depth) -> {
                    WMUtil.writeObject(buffer, entry.settingName, depth);
                    WMUtil.writeObject(buffer, entry.value, depth);
                    WMUtil.writeObject(buffer, entry.comment, depth);
                },
                (buffer, depth) -> new FloatSetting(
                        readDescription(buffer, depth),
                        readFloatValue(buffer, depth),
                        readDescription(buffer, depth)));
    }

    private static int readIntValue(final ByteBuf buffer, final int depth) {
        Object value = WMUtil.readObject(buffer, depth);
        if (!(value instanceof Integer)) throw new IllegalArgumentException("Invalid synced int setting value");
        return (Integer) value;
    }

    private static boolean readBooleanValue(final ByteBuf buffer, final int depth) {
        Object value = WMUtil.readObject(buffer, depth);
        if (!(value instanceof Boolean)) throw new IllegalArgumentException("Invalid synced boolean setting value");
        return (Boolean) value;
    }

    private static float readFloatValue(final ByteBuf buffer, final int depth) {
        Object value = WMUtil.readObject(buffer, depth);
        if (!(value instanceof Float)) throw new IllegalArgumentException("Invalid synced float setting value");
        return (Float) value;
    }

    private static String readDescription(final ByteBuf buffer, final int depth) {
        Object description = WMUtil.readObject(buffer, depth);
        if (description != null && !(description instanceof String)) {
            throw new IllegalArgumentException("Invalid synced setting description");
        }
        return (String) description;
    }

    public void postLoadConfig() {
        if (builder == null) return; // Probably temporary synced config - do not sync!

        cannonDoesBlockDamage.value = cannonDoesBlockDamage.configValue.get();
        dynamiteDoesBlockDamage.value = dynamiteDoesBlockDamage.configValue.get();
        mortarDoesBlockDamage.value = mortarDoesBlockDamage.configValue.get();
        canThrowKnife.value = canThrowKnife.configValue.get();
        canThrowSpear.value = canThrowSpear.configValue.get();
        allCanPickup.value = allCanPickup.configValue.get();
        guiOverlayReloaded.value = guiOverlayReloaded.configValue.get();
        itemModelForEntity.value = itemModelForEntity.configValue.get();
        legacyCannonModel.value = legacyCannonModel.configValue.get();
        enableLootTables.value = enableLootTables.configValue.get();
        zombiesSpawnWithWeapons.value = zombiesSpawnWithWeapons.configValue.get();
        keepMusketBayonetEnchantments.value = keepMusketBayonetEnchantments.configValue.get();
        syncAllBools(enableSettings);
        syncAllInts(reloadTimeSettings);
        syncAllFloats(meleeDamageSettings);
        syncAllFloats(projectileDamageSettings);
        syncAllFloats(meleeAttackSpeedSettings);
        syncAllFloats(meleeKnockbackSettings);
        syncAllFloats(meleeReachSettings);
        syncAllFloats(projectileSpeedSettings);
        syncAllFloats(projectileInaccuracySettings);
        syncAllFloats(explosionSizeSettings);
        syncAllInts(weaponCooldownSettings);
        syncAllInts(fireDurationSettings);
    }

    public void addEnableSetting(String weapon) {
        enableSettings.put(weapon, new BoolSetting(weapon, true));
    }

    public void addReloadTimeSetting(String weapon, int defaulttime) {
        reloadTimeSettings.put(weapon, new IntSetting(weapon, defaulttime));
    }

    public void addMeleeDamageSetting(String weapon, float defaultMultiplier) {
        meleeDamageSettings.put(weapon, new FloatSetting(weapon, defaultMultiplier));
    }

    public void addProjectileDamageSetting(String weapon, float defaultDamage,
                                           String description) {
        projectileDamageSettings.put(weapon, new FloatSetting(weapon, defaultDamage, description));
    }

    public void addProjectileSpeedSetting(String weapon, float defaultSpeed) {
        projectileSpeedSettings.put(weapon, new FloatSetting(weapon, defaultSpeed));
    }

    public void addProjectileInaccuracySetting(String weapon, float defaultInaccuracy) {
        projectileInaccuracySettings.put(weapon, new FloatSetting(weapon, defaultInaccuracy));
    }

    public void addMeleeAttackSpeedSetting(String weapon, float defaultMultiplier) {
        meleeAttackSpeedSettings.put(weapon, new FloatSetting(weapon, defaultMultiplier));
    }

    public void addMeleeKnockbackSetting(String weapon, float defaultMultiplier) {
        meleeKnockbackSettings.put(weapon, new FloatSetting(weapon, defaultMultiplier));
    }

    public void addMeleeReachSetting(String weapon, float defaultReach) {
        meleeReachSettings.put(weapon, new FloatSetting(weapon, defaultReach));
    }

    public void addExplosionSizeSetting(String weapon, float defaultSize) {
        explosionSizeSettings.put(weapon, new FloatSetting(weapon, defaultSize));
    }

    public void addWeaponCooldownSetting(String weapon, int defaultTicks) {
        weaponCooldownSettings.put(weapon, new IntSetting(weapon, defaultTicks));
    }

    public void addFireDurationSetting(String weapon, int defaultTicks) {
        fireDurationSettings.put(weapon, new IntSetting(weapon, defaultTicks));
    }

    public boolean isEnabled(String weapon) {
        BoolSetting s = enableSettings.get(weapon);
        return s == null || s.value;
    }

    public int getReloadTime(String weapon) {
        IntSetting s = reloadTimeSettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    public float getProjectileDamage(final String weapon) {
        FloatSetting s = projectileDamageSettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    public float getMeleeDamage(final String weapon) {
        FloatSetting s = meleeDamageSettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    public float getProjectileSpeed(final String weapon) {
        FloatSetting s = projectileSpeedSettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    public float getProjectileInaccuracy(final String weapon) {
        FloatSetting s = projectileInaccuracySettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    public float getMeleeAttackSpeed(final String weapon) {
        FloatSetting s = meleeAttackSpeedSettings.get(weapon);
        return (s == null) ? 1 : s.value;
    }

    public float getMeleeKnockback(final String weapon) {
        FloatSetting s = meleeKnockbackSettings.get(weapon);
        return (s == null) ? 1 : s.value;
    }

    public float getMeleeReach(final String weapon) {
        FloatSetting s = meleeReachSettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    public float getExplosionSize(final String weapon) {
        FloatSetting s = explosionSizeSettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    public int getWeaponCooldown(final String weapon) {
        IntSetting s = weaponCooldownSettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    public int getFireDuration(final String weapon) {
        IntSetting s = fireDurationSettings.get(weapon);
        return (s == null) ? 0 : s.value;
    }

    private void defineAllInts(Map<String, IntSetting> settings) {
        for (IntSetting s : settings.values()) {
            if (s.comment != null) builder.comment(s.comment);
            s.configValue = builder.define(s.settingName, s.value);
        }
    }

    private void defineAllBools(Map<String, BoolSetting> settings) {
        for (BoolSetting s : settings.values()) {
            if (s.comment != null) builder.comment(s.comment);
            s.configValue = builder.define(s.settingName, s.value);
        }
    }

    private void defineAllFloats(Map<String, FloatSetting> settings) {
        for (FloatSetting s : settings.values()) {
            if (s.comment != null) builder.comment(s.comment);
            s.configValue = builder.define(s.settingName, (double) s.value);
        }
    }

    private void syncAllInts(Map<String, IntSetting> settings) {
        for (IntSetting s : settings.values())
            s.value = s.configValue.get();
    }

    private void syncAllBools(Map<String, BoolSetting> settings) {
        for (BoolSetting s : settings.values())
            s.value = s.configValue.get();
    }

    private void syncAllFloats(Map<String, FloatSetting> settings) {
        for (FloatSetting s : settings.values())
            s.value = s.configValue.get().floatValue();
    }

    public abstract static class Setting<T> {
        ForgeConfigSpec.ConfigValue<T> configValue;
        final String settingName;
        final String comment;

        Setting(String name) {
            this(name, null);
        }

        Setting(String name, String comment) {
            settingName = name;
            this.comment = comment;
        }

        abstract Setting<T> define(ForgeConfigSpec.Builder builder);
    }

    public static class IntSetting extends Setting<Integer> {
        private int value;

        IntSetting(String name, int value) {
            this(name, value, null);
        }

        IntSetting(String name, int value, String comment) {
            super(name, comment);
            this.value = value;
        }

        IntSetting define(ForgeConfigSpec.Builder builder) {
            if (comment != null) builder.comment(comment);
            configValue = builder.define(settingName, value);
            return this;
        }

        public int get() {
            return value;
        }
    }

    public static class BoolSetting extends Setting<Boolean> {
        private boolean value;

        BoolSetting(String name, boolean value) {
            this(name, value, null);
        }

        BoolSetting(String name, boolean value, String comment) {
            super(name, comment);
            this.value = value;
        }

        BoolSetting define(ForgeConfigSpec.Builder builder) {
            if (comment != null) builder.comment(comment);
            configValue = builder.define(settingName, value);
            return this;
        }

        public boolean get() {
            return value;
        }
    }

    public static class FloatSetting extends Setting<Double> {
        private float value;

        FloatSetting(String name, float value) {
            this(name, value, null);
        }

        FloatSetting(String name, float value, String comment) {
            super(name, comment);
            this.value = value;
        }

        FloatSetting define(ForgeConfigSpec.Builder builder) {
            if (comment != null) builder.comment(comment);
            configValue = builder.define(settingName, (double) value);
            return this;
        }

        public float get() {
            return value;
        }
    }

}
