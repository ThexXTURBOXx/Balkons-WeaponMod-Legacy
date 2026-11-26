package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.entity.projectile.EntityDynamite;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class ItemDynamite extends WMItem {
    public ItemDynamite(String id) {
        this(BalkonsWeaponMod.MOD_ID, id);
    }

    public ItemDynamite(String modId, String id) {
        super(modId, id);
        maxStackSize = 64;
    }

    @Override
    public int getItemEnchantability() {
        return 0;
    }

    @Override
    public ItemStack onItemRightClick(ItemStack itemstack, World world, EntityPlayer entityplayer) {
        if (!entityplayer.capabilities.isCreativeMode) {
            --itemstack.stackSize;
        }
        world.playSoundAtEntity(entityplayer, "game.tnt.primed", 1.0F, 1.0F / (itemRand.nextFloat() * 0.4F + 0.8F));
        if (!world.isRemote) {
            EntityDynamite entitydynamite = new EntityDynamite(world, entityplayer,
                    40 + itemRand.nextInt(10));
            entitydynamite.setAim(entityplayer, entityplayer.rotationPitch, entityplayer.rotationYaw, 0.0f,
                    BalkonsWeaponMod.instance.modConfig.getProjectileSpeed("dynamite"),
                    BalkonsWeaponMod.instance.modConfig.getProjectileInaccuracy("dynamite"));
            world.spawnEntityInWorld(entitydynamite);
        }
        return itemstack;
    }

    @Override
    public boolean isFull3D() {
        return true;
    }

    @Override
    public boolean shouldRotateAroundWhenRendering() {
        return true;
    }
}
