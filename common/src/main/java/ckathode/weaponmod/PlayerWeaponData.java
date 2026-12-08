package ckathode.weaponmod;

import com.mojang.serialization.Codec;
import dev.architectury.attachment.AttachmentRegistry;
import dev.architectury.attachment.AttachmentSyncPredicate;
import dev.architectury.attachment.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.entity.player.Player;

public final class PlayerWeaponData {

    private static AttachmentType<Integer> WARHAMMER_SMASH_TICKS;
    private static AttachmentType<Boolean> FLAIL_THROWN;
    private static AttachmentType<Integer> FLAIL_ENTITY_ID;

    public static int getLastWarhammerSmashTicks(Player player) {
        return WARHAMMER_SMASH_TICKS.getOrCreate(player);
    }

    public static void setLastWarhammerSmashTicks(Player player, int age) {
        WARHAMMER_SMASH_TICKS.set(player, age);
    }

    public static boolean isFlailThrown(Player player) {
        return FLAIL_THROWN.getOrCreate(player);
    }

    public static void setFlailThrown(Player player, boolean flag) {
        FLAIL_THROWN.set(player, flag);
    }

    public static int getFlailEntityId(Player player) {
        return FLAIL_ENTITY_ID.getOrCreate(player);
    }

    public static void setFlailEntityId(Player player, int id) {
        FLAIL_ENTITY_ID.set(player, id);
    }

    public static void init() {
        WARHAMMER_SMASH_TICKS = AttachmentRegistry.register(BalkonsWeaponMod.id("warhammer_last_smash_ticks"), b ->
                b.initializer(() -> 0)
                        .syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.targetOnly()));

        FLAIL_THROWN = AttachmentRegistry.register(BalkonsWeaponMod.id("flail_thrown"), b ->
                b.initializer(() -> false)
                        .persistent(Codec.BOOL)
                        .syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all()));

        FLAIL_ENTITY_ID = AttachmentRegistry.register(BalkonsWeaponMod.id("flail_entity_id"), b ->
                b.initializer(() -> 0)
                        .persistent(Codec.INT)
                        .syncWith(ByteBufCodecs.INT, AttachmentSyncPredicate.all()));
    }

}
