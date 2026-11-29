package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.PhysHelper;
import ckathode.weaponmod.ReloadHelper;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.enchantment.UnbreakingEnchantment;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.stats.Stats;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.World;
import net.minecraftforge.registries.ForgeRegistries;
import org.jetbrains.annotations.NotNull;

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
    public boolean canApplyAtEnchantingTable(@NotNull ItemStack stack, @NotNull Enchantment enchantment) {
        return rangedComponent.canApplyEnchantment(stack, enchantment); // do not allow melee enchantments
    }

    @Override
    public void addInformation(ItemStack stack, @Nullable World world, List<ITextComponent> tooltip,
                               ITooltipFlag flag) {
        super.addInformation(stack, world, tooltip, flag);
        // 2 is ID for short
        if (hasBayonet() && stack.hasTag() && stack.getTag().contains("bayonetDamage", 2)) {
            short dmg = stack.getTag().getShort("bayonetDamage");
            if (dmg != 0) {
                tooltip.add(new TranslationTextComponent("tooltip.bayonetdurability",
                        bayonetDurability - dmg, bayonetDurability));
            }
        }
    }

    @Override
    public boolean hitEntity(@NotNull ItemStack itemstack, @NotNull LivingEntity entityliving,
                             @NotNull LivingEntity attacker) {
        if (hasBayonet()) {
            if (entityliving.hurtResistantTime == entityliving.maxHurtResistantTime) {
                float kb = meleeComponent.getKnockBack(itemstack, entityliving, attacker);
                PhysHelper.knockBack(entityliving, attacker, kb);
                entityliving.hurtResistantTime -= (int) (2.0f / meleeComponent.meleeSpecs.attackDelay);
            }
            if (attacker instanceof PlayerEntity && !((PlayerEntity) attacker).isCreative()) {
                bayonetDamage(itemstack, attacker, meleeComponent.meleeSpecs.dmgFromEntity);
            }
        }
        return true;
    }

    @Override
    public boolean onBlockDestroyed(@NotNull ItemStack itemstack, @NotNull World world,
                                    @NotNull BlockState block, @NotNull BlockPos pos,
                                    @NotNull LivingEntity entityliving) {
        if (hasBayonet() && block.getBlockHardness(world, pos) != 0.0 &&
            entityliving instanceof PlayerEntity && !((PlayerEntity) entityliving).isCreative()) {
            bayonetDamage(itemstack, entityliving, meleeComponent.meleeSpecs.dmgFromBlock);
        }
        return true;
    }

    public void bayonetDamage(ItemStack itemstack, LivingEntity entityliving, int damage) {
        if (!itemstack.isDamageable()) return;

        if (itemstack.getTag() == null) {
            itemstack.setTag(new CompoundNBT());
        }

        int bayonetdamage = itemstack.getTag().getShort("bayonetDamage") +
                            getBayonetDamageToAdd(itemstack, entityliving, damage);
        if (bayonetdamage > bayonetDurability) {
            entityliving.renderBrokenItemStack(itemstack);
            if (entityliving instanceof PlayerEntity)
                ((PlayerEntity) entityliving).addStat(Stats.ITEM_BROKEN.get(this));
            bayonetdamage = 0;
            ItemStack itemstack2 = new ItemStack(BalkonsWeaponMod.musket, 1);
            itemstack2.setDamage(itemstack.getDamage());
            if (BalkonsWeaponMod.instance.config().keepMusketBayonetEnchantments.get()) {
                copyNbtAndApplicableEnchantments(itemstack, itemstack2);
            }
            entityliving.setItemStackToSlot(EquipmentSlotType.MAINHAND, itemstack2);
            ReloadHelper.setReloadState(itemstack2, ReloadHelper.getReloadState(itemstack));
        }
        itemstack.getTag().putShort("bayonetDamage", (short) bayonetdamage);
    }

    public static void copyNbtAndApplicableEnchantments(ItemStack source, ItemStack target) {
        if (!source.hasTag()) return;

        target.setTag(source.getTag().copy());
        target.getTag().remove("bayonetDamage");
        ListNBT enchantments = target.getEnchantmentTagList();
        if (enchantments == null) return;

        for (int i = enchantments.size() - 1; i >= 0; i--) {
            ResourceLocation enchantmentId = ResourceLocation.tryCreate(enchantments.getCompound(i).getString("id"));
            Enchantment enchantment = ForgeRegistries.ENCHANTMENTS.getValue(enchantmentId);
            if (enchantment == null || !enchantment.canApply(target)) {
                enchantments.remove(i);
            }
        }
    }

    protected int getBayonetDamageToAdd(ItemStack itemstack, LivingEntity entityliving, int damage) {
        if (damage > 0) {
            int j = EnchantmentHelper.getEnchantmentLevel(Enchantments.UNBREAKING, itemstack);
            int k = 0;

            for (int l = 0; j > 0 && l < damage; l++) {
                if (UnbreakingEnchantment.negateDamage(itemstack, j, entityliving.getRNG())) {
                    k++;
                }
            }

            damage -= k;
        }
        return Math.max(damage, 0);
    }

}
