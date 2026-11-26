package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class MeleeCompFirerod extends MeleeComponent {
    public MeleeCompFirerod() {
        super(MeleeSpecs.FIREROD, Item.ToolMaterial.WOOD);
    }

    @Override
    public boolean hitEntity(ItemStack itemstack, EntityLivingBase entityliving, EntityLivingBase attacker) {
        boolean flag = super.hitEntity(itemstack, entityliving, attacker);
        if (flag) applyFire(entityliving, itemstack);
        return flag;
    }

    public void applyFire(EntityLivingBase entity, ItemStack stack) {
        entity.setFire(Math.max(entity.fire / 20, 0)
                       + BalkonsWeaponMod.instance.modConfig.getFireDuration("firerod") +
                       2 * EnchantmentHelper.getEnchantmentLevel(Enchantment.fireAspect.effectId, stack) +
                       weapon.getItemRand().nextInt(3));
        if (entity instanceof EntityCreeper && !entity.worldObj.isRemote)
            ((EntityCreeper) entity).func_146079_cb();
    }

    @Override
    public EnumAction getItemUseAction(ItemStack itemstack) {
        return EnumAction.none;
    }

    @Override
    public void onUpdate(ItemStack itemstack, World world, Entity entity, int i, boolean flag) {
        super.onUpdate(itemstack, world, entity, i, flag);
        if (!(entity instanceof EntityPlayer)) return; // render particles only for players
        EntityPlayer player = (EntityPlayer) entity;
        if (player.isInsideOfMaterial(Material.water)) return;
        if (player.inventory.getCurrentItem() != itemstack) return;
        if (!world.isRemote || Minecraft.getMinecraft().gameSettings.thirdPersonView != 0) return;

        float yaw = player.rotationYaw * (float) Math.PI / 180F;
        float pitch = player.rotationPitch * (float) Math.PI / 180F;

        float sy = MathHelper.sin(yaw), cy = MathHelper.cos(yaw);
        float sp = MathHelper.sin(pitch), cp = MathHelper.cos(pitch);

        double fx = -sy * cp, fy = -sp, fz = cy * cp; // forward (look)
        double rx = -cy, ry = 0, rz = -sy; // right
        double ux = -sy * sp, uy = cp, uz = cy * sp; // up

        double forward = 0.8;
        double right = 0.5;
        double up = -0.15;

        double px = player.posX + fx * forward + rx * right + ux * up;
        double py = player.posY + player.getEyeHeight() + fy * forward + ry * right + uy * up;
        double pz = player.posZ + fz * forward + rz * right + uz * up;

        if (weapon.getItemRand().nextInt(5) == 0) {
            world.spawnParticle("flame", px, py, pz, 0.0D, 0.0D, 0.0D);
        }
        if (weapon.getItemRand().nextInt(5) == 0) {
            world.spawnParticle("smoke", px, py, pz, 0.0D, 0.0D, 0.0D);
        }
    }

    @Override
    public int getDynamicLightsValue(@Nullable ItemStack stack) {
        return 15;
    }
}
