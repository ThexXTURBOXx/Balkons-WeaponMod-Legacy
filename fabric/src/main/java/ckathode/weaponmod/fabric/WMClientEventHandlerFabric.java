package ckathode.weaponmod.fabric;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.render.GuiOverlayReloaded;
import net.fabricmc.fabric.api.client.rendering.v1.HudLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.IdentifiedLayer;

public class WMClientEventHandlerFabric {

    public static void init() {
        HudLayerRegistrationCallback.EVENT.register(layeredDrawer ->
                layeredDrawer.attachLayerBefore(IdentifiedLayer.HOTBAR_AND_BARS, BalkonsWeaponMod.id("overlay"),
                        GuiOverlayReloaded::renderGUIOverlay));
    }

}