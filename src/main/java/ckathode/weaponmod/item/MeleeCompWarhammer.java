package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.PhysHelper;
import ckathode.weaponmod.PlayerWeaponData;
import ckathode.weaponmod.WMUtil;
import ckathode.weaponmod.WarhammerExplosion;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.world.World;

public class MeleeCompWarhammer extends MeleeComponent {

    public MeleeCompWarhammer(Item.ToolMaterial toolmaterial) {
        super(MeleeSpecs.WARHAMMER, toolmaterial);
    }

    @Override
    public float getBlockDamage(ItemStack itemstack, IBlockState block) {
        float f = super.getBlockDamage(itemstack, block);
        float f2 = weaponMaterial.getDamageVsEntity() + 2.0f;
        return f * f2;
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack itemstack, World world,
                                     EntityLivingBase entityliving, int i) {
        int j = getMaxItemUseDuration(itemstack) - i;
        float f = j / 20.0f;
        f = (f * f + f * 2.0f) / 4.0f;
        if (f > 1.0f) {
            superSmash(itemstack, world, entityliving);
        }
    }

    protected void superSmash(ItemStack itemstack, World world, EntityLivingBase entityLiving) {
        entityLiving.swingArm(EnumHand.MAIN_HAND);
        float f = getEntityDamage() / 2.0f;
        f *= BalkonsWeaponMod.instance.config().getExplosionSize("warhammer");
        WarhammerExplosion expl = new WarhammerExplosion(world, entityLiving, entityLiving.posX,
                entityLiving.posY, entityLiving.posZ, f, false, true);
        DamageSource source = entityLiving instanceof EntityPlayer
                ? DamageSource.causePlayerDamage((EntityPlayer) entityLiving)
                : DamageSource.causeMobDamage(entityLiving);
        expl.doEntityExplosion(source);
        expl.doParticleExplosion(true, false);
        PhysHelper.sendExplosion(world, expl, true, false);
        itemstack.damageItem(16, entityLiving);
        if (entityLiving instanceof EntityPlayer) {
            ((EntityPlayer) entityLiving).addExhaustion(6.0f);
            setSmashed((EntityPlayer) entityLiving);
        }
    }

    public void setSmashed(EntityPlayer entityplayer) {
        PlayerWeaponData.setLastWarhammerSmashTicks(entityplayer, entityplayer.ticksExisted);
    }

    public boolean isCharged(EntityPlayer entityplayer) {
        return getCooldown(entityplayer) <= 0;
    }

    @Deprecated
    public float getScaledCooldown(EntityPlayer entityplayer) {
        return getScaledCooldown(entityplayer, 0);
    }

    public float getScaledCooldown(EntityPlayer entityplayer, float partialTicks) {
        return (getCooldown(entityplayer) - partialTicks)
               / BalkonsWeaponMod.instance.config().getWeaponCooldown("warhammer");
    }

    public int getCooldown(EntityPlayer entityplayer) {
        return PlayerWeaponData.getLastWarhammerSmashTicks(entityplayer)
               + BalkonsWeaponMod.instance.config().getWeaponCooldown("warhammer")
               - entityplayer.ticksExisted;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack itemstack) {
        return EnumAction.BOW;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack itemstack) {
        return 72000;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(ItemStack itemstack, World world,
                                                    EntityPlayer entityplayer, EnumHand hand) {
        if (itemstack.isEmpty()) {
            return new ActionResult<>(EnumActionResult.FAIL, itemstack);
        }
        if (isCharged(entityplayer)) {
            entityplayer.setActiveHand(hand);
            return new ActionResult<>(EnumActionResult.SUCCESS, itemstack);
        }
        return new ActionResult<>(EnumActionResult.FAIL, itemstack);
    }

    @Override
    public boolean shouldRenderCooldown() {
        return !isCharged(WMUtil.Client.getLocalPlayer());
    }

    @Override
    public float getCooldown(float partialTicks) {
        EntityPlayer p = WMUtil.Client.getLocalPlayer();
        return p == null ? 0 : getScaledCooldown(p, partialTicks);
    }

}
