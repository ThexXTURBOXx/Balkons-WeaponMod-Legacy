package ckathode.weaponmod;

import ckathode.weaponmod.entity.EntityCannon;
import ckathode.weaponmod.entity.EntityDummy;
import ckathode.weaponmod.entity.projectile.EntityBlowgunDart;
import ckathode.weaponmod.entity.projectile.EntityBlunderShot;
import ckathode.weaponmod.entity.projectile.EntityBoomerang;
import ckathode.weaponmod.entity.projectile.EntityCannonBall;
import ckathode.weaponmod.entity.projectile.EntityCrossbowBolt;
import ckathode.weaponmod.entity.projectile.EntityDynamite;
import ckathode.weaponmod.entity.projectile.EntityFlail;
import ckathode.weaponmod.entity.projectile.EntityJavelin;
import ckathode.weaponmod.entity.projectile.EntityKnife;
import ckathode.weaponmod.entity.projectile.EntityMortarShell;
import ckathode.weaponmod.entity.projectile.EntityMusketBullet;
import ckathode.weaponmod.entity.projectile.EntitySpear;
import ckathode.weaponmod.entity.projectile.dispense.DispenseBlowgunDart;
import ckathode.weaponmod.entity.projectile.dispense.DispenseBlunderShot;
import ckathode.weaponmod.entity.projectile.dispense.DispenseCannonBall;
import ckathode.weaponmod.entity.projectile.dispense.DispenseCrossbowBolt;
import ckathode.weaponmod.entity.projectile.dispense.DispenseDynamite;
import ckathode.weaponmod.entity.projectile.dispense.DispenseJavelin;
import ckathode.weaponmod.entity.projectile.dispense.DispenseMortarShell;
import ckathode.weaponmod.entity.projectile.dispense.DispenseMusketBullet;
import ckathode.weaponmod.item.DartType;
import ckathode.weaponmod.item.ItemBlowgunDart;
import ckathode.weaponmod.item.ItemCannon;
import ckathode.weaponmod.item.ItemDummy;
import ckathode.weaponmod.item.ItemDynamite;
import ckathode.weaponmod.item.ItemFlail;
import ckathode.weaponmod.item.ItemJavelin;
import ckathode.weaponmod.item.ItemMelee;
import ckathode.weaponmod.item.ItemMusket;
import ckathode.weaponmod.item.ItemShooter;
import ckathode.weaponmod.item.WMItem;
import ckathode.weaponmod.network.MsgConfig;
import ckathode.weaponmod.network.WMMessagePipeline;
import java.util.Map;
import net.minecraft.block.BlockDispenser;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.Item.ToolMaterial;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.common.registry.IForgeRegistry;
import net.minecraftforge.oredict.ShapedOreRecipe;
import org.apache.logging.log4j.Logger;

@Mod.EventBusSubscriber
@Mod(modid = BalkonsWeaponMod.MOD_ID, name = BalkonsWeaponMod.MOD_NAME, version = BalkonsWeaponMod.MOD_VERSION,
        updateJSON = BalkonsWeaponMod.UPDATE_JSON, acceptedMinecraftVersions = "@MC_RANGE@",
        guiFactory = "ckathode.weaponmod.WeaponModConfig$GuiFactory")
public class BalkonsWeaponMod {

