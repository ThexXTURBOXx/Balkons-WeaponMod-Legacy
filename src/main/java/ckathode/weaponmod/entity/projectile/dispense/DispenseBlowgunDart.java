package ckathode.weaponmod.entity.projectile.dispense;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.entity.projectile.EntityBlowgunDart;
import javax.annotation.Nonnull;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class DispenseBlowgunDart extends DispenseWeaponProjectile {

    @Nonnull
    @Override
    protected IProjectile getProjectileEntity(@Nonnull World world, IPosition pos,
                                              @Nonnull ItemStack itemstack) {
        EntityBlowgunDart dart = new EntityBlowgunDart(world, pos.getX(), pos.getY(), pos.getZ());
        ItemStack stack = itemstack.copy();
        stack.stackSize = 1;
        dart.setThrownItemStack(stack);
        return dart;
    }

    @Override
    public float getProjectileVelocity() {
        return BalkonsWeaponMod.instance.modConfig.getProjectileSpeed("blowgun");
    }

    @Override
    protected float getProjectileInaccuracy() {
        return BalkonsWeaponMod.instance.modConfig.getProjectileInaccuracy("blowgun");
    }

    @Override
    protected void playDispenseSound(@Nonnull IBlockSource blocksource) {
        blocksource.getWorld().playSound(null, blocksource.getBlockPos(), SoundEvents.ENTITY_ARROW_SHOOT,
                SoundCategory.NEUTRAL, 1.0f, 1.2f);
    }
}
