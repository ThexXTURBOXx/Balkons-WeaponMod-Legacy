package ckathode.weaponmod.entity.projectile;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.PlayerWeaponData;
import ckathode.weaponmod.WeaponDamageSource;
import ckathode.weaponmod.item.ItemFlail;
import javax.annotation.Nonnull;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.world.World;

public class EntityFlail extends EntityMaterialProjectile<EntityFlail> {
    public static final String NAME = "flail";

    public boolean isSwinging;
    private float flailDamage;
    private double distanceTotal;
    private double distanceX;
    private double distanceY;
    private double distanceZ;

    public EntityFlail(World world) {
        super(BalkonsWeaponMod.entityFlail, world);
        ignoreFrustumCheck = true;
        flailDamage = 1.0f;
        distanceTotal = 0.0;
        distanceZ = distanceTotal;
        distanceY = distanceTotal;
        distanceX = distanceTotal;
    }

    public EntityFlail(World world, double d, double d1, double d2) {
        this(world);
        setPosition(d, d1, d2);
    }

    public EntityFlail(World worldIn, EntityLivingBase shooter, ItemStack itemstack) {
        this(worldIn, shooter.posX, shooter.posY + shooter.getEyeHeight() - 0.3, shooter.posZ);
        setShooter(shooter);
        setPickupStatusFromEntity(shooter);
        setThrownItemStack(itemstack);
        distanceTotal = 0.0;
    }

    @Override
    protected boolean isDisabled() {
        return !BalkonsWeaponMod.instance.modConfig.isEnabled("flail");
    }

    @Override
    public void shoot(Entity entity, float f, float f1, float f2, float f3, float f4) {
        motionX += entity.motionX;
        motionZ += entity.motionZ;
        if (!entity.onGround) {
            motionY += entity.motionY;
        }
        swing(f, f1, f3, f4);
    }