    public static final String MOD_ID = "@MOD_ID@";
    public static final String MOD_NAME = "@MOD_NAME@";
    public static final String MOD_VERSION = "@MOD_VERSION@";
    public static final String UPDATE_JSON = "@MOD_UPDATE_JSON@";
    @Mod.Instance(MOD_ID)
    public static BalkonsWeaponMod instance;
    public static Logger modLog;
    @SidedProxy(clientSide = "ckathode.weaponmod.WMClientProxy", serverSide = "ckathode.weaponmod.WMCommonProxy")
    public static WMCommonProxy proxy;
    public static ItemJavelin javelin;
    public static ItemMelee spearWood;
    public static ItemMelee spearStone;
    public static ItemMelee spearSteel;
    public static ItemMelee spearDiamond;
    public static ItemMelee spearGold;
    public static ItemMelee halberdWood;
    public static ItemMelee halberdStone;
    public static ItemMelee halberdSteel;
    public static ItemMelee halberdDiamond;
    public static ItemMelee halberdGold;
    public static ItemMelee knifeWood;
    public static ItemMelee knifeStone;
    public static ItemMelee knifeSteel;
    public static ItemMelee knifeDiamond;
    public static ItemMelee knifeGold;
    public static ItemMusket bayonetWood;
    public static ItemMusket bayonetStone;
    public static ItemMusket bayonetSteel;
    public static ItemMusket bayonetDiamond;
    public static ItemMusket bayonetGold;
    public static ItemMusket musket;
    public static WMItem musketBullet;
    public static WMItem gunStock;
    public static WMItem musketIronPart;
    public static ItemMelee battleaxeWood;
    public static ItemMelee battleaxeStone;
    public static ItemMelee battleaxeSteel;
    public static ItemMelee battleaxeDiamond;
    public static ItemMelee battleaxeGold;
    public static ItemMelee warhammerWood;
    public static ItemMelee warhammerStone;
    public static ItemMelee warhammerSteel;
    public static ItemMelee warhammerDiamond;
    public static ItemMelee warhammerGold;
    public static ItemShooter crossbow;
    public static WMItem bolt;
    public static ItemShooter blowgun;
    public static ItemBlowgunDart dart;
    public static ItemDynamite dynamite;
    public static ItemFlail flailWood;
    public static ItemFlail flailStone;
    public static ItemFlail flailSteel;
    public static ItemFlail flailDiamond;
    public static ItemFlail flailGold;
    public static ItemMelee fireRod;
    public static ItemCannon cannon;
    public static WMItem cannonBall;
    public static WMItem blunderShot;
    public static ItemShooter blunderbuss;
    public static WMItem blunderIronPart;
    public static ItemDummy dummy;
    public static ItemMelee boomerangWood;
    public static ItemMelee boomerangStone;
    public static ItemMelee boomerangSteel;
    public static ItemMelee boomerangDiamond;
    public static ItemMelee boomerangGold;
    public static ItemMelee katanaWood;
    public static ItemMelee katanaStone;
    public static ItemMelee katanaSteel;
    public static ItemMelee katanaDiamond;
    public static ItemMelee katanaGold;
    public static ItemShooter flintlockPistol;
    public static WMItem mortarShell;
    public static ItemShooter mortar;
    public static WMItem mortarIronPart;
    @Deprecated // Use config() instead to profit from config syncing
    public WeaponModConfig modConfig;
    private WeaponModConfig syncedConfig;
    public WMMessagePipeline messagePipeline;

    public BalkonsWeaponMod() {
        instance = this;
        MsgConfig.registerConfig(MOD_ID, () -> modConfig, this::setSyncedConfig);
        messagePipeline = new WMMessagePipeline();
        MinecraftForge.EVENT_BUS.register(this);
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }

    public WeaponModConfig config() {
        return syncedConfig != null ? syncedConfig : modConfig;
    }

    public void setSyncedConfig(Map<String, Object> syncedConfig) {
        if (syncedConfig == null) {
            this.syncedConfig = null;
        } else {
            if (modConfig == null)
                throw new IllegalStateException("Local config has not been initialized");
            this.syncedConfig = new WeaponModConfig(modConfig, syncedConfig);
        }
    }

