package ckathode.weaponmod;

import ckathode.weaponmod.item.IItemWeapon;
import ckathode.weaponmod.item.MeleeCompFirerod;
import ckathode.weaponmod.network.MsgConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.MobEffects;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.LootTableLoadEvent;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;

public class WMCommonEventHandler {

    @SubscribeEvent
    public void initPlayerWeaponData(EntityEvent.EntityConstructing event) {
        Entity entity = event.getEntity();
        if (!(entity instanceof EntityPlayer)) return;

        PlayerWeaponData.initPlayerWeaponData((EntityPlayer) entity);
    }

    @SubscribeEvent
    public void syncConfigsOnLogin(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer player = event.getPlayer();
        if (!(player instanceof EntityPlayerMP)) return;

        MsgConfig.syncAllRegisteredConfigs((EntityPlayerMP) player);
    }

    @SubscribeEvent
    public void clearConfigsOnQuit(WorldEvent.Unload event) {
        if (!event.getWorld().isRemote()) return;

        NetHandlerPlayClient connection = Minecraft.getInstance().getConnection();
        if (connection == null || !connection.getNetworkManager().isChannelOpen()) {
            MsgConfig.clearClientSideConfigs();
        }
    }

    @SubscribeEvent
    public void applyFireFromFirerod(LivingAttackEvent event) {
        Entity source = event.getSource().getTrueSource();
        if (!(source instanceof EntityLivingBase)) return;
        if (source instanceof EntityPlayer) return; // Already handled in MeleeCompFirerod

        EntityLivingBase living = (EntityLivingBase) source;
        ItemStack stack = living.getHeldItemMainhand();
        Item item = stack.getItem();
        if (item == BalkonsWeaponMod.fireRod) {
            ((MeleeCompFirerod) BalkonsWeaponMod.fireRod.meleeComponent).applyFire(event.getEntityLiving(), stack);
        }
    }

    @SubscribeEvent
    public void equipZombies(LivingSpawnEvent.SpecialSpawn event) {
        WMMobEquipment.equipZombies(event.getEntityLiving(), event.getWorld());
    }

    @SubscribeEvent
    public void cancelBlockingOfRangedWeapons(LivingAttackEvent event) {
        if (!BalkonsWeaponMod.instance.config().cancelReloadOnDamage.get()) return;

        EntityLivingBase entity = event.getEntityLiving();
        DamageSource source = event.getSource();
        float amount = event.getAmount();

        ItemStack stack = entity.getActiveItemStack();
        Item item = stack.isEmpty() ? null : stack.getItem();
        if (Float.isFinite(amount) && amount <= 0) return;
        if (!(item instanceof IItemWeapon)) return;
        if (entity.isInvulnerableTo(source)) return;
        if (entity.getHealth() <= 0) return;
        if (source.isFireDamage() && entity.isPotionActive(MobEffects.FIRE_RESISTANCE)) return;
        if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            if (player.abilities.disableDamage && !source.canHarmInCreative()) return;
        }

        entity.resetActiveHand();
    }

    @SubscribeEvent
    public void registerLootTableAdditions(LootTableLoadEvent event) {
        ResourceLocation oldId = event.getName();
        ResourceLocation newId = new ResourceLocation(oldId.getNamespace(),
                oldId.getPath()
                        .replaceFirst("^loot_tables/", "")
                        .replaceAll("\\.json$", ""));
        WMLootTables.registerLootTableAdditions(newId, event.getTable());
    }

}
