package ckathode.weaponmod.entity.projectile.dispense;

import ckathode.weaponmod.BalkonsWeaponMod;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.dispenser.ShootProjectileDispenseBehavior.DispenseSound;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.util.valueproviders.ConstantFloat;
import net.minecraft.util.valueproviders.FloatProvider;
import net.minecraft.util.valueproviders.FloatProviders;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public record DispenseWeaponProjectile(
        Vec3 offset, double scale, float uncertainty, float power, float yvel,
        boolean noDefaultSound, boolean noDefaultParticle, List<DispenseSound> sounds, List<DispenseParticle> particles
) implements DispenseBehavior {

    public static final Identifier ID = BalkonsWeaponMod.id("weapon-projectile");

    public static final MapCodec<DispenseWeaponProjectile> MAP_CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                            Vec3.CODEC.fieldOf("offset").orElse(new Vec3(0.0, 0.1, 0.0)).forGetter(DispenseWeaponProjectile::offset),
                            Codec.DOUBLE.fieldOf("scale").orElse(0.7).forGetter(DispenseWeaponProjectile::scale),
                            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("uncertainty").orElse(6.0f).forGetter(DispenseWeaponProjectile::uncertainty),
                            ExtraCodecs.NON_NEGATIVE_FLOAT.fieldOf("power").orElse(1.1f).forGetter(DispenseWeaponProjectile::power),
                            Codec.FLOAT.fieldOf("yvel").orElse(0.1f).forGetter(DispenseWeaponProjectile::yvel),
                            Codec.BOOL.fieldOf("no_default_sound").orElse(false).forGetter(DispenseWeaponProjectile::noDefaultSound),
                            Codec.BOOL.fieldOf("no_default_particle").orElse(false).forGetter(DispenseWeaponProjectile::noDefaultParticle),
                            Codec.list(DispenseSound.CODEC).fieldOf("sounds").orElse(List.of()).forGetter(DispenseWeaponProjectile::sounds),
                            Codec.list(DispenseParticle.CODEC).fieldOf("particles").orElse(List.of()).forGetter(DispenseWeaponProjectile::particles)
                    )
                    .apply(i, DispenseWeaponProjectile::new)
    );

    @NotNull
    @Override
    public DispenseBehavior.DispenseResult execute(@NotNull BlockSource source, @NotNull ItemStack dispensed) {
        ServerLevel level = source.level();
        Direction direction = source.state().getValue(DispenserBlock.FACING);
        Position position = DispenserBlock.getDispensePosition(source, scale, offset);
        if (dispensed.getItem() instanceof ProjectileItem projectileItem) {
            Projectile.spawnProjectileUsingShoot(
                    projectileItem.asProjectile(level, position, dispensed, direction),
                    level,
                    dispensed,
                    direction.getStepX(),
                    direction.getStepY() + yvel,
                    direction.getStepZ(),
                    power,
                    uncertainty
            );
        }

        dispensed.shrink(1);
        return DispenseBehavior.DispenseResult.success(dispensed);
    }

    @Override
    public void playSuccessSound(@NotNull BlockSource source) {
        if (!noDefaultSound)
            DispenseBehavior.super.playSuccessSound(source);

        Direction direction = source.state().getValueOrElse(DispenserBlock.FACING, Direction.UP);
        Vec3 pos = Vec3.atCenterOf(source.pos()).relative(direction, 0.5);
        RandomSource random = source.level().getRandom();
        for (DispenseSound sound : sounds) {
            source.level().playSound(null, pos.x(), pos.y(), pos.z(), sound.sound(), SoundSource.BLOCKS,
                    sound.volume().sample(random), sound.pitch().sample(random));
        }
    }

    @Override
    public void playAnimation(@NotNull BlockSource source, @NotNull Direction direction) {
        if (!noDefaultParticle)
            DispenseBehavior.super.playAnimation(source, direction);

        Vec3 pos = Vec3.atCenterOf(source.pos()).relative(direction, 0.5);
        RandomSource random = source.level().getRandom();
        for (DispenseParticle particle : particles) {
            source.level().addParticle(particle.particle,
                    pos.x() + direction.getStepX(), pos.y() + direction.getStepY(), pos.z() + direction.getStepZ(),
                    particle.xd.sample(random), particle.yd.sample(random), particle.zd.sample(random));
        }
    }

    public static DispenseWeaponProjectile.Builder builder() {
        return new DispenseWeaponProjectile.Builder();
    }

    @NotNull
    @Override
    public MapCodec<DispenseWeaponProjectile> codec() {
        return MAP_CODEC;
    }

    public record DispenseParticle(ParticleOptions particle,
                                   FloatProvider xd, FloatProvider yd, FloatProvider zd) {

        public static final Codec<DispenseParticle> CODEC = RecordCodecBuilder.create(
                i -> i.group(
                                ParticleTypes.CODEC.fieldOf("particle").forGetter(DispenseParticle::particle),
                                FloatProviders.CODEC.fieldOf("xd").forGetter(DispenseParticle::xd),
                                FloatProviders.CODEC.fieldOf("yd").forGetter(DispenseParticle::yd),
                                FloatProviders.CODEC.fieldOf("zd").forGetter(DispenseParticle::zd)
                        )
                        .apply(i, DispenseParticle::new)
        );

        public DispenseParticle(ParticleOptions particle, float xd, float yd, float zd) {
            this(particle, ConstantFloat.of(xd), ConstantFloat.of(yd), ConstantFloat.of(zd));
        }

    }

    public static class Builder {

        private Vec3 offset = new Vec3(0.0, 0.1, 0.0);
        private double scale = 0.7F;
        private float uncertainty = 6.0F;
        private float power = 1.1F;
        private float yvel = 0.1F;
        private boolean noDefaultSound = false;
        private boolean noDefaultParticle = false;
        private final List<DispenseSound> sounds = new ArrayList<>();
        private final List<DispenseParticle> particles = new ArrayList<>();

        public DispenseWeaponProjectile.Builder position(Vec3 offset, double scale) {
            this.offset = offset;
            this.scale = scale;
            return this;
        }

        public DispenseWeaponProjectile.Builder uncertainty(float uncertainty) {
            this.uncertainty = uncertainty;
            return this;
        }

        public DispenseWeaponProjectile.Builder power(float power) {
            this.power = power;
            return this;
        }

        public DispenseWeaponProjectile.Builder yvel(float yvel) {
            this.yvel = yvel;
            return this;
        }

        public DispenseWeaponProjectile.Builder noDefaultSound() {
            this.noDefaultSound = true;
            return this;
        }

        public DispenseWeaponProjectile.Builder noDefaultParticle() {
            this.noDefaultParticle = true;
            return this;
        }

        public DispenseWeaponProjectile.Builder sound(DispenseSound sound) {
            this.sounds.add(sound);
            return this;
        }

        public DispenseWeaponProjectile.Builder particle(DispenseParticle particle) {
            this.particles.add(particle);
            return this;
        }

        public DispenseWeaponProjectile build() {
            return new DispenseWeaponProjectile(offset, scale, uncertainty, power, yvel,
                    noDefaultSound, noDefaultParticle, sounds, particles);
        }

    }

}
