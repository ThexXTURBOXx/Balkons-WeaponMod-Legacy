package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.PhysHelper;
import ckathode.weaponmod.ReloadHelper;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDurability;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.stats.StatList;
import net.minecraft.util.StatCollector;
import net.minecraft.world.World;

public class ItemMusket extends ItemShooter {

    @Nullable
    protected final Item bayonetItem;
    private final int bayonetDurability;

    public ItemMusket(String id, MeleeComponent meleecomponent, @Nullable Item bayonetitem) {
        this(BalkonsWeaponMod.MOD_ID, id, meleecomponent, bayonetitem);
    }

    public ItemMusket(String modId, String id, MeleeComponent meleecomponent, @Nullable Item bayonetitem) {
        super(modId, id, new RangedCompMusket(), meleecomponent);
        bayonetItem = bayonetitem;
        bayonetDurability =
                meleecomponent.meleeSpecs != MeleeComponent.MeleeSpecs.NONE && meleecomponent.weaponMaterial != null
                        ? meleecomponent.meleeSpecs.durabilityBase +
                          (int) (meleecomponent.weaponMaterial.getMaxUses() * meleecomponent.meleeSpecs.durabilityMult)
                        : 0;
    }

    public boolean hasBayonet() {
        return bayonetItem != null;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void addInformation(ItemStack stack, EntityPlayer player, List tooltip, boolean b) {
        super.addInformation(stack, player, tooltip, b);
        // 2 is ID for short
        if (hasBayonet() && stack.hasTagCompound() && stack.getTagCompound().hasKey("bayonetDamage", 2)) {
            short dmg = stack.getTagCompound().getShort("bayonetDamage");
            if (dmg != 0) {
                tooltip.add(StatCollector.translateToLocalFormatted("tooltip.bayonetdurability",
                        bayonetDurability - dmg, bayonetDurability));
            }
        }
    }

    @Override
    public boolean hitEntity(@Nonnull ItemStack itemstack, @Nonnull EntityLivingBase entityliving,
                             @Nonnull EntityLivingBase attacker) {
        if (hasBayonet()) {
            if (entityliving.hurtResistantTime == entityliving.maxHurtResistantTime) {
                float kb = meleeComponent.getKnockBack(itemstack, entityliving, attacker);
                PhysHelper.knockBack(entityliving, attacker, kb);
                entityliving.hurtResistantTime -= (int) (2.0f / meleeComponent.meleeSpecs.attackDelay);
            }
            if (attacker instanceof EntityPlayer && !((EntityPlayer) attacker).capabilities.isCreativeMode) {
                bayonetDamage(itemstack, attacker, meleeComponent.meleeSpecs.dmgFromEntity);
            }
        }
        return true;
    }

    @Override
    public boolean onBlockDestroyed(ItemStack itemstack, World world, Block block,
                                    int x, int y, int z, EntityLivingBase entityliving) {
        if (hasBayonet() && block.getBlockHardness(world, x, y, z) != 0.0 &&
            entityliving instanceof EntityPlayer && !((EntityPlayer) entityliving).capabilities.isCreativeMode) {
            bayonetDamage(itemstack, entityliving, meleeComponent.meleeSpecs.dmgFromBlock);
        }
        return true;
    }

    public void bayonetDamage(ItemStack itemstack, EntityLivingBase entityliving, int damage) {
        if (!itemstack.isItemStackDamageable()) return;

        if (itemstack.getTagCompound() == null) {
            itemstack.setTagCompound(new NBTTagCompound());
        }

        int bayonetdamage = itemstack.getTagCompound().getShort("bayonetDamage") +
                            getBayonetDamageToAdd(itemstack, entityliving, damage);
        if (bayonetdamage > bayonetDurability) {
            entityliving.renderBrokenItemStack(itemstack);
            if (entityliving instanceof EntityPlayer)
                ((EntityPlayer) entityliving).triggerAchievement(StatList.objectBreakStats[Item.getIdFromItem(this)]);
            bayonetdamage = 0;
            ItemStack itemstack2 = new ItemStack(BalkonsWeaponMod.musket, 1);
            itemstack2.setItemDamage(itemstack.getItemDamage());
            if (BalkonsWeaponMod.instance.config().keepMusketBayonetEnchantments) {
                copyNbtAndApplicableEnchantments(itemstack, itemstack2);
            }
            entityliving.setCurrentItemOrArmor(0, itemstack2);
            ReloadHelper.setReloadState(itemstack2, ReloadHelper.getReloadState(itemstack));
        }
        itemstack.getTagCompound().setShort("bayonetDamage", (short) bayonetdamage);
    }

    public static void copyNbtAndApplicableEnchantments(ItemStack source, ItemStack target) {
        if (!source.hasTagCompound()) return;

        target.setTagCompound((NBTTagCompound) source.getTagCompound().copy());
        target.getTagCompound().removeTag("bayonetDamage");
        NBTTagList enchantments = target.getEnchantmentTagList();
        if (enchantments == null) return;

        for (int i = enchantments.tagCount() - 1; i >= 0; i--) {
            short enchantmentId = enchantments.getCompoundTagAt(i).getShort("id");
            Enchantment enchantment = enchantmentId >= 0 && enchantmentId < Enchantment.enchantmentsList.length
                    ? Enchantment.enchantmentsList[enchantmentId] : null;
            if (enchantment == null || !enchantment.canApply(target)) {
                enchantments.removeTag(i);
            }
        }
    }

    protected int getBayonetDamageToAdd(ItemStack itemstack, EntityLivingBase entityliving, int damage) {
        if (damage > 0) {
            int j = EnchantmentHelper.getEnchantmentLevel(Enchantment.unbreaking.effectId, itemstack);
            int k = 0;

            for (int l = 0; j > 0 && l < damage; l++) {
                if (EnchantmentDurability.negateDamage(itemstack, j, entityliving.getRNG())) {
                    k++;
                }
            }

            damage -= k;
        }
        return Math.max(damage, 0);
    }

}
