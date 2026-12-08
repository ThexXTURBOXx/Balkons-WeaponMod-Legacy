package ckathode.weaponmod.entity.projectile.dispense;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WMRegistries;
import ckathode.weaponmod.entity.projectile.EntityCannonBall;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import org.jetbrains.annotations.NotNull;

public record DispenseCannonBall(float uncertainty, float power) implements DispenseBehavior {

    public static final Identifier ID = BalkonsWeaponMod.id("cannonball");

    public static final MapCodec<DispenseCannonBall> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("uncertainty").orElse(2.0f).forGetter(DispenseCannonBall::uncertainty),
                            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("power").orElse(2.0f).forGetter(DispenseCannonBall::power)
                    )
                    .apply(i, DispenseCannonBall::new)
    );

    @NotNull
    @Override
    public DispenseBehavior.DispenseResult execute(@NotNull BlockSource source, @NotNull ItemStack dispensed) {
        boolean canFire = false;
        BlockEntity blockEntity = source.level().getBlockEntity(source.pos());
        if (blockEntity instanceof DispenserBlockEntity dispenser) {
            Item itemToCheck = null;
            if (dispensed.getItem() == Items.GUNPOWDER) {
                itemToCheck = WMRegistries.ITEM_CANNON_BALL.get();
            } else if (dispensed.getItem() == WMRegistries.ITEM_CANNON_BALL.get()) {
                itemToCheck = Items.GUNPOWDER;
            }
            for (int i = 0; i < dispenser.getContainerSize(); ++i) {
                ItemStack itemStack2 = dispenser.getItem(i);
                if (!itemStack2.isEmpty() && itemStack2.getItem() == itemToCheck) {
                    dispenser.removeItem(i, 1);
                    canFire = true;
                    break;
                }
            }
        }

        if (!canFire) return DispenseBehavior.DispenseResult.failure();

        Direction face = source.state().getValue(DispenserBlock.FACING);
        double xVel = face.getStepX() * 1.5;
        double yVel = face.getStepY() * 1.5;
        double zVel = face.getStepZ() * 1.5;
        Position pos = DispenserBlock.getDispensePosition(source);
        EntityCannonBall entitycannonball = new EntityCannonBall(source.level(), pos.x() + xVel,
                pos.y() + yVel, pos.z() + zVel, null);
        entitycannonball.shoot(xVel, yVel + 0.15, zVel, power, uncertainty);
        source.level().addFreshEntity(entitycannonball);
        dispensed.shrink(1);
        return DispenseBehavior.DispenseResult.success(dispensed);
    }

    @Override
    public void playSuccessSound(@NotNull BlockSource source) {
        RandomSource random = source.level().getRandom();
        source.level().playSound(null, source.pos(), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.NEUTRAL, 8.0f, 1.0f / (random.nextFloat() * 0.8f + 0.9f));
        source.level().playSound(null, source.pos(), SoundEvents.LIGHTNING_BOLT_THUNDER,
                SoundSource.NEUTRAL, 8.0f, 1.0f / (random.nextFloat() * 0.4f + 0.6f));
    }

    @Override
    public void playAnimation(@NotNull BlockSource source, @NotNull Direction direction) {
        DispenseBehavior.super.playAnimation(source, direction);
        Position pos = DispenserBlock.getDispensePosition(source);
        if (source.level().isClientSide()) {
            source.level().addParticle(ParticleTypes.FLAME, pos.x() + direction.getStepX(),
                    pos.y() + direction.getStepY(), pos.z() + direction.getStepZ(), 0.0, 0.0, 0.0);
        }
    }

    @NotNull
    @Override
    public MapCodec<DispenseCannonBall> codec() {
        return MAP_CODEC;
    }

}
