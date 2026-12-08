package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WMItemBuilder;
import ckathode.weaponmod.entity.projectile.EntityCrossbowBolt;
import ckathode.weaponmod.entity.projectile.EntityMortarShell;
import ckathode.weaponmod.entity.projectile.EntityMusketBullet;
import ckathode.weaponmod.entity.projectile.dispense.WMDispenseBehaviors;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public abstract class WMItemProjectile extends WMItem implements ProjectileItem {

    public static final String BULLET_MUSKET_ID = "bullet";
    public static final WMItemProjectile BULLET_MUSKET_ITEM =
            WMItemBuilder.createWMItemProjectile(new ProjectileItem() {
                @NotNull
                @Override
                public Projectile asProjectile(@NotNull Level level, @NotNull Position pos,
                                               @NotNull ItemStack stack, @NotNull Direction direction) {
                    return new EntityMusketBullet(level, pos.x(), pos.y(), pos.z(), null);
                }
            }, WMDispenseBehaviors.BULLET, BalkonsWeaponMod.id(BULLET_MUSKET_ID));

    public static final String CROSSBOW_BOLT_ID = "bolt";
    public static final WMItemProjectile CROSSBOW_BOLT_ITEM =
            WMItemBuilder.createWMItemProjectile(new ProjectileItem() {
                @NotNull
                @Override
                public Projectile asProjectile(@NotNull Level level, @NotNull Position pos,
                                               @NotNull ItemStack stack, @NotNull Direction direction) {
                    return new EntityCrossbowBolt(level, pos.x(), pos.y(), pos.z(), null);
                }
            }, WMDispenseBehaviors.BOLT, BalkonsWeaponMod.id(CROSSBOW_BOLT_ID));

    public static final String MORTAR_SHELL_ID = "shell";
    public static final WMItemProjectile MORTAR_SHELL_ITEM =
            WMItemBuilder.createWMItemProjectile(new ProjectileItem() {
                @NotNull
                @Override
                public Projectile asProjectile(@NotNull Level level, @NotNull Position pos,
                                               @NotNull ItemStack stack, @NotNull Direction direction) {
                    return new EntityMortarShell(level, pos.x(), pos.y(), pos.z(), null);
                }
            }, WMDispenseBehaviors.SHELL, BalkonsWeaponMod.id(MORTAR_SHELL_ID));

    public WMItemProjectile(@NotNull Identifier id, @NotNull ResourceKey<List<DispenseBehavior>> dispenseBehavior) {
        this(WMItemProjectile.getBaseProperties(id).dispensed(dispenseBehavior));
    }

    public WMItemProjectile(@NotNull Properties properties) {
        super(properties);
    }

}
