package ckathode.weaponmod;

import ckathode.weaponmod.network.MsgConfig;
import ckathode.weaponmod.network.MsgConfig.Synced;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Category;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.Excluded;
import me.shedaniel.autoconfig.annotation.ConfigEntry.Gui.RequiresRestart;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Jankson;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.JsonObject;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.JsonPrimitive;

import static ckathode.weaponmod.BalkonsWeaponMod.MOD_ID;

@Config(name = MOD_ID)
@SuppressWarnings("FieldMayBeFinal")
public class WeaponModConfig implements ConfigData {

    @Excluded
    @Category("settings")
    private static WeaponModConfig syncedConfig;

    @Synced
    @Category("settings")
    @Comment("Whether the cannon should do block damage.")
    public volatile boolean cannonDoesBlockDamage = true;
    @Synced
    @Category("settings")
    @Comment("Whether dynamite should do block damage.")
    public volatile boolean dynamiteDoesBlockDamage = true;
    @Synced
    @Category("settings")
    @Comment("Whether the mortar should do block damage.")
    public volatile boolean mortarDoesBlockDamage = true;
    @Synced
    @Category("settings")
    @Comment("Whether the knife can be thrown.")
    public volatile boolean canThrowKnife = true;
    @Synced
    @Category("settings")
    @Comment("Whether the spear can be thrown.")
    public volatile boolean canThrowSpear = true;
    @Synced
    @Category("settings")
    @Comment("Change this to 'false' to allow only the thrower/shooter of the projectile to " +
             "pick the item up. If set to 'true' everyone can pick the item up.")
    public volatile boolean allCanPickup = true;
    @Category("settings")
    @Comment("Show reload progress in hotbar.")
    public volatile boolean guiOverlayReloaded = true;
    @Category("settings")
    @Comment("Item model for entity (knife, spear, etc).")
    public volatile boolean itemModelForEntity = true;
    @Category("settings")
    @Comment("Changes the cannon to the legacy model from older versions of BWM!")
    public volatile boolean legacyCannonModel = false;
    @Category("settings")
    @Comment("Weapons can sometimes be found in loot chests.")
    public volatile boolean enableLootTables = true;
    @Category("settings")
    @Comment("Zombies sometimes hold this mod's weapons when they spawn.")
    public volatile boolean zombiesSpawnWithWeapons = true;
    @Synced
    @Category("settings")
    @Comment("Keep applicable enchantments and NBT data when a musket or its bayonet breaks.")
    public volatile boolean keepMusketBayonetEnchantments = false;

    @Synced
    @Category("enable")
    @StringBooleanMap
    @Comment("Enable/disable recipes for the different weapons (only works in Forge).")
    private volatile Map<String, Boolean> enableSettings = new HashMap<>();

    @Synced
    @Category("reloadTimes")
    @StringIntMap
    @Comment("Change the reload times of the different weapons.")
    private volatile Map<String, Integer> reloadTimeSettings = new HashMap<>();

    @Synced
    @Category("meleeDamages")
    @StringFloatMap
    @RequiresRestart
    @Comment("Multipliers for melee weapons. The final damage is " +
             "(weapon base damage + tool-material damage) multiplied by this value.")
    private volatile Map<String, Float> meleeDamageSettings = new HashMap<>();

    @Synced
    @Category("projectileDamages")
    @StringCommentedFloatMap
    // No comment here: takes precedence over the tooltips in the Gui
    // @Comment("Base or extra projectile damage. The formula differs by weapon. " +
    //          "Check each property's description for the exact formula.")
    private volatile Map<String, CommentedFloat> projectileDamageSettings = new String2CommentedFloatMap();

    @Synced
    @Category("meleeAttackSpeeds")
    @StringFloatMap
    @RequiresRestart
    @Comment("Multipliers for melee attack speed; values above 1 attack faster.")
    private volatile Map<String, Float> meleeAttackSpeedSettings = new HashMap<>();

    @Synced
    @Category("meleeKnockbacks")
    @StringFloatMap
    @RequiresRestart
    @Comment("Multipliers for melee knockback.")
    private volatile Map<String, Float> meleeKnockbackSettings = new HashMap<>();

    @Synced
    @Category("meleeReaches")
    @StringFloatMap
    @RequiresRestart
    @Comment("Extended melee reach in blocks.")
    private volatile Map<String, Float> meleeReachSettings = new HashMap<>();

    @Synced
    @Category("projectileSpeeds")
    @StringFloatMap
    @Comment("Projectile launch speed.")
    private volatile Map<String, Float> projectileSpeedSettings = new HashMap<>();

