package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.PhysHelper;
import ckathode.weaponmod.WeaponModAttributes;
import ckathode.weaponmod.entity.projectile.EntityProjectile;
import com.google.common.collect.Multimap;
import java.util.Locale;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Enchantments;
import net.minecraft.item.EnumAction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.jetbrains.annotations.Nullable;

public class MeleeComponent extends AbstractWeaponComponent {

    public final MeleeSpecs meleeSpecs;
    public final Item.ToolMaterial weaponMaterial;

    public MeleeComponent(MeleeSpecs meleespecs, Item.ToolMaterial toolmaterial) {
        meleeSpecs = meleespecs;
        weaponMaterial = toolmaterial;
    }

    @Override
    protected void onSetItem() {
    }

    @Override
    public void setThisItemProperties() {
        item.setMaxDamage(weaponMaterial == null
                ? meleeSpecs.durabilityBase
                : (int) (meleeSpecs.durabilityBase
                         + weaponMaterial.getMaxUses() * meleeSpecs.durabilityMult));
    }

    @Nullable
    @Override
    public Item.ToolMaterial getWeaponMaterial() {
        return weaponMaterial;
    }

    @Override
    public float getEntityDamageMaterialPart() {
        if (weaponMaterial == null) {
            return 0.0f;
        }
        return weaponMaterial.getDamageVsEntity() * meleeSpecs.damageMult;
    }

    @Override
    public float getEntityDamage() {
        float damage = meleeSpecs.damageBase + getEntityDamageMaterialPart();
        String meleeName = meleeSpecs.name().toLowerCase(Locale.ROOT);
        return damage * BalkonsWeaponMod.instance.config().getMeleeDamage(meleeName);
    }

    @Override
    public float getBlockDamage(ItemStack itemstack, IBlockState block) {
        if (canHarvestBlock(block)) {
            return meleeSpecs.blockDamage * 10.0f;
        }
        Material material = block.getMaterial();
        return (material != Material.PLANTS && material != Material.VINE && material != Material.CORAL && material != Material.LEAVES && material != Material.GOURD) ? 1.0f : meleeSpecs.blockDamage;
    }

    @Override
    public boolean canHarvestBlock(IBlockState state) {
        Block block = state.getBlock();
        return block == Blocks.WEB;
    }

    @Override
    public boolean onBlockDestroyed(ItemStack itemstack, World world, IBlockState block,
                                    BlockPos pos, EntityLivingBase entityliving) {
        if (block.getBlockHardness(world, pos) != 0.0f) {
            itemstack.damageItem(meleeSpecs.dmgFromBlock, entityliving);
        }
        return true;
    }

    @Override
    public boolean hitEntity(ItemStack itemstack, EntityLivingBase entityliving,
                             EntityLivingBase attacker) {
        if (entityliving.hurtResistantTime == entityliving.maxHurtResistantTime) {
            float kb = getKnockBack(itemstack, entityliving, attacker);
            PhysHelper.knockBack(entityliving, attacker, kb);
            float ad = getAttackDelay(itemstack, entityliving, attacker);
            entityliving.hurtResistantTime += translateToAttackSpeed(ad);
        }
        itemstack.damageItem(meleeSpecs.dmgFromEntity, attacker);
        return true;
    }

    @Override
    public float getAttackDelay(ItemStack itemstack, EntityLivingBase entityliving,
                                EntityLivingBase attacker) {
        return meleeSpecs.attackDelay
               / BalkonsWeaponMod.instance.config().getMeleeAttackSpeed(
                meleeSpecs.name().toLowerCase(Locale.ROOT));
    }

    private int translateToAttackSpeed(float ad) {
        if (ad <= 0.0f) return 0;
        int delta = Math.round(10f * (ad / 2.5f - 1.0f));
        return (int) Math.max(-9f, Math.min(10f, delta));
    }

    @Override
    public float getKnockBack(ItemStack itemstack, EntityLivingBase entityliving,
                              EntityLivingBase attacker) {
        return meleeSpecs.getKnockBack(weaponMaterial)
               * BalkonsWeaponMod.instance.config().getMeleeKnockback(
                meleeSpecs.name().toLowerCase(Locale.ROOT));
    }

