package ckathode.weaponmod.neoforge;

import ckathode.weaponmod.entity.projectile.dispense.WMDispenseBehaviors;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.ModifyDefaultComponentsEvent;

public class WMCommonEventHandlerNeoForge {

    public static class MainEvents {
    }

    public static class ModEvents {

        @SubscribeEvent
        public void modifyDefaultComponents(ModifyDefaultComponentsEvent event) {
            event.modify(Items.GUNPOWDER, (builder, lookup, _) ->
                    builder.set(
                            DataComponents.DISPENSE_BEHAVIOR,
                            lookup.lookupOrThrow(Registries.DISPENSE_BEHAVIOR)
                                    .getOrThrow(WMDispenseBehaviors.CANNON_BALL)));
        }

    }

}