    @Synced
    @Category("projectileInaccuracies")
    @StringFloatMap
    @Comment("Projectile spread or deviation.")
    private volatile Map<String, Float> projectileInaccuracySettings = new HashMap<>();

    @Synced
    @Category("explosionSizes")
    @StringFloatMap
    @Comment("Explosion radii for explosive weapons.")
    private volatile Map<String, Float> explosionSizeSettings = new HashMap<>();

    @Synced
    @Category("weaponCooldowns")
    @StringIntMap
    @Comment("Cooldown durations in ticks.")
    private volatile Map<String, Integer> weaponCooldownSettings = new HashMap<>();

    @Synced
    @Category("fireDurations")
    @StringIntMap
    @Comment("Base fire durations in ticks.")
    private volatile Map<String, Integer> fireDurationSettings = new HashMap<>();

    private WeaponModConfig() {
        addEnableSetting("spear");
        addEnableSetting("halberd");
        addEnableSetting("battleaxe");
        addEnableSetting("knife");
        addEnableSetting("warhammer");
        addEnableSetting("flail");
        addEnableSetting("katana");
        addEnableSetting("boomerang");
        addEnableSetting("firerod");
        addEnableSetting("javelin");
        addEnableSetting("crossbow");
        addEnableSetting("blowgun");
        addEnableSetting("musket");
        addEnableSetting("blunderbuss");
        addEnableSetting("flintlock");
        addEnableSetting("dynamite");
        addEnableSetting("cannon");
        addEnableSetting("dummy");
        addEnableSetting("mortar");

        addReloadTimeSetting("musket", 30);
        addReloadTimeSetting("crossbow", 15);
        addReloadTimeSetting("blowgun", 10);
        addReloadTimeSetting("blunderbuss", 20);
        addReloadTimeSetting("flintlock", 15);
        addReloadTimeSetting("mortar", 50);

        addProjectileDamageSetting("musket", 20,
                "Direct damage dealt by musket bullets.");
        addProjectileDamageSetting("crossbow", 4,
                "Crossbow damage multiplier: total projectile velocity multiplied by this value.");
        addProjectileDamageSetting("blowgun", 1,
                "Direct damage dealt by blowgun darts.");
        addProjectileDamageSetting("blunderbuss", 4,
                "Direct damage dealt by each blunderbuss pellet.");
        addProjectileDamageSetting("flintlock", -10,
                "Damage offset added to flintlock bullets (this is being added to the musket bullet damage); " +
                "can be negative.");
        addProjectileDamageSetting("mortar", 5,
                "Direct damage dealt by mortar shells.");
        addProjectileDamageSetting("javelin", 3,
                "Javelin damage multiplier: total projectile velocity multiplied by this value.");
        addProjectileDamageSetting("knife", 0,
                "Extra direct damage added to thrown knife damage.");
        addProjectileDamageSetting("spear", 0,
                "Extra direct damage added to thrown spear damage.");
        addProjectileDamageSetting("boomerang", 2,
                "Extra damage offset added to thrown boomerang damage.");
        addProjectileDamageSetting("flail", 0,
                "Extra direct damage added to thrown flail damage.");
        addProjectileDamageSetting("dynamite", 1,
                "Direct damage dealt by dynamite on entity hit.");
        addProjectileDamageSetting("cannon", 30,
                "Direct damage dealt by cannonballs.");

        addProjectileSpeedSetting("musket", 5);
        addProjectileSpeedSetting("crossbow", 5);
        addProjectileSpeedSetting("blowgun", 1.5f);
        addProjectileSpeedSetting("blunderbuss", 5);
        addProjectileSpeedSetting("flintlock", 5);
        addProjectileSpeedSetting("mortar", 1.4f);
        addProjectileSpeedSetting("javelin", 1);
        addProjectileSpeedSetting("knife", 0.8f);
        addProjectileSpeedSetting("spear", 0.8f);
        addProjectileSpeedSetting("boomerang", 1);
        addProjectileSpeedSetting("flail", 0.75f);
        addProjectileSpeedSetting("dynamite", 0.7f);
        addProjectileSpeedSetting("cannon", 2);

        addProjectileInaccuracySetting("musket", 1);
        addProjectileInaccuracySetting("crossbow", 1.5f);
        addProjectileInaccuracySetting("blowgun", 1);
        addProjectileInaccuracySetting("blunderbuss", 15);
        addProjectileInaccuracySetting("flintlock", 4);
        addProjectileInaccuracySetting("mortar", 1);
        addProjectileInaccuracySetting("javelin", 3);
        addProjectileInaccuracySetting("knife", 3);
        addProjectileInaccuracySetting("spear", 3);
        addProjectileInaccuracySetting("boomerang", 5);
        addProjectileInaccuracySetting("flail", 3);
        addProjectileInaccuracySetting("dynamite", 4);
        addProjectileInaccuracySetting("cannon", 2);

        addMeleeDamageSetting("spear", 1);
        addMeleeDamageSetting("halberd", 1);
        addMeleeDamageSetting("battleaxe", 1);
        addMeleeDamageSetting("warhammer", 1);
        addMeleeDamageSetting("knife", 1);
        addMeleeDamageSetting("katana", 1);
        addMeleeDamageSetting("firerod", 1);
        addMeleeDamageSetting("boomerang", 1);
        addMeleeDamageSetting("flail", 1);

        addMeleeAttackSpeedSetting("spear", 1);
        addMeleeAttackSpeedSetting("halberd", 1);
        addMeleeAttackSpeedSetting("battleaxe", 1);
        addMeleeAttackSpeedSetting("warhammer", 1);
        addMeleeAttackSpeedSetting("knife", 1);
        addMeleeAttackSpeedSetting("katana", 1);
        addMeleeAttackSpeedSetting("firerod", 1);
        addMeleeAttackSpeedSetting("boomerang", 1);
        addMeleeAttackSpeedSetting("flail", 1);

        addMeleeKnockbackSetting("spear", 1);
        addMeleeKnockbackSetting("halberd", 1);
        addMeleeKnockbackSetting("battleaxe", 1);
        addMeleeKnockbackSetting("warhammer", 1);
        addMeleeKnockbackSetting("knife", 1);
        addMeleeKnockbackSetting("katana", 1);
        addMeleeKnockbackSetting("firerod", 1);
        addMeleeKnockbackSetting("boomerang", 1);
        addMeleeKnockbackSetting("flail", 1);

        addMeleeReachSetting("spear", 4);
        addMeleeReachSetting("halberd", 4);

        addExplosionSizeSetting("dynamite", 2);
        addExplosionSizeSetting("mortar", 2);
        addExplosionSizeSetting("cannon", 2.5f);
        addExplosionSizeSetting("warhammer", 1);

        addWeaponCooldownSetting("warhammer", 400);

        addFireDurationSetting("firerod", 12);
    }

