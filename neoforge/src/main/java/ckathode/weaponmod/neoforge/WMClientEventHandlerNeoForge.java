package ckathode.weaponmod.neoforge;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WMClientEventHandler;
import ckathode.weaponmod.render.GuiOverlayReloaded;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.RegisterHudLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaHudLayers;

public class WMClientEventHandlerNeoForge {

    public static class MainEvents {

        @SubscribeEvent
        public void onFOVUpdateEvent(ComputeFovModifierEvent e) {
            e.setNewFovModifier(WMClientEventHandler.getNewFOV(e.getPlayer(), e.getFovModifier(),
                    e.getNewFovModifier()));
        }

    }

    public static class ModEvents {

        @SubscribeEvent
        public void registerGameOverlay(RegisterHudLayersEvent e) {
            e.registerBelow(VanillaHudLayers.HOTBAR, BalkonsWeaponMod.id("overlay"),
                    GuiOverlayReloaded::renderGUIOverlay);
        }

    }

}
