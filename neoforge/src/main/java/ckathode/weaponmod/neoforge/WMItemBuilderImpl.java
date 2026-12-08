package ckathode.weaponmod.neoforge;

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
import ckathode.weaponmod.item.MeleeComponent;
import ckathode.weaponmod.item.RangedComponent;
import ckathode.weaponmod.item.WMItem;
import ckathode.weaponmod.item.WMItemProjectile;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class WMItemBuilderImpl {

    public static ItemBlowgunDart createItemBlowgunDart(@NotNull DartType dartType, @NotNull Identifier id) {
        return new ItemBlowgunDart(dartType, id);
    }

    public static ItemCannon createItemCannon(@NotNull Identifier id) {
        return new ItemCannon(id);
    }

    public static ItemDummy createItemDummy(@NotNull Identifier id) {
        return new ItemDummy(id);
    }

    public static ItemDynamite createItemDynamite(@NotNull Identifier id) {
        return new ItemDynamite(id);
    }

    public static ItemFlail createItemFlail(MeleeComponent meleeComponent, @NotNull Identifier id) {
        return new ItemFlail(meleeComponent, id) {
            @Override
            public boolean onLeftClickEntity(@NotNull ItemStack itemstack, @NotNull Player player,
                                             @NotNull Entity entity) {
                return leftClickEntity(itemstack, player, entity);
            }
        };
    }

    public static ItemJavelin createItemJavelin(@NotNull Identifier id) {
        return new ItemJavelin(id);
    }

    public static ItemMelee createItemMelee(MeleeComponent meleeComponent, @NotNull Identifier id) {
        return new ItemMelee(meleeComponent, id) {
            @Override
            public boolean onLeftClickEntity(@NotNull ItemStack itemstack, @NotNull Player player,
                                             @NotNull Entity entity) {
                return leftClickEntity(itemstack, player, entity);
            }
        };
    }

    public static ItemMelee createItemMelee(MeleeComponent meleeComponent, @NotNull Item.Properties properties) {
        return new ItemMelee(meleeComponent, properties) {
            @Override
            public boolean onLeftClickEntity(@NotNull ItemStack itemstack, @NotNull Player player,
                                             @NotNull Entity entity) {
                return leftClickEntity(itemstack, player, entity);
            }
        };
    }

    public static ItemMusket createItemMusket(MeleeComponent meleeComponent, @Nullable Item bayonetItem,
                                              @NotNull Identifier id) {
        return new ItemMusket(meleeComponent, bayonetItem, id) {
            @Override
            public boolean onLeftClickEntity(@NotNull ItemStack itemstack, @NotNull Player player,
                                             @NotNull Entity entity) {
                return leftClickEntity(itemstack, player, entity);
            }
        };
    }

    public static ItemShooter createItemShooter(RangedComponent rangedComponent, MeleeComponent meleeComponent,
                                                @NotNull Identifier id) {
        return new ItemShooter(rangedComponent, meleeComponent, id) {
            @Override
            public boolean onLeftClickEntity(@NotNull ItemStack itemstack, @NotNull Player player,
                                             @NotNull Entity entity) {
                return leftClickEntity(itemstack, player, entity);
            }
        };
    }

    public static ItemShooter createItemShooter(RangedComponent rangedComponent, MeleeComponent meleeComponent,
                                                Item.Properties properties) {
        return new ItemShooter(rangedComponent, meleeComponent, properties) {
            @Override
            public boolean onLeftClickEntity(@NotNull ItemStack itemstack, @NotNull Player player,
                                             @NotNull Entity entity) {
                return leftClickEntity(itemstack, player, entity);
            }
        };
    }

    public static WMItem createWMItem(@NotNull Identifier id) {
        return new WMItem(id);
    }

    public static WMItem createWMItem(Item.Properties properties) {
        return new WMItem(properties);
    }

    public static WMItemProjectile createWMItemProjectile(ProjectileItem projectile,
                                                          @NotNull ResourceKey<List<DispenseBehavior>> dispenseBehavior,
                                                          @NotNull Identifier id) {
        return new WMItemProjectile(id, dispenseBehavior) {

            @NotNull
            @Override
            public Projectile asProjectile(@NotNull Level level, @NotNull Position pos,
                                           @NotNull ItemStack stack, @NotNull Direction direction) {
                return projectile.asProjectile(level, pos, stack, direction);
            }

            @Override
            public void shoot(@NotNull Projectile proj, double xd, double yd, double zd, float pow, float uncertainty) {
                projectile.shoot(proj, xd, yd, zd, pow, uncertainty);
            }

        };
    }

    public static WMItemProjectile createWMItemProjectile(ProjectileItem projectile,
                                                          @NotNull Item.Properties properties) {
        return new WMItemProjectile(properties) {

            @NotNull
            @Override
            public Projectile asProjectile(@NotNull Level level, @NotNull Position pos,
                                           @NotNull ItemStack stack, @NotNull Direction direction) {
                return projectile.asProjectile(level, pos, stack, direction);
            }

            @Override
            public void shoot(@NotNull Projectile proj, double xd, double yd, double zd, float pow, float uncertainty) {
                projectile.shoot(proj, xd, yd, zd, pow, uncertainty);
            }

        };
    }

}
