package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.entity.projectile.EntityJavelin;
import javax.annotation.Nonnull;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemJavelin extends WMItem {
    public ItemJavelin(String id) {
        this(BalkonsWeaponMod.MOD_ID, id);
    }

    public ItemJavelin(String modId, String id) {
        super(modId, id);
        maxStackSize = 16;
    }

    @Override
    public int getItemEnchantability() {
        return 0;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack itemstack, World world, EntityPlayer entityLiving, int i) {
        int j = getMaxItemUseDuration(itemstack) - i;
        float f = j / 20.0f;
        f = (f * f + f * 2.0f) / 3.0f;
        if (f < 0.1f) {
            return;
        }
        if (f > 1.0f) {
            f = 1.0f;
        }
        boolean crit = !entityLiving.onGround && !entityLiving.isInWater();
        if (!world.isRemote) {
            EntityJavelin entityjavelin = new EntityJavelin(world, entityLiving);
            entityjavelin.setAim(entityLiving, entityLiving.rotationPitch, entityLiving.rotationYaw, 0.0f,
                    f * BalkonsWeaponMod.instance.modConfig.getProjectileSpeed("javelin") *
                    (1.0f + (crit ? 0.5f : 0.0f)),
                    BalkonsWeaponMod.instance.modConfig.getProjectileInaccuracy("javelin"));
            entityjavelin.setIsCritical(crit);
            world.spawnEntityInWorld(entityjavelin);
        }
        world.playSoundAtEntity(entityLiving, "random.bow", 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!entityLiving.capabilities.isCreativeMode) {
            WMItem.decrStackSize(itemstack, 1, entityLiving);
        }
    }

    @Override
    public int getMaxItemUseDuration(@Nonnull ItemStack itemstack) {
        return 72000;
    }

    @Nonnull
    @Override
    public EnumAction getItemUseAction(@Nonnull ItemStack itemstack) {
        return EnumAction.bow;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemstack, World world, EntityPlayer entityplayer) {
        entityplayer.setItemInUse(itemstack, getMaxItemUseDuration(itemstack));
        return itemstack;
    }

    @Override
    public boolean isFull3D() {
        return true;
    }
}
