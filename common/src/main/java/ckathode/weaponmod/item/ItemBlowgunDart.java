package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WMItemBuilder;
import ckathode.weaponmod.entity.projectile.EntityBlowgunDart;
import ckathode.weaponmod.entity.projectile.dispense.WMDispenseBehaviors;
import com.mojang.datafixers.util.Pair;
import java.util.Collections;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class ItemBlowgunDart extends WMItem implements ProjectileItem {

    public static final String ID_PREFIX = "dart";
    public static final Map<DartType, ItemBlowgunDart> ITEMS = DartType.DART_TYPES.stream()
            .map(t -> new Pair<>(
                    t, WMItemBuilder.createStandardBlowgunDart(t, BalkonsWeaponMod.id(t.typeName()))))
            .collect(Collectors.toMap(Pair::getFirst, Pair::getSecond));

    @NotNull
    private final DartType dartType;

    public ItemBlowgunDart(@NotNull DartType dartType, @NotNull Identifier id) {
        super(getBaseProperties(id)
                .component(DataComponents.POTION_CONTENTS, dartType.potionContents())
                .dispensed(WMDispenseBehaviors.DART)
        );
        this.dartType = dartType;
    }

    @NotNull
    public DartType getDartType() {
        return dartType;
    }

    @NotNull
    private static DartType getDartType(@NotNull ItemStack stack) {
        return stack.getItem() instanceof ItemBlowgunDart dart ? dart.getDartType() : DartType.DAMAGE;
    }

    public static Iterable<MobEffectInstance> getEffects(@NotNull ItemStack stack) {
        if (stack.isEmpty()) return Collections.emptyList();

        PotionContents effects = stack.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
        return effects.getAllEffects();
    }

    public static float[] getColor(ItemStack stack) {
        if (stack.isEmpty()) return DartType.DAMAGE.color();
        return getDartType(stack).color();
    }

    @NotNull
    @Override
    public Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        EntityBlowgunDart dart = new EntityBlowgunDart(level, pos.x(), pos.y(), pos.z(), null);
        dart.setThrownItemStack(stack.copyWithCount(1));
        return dart;
    }

}
