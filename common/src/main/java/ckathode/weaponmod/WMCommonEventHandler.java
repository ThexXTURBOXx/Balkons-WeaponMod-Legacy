package ckathode.weaponmod;

import ckathode.weaponmod.item.IItemWeapon;
import ckathode.weaponmod.item.MeleeCompFirerod;
import ckathode.weaponmod.network.MsgConfig;
import dev.architectury.event.Event;
import dev.architectury.event.EventFactory;
import dev.architectury.event.EventResult;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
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

    public static void initPlayerWeaponData(Entity entity) {
        if (!(entity instanceof Player player)) return;

        PlayerWeaponData.initPlayerWeaponData(player);
    }

    public static void syncConfigsOnLogin(ServerPlayer player) {
        MsgConfig.queueSyncAllRegisteredConfigs(player);
    }

    public static void syncPendingConfigs(MinecraftServer server) {
        MsgConfig.syncAllPendingConfigs(server);
    }

    public static EventResult applyFireFromFirerod(LivingEntity entity, DamageSource damageSource, float amount) {
        Entity source = damageSource.getEntity();
        if (!(source instanceof LivingEntity living)) return EventResult.pass();

        ItemStack stack = living.getMainHandItem();
        if (stack.is(MeleeCompFirerod.ITEM)) {
            ((MeleeCompFirerod) MeleeCompFirerod.ITEM.meleeComponent).applyFire(entity, stack);
        }

        return EventResult.pass();
    }

    public static void equipZombies(LivingEntity living, LevelAccessor level) {
        WMMobEquipment.equipZombies(living, level);
    }

    public static EventResult cancelBlockingOfRangedWeapons(LivingEntity entity, DamageSource source, float amount) {
        if (!WeaponModConfig.get().cancelReloadOnDamage) return EventResult.pass();

        ItemStack stack = entity.getUseItem();
        Item item = stack.isEmpty() ? null : stack.getItem();
        if (Float.isFinite(amount) && amount <= 0) return EventResult.pass();
        if (!(item instanceof IItemWeapon)) return EventResult.pass();
        if (entity.isInvulnerableTo(source)) return EventResult.pass();
        if (entity.isDeadOrDying()) return EventResult.pass();
        if (source.isFire() && entity.hasEffect(MobEffects.FIRE_RESISTANCE))
            return EventResult.pass();
        if (entity instanceof Player player) {
            if (player.getAbilities().invulnerable && !source.isBypassInvul())
                return EventResult.pass();
        }

        entity.stopUsingItem();
        return EventResult.pass();
    }

    public static void registerLootTableAdditions(LootTables lootTables, ResourceLocation id,
                                                  LootTableModificationContext context) {
        WMLootTables.registerLootTableAdditions(id, context);
    }

    public static void init() {
        PlayerEvent.PLAYER_JOIN.register(WMCommonEventHandler::syncConfigsOnLogin);
        TickEvent.SERVER_PRE.register(WMCommonEventHandler::syncPendingConfigs);
        EntityEvent.LIVING_HURT.register(WMCommonEventHandler::applyFireFromFirerod);
        EntityEvent.LIVING_HURT.register(WMCommonEventHandler::cancelBlockingOfRangedWeapons);
        MODIFY_LOOT_TABLE.register(WMCommonEventHandler::registerLootTableAdditions);
    }

}
