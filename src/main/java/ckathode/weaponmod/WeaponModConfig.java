package ckathode.weaponmod;

import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

public class WeaponModConfig {

    private final ForgeConfigSpec.Builder builder;
    public ForgeConfigSpec.BooleanValue cannonDoesBlockDamage;
    public ForgeConfigSpec.BooleanValue dynamiteDoesBlockDamage;
    public ForgeConfigSpec.BooleanValue mortarDoesBlockDamage;
    public ForgeConfigSpec.BooleanValue canThrowKnife;
    public ForgeConfigSpec.BooleanValue canThrowSpear;
    public ForgeConfigSpec.BooleanValue allCanPickup;
    public ForgeConfigSpec.BooleanValue guiOverlayReloaded;
    public ForgeConfigSpec.BooleanValue itemModelForEntity;
    public ForgeConfigSpec.BooleanValue legacyCannonModel;
    public ForgeConfigSpec.BooleanValue enableLootTables;
    public ForgeConfigSpec.BooleanValue zombiesSpawnWithWeapons;
    public ForgeConfigSpec.BooleanValue keepMusketBayonetEnchantments;
    private final Map<String, BoolSetting> enableSettings;
    private final Map<String, IntSetting> reloadTimeSettings;
    private final Map<String, FloatSetting> meleeDamageSettings;
    private final Map<String, FloatSetting> projectileDamageSettings;
    private final Map<String, FloatSetting> meleeAttackSpeedSettings;
    private final Map<String, FloatSetting> meleeKnockbackSettings;
    private final Map<String, FloatSetting> meleeReachSettings;
    private final Map<String, FloatSetting> projectileSpeedSettings;
    private final Map<String, FloatSetting> projectileInaccuracySettings;
    private final Map<String, FloatSetting> explosionSizeSettings;
    private final Map<String, IntSetting> weaponCooldownSettings;
    private final Map<String, IntSetting> fireDurationSettings;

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
        cannonDoesBlockDamage = builder
                .define("cannon-block-damage", true);
        dynamiteDoesBlockDamage = builder
                .define("dynamite-block-damage", true);
        mortarDoesBlockDamage = builder
                .define("mortar-block-damage", true);
        canThrowKnife = builder
                .define("can-throw-knife", true);
        canThrowSpear = builder
                .define("can-throw-spear", true);
        allCanPickup = builder
                .comment("Change this to 'false' to allow only the thrower/shooter of the projectile to " +
                         "pick the item up. If set to 'true' everyone can pick the item up.")
                .define("pickup-all", true);
        guiOverlayReloaded = builder
                .comment("Show reload progress in hotbar.")
                .define("reload-progress", true);
        itemModelForEntity = builder
                .comment("Item model for entity (knife, spear, etc).")
                .define("render-entity-model", true);
        legacyCannonModel = builder
                .comment("Changes the cannon to the legacy model from older versions of BWM!")
                .define("legacy-cannon-model", false);
        enableLootTables = builder
                .comment("Weapons can sometimes be found in loot chests.")
                .define("enable-loot-tables", true);
        zombiesSpawnWithWeapons = builder
                .comment("Zombies sometimes hold this mod's weapons when they spawn.")
                .define("zombies-spawn-with-weapons", true);
        keepMusketBayonetEnchantments = builder
                .comment("Keep applicable enchantments and NBT data when a musket or its bayonet breaks.")
                .define("keep-musket-bayonet-enchantments", false);
        builder.pop();

        context.registerConfig(ModConfig.Type.COMMON, builder.build());
    }

    public void postLoadConfig() {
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
            s.configValue = builder.define(s.settingName, s.value);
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
            s.value = s.configValue.get();
    }

    private abstract static class Setting<T> {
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
    }

    private static class IntSetting extends Setting<Integer> {
        int value;

        IntSetting(String name, int value) {
            super(name);
            this.value = value;
        }
    }

    private static class BoolSetting extends Setting<Boolean> {
        boolean value;

        BoolSetting(String name, boolean value) {
            super(name);
            this.value = value;
        }
    }

    private static class FloatSetting extends Setting<Float> {
        float value;

        FloatSetting(String name, float value) {
            this(name, value, null);
        }

        FloatSetting(String name, float value, String comment) {
            super(name, comment);
            this.value = value;
        }
    }

}
