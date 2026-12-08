package ckathode.weaponmod.fabric;

import ckathode.weaponmod.entity.projectile.dispense.WMDispenseBehaviors;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;

public class WMCommonEventHandlerFabric {

    public static void init() {
        DefaultItemComponentEvents.MODIFY.register(context ->
                context.modify(Items.GUNPOWDER, (builder, lookup, _) ->
                        builder.set(
                                DataComponents.DISPENSE_BEHAVIOR,
                                lookup.lookupOrThrow(Registries.DISPENSE_BEHAVIOR)
                                        .getOrThrow(WMDispenseBehaviors.CANNON_BALL))));
    }

}
