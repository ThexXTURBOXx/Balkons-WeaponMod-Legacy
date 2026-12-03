package ckathode.weaponmod.item;

import ckathode.weaponmod.BalkonsWeaponMod;
import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import java.util.Random;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.block.BlockState;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.BowItem;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;
import net.minecraft.item.UseAction;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ItemShooter extends BowItem implements IItemWeapon {

    protected static final int MAX_DELAY = 72000;
    public final RangedComponent rangedComponent;
    public final MeleeComponent meleeComponent;

    public ItemShooter(String id, RangedComponent rangedcomponent, MeleeComponent meleecomponent) {
        this(BalkonsWeaponMod.MOD_ID, id, rangedcomponent, meleecomponent);
    }

    public ItemShooter(String modId, String id, RangedComponent rangedcomponent, MeleeComponent meleecomponent) {
        this(modId, id, rangedcomponent, meleecomponent, new Properties());
    }

    public ItemShooter(String id, RangedComponent rangedcomponent, MeleeComponent meleecomponent,
                       Properties properties) {
        this(BalkonsWeaponMod.MOD_ID, id, rangedcomponent, meleecomponent, properties);
    }

    public ItemShooter(String modId, String id, RangedComponent rangedcomponent, MeleeComponent meleecomponent,
                       Properties properties) {
        super(rangedcomponent.setProperties(properties).group(ItemGroup.COMBAT));
        setRegistryName(new ResourceLocation(modId, id));
        rangedComponent = rangedcomponent;
        meleeComponent = meleecomponent;
        rangedcomponent.setItem(this);
        meleecomponent.setItem(this);
        addPropertyOverride(BalkonsWeaponMod.id("reload"), (stack, world, entity) ->
                (entity != null && entity.isHandActive() && entity.getActiveItemStack() == stack && !RangedComponent.isReloaded(stack)) ? 1.0f : 0.0f);
        addPropertyOverride(BalkonsWeaponMod.id("reloaded"), (stack, world, entity) ->
                RangedComponent.isReloaded(stack) ? 1.0f : 0.0f);
    }

    @Override
    public boolean isRepairable(ItemStack stack) {
        return super.isRepairable(stack) &&
               (meleeComponent.isRepairableInCraft(stack) || rangedComponent.isRepairableInCraft(stack));
    }

    @Override
    public boolean getIsRepairable(ItemStack toRepair, ItemStack repairMaterial) {
        return meleeComponent.isRepairableInAnvil(toRepair, repairMaterial)
               || rangedComponent.isRepairableInAnvil(toRepair, repairMaterial);
    }

    @Override
    public float getDestroySpeed(@Nonnull ItemStack itemstack, @Nonnull BlockState block) {
        return meleeComponent.getBlockDamage(itemstack, block);
    }

    @Override
    public boolean canHarvestBlock(@Nonnull BlockState block) {
        return meleeComponent.canHarvestBlock(block);
    }

    @Override
    public boolean hitEntity(@Nonnull ItemStack itemstack, @Nonnull LivingEntity entityliving,
                             @Nonnull LivingEntity attacker) {
        return meleeComponent.hitEntity(itemstack, entityliving, attacker);
    }

    @Override
    public boolean onBlockDestroyed(@Nonnull ItemStack itemstack, @Nonnull World world,
                                    @Nonnull BlockState block, @Nonnull BlockPos pos,
                                    @Nonnull LivingEntity entityliving) {
        return meleeComponent.onBlockDestroyed(itemstack, world, block, pos, entityliving);
    }

    @Override
    public boolean canApplyAtEnchantingTable(@Nonnull ItemStack stack, @Nonnull Enchantment enchantment) {
        return rangedComponent.canApplyEnchantment(stack, enchantment) ||
               meleeComponent.canApplyEnchantment(stack, enchantment);
    }

    @Override
    public int getItemEnchantability() {
        return meleeComponent.getItemEnchantability();
    }

    @Nonnull
    @Override
    public Multimap<String, AttributeModifier> getAttributeModifiers(@Nonnull EquipmentSlotType equipmentSlot,
                                                                     @Nonnull ItemStack itemstack) {
        Multimap<String, AttributeModifier> multimap = HashMultimap.create();
        if (equipmentSlot == EquipmentSlotType.MAINHAND) {
            meleeComponent.addItemAttributeModifiers(multimap);
            rangedComponent.addItemAttributeModifiers(multimap);
        }
        return multimap;
    }

    @Override
    public boolean onLeftClickEntity(@Nonnull ItemStack itemstack, @Nonnull PlayerEntity player,
                                     @Nonnull Entity entity) {
        return meleeComponent.onLeftClickEntity(itemstack, player, entity) && rangedComponent.onLeftClickEntity(itemstack, player, entity);
    }

    @Nonnull
    @Override
    public UseAction getUseAction(@Nonnull ItemStack itemstack) {
        return rangedComponent.getUseAction(itemstack);
    }

    @Override
    public int getUseDuration(@Nonnull ItemStack itemstack) {
        return rangedComponent.getUseDuration(itemstack);
    }

    @Nonnull
    @Override
    public ActionResult<ItemStack> onItemRightClick(@Nonnull World world,
                                                    @Nonnull PlayerEntity entityplayer,
                                                    @Nonnull Hand hand) {
        return rangedComponent.onItemRightClick(entityplayer.getHeldItem(hand), world, entityplayer, hand);
    }

    @Override
    public void onUsingTick(@Nonnull ItemStack itemstack, @Nonnull LivingEntity entityplayer,
                            int count) {
        rangedComponent.onUsingTick(itemstack, entityplayer, count);
    }

    @Override
    public void onPlayerStoppedUsing(@Nonnull ItemStack itemstack, @Nonnull World world,
                                     @Nonnull LivingEntity entityplayer, int i) {
        rangedComponent.onPlayerStoppedUsing(itemstack, world, entityplayer, i);
    }

    @Override
    public void inventoryTick(@Nonnull ItemStack itemstack, @Nonnull World world,
                              @Nonnull Entity entity, int i, boolean flag) {
        meleeComponent.inventoryTick(itemstack, world, entity, i, flag);
        rangedComponent.inventoryTick(itemstack, world, entity, i, flag);
    }

    @Override
    public Random getItemRand() {
        return random;
    }

    @Override
    public MeleeComponent getMeleeComponent() {
        return meleeComponent;
    }

    @Override
    public RangedComponent getRangedComponent() {
        return rangedComponent;
    }

    @Override
    public boolean isShield(ItemStack stack, @Nullable LivingEntity entity) {
        if (BalkonsWeaponMod.instance.config().damageBlockingWeapons.get() &&
            entity != null && entity.getActiveItemStack() == stack &&
            stack.getItem() instanceof ItemShooter && entity.isActiveItemStackBlocking())
            return true;
        return super.isShield(stack, entity);
    }

}
