package ckathode.weaponmod;

import ckathode.weaponmod.item.MeleeCompFirerod;
import ckathode.weaponmod.network.MsgConfig;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.PlayerEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

public class WMCommonEventHandler {

    @SubscribeEvent
    public void initPlayerWeaponData(EntityEvent.EntityConstructing event) {
        Entity entity = event.entity;
        if (!(entity instanceof EntityPlayer)) return;

        PlayerWeaponData.initPlayerWeaponData((EntityPlayer) entity);
    }

    @SubscribeEvent
    public void syncConfigsOnLogin(PlayerEvent.PlayerLoggedInEvent event) {
        EntityPlayer player = event.player;
        if (!(player instanceof EntityPlayerMP)) return;

        MsgConfig.syncAllRegisteredConfigs((EntityPlayerMP) player);
    }

    @SubscribeEvent
    public void clearConfigsOnQuit(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
        MsgConfig.clearClientSideConfigs();
    }

    @SubscribeEvent
    public void applyFireFromFirerod(LivingAttackEvent event) {
        Entity source = event.source.getEntity();
        if (!(source instanceof EntityLivingBase)) return;
        if (source instanceof EntityPlayer) return; // Already handled in MeleeCompFirerod

        EntityLivingBase living = (EntityLivingBase) source;
        ItemStack stack = living.getHeldItem();
        if (stack == null) return;
        Item item = stack.getItem();
        if (item == BalkonsWeaponMod.fireRod) {
            ((MeleeCompFirerod) BalkonsWeaponMod.fireRod.meleeComponent).applyFire(event.entityLiving, stack);
        }
    }

    @SubscribeEvent
    public void equipZombies(LivingSpawnEvent.SpecialSpawn event) {
        WMMobEquipment.equipZombies(event.entityLiving, event.world);
    }

}
