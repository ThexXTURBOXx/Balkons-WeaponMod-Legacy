package ckathode.weaponmod.item;

import ckathode.weaponmod.PhysHelper;
import ckathode.weaponmod.WMRegistries;
import ckathode.weaponmod.WeaponModAttributes;
import ckathode.weaponmod.WeaponModConfig;
import ckathode.weaponmod.entity.projectile.EntityProjectile;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.AttackRange;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.item.component.Weapon;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class MeleeComponent extends AbstractWeaponComponent {

    public final MeleeSpecs meleeSpecs;
    public final ToolMaterial weaponMaterial;

    public MeleeComponent(MeleeSpecs meleespecs, ToolMaterial itemTier) {
        meleeSpecs = meleespecs;
        weaponMaterial = itemTier;
    }

    @Nullable
    @Override
    public ToolMaterial getWeaponMaterial() {
        return weaponMaterial;
    }

    @Override
    protected void onSetItem() {
    }

    @Nullable
    public Tool getToolComponent() {
        HolderGetter<Block> holderGetter =
                BuiltInRegistries.acquireBootstrapRegistrationLookup(BuiltInRegistries.BLOCK);
        return new Tool(List.of(
                Tool.Rule.minesAndDrops(HolderSet.direct(Blocks.COBWEB.arch$holder()),
                        meleeSpecs.blockDamage * 10),
                Tool.Rule.overrideSpeed(holderGetter.getOrThrow(BlockTags.SWORD_INSTANTLY_MINES), Float.MAX_VALUE),
                Tool.Rule.overrideSpeed(holderGetter.getOrThrow(BlockTags.SWORD_EFFICIENT), meleeSpecs.blockDamage)),
                1.0F, meleeSpecs.dmgFromBlock, false);
    }

    @Nullable
    public Weapon getWeaponComponent() {
        return new Weapon(meleeSpecs.dmgFromEntity);
    }

    public float getAttackRange() {
        return 3.0f;
    }

    @Nullable
    public AttackRange getAttackRangeComponent() {
        float r = getAttackRange();
        if (r == 3.0f) return null;
        return new AttackRange(0.0F, r, 0.0F, r + 2, 0.3F, 1.0F);
    }

    @Nullable
    public TagKey<Item> getRepairTag() {
        return weaponMaterial != null ? weaponMaterial.repairItems() : null;
    }

    @Override
    public ItemAttributeModifiers.Builder setAttributes(ItemAttributeModifiers.Builder attributeBuilder) {
        float dmg = getEntityDamage();
        if (dmg > 0.0f || meleeSpecs.damageMult > 0.0f) {
            try {
                attributeBuilder = attributeBuilder
                        .add(Attributes.ATTACK_DAMAGE, new AttributeModifier(Item.BASE_ATTACK_DAMAGE_ID,
                                        dmg, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND);
            } catch (Throwable ignored) {
            }
            try {
                float delay = getAttackDelay(null, null, null);
                attributeBuilder = attributeBuilder
                        .add(Attributes.ATTACK_SPEED, new AttributeModifier(Item.BASE_ATTACK_SPEED_ID,
                                        -delay, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND);
            } catch (Throwable ignored) {
            }
        }
        float kb = meleeSpecs.getKnockBack(weaponMaterial);
        if (kb != 0.4f) {
            try {
                attributeBuilder = attributeBuilder
                        .add(WMRegistries.WEAPON_KNOCKBACK, new AttributeModifier(
                                        WeaponModAttributes.WEAPON_KNOCKBACK_ID,
                                        kb - 0.4f, AttributeModifier.Operation.ADD_VALUE),
                                EquipmentSlotGroup.MAINHAND);
            } catch (Throwable ignored) {
            }
        }
        AttackRange ar = getAttackRangeComponent();
        if (ar != null && ar.maxRange() != 3.0f) {
            attributeBuilder = attributeBuilder
                    .add(WMRegistries.WEAPON_REACH, new AttributeModifier(WeaponModAttributes.WEAPON_REACH_ID,
                                    ar.maxRange() - 3.0f,
                                    AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND);
        }
        return attributeBuilder;
    }

    @Override
    public Properties setProperties(Properties properties) {
        properties = properties
                .durability(weaponMaterial == null
                        ? meleeSpecs.durabilityBase
                        : (int) (meleeSpecs.durabilityBase
                                 + weaponMaterial.durability() * meleeSpecs.durabilityMult));

        TagKey<Item> repairTag = getRepairTag();
        if (repairTag != null)
            properties = properties.repairable(repairTag);

        Tool tool = getToolComponent();
        if (tool != null)
            properties = properties.component(DataComponents.TOOL, tool);

        Weapon weapon = getWeaponComponent();
        if (weapon != null)
            properties = properties.component(DataComponents.WEAPON, weapon);

        AttackRange attackRange = getAttackRangeComponent();
        if (attackRange != null)
            properties = properties.component(DataComponents.ATTACK_RANGE, attackRange);

        return properties;
    }

    @Override
    public float getDamage() {
        if (weaponMaterial == null) {
            return 0.0f;
        }
        return weaponMaterial.attackDamageBonus() * meleeSpecs.damageMult;
    }

    @Override
    public float getEntityDamage() {
        float damage = meleeSpecs.damageBase + getDamage();
        String meleeName = meleeSpecs.name().toLowerCase(Locale.ROOT);
        return damage * WeaponModConfig.get().getMeleeDamage(meleeName);
    }

    @Override
    public void hurtEnemy(@NotNull ItemStack itemstack, @NotNull LivingEntity entityliving,
                          @NotNull LivingEntity attacker) {
        if (entityliving.invulnerableTime == 20) { // == invulnerableDuration
            float kb = getKnockBack(itemstack, entityliving, attacker);
            PhysHelper.knockBack(entityliving, attacker, kb);
            float ad = getAttackDelay(itemstack, entityliving, attacker);
            entityliving.invulnerableTime += translateToAttackSpeed(ad);
        }
    }

    @Override
    public float getAttackDelay(ItemStack itemstack, LivingEntity entityliving,
                                LivingEntity attacker) {
        return meleeSpecs.attackDelay
               / WeaponModConfig.get().getMeleeAttackSpeed(meleeSpecs.name().toLowerCase(Locale.ROOT));
    }

    private int translateToAttackSpeed(float ad) {
        if (ad <= 0.0f) return 0;
        int delta = Math.round(10f * (ad / 2.5f - 1.0f));
        return (int) Math.clamp(delta, -9f, 10f);
    }

    @Override
    public float getKnockBack(ItemStack itemstack, LivingEntity entityliving,
                              LivingEntity attacker) {
        return meleeSpecs.getKnockBack(weaponMaterial)
               * WeaponModConfig.get().getMeleeKnockback(meleeSpecs.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public int getEnchantmentValue() {
        return (weaponMaterial == null) ? 1 : weaponMaterial.enchantmentValue();
    }

    @Override
    public boolean onLeftClickEntity(ItemStack itemstack, Player player, Entity entity) {
        if (entity instanceof LivingEntity livingEntity) {
            PhysHelper.prepareKnockbackOnEntity(player, livingEntity);
        }
        return false;
    }

    @Override
    public @NotNull ItemUseAnimation getUseAnimation(ItemStack itemstack) {
        return ItemUseAnimation.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack itemstack) {
        return 72000;
    }

    @NotNull
    @Override
    public InteractionResult use(ItemStack itemstack, Level world,
                                 Player entityplayer, InteractionHand hand) {
        if (getUseAnimation(itemstack) != ItemUseAnimation.NONE)
            entityplayer.startUsingItem(hand);
        return InteractionResult.PASS;
    }

    @Override
    public void onUsingTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
    }

    @Override
    public boolean releaseUsing(ItemStack itemstack, Level world, LivingEntity entityliving, int i) {
        return false;
    }

    @Override
    public void inventoryTick(@NotNull ItemStack itemStack, @NotNull ServerLevel serverLevel,
                              @NotNull Entity entity, @Nullable EquipmentSlot equipmentSlot) {
    }

    public boolean shouldRenderCooldown() {
        return false;
    }

    @Deprecated
    public float getCooldown() {
        return getCooldown(0);
    }

    public float getCooldown(float partialTicks) {
        return 0;
    }

    public static void applyProjectileEnchantments(EntityProjectile<?> entity, ItemStack itemstack) {
        Registry<Enchantment> enchRegistry = entity.registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        Holder<Enchantment> fireAspect = enchRegistry.get(Enchantments.FIRE_ASPECT).orElse(null);
        if (fireAspect != null && EnchantmentHelper.getItemEnchantmentLevel(fireAspect, itemstack) > 0) {
            entity.igniteForSeconds(100);
        }
    }

    public enum MeleeSpecs {
        SPEAR(0, 1.0f, 3.0f, 1.0f, 1.0f, 0.2f, 1, 2, 2.7f),
        HALBERD(0, 1.0f, 4.0f, 1.0f, 1.5f, 0.6f, 1, 2, 3.2f),
        BATTLEAXE(0, 1.0f, 3.0f, 1.0f, 1.5f, 0.5f, 1, 2, 3.0f),
        WARHAMMER(0, 1.0f, 4.0f, 1.0f, 1.0f, 0.7f, 1, 2, 3.0f),
        KNIFE(0, 0.5f, 3.0f, 1.0f, 1.5f, 0.2f, 1, 2, 2.0f),
        KATANA(0, 1.0f, 1.0f, 1.0f, 1.0f, 0.0f, 1, 2, 1.5f),
        FIREROD(1, 0.0f, 1.0f, 0.0f, 1.0f, 0.4f, 2, 0, 0.0f),
        BOOMERANG(0, 0.5f, 2.0f, 1.0f, 1.0f, 0.4f, 1, 1, 2.0f),
        NONE(0, 1.0f, 1.0f, 0.0f, 1.0f, 0.4f, 0, 0, 0.0f);

        public final int durabilityBase;
        public final float durabilityMult;
        public final float damageBase;
        public final float damageMult;
        public final float blockDamage;
        public final float knockback;
        public final float attackDelay;
        public final int dmgFromEntity;
        public final int dmgFromBlock;

        MeleeSpecs(int durbase, float durmult, float dmgbase, float dmgmult,
                   float blockdmg, float knockbck, int dmgfromentity, int dmgfromblock,
                   float attackdelay) {
            durabilityBase = durbase;
            durabilityMult = durmult;
            damageBase = dmgbase;
            damageMult = dmgmult;
            blockDamage = blockdmg;
            knockback = knockbck;
            dmgFromEntity = dmgfromentity;
            dmgFromBlock = dmgfromblock;
            attackDelay = attackdelay;
        }

        public float getKnockBack(ToolMaterial material) {
            return (material == ToolMaterial.GOLD) ? (knockback * 1.5f) : knockback;
        }
    }

}
