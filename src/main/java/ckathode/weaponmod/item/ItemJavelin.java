package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.entity.projectile.EntityJavelin;
import javax.annotation.Nonnull;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumAction;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;
import org.jetbrains.annotations.NotNull;

public class ItemJavelin extends WMItem {
    public ItemJavelin(String id) {
        this(BalkonsWeaponMod.MOD_ID, id);
    }

    public ItemJavelin(String modId, String id) {
        super(modId, id);
        maxStackSize = 16;
    }

    @Override
    public int getItemEnchantability() {
        return 0;
    }

    @Override
    public void onPlayerStoppedUsing(@NotNull ItemStack itemstack, @Nonnull World world,
                                     @Nonnull EntityLivingBase entityLiving, int i) {
        int j = getMaxItemUseDuration(itemstack) - i;
        float f = j / 20.0f;
        f = (f * f + f * 2.0f) / 3.0f;
        if (f < 0.1f) {
            return;
        }
        if (f > 1.0f) {
            f = 1.0f;
        }
        boolean crit = !entityLiving.onGround && !entityLiving.isInWater();
        if (!world.isRemote) {
            EntityJavelin entityjavelin = new EntityJavelin(world, entityLiving);
            entityjavelin.shoot(entityLiving, entityLiving.rotationPitch, entityLiving.rotationYaw, 0.0f,
                    f * BalkonsWeaponMod.instance.modConfig.getProjectileSpeed("javelin") *
                    (1.0f + (crit ? 0.5f : 0.0f)),
                    BalkonsWeaponMod.instance.modConfig.getProjectileInaccuracy("javelin"));
            entityjavelin.setIsCritical(crit);
            world.spawnEntity(entityjavelin);
        }
        world.playSound(null, entityLiving.posX, entityLiving.posY, entityLiving.posZ, SoundEvents.ENTITY_ARROW_SHOOT,
                SoundCategory.PLAYERS, 1.0f, 1.0f / (itemRand.nextFloat() * 0.4f + 0.8f));
        if (entityLiving instanceof EntityPlayer && !((EntityPlayer) entityLiving).isCreative()) {
            WMItem.decrStackSize(itemstack, 1, entityLiving);
        }
    }

    @Override
    public int getMaxItemUseDuration(@Nonnull ItemStack itemstack) {
        return 72000;
    }

    @Nonnull
    @Override
    public EnumAction getItemUseAction(@Nonnull ItemStack itemstack) {
        return EnumAction.BOW;
    }

    @Nonnull
    @Override
    public ActionResult<ItemStack> onItemRightClick(@Nonnull World world, EntityPlayer entityplayer,
                                                    @Nonnull EnumHand hand) {
        entityplayer.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.SUCCESS, entityplayer.getHeldItem(hand));
    }

    @Override
    public boolean isFull3D() {
        return true;
    }
}