    @Mod.EventHandler
    public void preInitMod(final FMLPreInitializationEvent event) {
        modLog = event.getModLog();

        modConfig = new WeaponModConfig(new Configuration(event.getSuggestedConfigurationFile()));
        modConfig.addEnableSetting("spear");
        modConfig.addEnableSetting("halberd");
        modConfig.addEnableSetting("battleaxe");
        modConfig.addEnableSetting("knife");
        modConfig.addEnableSetting("warhammer");
        modConfig.addEnableSetting("flail");
        modConfig.addEnableSetting("katana");
        modConfig.addEnableSetting("boomerang");
        modConfig.addEnableSetting("firerod");
        modConfig.addEnableSetting("javelin");
        modConfig.addEnableSetting("crossbow");
        modConfig.addEnableSetting("blowgun");
        modConfig.addEnableSetting("musket");
        modConfig.addEnableSetting("blunderbuss");
        modConfig.addEnableSetting("flintlock");
        modConfig.addEnableSetting("dynamite");
        modConfig.addEnableSetting("cannon");
        modConfig.addEnableSetting("dummy");
        modConfig.addEnableSetting("mortar");
        modConfig.addReloadTimeSetting("musket", 30);
        modConfig.addReloadTimeSetting("crossbow", 15);
        modConfig.addReloadTimeSetting("blowgun", 10);
        modConfig.addReloadTimeSetting("blunderbuss", 20);
        modConfig.addReloadTimeSetting("flintlock", 15);
        modConfig.addReloadTimeSetting("mortar", 50);
        modConfig.addProjectileDamageSetting("musket", 20,
                "Direct damage dealt by musket bullets.");
        modConfig.addProjectileDamageSetting("crossbow", 4,
                "Crossbow damage multiplier: total projectile velocity multiplied by this value.");
        modConfig.addProjectileDamageSetting("blowgun", 1,
                "Direct damage dealt by blowgun darts.");
        modConfig.addProjectileDamageSetting("blunderbuss", 4,
                "Direct damage dealt by each blunderbuss pellet.");
        modConfig.addProjectileDamageSetting("flintlock", -10,
                "Damage offset added to flintlock bullets (this is being added to the musket bullet damage); " +
                "can be negative.");
        modConfig.addProjectileDamageSetting("mortar", 5,
                "Direct damage dealt by mortar shells.");
        modConfig.addProjectileDamageSetting("javelin", 3,
                "Javelin damage multiplier: total projectile velocity multiplied by this value.");
        modConfig.addProjectileDamageSetting("knife", 0,
                "Extra direct damage added to thrown knife damage.");
        modConfig.addProjectileDamageSetting("spear", 0,
                "Extra direct damage added to thrown spear damage.");
        modConfig.addProjectileDamageSetting("boomerang", 2,
                "Extra damage offset added to thrown boomerang damage.");
        modConfig.addProjectileDamageSetting("flail", 0,
                "Extra direct damage added to thrown flail damage.");
        modConfig.addProjectileDamageSetting("dynamite", 1,
                "Direct damage dealt by dynamite on entity hit.");
        modConfig.addProjectileDamageSetting("cannon", 30,
                "Direct damage dealt by cannonballs.");
        modConfig.addProjectileSpeedSetting("musket", 5);
        modConfig.addProjectileSpeedSetting("crossbow", 5);
        modConfig.addProjectileSpeedSetting("blowgun", 1.5f);
        modConfig.addProjectileSpeedSetting("blunderbuss", 5);
        modConfig.addProjectileSpeedSetting("flintlock", 5);
        modConfig.addProjectileSpeedSetting("mortar", 1.4f);
        modConfig.addProjectileSpeedSetting("javelin", 1);
        modConfig.addProjectileSpeedSetting("knife", 0.8f);
        modConfig.addProjectileSpeedSetting("spear", 0.8f);
        modConfig.addProjectileSpeedSetting("boomerang", 1);
        modConfig.addProjectileSpeedSetting("flail", 0.75f);
        modConfig.addProjectileSpeedSetting("dynamite", 0.7f);
        modConfig.addProjectileSpeedSetting("cannon", 2);
        modConfig.addProjectileInaccuracySetting("musket", 1);
        modConfig.addProjectileInaccuracySetting("crossbow", 1.5f);
        modConfig.addProjectileInaccuracySetting("blowgun", 1);
        modConfig.addProjectileInaccuracySetting("blunderbuss", 15);
        modConfig.addProjectileInaccuracySetting("flintlock", 4);
        modConfig.addProjectileInaccuracySetting("mortar", 1);
        modConfig.addProjectileInaccuracySetting("javelin", 3);
        modConfig.addProjectileInaccuracySetting("knife", 3);
        modConfig.addProjectileInaccuracySetting("spear", 3);
        modConfig.addProjectileInaccuracySetting("boomerang", 5);
        modConfig.addProjectileInaccuracySetting("flail", 3);
        modConfig.addProjectileInaccuracySetting("dynamite", 4);
        modConfig.addProjectileInaccuracySetting("cannon", 2);
        modConfig.addMeleeDamageSetting("spear", 1);
        modConfig.addMeleeDamageSetting("halberd", 1);
        modConfig.addMeleeDamageSetting("battleaxe", 1);
        modConfig.addMeleeDamageSetting("warhammer", 1);
        modConfig.addMeleeDamageSetting("knife", 1);
        modConfig.addMeleeDamageSetting("katana", 1);
        modConfig.addMeleeDamageSetting("firerod", 1);
        modConfig.addMeleeDamageSetting("boomerang", 1);
        modConfig.addMeleeDamageSetting("flail", 1);
        modConfig.addMeleeAttackSpeedSetting("spear", 1);
        modConfig.addMeleeAttackSpeedSetting("halberd", 1);
        modConfig.addMeleeAttackSpeedSetting("battleaxe", 1);
        modConfig.addMeleeAttackSpeedSetting("warhammer", 1);
        modConfig.addMeleeAttackSpeedSetting("knife", 1);
        modConfig.addMeleeAttackSpeedSetting("katana", 1);
        modConfig.addMeleeAttackSpeedSetting("firerod", 1);
        modConfig.addMeleeAttackSpeedSetting("boomerang", 1);
        modConfig.addMeleeAttackSpeedSetting("flail", 1);
        modConfig.addMeleeKnockbackSetting("spear", 1);
        modConfig.addMeleeKnockbackSetting("halberd", 1);
        modConfig.addMeleeKnockbackSetting("battleaxe", 1);
        modConfig.addMeleeKnockbackSetting("warhammer", 1);
        modConfig.addMeleeKnockbackSetting("knife", 1);
        modConfig.addMeleeKnockbackSetting("katana", 1);
        modConfig.addMeleeKnockbackSetting("firerod", 1);
        modConfig.addMeleeKnockbackSetting("boomerang", 1);
        modConfig.addMeleeKnockbackSetting("flail", 1);
        modConfig.addMeleeReachSetting("spear", 4);
        modConfig.addMeleeReachSetting("halberd", 4);
        modConfig.addExplosionSizeSetting("dynamite", 2);
        modConfig.addExplosionSizeSetting("mortar", 2);
        modConfig.addExplosionSizeSetting("cannon", 2.5f);
        modConfig.addExplosionSizeSetting("warhammer", 1);
        modConfig.addWeaponCooldownSetting("warhammer", 400);
        modConfig.addFireDurationSetting("firerod", 12);
        modConfig.init();

        proxy.registerRenderersEntity(modConfig);
    }