    @Override
    public int getItemEnchantability() {
        return (weaponMaterial == null) ? 1 : weaponMaterial.getEnchantability();
    }

    @Override
    public void addItemAttributeModifiers(Multimap<String, AttributeModifier> multimap) {
        float dmg = getEntityDamage();
        if (dmg > 0.0f || meleeSpecs.damageMult > 0.0f) {
            try {
                multimap.put(SharedMonsterAttributes.ATTACK_DAMAGE.getAttributeUnlocalizedName(),
                        new AttributeModifier(IItemWeapon.ATTACK_DAMAGE_MODIFIER,
                                "Weapon attack damage modifier", dmg, 0));
            } catch (Throwable ignored) {
            }
            try {
                float delay = getAttackDelay(null, null, null);
                multimap.put(SharedMonsterAttributes.ATTACK_SPEED.getAttributeUnlocalizedName(),
                        new AttributeModifier(IItemWeapon.ATTACK_SPEED_MODIFIER,
                                "Weapon attack speed modifier", -delay, 0));
            } catch (Throwable ignored) {
            }
        }
        float kb = meleeSpecs.getKnockBack(weaponMaterial);
        if (kb != 0.4f) {
            try {
                multimap.put(WeaponModAttributes.WEAPON_KNOCKBACK.getAttributeUnlocalizedName(),
                        new AttributeModifier(IItemWeapon.KNOCKBACK_MODIFIER,
                                "Weapon knockback modifier", kb - 0.4f, 0));
            } catch (Throwable ignored) {
            }
        }
        if (this instanceof IExtendedReachItem) {
            try {
                float reach = ((IExtendedReachItem) this).getExtendedReach(null, null, null);
                multimap.put(WeaponModAttributes.WEAPON_REACH.getAttributeUnlocalizedName(),
                        new AttributeModifier(IItemWeapon.REACH_MODIFIER,
                                "Weapon reach modifier", reach - 3.0f, 0));
            } catch (Throwable ignored) {
            }
        }
    }

    @Override
    public boolean onLeftClickEntity(ItemStack itemstack, EntityPlayer player, Entity entity) {
        if (entity instanceof EntityLivingBase) {
            PhysHelper.prepareKnockbackOnEntity(player, (EntityLivingBase) entity);
        }
        return false;
    }

    @Override
    public EnumAction getItemUseAction(ItemStack itemstack) {
        return EnumAction.BLOCK;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack itemstack) {
        return 72000;
    }

    @Override
    public ActionResult<ItemStack> onItemRightClick(ItemStack itemstack, World world,
                                                    EntityPlayer entityplayer, EnumHand hand) {
        if (getItemUseAction(itemstack) != EnumAction.NONE)
            entityplayer.setActiveHand(hand);
        return new ActionResult<>(EnumActionResult.PASS, itemstack);
    }

    @Override
    public void onUsingTick(ItemStack itemstack, EntityLivingBase entityliving, int count) {
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack itemstack, World world,
                                     EntityLivingBase entityliving, int i) {
    }

    @Override
    public void onUpdate(ItemStack itemstack, World world, Entity entity, int i,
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

    public static void applyProjectileEnchantments(EntityProjectile entity, ItemStack itemstack) {
        int knockback = EnchantmentHelper.getEnchantmentLevel(Enchantments.KNOCKBACK, itemstack);
        if (knockback > 0) {
            entity.setKnockbackStrength(knockback);
        }
        if (EnchantmentHelper.getEnchantmentLevel(Enchantments.FIRE_ASPECT, itemstack) > 0) {
            entity.setFire(100);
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
                   float blockdmg, float knockback, int dmgfromentity, int dmgfromblock,
                   float attackdelay) {
            durabilityBase = durbase;
            durabilityMult = durmult;
            damageBase = dmgbase;
            damageMult = dmgmult;
            blockDamage = blockdmg;
            this.knockback = knockback;
            dmgFromEntity = dmgfromentity;
            dmgFromBlock = dmgfromblock;
            attackDelay = attackdelay;
        }

        public float getKnockBack(final Item.ToolMaterial material) {
            return (material == Item.ToolMaterial.GOLD) ? (knockback * 1.5f) : knockback;
        }
    }

}
