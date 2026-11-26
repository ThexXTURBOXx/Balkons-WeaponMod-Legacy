package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.entity.projectile.EntityKnife;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class MeleeCompKnife extends MeleeComponent {

    private final boolean bayonet;

    public MeleeCompKnife(Item.ToolMaterial toolmaterial) {
        this(toolmaterial, false);
    }

    public MeleeCompKnife(Item.ToolMaterial toolmaterial, boolean bayonet) {
        super(MeleeSpecs.KNIFE, toolmaterial);
        this.bayonet = bayonet;
    }

    @Override
    public boolean isRepairableInAnvil(ItemStack toRepair, ItemStack repairMaterial) {
        return !bayonet && super.isRepairableInAnvil(toRepair, repairMaterial);
    }

    @Override
    public ItemStack onItemRightClick(World world, EntityPlayer entityplayer, ItemStack itemstack) {
        if (itemstack == null) {
            return itemstack;
        }
        if (!BalkonsWeaponMod.instance.modConfig.canThrowKnife) {
            return super.onItemRightClick(world, entityplayer, itemstack);
        }
        if (!world.isRemote) {
            EntityKnife entityknife = new EntityKnife(world, entityplayer, itemstack.copy());
            entityknife.setAim(entityplayer, entityplayer.rotationPitch, entityplayer.rotationYaw, 0.0f,
                    BalkonsWeaponMod.instance.modConfig.getProjectileSpeed("knife"),
                    BalkonsWeaponMod.instance.modConfig.getProjectileInaccuracy("knife"));
            applyProjectileEnchantments(entityknife, itemstack);
            world.spawnEntityInWorld(entityknife);
        }
        world.playSoundAtEntity(entityplayer, "random.bow", 1.0F,
                1.0F / (weapon.getItemRand().nextFloat() * 0.4F + 0.8F));
        if (!entityplayer.capabilities.isCreativeMode) {
            itemstack = itemstack.copy();
            itemstack.splitStack(1);
        }
        return itemstack;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack itemstack) {
        return BalkonsWeaponMod.instance.modConfig.canThrowKnife ? EnumAction.none : super.getItemUseAction(itemstack);
    }

    @Override
    public boolean shouldRotateAroundWhenRendering() {
        return true;
    }

}
