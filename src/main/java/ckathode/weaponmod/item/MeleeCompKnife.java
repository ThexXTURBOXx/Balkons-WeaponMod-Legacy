package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.entity.projectile.EntityKnife;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.EnumAction;
import net.minecraft.item.IItemTier;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.world.World;

public class MeleeCompKnife extends MeleeComponent {

    private final boolean bayonet;

    public MeleeCompKnife(IItemTier itemTier) {
        this(itemTier, false);
    }

    public MeleeCompKnife(IItemTier itemTier, boolean bayonet) {
        super(MeleeSpecs.KNIFE, itemTier);
        this.bayonet = bayonet;
    }

    @Override
    public boolean isRepairableInAnvil(ItemStack toRepair, ItemStack repairMaterial) {
        return !bayonet && super.isRepairableInAnvil(toRepair, repairMaterial);
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(ItemStack itemstack, World world,
                                                    EntityPlayer entityplayer, EnumHand hand) {
        if (!BalkonsWeaponMod.instance.modConfig.canThrowKnife.get()) {
            return super.onItemRightClick(itemstack, world, entityplayer, hand);
        }
        if (!world.isRemote()) {
            EntityKnife entityknife = new EntityKnife(world, entityplayer, itemstack.copy());
            entityknife.shoot(entityplayer, entityplayer.rotationPitch, entityplayer.rotationYaw, 0.0f,
                    BalkonsWeaponMod.instance.modConfig.getProjectileSpeed("knife"),
                    BalkonsWeaponMod.instance.modConfig.getProjectileInaccuracy("knife"));
            applyProjectileEnchantments(entityknife, itemstack);
            world.spawnEntity(entityknife);
        }
        world.playSound(null, entityplayer.posX, entityplayer.posY, entityplayer.posZ, SoundEvents.ENTITY_ARROW_SHOOT
                , SoundCategory.PLAYERS, 1.0f, 1.0f / (weapon.getItemRand().nextFloat() * 0.4f + 0.8f));
        if (!entityplayer.isCreative()) {
            itemstack = itemstack.copy();
            itemstack.shrink(1);
        }
        return new ActionResult<>(EnumActionResult.SUCCESS, itemstack);
    }

    @Override
    public EnumAction getUseAction(ItemStack itemstack) {
        return BalkonsWeaponMod.instance.modConfig.canThrowKnife.get()
                ? EnumAction.NONE : super.getUseAction(itemstack);
    }

}
