package ckathode.weaponmod.item;

import ckathode.weaponmod.PhysHelper;
import ckathode.weaponmod.ReloadHelper;
import ckathode.weaponmod.WMItemBuilder;
import ckathode.weaponmod.WMRegistries;
import ckathode.weaponmod.WeaponModConfig;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.DigDurabilityEnchantment;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ItemMusket extends ItemShooter {

    public static final String ID = "musket";
    public static final ItemMusket ITEM = WMItemBuilder.createStandardMusket();

    public static final String WOOD_ID = "musketbayonet.wood";
    public static final ItemMusket WOOD_ITEM =
            WMItemBuilder.createStandardMusketWithBayonet(Tiers.WOOD, MeleeCompKnife.WOOD_ITEM);

    public static final String STONE_ID = "musketbayonet.stone";
    public static final ItemMusket STONE_ITEM =
            WMItemBuilder.createStandardMusketWithBayonet(Tiers.STONE, MeleeCompKnife.STONE_ITEM);

    public static final String IRON_ID = "musketbayonet.iron";
    public static final ItemMusket IRON_ITEM =
            WMItemBuilder.createStandardMusketWithBayonet(Tiers.IRON, MeleeCompKnife.IRON_ITEM);

    public static final String GOLD_ID = "musketbayonet.gold";
    public static final ItemMusket GOLD_ITEM =
            WMItemBuilder.createStandardMusketWithBayonet(Tiers.GOLD, MeleeCompKnife.GOLD_ITEM);

    public static final String DIAMOND_ID = "musketbayonet.diamond";
    public static final ItemMusket DIAMOND_ITEM =
            WMItemBuilder.createStandardMusketWithBayonet(Tiers.DIAMOND, MeleeCompKnife.DIAMOND_ITEM);

    public static final String NETHERITE_ID = "musketbayonet.netherite";
    public static final ItemMusket NETHERITE_ITEM =
            WMItemBuilder.createStandardMusketWithBayonet(Tiers.NETHERITE, MeleeCompKnife.NETHERITE_ITEM);

    @Nullable
    protected final Item bayonetItem;
    private final int bayonetDurability;

    public ItemMusket(MeleeComponent meleecomponent, @Nullable Item bayonetitem) {
        super(new RangedCompMusket(), meleecomponent);
        bayonetItem = bayonetitem;
        bayonetDurability =
                meleecomponent.meleeSpecs != MeleeComponent.MeleeSpecs.NONE && meleecomponent.weaponMaterial != null
                        ? meleecomponent.meleeSpecs.durabilityBase +
                          (int) (meleecomponent.weaponMaterial.getUses() * meleecomponent.meleeSpecs.durabilityMult)
                        : 0;
    }

    public boolean hasBayonet() {
        return bayonetItem != null;
    }

    @Override
    public boolean canApplyEnchantment(@NotNull ItemStack stack, @NotNull Enchantment enchantment) {
        return rangedComponent.canApplyEnchantment(stack, enchantment); // do not allow melee enchantments
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltipComponents,
                                TooltipFlag isAdvanced) {
        super.appendHoverText(stack, level, tooltipComponents, isAdvanced);
        // 2 is ID for short
        if (hasBayonet() && stack.hasTag() && stack.getTag().contains("bayonetDamage", 2)) {
            short dmg = stack.getTag().getShort("bayonetDamage");
            if (dmg != 0) {
                tooltipComponents.add(new TranslatableComponent("tooltip.bayonetdurability",
                        bayonetDurability - dmg, bayonetDurability));
            }
        }
    }

    @Override
    public boolean hurtEnemy(@NotNull ItemStack itemstack, @NotNull LivingEntity entityliving,
                             @NotNull LivingEntity attacker) {
        if (hasBayonet()) {
            if (entityliving.invulnerableTime == entityliving.invulnerableDuration) {
                float kb = meleeComponent.getKnockBack(itemstack, entityliving, attacker);
                PhysHelper.knockBack(entityliving, attacker, kb);
                entityliving.invulnerableTime -= (int) (2.0f / meleeComponent.meleeSpecs.attackDelay);
            }
            if (attacker instanceof Player && !((Player) attacker).isCreative()) {
                bayonetDamage(itemstack, attacker, meleeComponent.meleeSpecs.dmgFromEntity);
            }
        }
        return true;
    }

    @Override
    public boolean mineBlock(@NotNull ItemStack itemstack, @NotNull Level world,
                             @NotNull BlockState block, @NotNull BlockPos pos,
                             @NotNull LivingEntity entityliving) {
        if (hasBayonet() && block.getDestroySpeed(world, pos) != 0.0 &&
            entityliving instanceof Player && !((Player) entityliving).isCreative()) {
            bayonetDamage(itemstack, entityliving, meleeComponent.meleeSpecs.dmgFromBlock);
        }
        return true;
    }

    public void bayonetDamage(ItemStack itemstack, LivingEntity entityliving, int damage) {
        if (!itemstack.isDamageableItem()) return;

        if (itemstack.getTag() == null) {
            itemstack.setTag(new CompoundTag());
        }

        int bayonetdamage = itemstack.getTag().getShort("bayonetDamage") +
                            getBayonetDamageToAdd(itemstack, entityliving, damage);
        if (bayonetdamage > bayonetDurability) {
            entityliving.broadcastBreakEvent(InteractionHand.MAIN_HAND);
            if (entityliving instanceof Player)
                ((Player) entityliving).awardStat(Stats.ITEM_BROKEN.get(this));
            bayonetdamage = 0;
            ItemStack itemstack2 = new ItemStack(WMRegistries.ITEM_MUSKET.get(), 1);
            itemstack2.setDamageValue(itemstack.getDamageValue());
            if (WeaponModConfig.get().keepMusketBayonetEnchantments) {
                copyNbtAndApplicableEnchantments(itemstack, itemstack2);
            }
            entityliving.setItemSlot(EquipmentSlot.MAINHAND, itemstack2);
            ReloadHelper.setReloadState(itemstack2, ReloadHelper.getReloadState(itemstack));
        }
        itemstack.getTag().putShort("bayonetDamage", (short) bayonetdamage);
    }

    public static void copyNbtAndApplicableEnchantments(ItemStack source, ItemStack target) {
        if (!source.hasTag()) return;

        target.setTag(source.getTag().copy());
        target.getTag().remove("bayonetDamage");
        ListTag enchantments = target.getEnchantmentTags();
        if (enchantments == null) return;

        for (int i = enchantments.size() - 1; i >= 0; i--) {
            ResourceLocation enchantmentId = ResourceLocation.tryParse(enchantments.getCompound(i).getString("id"));
            int finalI = i;
            Registry.ENCHANTMENT.getOptional(enchantmentId).ifPresent(enchantment -> {
                if (!enchantment.canEnchant(target)) {
                    enchantments.remove(finalI);
                }
            });
        }
    }

    protected int getBayonetDamageToAdd(ItemStack itemstack, LivingEntity entityliving, int damage) {
        if (damage > 0) {
            int j = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.UNBREAKING, itemstack);
            int k = 0;

            for (int l = 0; j > 0 && l < damage; l++) {
                if (DigDurabilityEnchantment.shouldIgnoreDurabilityDrop(itemstack, j, entityliving.getRandom())) {
                    k++;
                }
            }

            damage -= k;
        }
        return Math.max(damage, 0);
    }

}
