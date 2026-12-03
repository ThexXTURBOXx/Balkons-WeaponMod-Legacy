package ckathode.weaponmod.fabric;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.render.GuiOverlayReloaded;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public class WMClientEventHandlerFabric {

    public static void init() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.HOTBAR, BalkonsWeaponMod.id("overlay"),
                GuiOverlayReloaded::renderGUIOverlay);
    }

}