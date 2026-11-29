package ckathode.weaponmod.item;

import ckathode.weaponmod.ReloadHelper.ReloadState;
import ckathode.weaponmod.WMUtil;
import ckathode.weaponmod.WeaponModConfig;
import ckathode.weaponmod.entity.projectile.EntityMusketBullet;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class RangedCompMusket extends RangedComponent {

    protected ItemMusket musket;

    public RangedCompMusket() {
        super(RangedSpecs.MUSKET);
    }

    @Override
    protected void onSetItem() {
        super.onSetItem();
        if (item instanceof ItemMusket m) {
            musket = m;
        }
    }

    @Override
    public void effectReloadDone(ItemStack itemstack, Level world, LivingEntity entityliving) {
        entityliving.swing(InteractionHand.MAIN_HAND, itemstack.getInteractAnimation(), true);
        world.playSound(null, entityliving.getX(), entityliving.getY(), entityliving.getZ(),
                SoundEvents.COMPARATOR_CLICK, SoundSource.PLAYERS, 1.0f,
                1.0f / (entityliving.getRandom().nextFloat() * 0.4f + 0.8f));
    }

    @Override
    public void fire(ItemStack itemstack, Level world, LivingEntity entityliving, int i) {
        int j = getUseDuration(itemstack) - i;
        float f = j / 20.0f;
        f = (f * f + f * 2.0f) / 3.0f;
        if (f > 1.0f) {
            f = 1.0f;
        }
        f += 0.02f;
        if (!world.isClientSide() && WeaponModConfig.get().isEnabled("musket")) {
            EntityMusketBullet entitymusketbullet = new EntityMusketBullet(world, entityliving, itemstack);
            entitymusketbullet.shootFromRotation(entityliving, entityliving.getXRot(), entityliving.getYRot(), 0.0f,
                    WeaponModConfig.get().getProjectileSpeed("musket"),
                    WeaponModConfig.get().getProjectileInaccuracy("musket") / f);
            applyProjectileEnchantments(entitymusketbullet, itemstack);
            world.addFreshEntity(entitymusketbullet);
        }
        int deltaDamage = 1;
        boolean flag = itemstack.getDamageValue() + deltaDamage >= itemstack.getMaxDamage();
        if (flag && musket != null && musket.hasBayonet()) {
            int bayonetDamage = itemstack.has(ItemMusket.BAYONET_DAMAGE_TYPE)
                    ? itemstack.get(ItemMusket.BAYONET_DAMAGE_TYPE) : 0;
            ItemStack newStack = new ItemStack(musket.bayonetItem, 1);
            newStack.setDamageValue(bayonetDamage);
            if (WeaponModConfig.get().keepMusketBayonetEnchantments) {
                ItemMusket.copyComponentsAndApplicableEnchantments(itemstack, newStack);
                newStack.remove(ReloadState.TYPE);
            }
            itemstack.hurtAndBreak(deltaDamage, entityliving,
                    entityliving.getUsedItemHand().asEquipmentSlot());
            if (entityliving instanceof Player entityplayer)
                entityplayer.getInventory().add(newStack);
        } else {
            itemstack.hurtAndBreak(deltaDamage, entityliving,
                    entityliving.getUsedItemHand().asEquipmentSlot());
            RangedComponent.setReloadState(itemstack, ReloadState.STATE_NONE);
        }
        postShootingEffects(itemstack, entityliving, world);
    }

    @Override
    public void effectPlayer(ItemStack itemstack, Player entityplayer, Level world) {
        float f = entityplayer.isShiftKeyDown() ? -0.05f : -0.1f;
        double d = -Mth.sin(entityplayer.getYRot() * 0.017453292f) * Mth.cos(0.0f) * f;
        double d2 = Mth.cos(entityplayer.getYRot() * 0.017453292f) * Mth.cos(0.0f) * f;
        entityplayer.setXRot(entityplayer.getXRot() - (entityplayer.isShiftKeyDown() ? 7.5f : 15.0f));
        entityplayer.push(d, 0.0, d2);
    }

    @Override
    public void effectShoot(Level world, double x, double y, double z, float yaw, float pitch) {
        world.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.PLAYERS, 3.0f,
                1.0f / (WMUtil.RANDOM.nextFloat() * 0.4f + 0.7f));
        world.playSound(null, x, y, z, SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 3.0f,
                1.0f / (WMUtil.RANDOM.nextFloat() * 0.4f + 0.4f));
        float particleX = -Mth.sin((yaw + 23.0f) * 0.017453292f) * Mth.cos(pitch * 0.017453292f);
        float particleY = -Mth.sin(pitch * 0.017453292f) + 1.6f;
        float particleZ = Mth.cos((yaw + 23.0f) * 0.017453292f) * Mth.cos(pitch * 0.017453292f);
        if (world.isClientSide()) {
            for (int i = 0; i < 3; ++i) {
                world.addParticle(ParticleTypes.SMOKE, x + particleX, y + particleY, z + particleZ, 0.0, 0.0, 0.0);
            }
            world.addParticle(ParticleTypes.FLAME, x + particleX, y + particleY, z + particleZ, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public float getMaxZoom() {
        return 0.15f;
    }

}