    @Override
    public void tick() {
        super.tick();
        Entity shooter = getShooter();
        if (shooter != null) {
            distanceX = shooter.posX - posX;
            distanceY = shooter.posY - posY;
            distanceZ = shooter.posZ - posZ;
            distanceTotal =
                    Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);
            if (distanceTotal > 3.0) {
                returnToOwner(true);
            }
            if (shooter instanceof EntityLivingBase) {
                ItemStack itemstack = ((EntityLivingBase) shooter).getHeldItemMainhand();
                ItemStack thrownItem = getWeapon();
                if (itemstack.isEmpty() ||
                    (!thrownItem.isEmpty() && !ItemStack.areItemStacksEqual(itemstack, thrownItem)) ||
                    !shooter.isAlive()) {
                    pickUpByOwner();
                }
            }
        } else if (!world.isRemote()) {
            remove();
        }
        if (inGround) {
            inGround = false;
            return;
        }
        returnToOwner(false);
    }

    public void returnToOwner(boolean looseFromGround) {
        if (looseFromGround) {
            inGround = false;
        }
        Entity shooter = getShooter();
        if (shooter == null) {
            return;
        }
        double targetPosX = shooter.posX;
        double targetPosY = shooter.getBoundingBox().minY + 0.4000000059604645;
        double targetPosZ = shooter.posZ;
        float f = 27.0f;
        float f2 = 2.0f;
        targetPosX += -Math.sin((shooter.rotationYaw + f) * 0.017453292f) * Math.cos(shooter.rotationPitch * 0.017453292f) * f2;
        targetPosZ += Math.cos((shooter.rotationYaw + f) * 0.017453292f) * Math.cos(shooter.rotationPitch * 0.017453292f) * f2;
        distanceX = targetPosX - posX;
        distanceY = targetPosY - posY;
        distanceZ = targetPosZ - posZ;
        distanceTotal =
                Math.sqrt(distanceX * distanceX + distanceY * distanceY + distanceZ * distanceZ);
        if (distanceTotal > 3.0) {
            posX = targetPosX;
            posY = targetPosY;
            posZ = targetPosZ;
        } else if (distanceTotal > 2.5) {
            isSwinging = false;
            motionX *= -0.5;
            motionY *= -0.5;
            motionZ *= -0.5;
        }
        if (!isSwinging) {
            float f3 = 0.2f;
            motionX = distanceX * f3 * distanceTotal;
            motionY = distanceY * f3 * distanceTotal;
            motionZ = distanceZ * f3 * distanceTotal;
        }
    }

    public void pickUpByOwner() {
        remove();
        Entity shooter = getShooter();
        if (shooter instanceof EntityPlayer && !getWeapon().isEmpty()) {
            PlayerWeaponData.setFlailThrown((EntityPlayer) shooter, false);
        }
    }

    public void swing(float f, float f1, float f2, float f3) {
        if (isSwinging) {
            return;
        }
        playSound(SoundEvents.ENTITY_ARROW_SHOOT, 0.5f, 0.4f / (rand.nextFloat() * 0.4f + 0.8f));
        float x = -MathHelper.sin(f1 * 0.017453292f) * MathHelper.cos(f * 0.017453292f);
        float y = -MathHelper.sin(f * 0.017453292f);
        float z = MathHelper.cos(f1 * 0.017453292f) * MathHelper.cos(f * 0.017453292f);
        shoot(x, y, z, f2, f3);
        isSwinging = true;
        inGround = false;
    }

    @Override
    public void onHitEntity(RayTraceResult raytraceResult) {
        Entity entity = raytraceResult.entity;
        if (entity.getUniqueID().equals(shootingEntity)) {
            return;
        }

        propagateHitEntity(raytraceResult);
        Entity shooter = getDamagingEntity();
        DamageSource damagesource = shooter instanceof EntityLivingBase
                ? DamageSource.causeMobDamage((EntityLivingBase) shooter)
                : WeaponDamageSource.causeProjectileWeaponDamage(this, shooter);
        if (entity.attackEntityFrom(damagesource, flailDamage
                                                  * BalkonsWeaponMod.instance.modConfig.getMeleeDamage("flail")
                                                  + BalkonsWeaponMod.instance.modConfig.getProjectileDamage("flail")
                                                  + getEnchantmentDamage(entity))) {
            applyEntityHitEffects(entity);
            playHitSound();
            returnToOwner(true);
        } else {
            bounceBack();
        }
    }

    @Override
    public void bounceBack() {
        motionX *= -0.8;
        motionY *= -0.8;
        motionZ *= -0.8;
        rotationYaw += 180.0f;
        prevRotationYaw += 180.0f;
        ticksInAir = 0;
    }

    @Override
    public void playHitSound() {
        if (inGround) {
            return;
        }
        playSound(SoundEvents.ENTITY_PLAYER_HURT, 1.0f, rand.nextFloat() * 0.4f + 0.8f);
    }

    @Override
    public void setThrownItemStack(@Nonnull ItemStack itemstack) {
        if (!itemstack.isEmpty() && !(itemstack.getItem() instanceof ItemFlail)) {
            return;
        }
        super.setThrownItemStack(itemstack);
        flailDamage = itemstack.isEmpty() ? 0 : ((ItemFlail) itemstack.getItem()).getFlailDamage();
    }

    @Override
    public void writeAdditional(NBTTagCompound nbttagcompound) {
        super.writeAdditional(nbttagcompound);
        nbttagcompound.putFloat("fDmg", flailDamage);
    }

    @Override
    public void readAdditional(NBTTagCompound nbttagcompound) {
        super.readAdditional(nbttagcompound);
        flailDamage = nbttagcompound.getFloat("fDmg");
    }

    @Override
    public void onCollideWithPlayer(@Nonnull EntityPlayer entityplayer) {
    }

    @Override
    public int getMaxArrowShake() {
        return 0;
    }
}
