package ckathode.weaponmod;

import ckathode.weaponmod.network.MsgConfig.Synced;
import io.netty.buffer.ByteBuf;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;
import net.minecraftforge.fml.client.event.ConfigChangedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class WeaponModConfig {

    private static final String CATEGORY_SETTINGS = "settings";
    private static final String CATEGORY_ENABLE = "enable";
    private static final String CATEGORY_RELOADTIME = "reloadtime";
    private static final String CATEGORY_MELEE_DAMAGE = "melee_damage";
    private static final String CATEGORY_PROJECTILE_DAMAGE = "projectile_damage";
    private static final String CATEGORY_MELEE_ATTACK_SPEED = "melee_attack_speed";
    private static final String CATEGORY_MELEE_KNOCKBACK = "melee_knockback";
    private static final String CATEGORY_MELEE_REACH = "melee_reach";
    private static final String CATEGORY_PROJECTILE_SPEED = "projectile_speed";
    private static final String CATEGORY_PROJECTILE_INACCURACY = "projectile_inaccuracy";
    private static final String CATEGORY_EXPLOSION_SIZE = "explosion_size";
    private static final String CATEGORY_WEAPON_COOLDOWN = "weapon_cooldown";
    private static final String CATEGORY_FIRE_DURATION = "fire_duration";
    private static final String CATEGORY_DATAWATCHER = "datawatcher";

    private static WeaponModConfig instance;

    private final Configuration config;

    @Synced
    public boolean cannonDoesBlockDamage;
    @Synced
    public boolean dynamiteDoesBlockDamage;
    @Synced
    public boolean mortarDoesBlockDamage;
    @Synced
    public boolean canThrowKnife;
    @Synced
    public boolean canThrowSpear;
    @Synced
    public boolean allCanPickup;
    public boolean guiOverlayReloaded;
    public boolean itemModelForEntity;
    public boolean legacyCannonModel;
    public boolean enableLootTables;
    public boolean zombiesSpawnWithWeapons;
    @Synced
    public boolean keepMusketBayonetEnchantments;
    @Synced
    private Map<String, Boolean> enableSettings;
    @Synced
    private Map<String, Integer> reloadTimeSettings;
    @Synced
    private Map<String, FloatEntry> meleeDamageSettings;
    @Synced
    private Map<String, FloatEntry> projectileDamageSettings;
    @Synced
    private Map<String, FloatEntry> meleeAttackSpeedSettings;
    @Synced
    private Map<String, FloatEntry> meleeKnockbackSettings;
    @Synced
    private Map<String, FloatEntry> meleeReachSettings;
    @Synced
    private Map<String, FloatEntry> projectileSpeedSettings;
    @Synced
    private Map<String, FloatEntry> projectileInaccuracySettings;
    @Synced
    private Map<String, FloatEntry> explosionSizeSettings;
    @Synced
    private Map<String, Integer> weaponCooldownSettings;
    @Synced
    private Map<String, Integer> fireDurationSettings;
    @Synced
    private Map<String, Integer> dataWatcherIds;

    public WeaponModConfig(final Configuration configuration) {
        instance = this;
        config = configuration;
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
        dataWatcherIds = new LinkedHashMap<>();
    }

    public WeaponModConfig(final WeaponModConfig client, final Map<String, Object> synced) {
        if (client == null) throw new IllegalArgumentException("Client config must not be null");
        if (synced == null) throw new IllegalArgumentException("Synced config must not be null");
        config = null;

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

    public void addEnableSetting(final String weapon) {
        enableSettings.put(weapon + ".enabled", true);
    }

    public void addReloadTimeSetting(final String weapon, final int defaulttime) {
        reloadTimeSettings.put(weapon + ".reloadtime", defaulttime);
    }

    public void addMeleeDamageSetting(final String weapon, final float defaultMultiplier) {
        meleeDamageSettings.put(weapon, new FloatEntry(defaultMultiplier,
                "Multiplier applied to this weapon's complete melee damage " +
                "(base damage plus tool-material damage)."));
    }

    public void addProjectileDamageSetting(final String weapon, final float defaultDamage,
                                           final String description) {
        projectileDamageSettings.put(weapon, new FloatEntry(defaultDamage, description));
    }

    public void addProjectileSpeedSetting(final String weapon, final float defaultSpeed) {
        projectileSpeedSettings.put(weapon, new FloatEntry(defaultSpeed,
                "Projectile launch speed."));
    }

    public void addProjectileInaccuracySetting(final String weapon, final float defaultInaccuracy) {
        projectileInaccuracySettings.put(weapon, new FloatEntry(defaultInaccuracy,
                "Projectile spread/deviation."));
    }

    public void addMeleeAttackSpeedSetting(final String weapon, final float defaultMultiplier) {
        meleeAttackSpeedSettings.put(weapon, new FloatEntry(defaultMultiplier,
                "Melee attack-speed multiplier; values above 1 make this weapon attack faster."));
    }

    public void addMeleeKnockbackSetting(final String weapon, final float defaultMultiplier) {
        meleeKnockbackSettings.put(weapon, new FloatEntry(defaultMultiplier,
                "Multiplier applied to this weapon's melee knockback."));
    }

    public void addMeleeReachSetting(final String weapon, final float defaultReach) {
        meleeReachSettings.put(weapon, new FloatEntry(defaultReach,
                "Extended melee reach in blocks."));
    }

    public void addExplosionSizeSetting(final String weapon, final float defaultSize) {
        explosionSizeSettings.put(weapon, new FloatEntry(defaultSize,
                "Explosion radius used by this weapon."));
    }

    public void addWeaponCooldownSetting(final String weapon, final int defaultTicks) {
        weaponCooldownSettings.put(weapon, defaultTicks);
    }

    public void addFireDurationSetting(final String weapon, final int defaultTicks) {
        fireDurationSettings.put(weapon, defaultTicks);
    }

    public void addDataWatcherIdSetting(final String desc, final int defaultId) {
        dataWatcherIds.put(desc, defaultId);
    }

    public boolean isEnabled(final String weapon) {
        final Boolean enabled = enableSettings.get(weapon + ".enabled");
        return enabled == null || enabled;
    }

    public int getReloadTime(final String weapon) {
        final Integer reloadTime = reloadTimeSettings.get(weapon + ".reloadtime");
        return reloadTime == null ? 0 : reloadTime;
    }

    public float getProjectileDamage(final String weapon) {
        final FloatEntry entry = projectileDamageSettings.get(weapon);
        return entry == null ? 0 : entry.value;
    }

    public float getMeleeDamage(final String weapon) {
        final FloatEntry entry = meleeDamageSettings.get(weapon);
        return entry == null ? 1 : entry.value;
    }

    public float getProjectileSpeed(final String weapon) {
        final FloatEntry entry = projectileSpeedSettings.get(weapon);
        return entry == null ? 0 : entry.value;
    }

    public float getProjectileInaccuracy(final String weapon) {
        final FloatEntry entry = projectileInaccuracySettings.get(weapon);
        return entry == null ? 0 : entry.value;
    }

    public float getMeleeAttackSpeed(final String weapon) {
        final FloatEntry entry = meleeAttackSpeedSettings.get(weapon);
        return entry == null ? 1 : entry.value;
    }

    public float getMeleeKnockback(final String weapon) {
        final FloatEntry entry = meleeKnockbackSettings.get(weapon);
        return entry == null ? 1 : entry.value;
    }

    public float getMeleeReach(final String weapon) {
        final FloatEntry entry = meleeReachSettings.get(weapon);
        return entry == null ? 0 : entry.value;
    }

    public float getExplosionSize(final String weapon) {
        final FloatEntry entry = explosionSizeSettings.get(weapon);
        return entry == null ? 0 : entry.value;
    }

    public int getWeaponCooldown(final String weapon) {
        final Integer ticks = weaponCooldownSettings.get(weapon);
        return ticks == null ? 0 : ticks;
    }

    public int getFireDuration(final String weapon) {
        final Integer ticks = fireDurationSettings.get(weapon);
        return ticks == null ? 0 : ticks;
    }

    public int getDataWatcherId(final String desc) {
        final Integer id = dataWatcherIds.get(desc);
        return id == null ? 0 : id;
    }

    public void init() {
        syncConfig(true);
        MinecraftForge.EVENT_BUS.register(this);
    }

    public void syncConfig(boolean load) {
        if (config == null) return; // Probably temporary synced config - do not sync!

        if (load) config.load();

        config.addCustomCategoryComment(CATEGORY_SETTINGS,
                "Miscellaneous mod settings");
        config.addCustomCategoryComment(CATEGORY_ENABLE,
                "Enable or disable certain weapons " +
                "(only disables their recipes; they are still obtainable " +
                "through Creative mode!)");
        config.addCustomCategoryComment(CATEGORY_PROJECTILE_DAMAGE,
                "Base or extra projectile damage. The formula differs by weapon. " +
                "Check each property's description for the exact formula.");
        config.addCustomCategoryComment(CATEGORY_MELEE_DAMAGE,
                "Multipliers for melee weapons. The final damage is " +
                "(weapon base damage + tool-material damage) multiplied by this value.");
        config.addCustomCategoryComment(CATEGORY_PROJECTILE_SPEED,
                "Projectile launch speed.");
        config.addCustomCategoryComment(CATEGORY_PROJECTILE_INACCURACY,
                "Projectile spread or deviation.");
        config.addCustomCategoryComment(CATEGORY_MELEE_ATTACK_SPEED,
                "Multipliers for melee attack speed; values above 1 attack faster.");
        config.addCustomCategoryComment(CATEGORY_MELEE_KNOCKBACK,
                "Multipliers for melee knockback.");
        config.addCustomCategoryComment(CATEGORY_MELEE_REACH,
                "Extended melee reach in blocks.");
        config.addCustomCategoryComment(CATEGORY_EXPLOSION_SIZE,
                "Explosion radii for explosive weapons.");
        config.addCustomCategoryComment(CATEGORY_WEAPON_COOLDOWN,
                "Cooldown durations in ticks.");
        config.addCustomCategoryComment(CATEGORY_FIRE_DURATION,
                "Base fire durations in ticks.");
        config.addCustomCategoryComment(CATEGORY_RELOADTIME,
                "The reload durations of the reloadable weapons");
        config.addCustomCategoryComment(CATEGORY_DATAWATCHER,
                "Data Watcher IDs - if your game crashes because there " +
                "is a conflict with another mod's Data Watcher " +
                "entries, you can fix it here by changing the ID(s)!");

        config.setCategoryRequiresMcRestart(CATEGORY_ENABLE, true);
        config.setCategoryRequiresWorldRestart(CATEGORY_ENABLE, true);
        config.setCategoryRequiresMcRestart(CATEGORY_RELOADTIME, true);
        config.setCategoryRequiresWorldRestart(CATEGORY_RELOADTIME, true);
        config.setCategoryRequiresMcRestart(CATEGORY_DATAWATCHER, true);
        config.setCategoryRequiresWorldRestart(CATEGORY_DATAWATCHER, true);

        cannonDoesBlockDamage = config.get(CATEGORY_SETTINGS, "cannon-block-damage", true).getBoolean(true);
        dynamiteDoesBlockDamage = config.get(CATEGORY_SETTINGS, "dynamite-block-damage", true).getBoolean(true);
        mortarDoesBlockDamage = config.get(CATEGORY_SETTINGS, "mortar-block-damage", true).getBoolean(true);
        canThrowKnife = config.get(CATEGORY_SETTINGS, "can-throw-knife", true).getBoolean(true);
        canThrowSpear = config.get(CATEGORY_SETTINGS, "can-throw-spear", true).getBoolean(true);
        allCanPickup = config.get(CATEGORY_SETTINGS, "pickup-all", true,
                "Change this to 'false' to allow only the thrower/shooter of the projectile to " +
                "pick the item up. If set to 'true' everyone can pick the item up.").getBoolean(true);
        guiOverlayReloaded = config.get(CATEGORY_SETTINGS, "reload-progress", true,
                "Show reload progress in hotbar.").getBoolean(true);
        itemModelForEntity = config.get(CATEGORY_SETTINGS, "render-entity-model", true,
                "Item model for entity (knife, spear, etc).").getBoolean(true);
        legacyCannonModel = config.get(CATEGORY_SETTINGS, "legacy-cannon-model", false,
                "Changes the cannon to the legacy model from older versions of BWM!").getBoolean(true);
        enableLootTables = config.get(CATEGORY_SETTINGS, "enable-loot-tables", true,
                "Weapons can sometimes be found in loot chests.").getBoolean(true);
        zombiesSpawnWithWeapons = config.get(CATEGORY_SETTINGS, "zombies-spawn-with-weapons", true,
                "Zombies sometimes hold this mod's weapons when they spawn.").getBoolean(true);
        keepMusketBayonetEnchantments = config.get(CATEGORY_SETTINGS, "keep-musket-bayonet-enchantments", false,
                "Keep applicable enchantments and NBT data when a musket or its bayonet breaks.").getBoolean(false);

        syncBooleanSettings(CATEGORY_ENABLE, enableSettings);
        syncIntSettings(CATEGORY_RELOADTIME, reloadTimeSettings);
        syncFloatSettings(CATEGORY_PROJECTILE_DAMAGE, projectileDamageSettings);
        syncFloatSettings(CATEGORY_MELEE_DAMAGE, meleeDamageSettings);
        syncFloatSettings(CATEGORY_PROJECTILE_SPEED, projectileSpeedSettings);
        syncFloatSettings(CATEGORY_PROJECTILE_INACCURACY, projectileInaccuracySettings);
        syncFloatSettings(CATEGORY_MELEE_ATTACK_SPEED, meleeAttackSpeedSettings);
        syncFloatSettings(CATEGORY_MELEE_KNOCKBACK, meleeKnockbackSettings);
        syncFloatSettings(CATEGORY_MELEE_REACH, meleeReachSettings);
        syncFloatSettings(CATEGORY_EXPLOSION_SIZE, explosionSizeSettings);
        syncIntSettings(CATEGORY_WEAPON_COOLDOWN, weaponCooldownSettings);
        syncIntSettings(CATEGORY_FIRE_DURATION, fireDurationSettings);
        syncIntSettings(CATEGORY_DATAWATCHER, dataWatcherIds);

        if (config.hasChanged()) config.save();
    }

    private void syncBooleanSettings(final String category, final Map<String, Boolean> settings) {
        for (final Map.Entry<String, Boolean> entry : settings.entrySet()) {
            entry.setValue(config.get(category, entry.getKey(), entry.getValue()).getBoolean(entry.getValue()));
        }
    }

    private void syncIntSettings(final String category, final Map<String, Integer> settings) {
        for (final Map.Entry<String, Integer> entry : settings.entrySet()) {
            entry.setValue(config.get(category, entry.getKey(), entry.getValue()).getInt(entry.getValue()));
        }
    }

    private void syncFloatSettings(final String category, final Map<String, FloatEntry> settings) {
        for (final Map.Entry<String, FloatEntry> entry : settings.entrySet()) {
            final FloatEntry floatEntry = entry.getValue();
            floatEntry.value = (float) config
                    .get(category, entry.getKey(), floatEntry.value, floatEntry.description)
                    .getDouble(floatEntry.value);
        }
    }

    private static class FloatEntry {
        float value;
        final String description;

        FloatEntry(final float value, final String description) {
            this.value = value;
            this.description = description;
        }
    }

    static {
        WMUtil.registerType(FloatEntry.class,
                (buffer, entry, depth) -> {
                    WMUtil.writeObject(buffer, entry.value, depth);
                    WMUtil.writeObject(buffer, entry.description, depth);
                },
                (buffer, depth) -> new FloatEntry(
                        readFloatValue(buffer, depth),
                        readFloatDescription(buffer, depth)));
    }

    private static float readFloatValue(final ByteBuf buffer, final int depth) {
        Object value = WMUtil.readObject(buffer, depth);
        if (!(value instanceof Float)) throw new IllegalArgumentException("Invalid synced float setting value");
        return (Float) value;
    }

    private static String readFloatDescription(final ByteBuf buffer, final int depth) {
        Object description = WMUtil.readObject(buffer, depth);
        if (!(description instanceof String)) {
            throw new IllegalArgumentException("Invalid synced float setting description");
        }
        return (String) description;
    }

    @SubscribeEvent
    public void onConfigChanged(ConfigChangedEvent.OnConfigChangedEvent e) {
        if (BalkonsWeaponMod.MOD_ID.equals(e.modID)) {
            syncConfig(false);
        }
    }

    public static class GuiFactory implements IModGuiFactory {

        @Override
        public void initialize(Minecraft minecraft) {
        }

        @Override
        public Class<? extends GuiScreen> mainConfigGuiClass() {
            return WMGUIConfig.class;
        }

        @Override
        public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
            return null;
        }

        @Override
        public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement runtimeOptionCategoryElement) {
            return null;
        }

    }

    public static class WMGUIConfig extends GuiConfig {

        public WMGUIConfig(GuiScreen parentScreen) {
            this(instance.config, parentScreen);
        }

        public WMGUIConfig(Configuration config, GuiScreen parentScreen) {
            super(parentScreen,
                    config.getCategoryNames().stream().sorted()
                            .map(c -> new ConfigElement(config.getCategory(c)))
                            .collect(Collectors.toList()),
                    BalkonsWeaponMod.MOD_ID, false, false,
                    BalkonsWeaponMod.MOD_NAME + " configuration");
        }

    }

}
