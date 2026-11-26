package ckathode.weaponmod.entity.projectile;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WeaponDamageSource;
import ckathode.weaponmod.item.IItemWeapon;
import javax.annotation.Nonnull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.network.datasync.DataParameter;
import net.minecraft.network.datasync.DataSerializers;
import net.minecraft.network.datasync.EntityDataManager;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityBoomerang extends EntityMaterialProjectile<EntityBoomerang> {
    public static final String NAME = "boomerang";

    private static final DataParameter<Float> BOOMERANG = EntityDataManager.createKey(EntityBoomerang.class,
            DataSerializers.FLOAT);
    public static final double RETURN_STRENGTH = 0.05;
    public static final float MIN_FLOAT_STRENGTH = 0.4f;
    private float soundTimer;
    public float floatStrength;

    public EntityBoomerang(World world) {
        super(BalkonsWeaponMod.entityBoomerang, world);
    }

    public EntityBoomerang(World world, double x, double y, double z) {
        this(world);
        setPosition(x, y, z);
    }

    public EntityBoomerang(World world, EntityLivingBase shooter, ItemStack itemstack) {
        this(world, shooter.posX, shooter.posY + shooter.getEyeHeight() - 0.1, shooter.posZ);
        setShooter(shooter);
        setPickupStatusFromEntity(shooter);
        setThrownItemStack(itemstack);
        soundTimer = 0.0f;
    }

    @Override
    protected boolean isDisabled() {
        return !BalkonsWeaponMod.instance.modConfig.isEnabled("boomerang");
    }

    @Override
    public void shoot(Entity entity, float f, float f1, float f2, float f3,
                      float f4) {
        float x = -MathHelper.sin(f1 * 0.017453292f) * MathHelper.cos(f * 0.017453292f);
        float y = -MathHelper.sin(f * 0.017453292f);
        float z = MathHelper.cos(f1 * 0.017453292f) * MathHelper.cos(f * 0.017453292f);
        shoot(x, y, z, f3, f4);
        motionX += entity.motionX;
        motionZ += entity.motionZ;
        if (!entity.onGround) {
            motionY += entity.motionY;
        }
        floatStrength = Math.min(1.5f, f3);
        dataManager.set(BOOMERANG, floatStrength);
    }

    @Override
    public void registerData() {
        super.registerData();
        dataManager.register(BOOMERANG, 0.0f);
    }

    @Override
    public void tick() {
        super.tick();
        floatStrength = dataManager.get(BOOMERANG);
        if (inGround) {
            return;
        }
        floatStrength *= 0.994f;
        if (floatStrength < MIN_FLOAT_STRENGTH) {
            if (getIsCritical()) {
                setIsCritical(false);
            }
            floatStrength = 0.0f;
        }
        float limitedStrength = Math.min(1.0f, floatStrength);
        if (!beenInGround) {
            rotationYaw += 20.0f * floatStrength;
        }
        Entity shooter;
        if (!beenInGround && (shooter = getShooter()) != null && floatStrength > 0.0f) {
            double dx = posX - shooter.posX;
            double dy = posY - shooter.posY - shooter.getEyeHeight();
            double dz = posZ - shooter.posZ;
            double d = Math.sqrt(dx * dx + dy * dy + dz * dz);
            dx /= d;
            dy /= d;
            dz /= d;
            motionX -= RETURN_STRENGTH * dx;
            motionY -= RETURN_STRENGTH * dy;
            motionZ -= RETURN_STRENGTH * dz;
            soundTimer += limitedStrength;
            if (soundTimer > 3.0f) {
                playSound(SoundEvents.ENTITY_ARROW_SHOOT, 0.6f,
                        1.0f / (rand.nextFloat() * 0.2f + 2.2f - limitedStrength));
                soundTimer %= 3.0f;
            }
        }
        dataManager.set(BOOMERANG, floatStrength);
    }

    @Override
    public void onHitEntity(RayTraceResult raytraceResult) {
        if (world.isRemote() || floatStrength < MIN_FLOAT_STRENGTH) {
            return;
        }
        Entity entity = raytraceResult.entity;
        Entity shooter = getShooter();
        if (entity == shooter) {
            if (entity instanceof EntityPlayer) {
                EntityPlayer player = (EntityPlayer) entity;
                ItemStack item = getPickupItem();
                if (item.isEmpty()) {
                    return;
                }
                if (player.isCreative() || player.inventory.addItemStackToInventory(item)) {
                    playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.2f,
                            ((rand.nextFloat() - rand.nextFloat()) * 0.7f + 1.0f) * 2.0f);
                    onItemPickup(player);
                    remove();
                }
            }
            return;
        }

        propagateHitEntity(raytraceResult);
        DamageSource damagesource = WeaponDamageSource.causeProjectileWeaponDamage(this, getDamagingEntity());
        ItemStack thrownItem = getWeapon();
        if (thrownItem.isEmpty() || !(thrownItem.getItem() instanceof IItemWeapon)) return;
        float damage =
                ((IItemWeapon) thrownItem.getItem()).getMeleeComponent().getEntityDamage()
                + BalkonsWeaponMod.instance.modConfig.getProjectileDamage("boomerang")
                + getEnchantmentDamage(entity);
        if (getIsCritical()) {
            damage += 2.0f;
        }
        if (entity.attackEntityFrom(damagesource, damage)) {
            applyEntityHitEffects(entity);
            playHitSound();
            if (thrownItem.getDamage() + 1 >= thrownItem.getMaxDamage()) {
                thrownItem.shrink(1);
                remove();
            } else {
                thrownItem.attemptDamageItem(1, rand,
                        shooter instanceof EntityPlayerMP ? (EntityPlayerMP) shooter : null);
                setVelocity(0.0, 0.0, 0.0);
            }
        } else {
            bounceBack();
        }
    }

    @Override
    public void onHitBlock(RayTraceResult raytraceResult) {
        propagateHitBlock(raytraceResult);

        BlockPos blockpos = raytraceResult.getBlockPos();
        xTile = blockpos.getX();
        yTile = blockpos.getY();
        zTile = blockpos.getZ();
        inBlockState = world.getBlockState(blockpos);
        motionX = raytraceResult.hitVec.x - posX;
        motionY = raytraceResult.hitVec.y - posY;
        motionZ = raytraceResult.hitVec.z - posZ;
        float f1 =
                MathHelper.sqrt(motionX * motionX + motionY * motionY + motionZ * motionZ);
        posX -= motionX / f1 * RETURN_STRENGTH;
        posY -= motionY / f1 * RETURN_STRENGTH;
        posZ -= motionZ / f1 * RETURN_STRENGTH;
        motionX *= -rand.nextFloat() * 0.5f;
        motionZ *= -rand.nextFloat() * 0.5f;
        motionY = rand.nextFloat() * 0.1f;
        inGround = raytraceResult.sideHit == EnumFacing.UP;
        setIsCritical(false);
        beenInGround = true;
        floatStrength = 0.0f;
        if (inBlockState != null) {
            inBlockState.onEntityCollision(world, blockpos, this);
        }
    }

    @Override
    public void playHitSound() {
        playSound(SoundEvents.ENTITY_ARROW_HIT, 1.0f, 1.0f / (rand.nextFloat() * 0.4f + 0.9f));
    }

    @Override
    public boolean aimRotation() {
        return beenInGround || floatStrength < MIN_FLOAT_STRENGTH;
    }

    @Override
    public int getMaxLifetime() {
        return (pickupStatus == PickupStatus.ALLOWED || pickupStatus == PickupStatus.OWNER_ONLY) ? 0 : 1200;
    }

    @Override
    public boolean canBeCritical() {
        return true;
    }

    @Override
    public int getMaxArrowShake() {
        return 0;
    }

    @Override
    public float getGravity() {
        return (beenInGround || floatStrength < MIN_FLOAT_STRENGTH) ? (float) RETURN_STRENGTH : 0.0f;
    }

    @Override
    public float getAirResistance() {
        return 0.98f;
    }

    @Override
    public void onCollideWithPlayer(@Nonnull EntityPlayer entityplayer) {
        if (!beenInGround && ticksInAir > 5 && !world.isRemote() && floatStrength >= MIN_FLOAT_STRENGTH &&
            entityplayer.getUniqueID().equals(shootingEntity)) {
            ItemStack item = getPickupItem();
            if (item.isEmpty()) {
                return;
            }
            if (entityplayer.isCreative() || entityplayer.inventory.addItemStackToInventory(item)) {
                playSound(SoundEvents.ENTITY_ITEM_PICKUP, 0.2f,
                        ((rand.nextFloat() - rand.nextFloat()) * 0.7f + 1.0f) * 2.0f);
                onItemPickup(entityplayer);
                remove();
                return;
            }
        }
        super.onCollideWithPlayer(entityplayer);
    }

}
