package ckathode.weaponmod.render;

import ckathode.weaponmod.WeaponModConfig;
import ckathode.weaponmod.WeaponModResources;
import ckathode.weaponmod.item.IItemWeapon;
import ckathode.weaponmod.item.MeleeComponent;
import ckathode.weaponmod.item.RangedComponent;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.util.ARGB;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class GuiOverlayReloaded {

    public static void renderGUIOverlay(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        if (!WeaponModConfig.get().guiOverlayReloaded) return;

        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null) return;

        float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);

        renderForHand(InteractionHand.MAIN_HAND, p, guiGraphics, partialTicks);
        renderForHand(InteractionHand.OFF_HAND, p, guiGraphics, partialTicks);
    }

    private static void renderForHand(InteractionHand hand, Player p,
                                      GuiGraphics guiGraphics, float partialTicks) {
        int currentItem = p.getInventory().selected;

        IItemWeapon item = null;
        ItemStack is = hand == InteractionHand.OFF_HAND
                ? p.getOffhandItem()
                : p.getInventory().getItem(currentItem);

        if (!is.isEmpty() && is.getItem() instanceof IItemWeapon iiw) item = iiw;
        if (item == null) return;

        RangedComponent rc = item.getRangedComponent();
        MeleeComponent mec = item.getMeleeComponent();

        boolean set = false;
        float f = 0;
        int offset = 0;
        if (rc != null) {
            if (p.getUsedItemHand() == hand) {
                if (RangedComponent.isReloaded(is)) {
                    f = 1.0f;
                    offset = RangedComponent.isReadyToFire(is) ? 48 : 24;
                } else {
                    f = (p.getTicksUsingItem() + partialTicks) / (float) rc.getReloadDuration(is);
                }
                set = true;
            }
        } else if (mec != null) {
            if (mec.shouldRenderCooldown()) {
                f = mec.getCooldown(partialTicks);
                set = true;
            }
        }

        f = Math.clamp(f, 0, 1);
        if (!set || f == 0.0f) return;

        HumanoidArm offHandSide = p.getMainArm().getOpposite();
        int x0 = guiGraphics.guiWidth() / 2 + (hand == InteractionHand.OFF_HAND ?
                (offHandSide == HumanoidArm.LEFT ? -120 : 91)
                : -91 - 1 + currentItem * 20);
        int y0 = guiGraphics.guiHeight() + 1;
        int tx = hand == InteractionHand.OFF_HAND ? (offHandSide == HumanoidArm.LEFT ? 24 : 53) : 0;
        int width = hand == InteractionHand.OFF_HAND ? 29 : 24;

        float exactHeight = f * 24;
        int height = (int) exactHeight;
        float partialHeight = exactHeight - height;

        guiGraphics.pose().pushPose();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        // -90 = at the same level as the hotbar itself
        guiGraphics.pose().translate(0, 0, -90);
        guiGraphics.blit(RenderType::guiTextured, WeaponModResources.Gui.OVERLAY, x0, y0 - height,
                tx, offset + 24 - height, width, height, 256, 256);
        guiGraphics.blit(RenderType::guiTextured, WeaponModResources.Gui.OVERLAY, x0, y0 - height - 1,
                tx, offset + 23 - height, width, 1, 256, 256,
                ARGB.colorFromFloat(partialHeight, 1.0f, 1.0f, 1.0f));
        guiGraphics.pose().popPose();
    }

}
