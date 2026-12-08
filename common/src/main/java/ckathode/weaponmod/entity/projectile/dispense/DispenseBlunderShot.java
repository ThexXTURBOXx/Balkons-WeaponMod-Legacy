package ckathode.weaponmod.entity.projectile.dispense;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.entity.projectile.EntityBlunderShot;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import org.jetbrains.annotations.NotNull;

public record DispenseBlunderShot(float uncertainty, float power) implements DispenseBehavior {

    public static final Identifier ID = BalkonsWeaponMod.id("blunder-shot");

    public static final MapCodec<DispenseBlunderShot> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("uncertainty").orElse(15.0f).forGetter(DispenseBlunderShot::uncertainty),
                            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("power").orElse(5.0f).forGetter(DispenseBlunderShot::power)
                    )
                    .apply(i, DispenseBlunderShot::new)
    );

    @NotNull
    @Override
    public DispenseBehavior.DispenseResult execute(@NotNull BlockSource source, @NotNull ItemStack dispensed) {
        ServerLevel level = source.level();
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        Position position = DispenserBlock.getDispensePosition(source);
        EntityBlunderShot.fireFromDispenser(level,
                position.x() + direction.getStepX(), position.y() + direction.getStepY(),
                position.z() + direction.getStepZ(),
                direction.getStepX(), direction.getStepY(), direction.getStepZ(),
                power, uncertainty);
        dispensed.shrink(1);
        return DispenseBehavior.DispenseResult.success(dispensed);
    }

    @Override
    public void playSuccessSound(@NotNull BlockSource source) {
        RandomSource random = source.level().getRandom();
        source.level().playSound(null, source.pos(), SoundEvents.GENERIC_EXPLODE.value(),
                SoundSource.NEUTRAL, 3.0f, 1.0f / (random.nextFloat() * 0.4f + 0.6f));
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
    public MapCodec<DispenseBlunderShot> codec() {
        return MAP_CODEC;
    }

}
