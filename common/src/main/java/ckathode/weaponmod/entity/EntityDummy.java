package ckathode.weaponmod.entity;

import ckathode.weaponmod.WMDamageSources;
import ckathode.weaponmod.WMRegistries;
import ckathode.weaponmod.WMUtil;
import ckathode.weaponmod.WeaponModConfig;
import ckathode.weaponmod.item.IItemWeapon;
import dev.architectury.networking.NetworkManager;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class EntityDummy extends Entity {

    public static final String ID = "dummy";
    public static final EntityType<EntityDummy> TYPE = WMRegistries.createEntityType(
            ID, EntityDimensions.fixed(0.5f, 1.9f).withEyeHeight(0.0f), 4, 20, EntityDummy::new);

    private static final EntityDataAccessor<Integer> TIME_SINCE_HIT = SynchedEntityData.defineId(EntityDummy.class,
            EntityDataSerializers.INT);
    private static final EntityDataAccessor<Byte> ROCK_DIRECTION = SynchedEntityData.defineId(EntityDummy.class,
            EntityDataSerializers.BYTE);
    private static final EntityDataAccessor<Integer> CURRENT_DAMAGE = SynchedEntityData.defineId(EntityDummy.class,
            EntityDataSerializers.INT);
    private int durability;

    public EntityDummy(EntityType<EntityDummy> entityType, Level world) {
        super(entityType, world);
        blocksBuilding = true;
        setXRot(-20.0f);
        setRot(getYRot(), getXRot());
        durability = 50;
    }

    public EntityDummy(Level world, double d, double d1, double d2) {
        this(TYPE, world);
        setPos(d, d1, d2);
        setDeltaMovement(Vec3.ZERO);
        xo = d;
        yo = d1;
        zo = d2;
    }

    @NotNull
    @Override
    public EntityType<?> getType() {
        return TYPE;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(TIME_SINCE_HIT, 0);
        builder.define(ROCK_DIRECTION, (byte) 1);
        builder.define(CURRENT_DAMAGE, 0);
    }

    @NotNull
    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity serverEntity) {
        return NetworkManager.createAddEntityPacket(this, serverEntity);
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(WMRegistries.ITEM_DUMMY.get());
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel serverLevel, DamageSource damageSource, float damage) {
        if (!isAlive() || damage <= 0.0f) {
            return false;
        }
        setRockDirection(-getRockDirection());
        setTimeSinceHit(10);
        int i = getCurrentDamage();
        i += (int) (damage * 5.0f);
        if (i > 50) {
            i = 50;
        }
        setCurrentDamage(i);
        markHurt();
        Entity entity = damageSource.getEntity();
        if (entity == null) {
            durability -= (int) damage;
        } else if (damageSource.is(WMDamageSources.WEAPON)) {
            if (entity.getDeltaMovement().length() > 0.5) {
                entity.setDeltaMovement(entity.getDeltaMovement().scale(0.10000000149011612));
                playRandomHitSound();
            } else {
                entity.setDeltaMovement(random.nextFloat() - 0.5f, random.nextFloat() - 0.5f,
                        random.nextFloat() - 0.5f);
            }
        } else {
            playRandomHitSound();
        }
        if (durability <= 0 && serverLevel.getGameRules().get(GameRules.ENTITY_DROPS)) {
            dropAsItem(serverLevel, true, true);
        }
        markHurt();
        return false;
    }

    public void playRandomHitSound() {
        int i = random.nextInt(2);
        if (i == 0) {
            SoundEvents.WOOL.stepSound().ifPresent(s ->
                    playSound(s, 0.7f, 1.0f / (random.nextFloat() * 0.2f + 0.4f)));
        } else {
            SoundEvents.WOOD.stepSound().ifPresent(s ->
                    playSound(s, 0.7f, 1.0f / (random.nextFloat() * 0.2f + 0.2f)));
        }
    }

    @Override
    public void animateHurt(float yaw) {
        setRockDirection(-getRockDirection());
        setTimeSinceHit(10);
        setCurrentDamage(getCurrentDamage() + 10);
    }

    @Override
    public boolean isPickable() {
        return isAlive();
    }

    @Override
    public void tick() {
        if (!WeaponModConfig.get().isEnabled("dummy")) {
            remove(RemovalReason.DISCARDED);
            return;
        }
        super.tick();
        int i = getTimeSinceHit();
        if (i > 0) {
            setTimeSinceHit(i - 1);
        }
        i = getCurrentDamage();
        if (i > 0) {
            setCurrentDamage(i - random.nextInt(2));
        }
        xo = getX();
        yo = getY();
        zo = getZ();
        if (onGround()) {
            setDeltaMovement(Vec3.ZERO);
        } else {
            Vec3 motion = getDeltaMovement();
            double motionX = motion.x * 0.99;
            double motionZ = motion.z * 0.99;
            double motionY = motion.y - 0.05;
            fallDistance += (float) (-motionY);
            setDeltaMovement(motionX, motionY, motionZ);
        }
        setRot(getYRot(), getXRot());
        move(MoverType.SELF, new Vec3(0.0, getDeltaMovement().y, 0.0));
        List<Entity> list = level().getEntities(this, getBoundingBox().inflate(0.2,
                0.0, 0.2), EntitySelector.pushableBy(this));
        if (!list.isEmpty()) {
            for (Entity entity : list) {
                if (!entity.hasPassenger(this)) {
                    push(entity);
                }
            }
        }
    }

    @Override
    public boolean causeFallDamage(double fallDistance, float multiplier, DamageSource source) {
        super.causeFallDamage(fallDistance, multiplier, source);
        if (!onGround()) {
            return false;
        }
        int i = Mth.floor(fallDistance);
        WMUtil.hurt(this, damageSources().fall(), (float) i);
        return false;
    }

    public void dropAsItem(Level level, boolean destroyed, boolean noCreative) {
        if (level instanceof ServerLevel serverLevel) {
            if (destroyed) {
                for (int i = 0; i < random.nextInt(8); ++i) {
                    spawnAtLocation(serverLevel, new ItemStack(Items.LEATHER), 1);
                }
            } else if (noCreative) {
                spawnAtLocation(serverLevel, new ItemStack(WMRegistries.ITEM_DUMMY.get()), 1);
            }
        }
        remove(RemovalReason.DISCARDED);
    }

    @NotNull
    @Override
    public InteractionResult interact(Player entityplayer, @NotNull InteractionHand hand, Vec3 location) {
        ItemStack itemstack = entityplayer.getInventory().getSelectedItem();
        if (!itemstack.isEmpty()) {
            if (itemstack.getItem() instanceof IItemWeapon || itemstack.is(ItemTags.SWORDS) || itemstack.getItem() instanceof BowItem || itemstack.getItem() instanceof ShieldItem) {
                return InteractionResult.FAIL;
            }
        }
        if (entityplayer.isCreative()) {
            dropAsItem(level(), false, false);
            return InteractionResult.SUCCESS;
        }
        dropAsItem(level(), false, true);
        return InteractionResult.SUCCESS;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput valueOutput) {
    }

    @Override
    protected void readAdditionalSaveData(ValueInput valueInput) {
        setPos(getX(), getY(), getZ());
        setRot(getYRot(), getXRot());
    }

    public void setTimeSinceHit(int i) {
        entityData.set(TIME_SINCE_HIT, i);
    }

    public void setRockDirection(int i) {
        entityData.set(ROCK_DIRECTION, (byte) i);
    }

    public void setCurrentDamage(int i) {
        entityData.set(CURRENT_DAMAGE, i);
    }

    public int getTimeSinceHit() {
        return entityData.get(TIME_SINCE_HIT);
    }

    public int getRockDirection() {
        return entityData.get(ROCK_DIRECTION);
    }

    public int getCurrentDamage() {
        return entityData.get(CURRENT_DAMAGE);
    }

}
