package ckathode.weaponmod.item;

import ckathode.weaponmod.PhysHelper;
import ckathode.weaponmod.PlayerWeaponData;
import ckathode.weaponmod.WMItemBuilder;
import ckathode.weaponmod.WMUtil;
import ckathode.weaponmod.WarhammerExplosion;
import ckathode.weaponmod.WeaponModConfig;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.component.Tool;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;

public class MeleeCompWarhammer extends MeleeComponent {

    public static final String WOOD_ID = "warhammer.wood";
    public static final ItemMelee WOOD_ITEM = WMItemBuilder.createStandardWarhammer(Tiers.WOOD);

    public static final String STONE_ID = "warhammer.stone";
    public static final ItemMelee STONE_ITEM = WMItemBuilder.createStandardWarhammer(Tiers.STONE);

    public static final String IRON_ID = "warhammer.iron";
    public static final ItemMelee IRON_ITEM = WMItemBuilder.createStandardWarhammer(Tiers.IRON);

    public static final String GOLD_ID = "warhammer.gold";
    public static final ItemMelee GOLD_ITEM = WMItemBuilder.createStandardWarhammer(Tiers.GOLD);

    public static final String DIAMOND_ID = "warhammer.diamond";
    public static final ItemMelee DIAMOND_ITEM = WMItemBuilder.createStandardWarhammer(Tiers.DIAMOND);

    public static final String NETHERITE_ID = "warhammer.netherite";
    public static final ItemMelee NETHERITE_ITEM = WMItemBuilder.createStandardWarhammer(Tiers.NETHERITE);

    public MeleeCompWarhammer(Tier itemTier) {
        super(MeleeSpecs.WARHAMMER, itemTier);
    }

    @Override
    public Tool getToolComponent() {
        Tool orig = super.getToolComponent();
        if (orig == null) return null;
        return new Tool(orig.rules(), orig.defaultMiningSpeed() * (weaponMaterial.getAttackDamageBonus() + 2.0f),
                meleeSpecs.dmgFromBlock);
    }

    @Override
    public void releaseUsing(ItemStack itemstack, Level world,
                             LivingEntity entityliving, int i) {
        int j = getUseDuration(itemstack) - i;
        float f = j / 20.0f;
        f = (f * f + f * 2.0f) / 4.0f;
        if (f > 1.0f) {
            superSmash(itemstack, world, entityliving);
        }
    }

    protected void superSmash(ItemStack itemstack, Level world, LivingEntity entityLiving) {
        entityLiving.swing(InteractionHand.MAIN_HAND);
        float f = getEntityDamage() / 2.0f;
        f *= WeaponModConfig.get().getExplosionSize("warhammer");
        WarhammerExplosion expl = new WarhammerExplosion(world, entityLiving, entityLiving.getX(),
                entityLiving.getY(), entityLiving.getZ(), f, false, Explosion.BlockInteraction.DESTROY);
        DamageSource source = entityLiving instanceof Player player
                ? world.damageSources().playerAttack(player)
                : world.damageSources().mobAttack(entityLiving);
        expl.doEntityExplosion(source);
        expl.doParticleExplosion(true, false);
        PhysHelper.sendExplosion(world, expl, true, false);
        itemstack.hurtAndBreak(16, entityLiving, EquipmentSlot.MAINHAND);
        if (entityLiving instanceof Player player) {
            player.causeFoodExhaustion(6.0f);
            setSmashed(player);
        }
    }

    public void setSmashed(Player entityplayer) {
        PlayerWeaponData.setLastWarhammerSmashTicks(entityplayer, entityplayer.tickCount);
    }

    public boolean isCharged(Player player) {
        return getCooldown(player) <= 0;
    }

    @Deprecated
    public float getScaledCooldown(Player player) {
        return getScaledCooldown(player, 0);
    }

    public float getScaledCooldown(Player player, float partialTicks) {
        return (getCooldown(player) - partialTicks)
               / WeaponModConfig.get().getWeaponCooldown("warhammer");
    }

    public int getCooldown(Player player) {
        return PlayerWeaponData.getLastWarhammerSmashTicks(player) +
               WeaponModConfig.get().getWeaponCooldown("warhammer") - player.tickCount;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack itemstack) {
        return UseAnim.BOW;
    }

    @Override
    public int getUseDuration(ItemStack itemstack) {
        return 72000;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(ItemStack itemstack, Level world,
                                                  Player entityplayer, InteractionHand hand) {
        if (itemstack.isEmpty()) {
            return new InteractionResultHolder<>(InteractionResult.FAIL, itemstack);
        }
        if (isCharged(entityplayer)) {
            entityplayer.startUsingItem(hand);
            return new InteractionResultHolder<>(InteractionResult.SUCCESS, itemstack);
        }
        return new InteractionResultHolder<>(InteractionResult.FAIL, itemstack);
    }

    @Override
    public boolean shouldRenderCooldown() {
        Player p = WMUtil.Client.getLocalPlayer();
        return p != null && !isCharged(p);
    }

    @Override
    public float getCooldown(float partialTicks) {
        Player p = WMUtil.Client.getLocalPlayer();
        return p == null ? 0 : getScaledCooldown(p, partialTicks);
    }

}
