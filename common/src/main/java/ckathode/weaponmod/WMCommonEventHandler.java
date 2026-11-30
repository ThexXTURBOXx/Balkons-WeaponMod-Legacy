package ckathode.weaponmod;

import ckathode.weaponmod.item.IItemWeapon;
import ckathode.weaponmod.item.MeleeCompFirerod;
import ckathode.weaponmod.network.MsgConfig;
import me.shedaniel.architectury.event.Event;
import me.shedaniel.architectury.event.EventFactory;
import me.shedaniel.architectury.event.events.EntityEvent;
import me.shedaniel.architectury.event.events.PlayerEvent;
import me.shedaniel.architectury.event.events.TickEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTables;
import org.jetbrains.annotations.ApiStatus;

public class WMCommonEventHandler {

    public static final Event<ModifyLootTable> MODIFY_LOOT_TABLE = EventFactory.createLoop();

    @FunctionalInterface
    public interface ModifyLootTable {
        /**
         * Modifies a loot table.
         *
         * @param registries the registries provider
         * @param id         the loot table id
         * @param context    the context used to modify the loot table
         */
        void modifyLootTable(LootTables registries, ResourceLocation id,
                             LootTableModificationContext context);
    }

    /**
     * A platform-specific bridge for modifying a specific loot table.
     */
    @ApiStatus.NonExtendable
    public interface LootTableModificationContext {
        /**
         * Adds a pool to the loot table.
         *
         * @param pool the pool to add
         */
        void addPool(LootPool pool);

        /**
         * Adds a pool to the loot table.
         *
         * @param pool the pool to add
         */
        default void addPool(LootPool.Builder pool) {
            addPool(pool.build());
        }
    }

    public static void constructEntity(Entity entity) {
        if (entity instanceof Player) {
            PlayerWeaponData.initPlayerWeaponData((Player) entity);
        }
    }

    public static InteractionResult onEntityAttack(LivingEntity entity, DamageSource damageSource, float amount) {
        Entity source = damageSource.getEntity();
        if (!(source instanceof LivingEntity)) return InteractionResult.PASS;

        LivingEntity living = (LivingEntity) source;
        ItemStack stack = living.getMainHandItem();
        Item item = stack.getItem();
        if (item == MeleeCompFirerod.ITEM) {
            ((MeleeCompFirerod) MeleeCompFirerod.ITEM.meleeComponent).applyFire(entity, stack);
        }

        return InteractionResult.PASS;
    }

    public static void equipZombies(LivingEntity living, LevelAccessor level) {
        WMMobEquipment.equipZombies(living, level);
    }

    public static InteractionResult cancelBlockingOfRangedWeapons(LivingEntity entity, DamageSource source,
                                                                  float amount) {
        ItemStack stack = entity.getUseItem();
        Item item = stack.isEmpty() ? null : stack.getItem();
        if (Float.isFinite(amount) && amount <= 0) return InteractionResult.PASS;
        if (!(item instanceof IItemWeapon)) return InteractionResult.PASS;
        if (entity.isInvulnerableTo(source)) return InteractionResult.PASS;
        if (entity.isDeadOrDying()) return InteractionResult.PASS;
        if (source.isFire() && entity.hasEffect(MobEffects.FIRE_RESISTANCE))
            return InteractionResult.PASS;
        if (entity instanceof Player) {
            Player player = (Player) entity;
            if (player.abilities.invulnerable && !source.isBypassInvul())
                return InteractionResult.PASS;
        }

        entity.stopUsingItem();
        return InteractionResult.PASS;
    }

    public static void onPlayerLoggedIn(ServerPlayer player) {
        MsgConfig.queueSyncRegisteredConfigs(player);
    }

    public static void syncPendingConfigs(MinecraftServer server) {
        MsgConfig.syncPendingConfigs(server);
    }

    public static void registerLootTableAdditions(LootTables lootTables, ResourceLocation id,
                                                  LootTableModificationContext context) {
        WMLootTables.registerLootTableAdditions(id, context);
    }

    public static void init() {
        EntityEvent.LIVING_ATTACK.register(WMCommonEventHandler::cancelBlockingOfRangedWeapons);
        EntityEvent.LIVING_ATTACK.register(WMCommonEventHandler::onEntityAttack);
        PlayerEvent.PLAYER_JOIN.register(WMCommonEventHandler::onPlayerLoggedIn);
        TickEvent.SERVER_PRE.register(WMCommonEventHandler::syncPendingConfigs);
        MODIFY_LOOT_TABLE.register(WMCommonEventHandler::registerLootTableAdditions);
    }

}
