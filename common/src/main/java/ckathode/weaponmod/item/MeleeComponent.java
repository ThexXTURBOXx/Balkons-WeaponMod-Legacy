package ckathode.weaponmod.item;

import ckathode.weaponmod.PhysHelper;
import ckathode.weaponmod.WeaponModAttributes;
import ckathode.weaponmod.WeaponModConfig;
import ckathode.weaponmod.entity.projectile.EntityProjectile;
import com.google.common.collect.Multimap;
import java.util.Locale;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Material;
import org.jetbrains.annotations.Nullable;

public class MeleeComponent extends AbstractWeaponComponent {

    public final MeleeSpecs meleeSpecs;
    public final Tier weaponMaterial;

    public MeleeComponent(MeleeSpecs meleespecs, Tier itemTier) {
        meleeSpecs = meleespecs;
        weaponMaterial = itemTier;
    }

    @Override
    protected void onSetItem() {
    }

    @Override
    public Properties setProperties(Properties properties) {
        return properties.defaultDurability(weaponMaterial == null
                ? meleeSpecs.durabilityBase
                : (int) (meleeSpecs.durabilityBase
                         + weaponMaterial.getUses() * meleeSpecs.durabilityMult));
    }

    @Nullable
    @Override
    public Tier getWeaponMaterial() {
        return weaponMaterial;
    }

    @Override
    public float getDamage() {
        if (weaponMaterial == null) {
            return 0.0f;
        }
        return weaponMaterial.getAttackDamageBonus() * meleeSpecs.damageMult;
    }

    @Override
    public float getEntityDamage() {
        float damage = meleeSpecs.damageBase + getDamage();
        String meleeName = meleeSpecs.name().toLowerCase(Locale.ROOT);
        return damage * WeaponModConfig.get().getMeleeDamage(meleeName);
    }

    @Override
    public float getDestroySpeed(ItemStack itemstack, BlockState block) {
        if (canHarvestBlock(block)) {
            return meleeSpecs.blockDamage * 10.0f;
        }
        Material material = block.getMaterial();
        return (material != Material.PLANT && material != Material.REPLACEABLE_PLANT && material != Material.CORAL && material != Material.LEAVES && material != Material.VEGETABLE) ? 1.0f : meleeSpecs.blockDamage;
    }

    @Override
    public boolean canHarvestBlock(BlockState state) {
        Block block = state.getBlock();
        return block == Blocks.COBWEB;
    }

    @Override
    public boolean mineBlock(ItemStack itemstack, Level world, BlockState block,
                             BlockPos pos, LivingEntity entityliving) {
        if (block.getDestroySpeed(world, pos) != 0.0f) {
            itemstack.hurtAndBreak(meleeSpecs.dmgFromBlock, entityliving,
                    s -> s.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        }
        return true;
    }

    @Override
    public boolean hurtEnemy(ItemStack itemstack, LivingEntity entityliving,
                             LivingEntity attacker) {
        if (entityliving.invulnerableTime == entityliving.invulnerableDuration) {
            float kb = getKnockBack(itemstack, entityliving, attacker);
            PhysHelper.knockBack(entityliving, attacker, kb);
            float ad = getAttackDelay(itemstack, entityliving, attacker);
            entityliving.invulnerableTime += translateToAttackSpeed(ad);
        }
        itemstack.hurtAndBreak(meleeSpecs.dmgFromEntity, attacker,
                s -> s.broadcastBreakEvent(InteractionHand.MAIN_HAND));
        return true;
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
        return (int) Math.max(-9f, Math.min(10f, delta));
    }

    @Override
    public float getKnockBack(ItemStack itemstack, LivingEntity entityliving,
                              LivingEntity attacker) {
        return meleeSpecs.getKnockBack(weaponMaterial)
               * WeaponModConfig.get().getMeleeKnockback(meleeSpecs.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public int getEnchantmentValue() {
        return (weaponMaterial == null) ? 1 : weaponMaterial.getEnchantmentValue();
    }

    @Override
    public void addItemAttributeModifiers(Multimap<Attribute, AttributeModifier> multimap) {
        float dmg = getEntityDamage();
        if (dmg > 0.0f || meleeSpecs.damageMult > 0.0f) {
            try {
                multimap.put(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(IItemWeapon.ATTACK_DAMAGE_MODIFIER,
                                "Weapon attack damage modifier", dmg,
                                AttributeModifier.Operation.ADDITION));
            } catch (Throwable ignored) {
            }
            try {
                float delay = getAttackDelay(null, null, null);
                multimap.put(Attributes.ATTACK_SPEED,
                        new AttributeModifier(IItemWeapon.ATTACK_SPEED_MODIFIER,
                                "Weapon attack speed modifier", -delay,
                                AttributeModifier.Operation.ADDITION));
            } catch (Throwable ignored) {
            }
        }
        float kb = meleeSpecs.getKnockBack(weaponMaterial);
        if (kb != 0.4f) {
            try {
                multimap.put(WeaponModAttributes.WEAPON_KNOCKBACK,
                        new AttributeModifier(IItemWeapon.KNOCKBACK_MODIFIER,
                                "Weapon knockback modifier", kb - 0.4f,
                                AttributeModifier.Operation.ADDITION));
            } catch (Throwable ignored) {
            }
        }
        if (this instanceof IExtendedReachItem) {
            try {
                float reach = ((IExtendedReachItem) this).getExtendedReach(null, null, null);
                multimap.put(WeaponModAttributes.WEAPON_REACH,
                        new AttributeModifier(IItemWeapon.REACH_MODIFIER,
                                "Weapon reach modifier", reach - 3.0f,
                                AttributeModifier.Operation.ADDITION));
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public boolean onLeftClickEntity(ItemStack itemstack, Player player, Entity entity) {
        if (entity instanceof LivingEntity) {
            PhysHelper.prepareKnockbackOnEntity(player, (LivingEntity) entity);
        }
        return false;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack itemstack) {
        return UseAnim.BLOCK;
    }

    @Override
    public int getUseDuration(ItemStack itemstack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(ItemStack itemstack, Level world,
                                                  Player entityplayer, InteractionHand hand) {
        if (getUseAnimation(itemstack) != UseAnim.NONE)
            entityplayer.startUsingItem(hand);
        return new InteractionResultHolder<>(InteractionResult.PASS, itemstack);
    }

    @Override
    public void onUsingTick(Level level, LivingEntity livingEntity, ItemStack stack, int remainingUseDuration) {
    }

    @Override
    public void releaseUsing(ItemStack itemstack, Level world,
                             LivingEntity entityliving, int i) {
    }

    @Override
    public void inventoryTick(ItemStack itemstack, Level world, Entity entity, int i,
                              boolean flag) {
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
        int knockback = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.KNOCKBACK, itemstack);
        if (knockback > 0) {
            entity.setKnockback(knockback);
        }
        if (EnchantmentHelper.getItemEnchantmentLevel(Enchantments.FIRE_ASPECT, itemstack) > 0) {
            entity.setSecondsOnFire(100);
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

        public float getKnockBack(Tier material) {
            return (material == Tiers.GOLD) ? (knockback * 1.5f) : knockback;
        }
    }

}