    @Mod.EventHandler
    public void initMod(final FMLInitializationEvent event) {
        messagePipeline.initialize();
        proxy.registerPackets(messagePipeline);
        proxy.registerEventHandlers();
        registerWeapons();
        registerDispenseBehavior();
        registerZombieWeapons();
    }

    @Mod.EventHandler
    public void postInitMod(FMLPostInitializationEvent event) {
        messagePipeline.postInitialize();
    }

    @SubscribeEvent
    public static void registerModels(ModelRegistryEvent event) {
        proxy.registerRenderersItem(instance.modConfig);
    }

    private void registerWeapons() {
        EntityRegistry.registerModEntity(id("spear"), EntitySpear.class, "spear",
                1, this, 64, 20, true);
        EntityRegistry.registerModEntity(id("knife"), EntityKnife.class, "knife",
                2, this, 64, 20, true);
        EntityRegistry.registerModEntity(id("javelin"), EntityJavelin.class, "javelin",
                3, this, 64, 20, true);
        EntityRegistry.registerModEntity(id("bullet"), EntityMusketBullet.class, "bullet",
                4, this, 16, 20, true);
        EntityRegistry.registerModEntity(id("bolt"), EntityCrossbowBolt.class, "bolt",
                5, this, 64, 20, true);
        EntityRegistry.registerModEntity(id("dart"), EntityBlowgunDart.class, "dart",
                6, this, 64, 20, true);
        EntityRegistry.registerModEntity(id("dynamite"), EntityDynamite.class, "dynamite",
                7, this, 64, 20, true);
        EntityRegistry.registerModEntity(id("flail"), EntityFlail.class, "flail",
                8, this, 32, 20, true);
        EntityRegistry.registerModEntity(id("cannon"), EntityCannon.class, "cannon",
                9, this, 64, 128, false);
        EntityRegistry.registerModEntity(id("cannonball"), EntityCannonBall.class,
                "cannonball", 10, this, 64, 20, true);
        EntityRegistry.registerModEntity(id("shot"), EntityBlunderShot.class, "shot",
                11, this, 16, 20, true);
        EntityRegistry.registerModEntity(id("dummy"), EntityDummy.class, "dummy",
                12, this, 64, 20, false);
        EntityRegistry.registerModEntity(id("boomerang"), EntityBoomerang.class,
                "boomerang", 13, this, 64, 20, true);
        EntityRegistry.registerModEntity(id("shell"), EntityMortarShell.class, "shell",
                14, this, 64, 20, true);

        if (modConfig.isEnabled("spear")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(spearWood, "  #", " X ", "X  ",
                    'X', "stickWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearStone, "  #", " X ", "X  ",
                    'X', "stickWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearSteel, "  #", " X ", "X  ",
                    'X', "stickWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearDiamond, "  #", " X ", "X  ",
                    'X', "stickWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearGold, "  #", " X ", "X  ",
                    'X', "stickWood", '#', "ingotGold"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearWood, "#  ", " X ", "  X",
                    'X', "stickWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearStone, "#  ", " X ", "  X",
                    'X', "stickWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearSteel, "#  ", " X ", "  X",
                    'X', "stickWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearDiamond, "#  ", " X ", "  X",
                    'X', "stickWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(spearGold, "#  ", " X ", "  X",
                    'X', "stickWood", '#', "ingotGold"));
            GameRegistry.addSmelting(spearSteel, new ItemStack(Items.field_191525_da), 0.1f);
            GameRegistry.addSmelting(spearGold, new ItemStack(Items.GOLD_NUGGET), 0.1f);
        }
        if (modConfig.isEnabled("halberd")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(halberdWood, " ##", " X#", "X  ",
                    'X', "stickWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(halberdStone, " ##", " X#", "X  ",
                    'X', "stickWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(halberdSteel, " ##", " X#", "X  ",
                    'X', "stickWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(halberdDiamond, " ##", " X#", "X  ",
                    'X', "stickWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(halberdGold, " ##", " X#", "X  ",
                    'X', "stickWood", '#', "ingotGold"));
            GameRegistry.addSmelting(halberdSteel, new ItemStack(Items.field_191525_da), 0.1f);
            GameRegistry.addSmelting(halberdGold, new ItemStack(Items.GOLD_NUGGET), 0.1f);
        }
        if (modConfig.isEnabled("knife")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeWood, "#X",
                    'X', "stickWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeStone, "#X",
                    'X', "stickWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeSteel, "#X",
                    'X', "stickWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeDiamond, "#X",
                    'X', "stickWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeGold, "#X",
                    'X', "stickWood", '#', "ingotGold"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeWood, "#", "X",
                    'X', "stickWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeStone, "#", "X",
                    'X', "stickWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeSteel, "#", "X",
                    'X', "stickWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeDiamond, "#", "X",
                    'X', "stickWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(knifeGold, "#", "X",
                    'X', "stickWood", '#', "ingotGold"));
            GameRegistry.addSmelting(knifeSteel, new ItemStack(Items.field_191525_da), 0.1f);
            GameRegistry.addSmelting(knifeGold, new ItemStack(Items.GOLD_NUGGET), 0.1f);
        }
        if (modConfig.isEnabled("javelin")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(javelin, 4), "  #", " X ", "X  ",
                    'X', "stickWood", '#', Items.FLINT));
        }
        if (modConfig.isEnabled("musket")) {
            if (modConfig.isEnabled("knife")) {
                GameRegistry.addShapelessRecipe(new ItemStack(bayonetWood), knifeWood, musket);
                GameRegistry.addShapelessRecipe(new ItemStack(bayonetStone), knifeStone, musket);
                GameRegistry.addShapelessRecipe(new ItemStack(bayonetSteel), knifeSteel, musket);
                GameRegistry.addShapelessRecipe(new ItemStack(bayonetDiamond), knifeDiamond, musket);
                GameRegistry.addShapelessRecipe(new ItemStack(bayonetGold), knifeGold, musket);
            }
            GameRegistry.addRecipe(new ItemStack(musket), "#", "X",
                    'X', gunStock, '#', musketIronPart);
            GameRegistry.addRecipe(new ShapedOreRecipe(musketIronPart, "XX#", "  X",
                    'X', "ingotIron", '#', Items.FLINT_AND_STEEL));
        }
        if (modConfig.isEnabled("musket") || modConfig.isEnabled("flintlock")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(musketBullet, 8), "X", "#", "O",
                    'X', "ingotIron", '#', "gunpowder", 'O', "paper"));
        }
        if (modConfig.isEnabled("battleaxe")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(battleaxeWood, "###", "#X#", " X ",
                    'X', "stickWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(battleaxeStone, "###", "#X#", " X ",
                    'X', "stickWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(battleaxeSteel, "###", "#X#", " X ",
                    'X', "stickWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(battleaxeDiamond, "###", "#X#", " X ",
                    'X', "stickWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(battleaxeGold, "###", "#X#", " X ",
                    'X', "stickWood", '#', "ingotGold"));
            GameRegistry.addSmelting(battleaxeSteel, new ItemStack(Items.field_191525_da), 0.1f);
            GameRegistry.addSmelting(battleaxeGold, new ItemStack(Items.GOLD_NUGGET), 0.1f);
        }
        if (modConfig.isEnabled("warhammer")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(warhammerWood, "#X#", "#X#", " X ",
                    'X', "stickWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(warhammerStone, "#X#", "#X#", " X ",
                    'X', "stickWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(warhammerSteel, "#X#", "#X#", " X ",
                    'X', "stickWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(warhammerDiamond, "#X#", "#X#", " X ",
                    'X', "stickWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(warhammerGold, "#X#", "#X#", " X ",
                    'X', "stickWood", '#', "ingotGold"));
            GameRegistry.addSmelting(warhammerSteel, new ItemStack(Items.field_191525_da), 0.1f);
            GameRegistry.addSmelting(warhammerGold, new ItemStack(Items.GOLD_NUGGET), 0.1f);
        }
        if (modConfig.isEnabled("crossbow")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(crossbow, "O##", "#X ", "# X",
                    'X', "plankWood", '#', "ingotIron", 'O', Items.BOW));
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(bolt, 4), "#", "X",
                    'X', "feather", '#', "ingotIron"));
        }
        if (modConfig.isEnabled("blowgun")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(blowgun), "X  ", " X ", "  X",
                    'X', "sugarcane"));
            for (DartType type : DartType.DART_TYPES.valueCollection()) {
                if (type != null) {
                    GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(dart, 4, type.typeID), "#", "X", "O",
                            'X', type.craftItem, '#', "stickWood", 'O', "feather"));
                }
            }
        }
        if (modConfig.isEnabled("dynamite")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(dynamite, 2), "#", "X", "X",
                    'X', "gunpowder", '#', "string"));
        }
        if (modConfig.isEnabled("flail")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(flailWood, "  O", " XO", "X #",
                    'X', "stickWood", 'O', "string", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(flailStone, "  O", " XO", "X #",
                    'X', "stickWood", 'O', "string", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(flailSteel, "  O", " XO", "X #",
                    'X', "stickWood", 'O', "string", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(flailDiamond, "  O", " XO", "X #",
                    'X', "stickWood", 'O', "string", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(flailGold, "  O", " XO", "X #",
                    'X', "stickWood", 'O', "string", '#', "ingotGold"));
            GameRegistry.addSmelting(flailSteel, new ItemStack(Items.field_191525_da), 0.1f);
            GameRegistry.addSmelting(flailGold, new ItemStack(Items.GOLD_NUGGET), 0.1f);
        }
        if (modConfig.isEnabled("firerod")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(fireRod, "#  ", " X ", "  X",
                    'X', "stickWood", '#', "torch"));
        }
        if (modConfig.isEnabled("cannon")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(cannon, "XX#", "  X", "XXO",
                    'X', "ingotIron", '#', Items.FLINT_AND_STEEL, 'O', "logWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(cannonBall, 4), " X ", "XXX", " X ",
                    'X', "stone"));
        }
        if (modConfig.isEnabled("blunderbuss")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(blunderShot, 8), "X", "#", "O",
                    'X', "gravel", '#', "gunpowder", 'O', "paper"));
            GameRegistry.addRecipe(new ItemStack(blunderbuss), "#", "X",
                    'X', gunStock, '#', blunderIronPart);
            GameRegistry.addRecipe(new ShapedOreRecipe(blunderIronPart, "X  ", " X#", "X X",
                    'X', "ingotIron", '#', Items.FLINT_AND_STEEL));
        }
        if (modConfig.isEnabled("musket") || modConfig.isEnabled("blunderbuss") || modConfig.isEnabled("mortar")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(gunStock, "XX#",
                    'X', "stickWood", '#', "plankWood"));
        }
        if (modConfig.isEnabled("dummy")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(dummy, " U ", "XOX", " # ",
                    '#', "stickWood", 'X', "cropWheat", 'O', Items.LEATHER_CHESTPLATE, 'U', Blocks.WOOL));
        }
        if (modConfig.isEnabled("boomerang")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(boomerangWood, "XX#", "  X", "  X",
                    'X', "plankWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(boomerangStone, "XX#", "  X", "  X",
                    'X', "plankWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(boomerangSteel, "XX#", "  X", "  X",
                    'X', "plankWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(boomerangDiamond, "XX#", "  X", "  X",
                    'X', "plankWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(boomerangGold, "XX#", "  X", "  X",
                    'X', "plankWood", '#', "ingotGold"));
            GameRegistry.addSmelting(boomerangSteel, new ItemStack(Items.field_191525_da), 0.1f);
            GameRegistry.addSmelting(boomerangGold, new ItemStack(Items.GOLD_NUGGET), 0.1f);
        }
        if (modConfig.isEnabled("katana")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(katanaWood, "  #", " # ", "X  ",
                    'X', "stickWood", '#', "plankWood"));
            GameRegistry.addRecipe(new ShapedOreRecipe(katanaStone, "  #", " # ", "X  ",
                    'X', "stickWood", '#', "cobblestone"));
            GameRegistry.addRecipe(new ShapedOreRecipe(katanaSteel, "  #", " # ", "X  ",
                    'X', "stickWood", '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(katanaDiamond, "  #", " # ", "X  ",
                    'X', "stickWood", '#', "gemDiamond"));
            GameRegistry.addRecipe(new ShapedOreRecipe(katanaGold, "  #", " # ", "X  ",
                    'X', "stickWood", '#', "ingotGold"));
            GameRegistry.addSmelting(katanaSteel, new ItemStack(Items.field_191525_da), 0.1f);
            GameRegistry.addSmelting(katanaGold, new ItemStack(Items.GOLD_NUGGET), 0.1f);
        }
        if (modConfig.isEnabled("flintlock")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(flintlockPistol, "XX#", " -O",
                    'X', "ingotIron", '#', Items.FLINT_AND_STEEL, '-', "stickWood", 'O', "plankWood"));
        }
        if (modConfig.isEnabled("mortar")) {
            GameRegistry.addRecipe(new ShapedOreRecipe(mortarIronPart, "## ", "##X", "  #",
                    'X', Items.FLINT_AND_STEEL, '#', "ingotIron"));
            GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(mortarShell, 2), "#", "X", "X",
                    'X', "gunpowder", '#', "ingotIron"));
            GameRegistry.addRecipe(new ItemStack(mortar), "X", "#",
                    'X', mortarIronPart, '#', gunStock);
            if (modConfig.isEnabled("dynamite")) {
                GameRegistry.addRecipe(new ShapedOreRecipe(new ItemStack(mortarShell, 2), "#", "X",
                        'X', dynamite, '#', "ingotIron"));
            }
        }
    }

    @SubscribeEvent
    public void registerItems(RegistryEvent.Register<Item> event) {
        IForgeRegistry<Item> registry = event.getRegistry();

        registry.register(spearWood = WMItemBuilder.createStandardSpear("spear.wood", ToolMaterial.WOOD));
        registry.register(spearStone = WMItemBuilder.createStandardSpear("spear.stone", ToolMaterial.STONE));
        registry.register(spearSteel = WMItemBuilder.createStandardSpear("spear.iron", ToolMaterial.IRON));
        registry.register(spearGold = WMItemBuilder.createStandardSpear("spear.gold", ToolMaterial.GOLD));
        registry.register(spearDiamond = WMItemBuilder.createStandardSpear("spear.diamond", ToolMaterial.DIAMOND));

        registry.register(halberdWood = WMItemBuilder.createStandardHalberd("halberd.wood", ToolMaterial.WOOD));
        registry.register(halberdStone = WMItemBuilder.createStandardHalberd("halberd.stone", ToolMaterial.STONE));
        registry.register(halberdSteel = WMItemBuilder.createStandardHalberd("halberd.iron", ToolMaterial.IRON));
        registry.register(halberdGold = WMItemBuilder.createStandardHalberd("halberd.gold", ToolMaterial.GOLD));
        registry.register(halberdDiamond =
                WMItemBuilder.createStandardHalberd("halberd.diamond", ToolMaterial.DIAMOND));

        registry.register(battleaxeWood = WMItemBuilder.createStandardBattleaxe("battleaxe.wood", ToolMaterial.WOOD));
        registry.register(battleaxeStone =
                WMItemBuilder.createStandardBattleaxe("battleaxe.stone", ToolMaterial.STONE));
        registry.register(battleaxeSteel = WMItemBuilder.createStandardBattleaxe("battleaxe.iron", ToolMaterial.IRON));
        registry.register(battleaxeGold = WMItemBuilder.createStandardBattleaxe("battleaxe.gold", ToolMaterial.GOLD));
        registry.register(battleaxeDiamond =
                WMItemBuilder.createStandardBattleaxe("battleaxe.diamond", ToolMaterial.DIAMOND));

        registry.register(knifeWood = WMItemBuilder.createStandardKnife("knife.wood", ToolMaterial.WOOD));
        registry.register(knifeStone = WMItemBuilder.createStandardKnife("knife.stone", ToolMaterial.STONE));
        registry.register(knifeSteel = WMItemBuilder.createStandardKnife("knife.iron", ToolMaterial.IRON));
        registry.register(knifeGold = WMItemBuilder.createStandardKnife("knife.gold", ToolMaterial.GOLD));
        registry.register(knifeDiamond = WMItemBuilder.createStandardKnife("knife.diamond", ToolMaterial.DIAMOND));

        registry.register(warhammerWood = WMItemBuilder.createStandardWarhammer("warhammer.wood", ToolMaterial.WOOD));
        registry.register(warhammerStone =
                WMItemBuilder.createStandardWarhammer("warhammer.stone", ToolMaterial.STONE));
        registry.register(warhammerSteel = WMItemBuilder.createStandardWarhammer("warhammer.iron", ToolMaterial.IRON));
        registry.register(warhammerGold = WMItemBuilder.createStandardWarhammer("warhammer.gold", ToolMaterial.GOLD));
        registry.register(warhammerDiamond =
                WMItemBuilder.createStandardWarhammer("warhammer.diamond", ToolMaterial.DIAMOND));

        registry.register(flailWood = WMItemBuilder.createStandardFlail("flail.wood", ToolMaterial.WOOD));
        registry.register(flailStone = WMItemBuilder.createStandardFlail("flail.stone", ToolMaterial.STONE));
        registry.register(flailSteel = WMItemBuilder.createStandardFlail("flail.iron", ToolMaterial.IRON));
        registry.register(flailGold = WMItemBuilder.createStandardFlail("flail.gold", ToolMaterial.GOLD));
        registry.register(flailDiamond = WMItemBuilder.createStandardFlail("flail.diamond", ToolMaterial.DIAMOND));

        registry.register(katanaWood = WMItemBuilder.createStandardKatana("katana.wood", ToolMaterial.WOOD));
        registry.register(katanaStone = WMItemBuilder.createStandardKatana("katana.stone", ToolMaterial.STONE));
        registry.register(katanaSteel = WMItemBuilder.createStandardKatana("katana.iron", ToolMaterial.IRON));
        registry.register(katanaGold = WMItemBuilder.createStandardKatana("katana.gold", ToolMaterial.GOLD));
        registry.register(katanaDiamond = WMItemBuilder.createStandardKatana("katana.diamond", ToolMaterial.DIAMOND));

        registry.register(boomerangWood = WMItemBuilder.createStandardBoomerang("boomerang.wood", ToolMaterial.WOOD));
        registry.register(boomerangStone =
                WMItemBuilder.createStandardBoomerang("boomerang.stone", ToolMaterial.STONE));
        registry.register(boomerangSteel = WMItemBuilder.createStandardBoomerang("boomerang.iron", ToolMaterial.IRON));
        registry.register(boomerangGold = WMItemBuilder.createStandardBoomerang("boomerang.gold", ToolMaterial.GOLD));
        registry.register(boomerangDiamond =
                WMItemBuilder.createStandardBoomerang("boomerang.diamond", ToolMaterial.DIAMOND));

        registry.register(fireRod = WMItemBuilder.createStandardFirerod("firerod"));

        registry.register(javelin = WMItemBuilder.createStandardJavelin("javelin"));

        registry.register(crossbow = WMItemBuilder.createStandardCrossbow("crossbow"));
        registry.register(bolt = WMItemBuilder.createWMItem("bolt"));

        registry.register(blowgun = WMItemBuilder.createStandardBlowgun("blowgun"));
        registry.register(dart = WMItemBuilder.createStandardBlowgunDart("dart"));

        registry.register(bayonetWood = WMItemBuilder.createStandardMusketWithBayonet("musketbayonet.wood",
                ToolMaterial.WOOD, knifeWood));
        registry.register(bayonetStone = WMItemBuilder.createStandardMusketWithBayonet("musketbayonet.stone",
                ToolMaterial.STONE, knifeStone));
        registry.register(bayonetSteel = WMItemBuilder.createStandardMusketWithBayonet("musketbayonet.iron",
                ToolMaterial.IRON, knifeSteel));
        registry.register(bayonetGold = WMItemBuilder.createStandardMusketWithBayonet("musketbayonet.gold",
                ToolMaterial.GOLD, knifeGold));
        registry.register(bayonetDiamond = WMItemBuilder.createStandardMusketWithBayonet("musketbayonet.diamond",
                ToolMaterial.DIAMOND, knifeDiamond));
        registry.register(musket = WMItemBuilder.createStandardMusket("musket"));
        registry.register(musketIronPart = WMItemBuilder.createWMItem("musket-ironpart"));

        registry.register(blunderbuss = WMItemBuilder.createStandardBlunderbuss("blunderbuss"));
        registry.register(blunderIronPart = WMItemBuilder.createWMItem("blunder-ironpart"));
        registry.register(blunderShot = WMItemBuilder.createWMItem("shot"));

        registry.register(flintlockPistol = WMItemBuilder.createStandardFlintlock("flintlock"));

        registry.register(dynamite = WMItemBuilder.createStandardDynamite("dynamite"));

        registry.register(cannon = WMItemBuilder.createStandardCannon("cannon"));
        registry.register(cannonBall = WMItemBuilder.createWMItem("cannonball"));

        registry.register(dummy = WMItemBuilder.createStandardDummy("dummy"));

        registry.register(gunStock = WMItemBuilder.createWMItem("gun-stock"));

        registry.register(musketBullet = WMItemBuilder.createWMItem("bullet"));

        registry.register(mortar = WMItemBuilder.createStandardMortar("mortar"));
        registry.register(mortarIronPart = WMItemBuilder.createWMItem("mortar-ironpart"));
        registry.register(mortarShell = WMItemBuilder.createWMItem("shell"));
    }

    private void registerDispenseBehavior() {
        if (musketBullet != null) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(musketBullet, new DispenseMusketBullet());
        }
        if (javelin != null) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(javelin, new DispenseJavelin());
        }
        if (bolt != null) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(bolt, new DispenseCrossbowBolt());
        }
        if (dart != null) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(dart, new DispenseBlowgunDart());
        }
        if (dynamite != null) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(dynamite, new DispenseDynamite());
        }
        if (blunderShot != null) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(blunderShot, new DispenseBlunderShot());
        }
        if (cannonBall != null) {
            DispenseCannonBall behavior = new DispenseCannonBall();
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(cannonBall, behavior);
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(Items.GUNPOWDER, behavior);
        }
        if (mortarShell != null) {
            BlockDispenser.DISPENSE_BEHAVIOR_REGISTRY.putObject(mortarShell, new DispenseMortarShell());
        }
    }

    private void registerZombieWeapons() {
        WMMobEquipment.registerZombieWeapon(battleaxeSteel, "battleaxe");
        WMMobEquipment.registerZombieWeapon(katanaSteel, "katana");
        WMMobEquipment.registerZombieWeapon(halberdSteel, "halberd");
        WMMobEquipment.registerZombieWeapon(knifeSteel, "knife");
        WMMobEquipment.registerZombieWeapon(spearSteel, "spear");
        WMMobEquipment.registerZombieWeapon(warhammerSteel, "warhammer");
        WMMobEquipment.registerZombieWeapon(fireRod, "firerod");
    }

}
