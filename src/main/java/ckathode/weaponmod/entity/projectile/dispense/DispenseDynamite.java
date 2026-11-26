package ckathode.weaponmod.entity.projectile.dispense;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.entity.projectile.EntityDynamite;
import javax.annotation.Nonnull;
import net.minecraft.dispenser.IBlockSource;
import net.minecraft.dispenser.IPosition;
import net.minecraft.entity.IProjectile;
import net.minecraft.world.World;

public class DispenseDynamite extends DispenseWeaponProjectile {
    @Nonnull
    @Override
    protected IProjectile getProjectileEntity(@Nonnull World world, IPosition pos) {
        return new EntityDynamite(world, pos.getX(), pos.getY(), pos.getZ());
    }

    @Override
    protected float func_82498_a() {
        return BalkonsWeaponMod.instance.modConfig.getProjectileInaccuracy("dynamite");
    }

    @Override
    public float func_82500_b() {
        return BalkonsWeaponMod.instance.modConfig.getProjectileSpeed("dynamite");
    }

    @Override
    protected void playDispenseSound(@Nonnull IBlockSource blocksource) {
        blocksource.getWorld().playSoundEffect(blocksource.getX(), blocksource.getY(), blocksource.getZ(),
                "random.fuse", 1.0F, 1.2F);
    }
}