    private WeaponModConfig(final WeaponModConfig client, final Map<String, Object> synced) {
        if (client == null) throw new IllegalArgumentException("Client config must not be null");
        if (synced == null) throw new IllegalArgumentException("Synced config must not be null");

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

    private void addEnableSetting(String weapon) {
        enableSettings.put(weapon, true);
    }

    public boolean isEnabled(String weapon) {
        Boolean enabled = enableSettings.get(weapon);
        return enabled == null || enabled;
    }

    private void addReloadTimeSetting(String weapon, int defaultTime) {
        reloadTimeSettings.put(weapon, defaultTime);
    }

    public int getReloadTime(String weapon) {
        Integer time = reloadTimeSettings.get(weapon);
        return (time == null) ? 0 : time;
    }

    private void addProjectileDamageSetting(String weapon, float defaultDamage, String comment) {
        projectileDamageSettings.put(weapon, new CommentedFloat(defaultDamage, comment));
    }

    public float getProjectileDamage(String weapon) {
        CommentedFloat dmg = projectileDamageSettings.get(weapon);
        return (dmg == null) ? 0 : dmg.value;
    }

    private void addProjectileSpeedSetting(String weapon, float defaultSpeed) {
        projectileSpeedSettings.put(weapon, defaultSpeed);
    }

    public float getProjectileSpeed(String weapon) {
        Float speed = projectileSpeedSettings.get(weapon);
        return (speed == null) ? 0 : speed;
    }

    private void addProjectileInaccuracySetting(String weapon, float defaultInacc) {
        projectileInaccuracySettings.put(weapon, defaultInacc);
    }

    public float getProjectileInaccuracy(String weapon) {
        Float inacc = projectileInaccuracySettings.get(weapon);
        return (inacc == null) ? 0 : inacc;
    }

    private void addMeleeDamageSetting(String weapon, float defaultDamage) {
        meleeDamageSettings.put(weapon, defaultDamage);
    }

    public float getMeleeDamage(String weapon) {
        Float dmg = meleeDamageSettings.get(weapon);
        return (dmg == null) ? 0 : dmg;
    }

    private void addMeleeAttackSpeedSetting(String weapon, float defaultSpeed) {
        meleeAttackSpeedSettings.put(weapon, defaultSpeed);
    }

    public float getMeleeAttackSpeed(String weapon) {
        Float speed = meleeAttackSpeedSettings.get(weapon);
        return (speed == null) ? 0 : speed;
    }

    private void addMeleeKnockbackSetting(String weapon, float defaultKnockback) {
        meleeKnockbackSettings.put(weapon, defaultKnockback);
    }

    public float getMeleeKnockback(String weapon) {
        Float kb = meleeKnockbackSettings.get(weapon);
        return (kb == null) ? 0 : kb;
    }

    private void addMeleeReachSetting(String weapon, float defaultReach) {
        meleeReachSettings.put(weapon, defaultReach);
    }

    public float getMeleeReach(String weapon) {
        Float reach = meleeReachSettings.get(weapon);
        return (reach == null) ? 0 : reach;
    }

    private void addExplosionSizeSetting(String weapon, float defaultSize) {
        explosionSizeSettings.put(weapon, defaultSize);
    }

    public float getExplosionSize(String weapon) {
        Float size = explosionSizeSettings.get(weapon);
        return (size == null) ? 0 : size;
    }

    private void addWeaponCooldownSetting(String weapon, int defaultCooldown) {
        weaponCooldownSettings.put(weapon, defaultCooldown);
    }

    public int getWeaponCooldown(String weapon) {
        Integer cd = weaponCooldownSettings.get(weapon);
        return (cd == null) ? 0 : cd;
    }

    private void addFireDurationSetting(String weapon, int defaultDuration) {
        fireDurationSettings.put(weapon, defaultDuration);
    }

    public int getFireDuration(String weapon) {
        Integer duration = fireDurationSettings.get(weapon);
        return (duration == null) ? 0 : duration;
    }

    public static WeaponModConfig getLocalConfig() {
        return AutoConfig.getConfigHolder(WeaponModConfig.class).getConfig();
    }

    public static WeaponModConfig get() {
        return syncedConfig != null ? syncedConfig : getLocalConfig();
    }

    public static void setSyncedConfig(Map<String, Object> syncedConfig) {
        if (syncedConfig == null) {
            WeaponModConfig.syncedConfig = null;
        } else {
            WeaponModConfig localConfig = getLocalConfig();
            if (localConfig == null)
                throw new IllegalStateException("Local config has not been initialized");
            WeaponModConfig.syncedConfig = new WeaponModConfig(localConfig, syncedConfig);
        }
    }

    public static void init() {
        AutoConfig.register(WeaponModConfig.class, (cfg, clazz) ->
                new JanksonConfigSerializer<>(cfg, clazz, Jankson.builder()
                        .registerSerializer(String2CommentedFloatMap.class, (map, m) -> {
                            JsonObject json = new JsonObject();
                            map.forEach((key, value) ->
                                    json.put(key, new JsonPrimitive(value.value), value.comment));
                            return json;
                        })
                        .registerSerializer(CommentedFloat.class, (o, m) ->
                                new JsonPrimitive(o.value))
                        .registerDeserializer(JsonPrimitive.class, CommentedFloat.class, (o, m) -> {
                            Object value = o.getValue();
                            if (!(value instanceof Number)) {
                                throw new IllegalArgumentException("Expected a numeric projectile damage value");
                            }
                            return new CommentedFloat(((Number) value).floatValue(), "");
                        })
                        .build()));

        WMUtil.registerType(CommentedFloat.class,
                (buffer, entry, depth) -> buffer.writeFloat(entry.value),
                (buffer, depth) -> new CommentedFloat(buffer.readFloat(), null));

        MsgConfig.registerConfig(MOD_ID, WeaponModConfig::getLocalConfig, WeaponModConfig::setSyncedConfig);
    }

    public static class CommentedFloat {
        public final float value;
        public final String comment;

        public CommentedFloat(float value, String comment) {
            this.value = value;
            this.comment = comment;
        }
    }

    private static class String2CommentedFloatMap extends HashMap<String, CommentedFloat> {
        @Override
        public CommentedFloat put(String key, CommentedFloat value) {
            CommentedFloat previous = get(key);
            if (previous != null && (value.comment == null || value.comment.isEmpty())) {
                value = new CommentedFloat(value.value, previous.comment);
            }
            return super.put(key, value);
        }
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface StringBooleanMap {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface StringIntMap {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface StringFloatMap {
    }

    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.FIELD)
    public @interface StringCommentedFloatMap {
    }

}
