package ckathode.weaponmod.render;

import ckathode.weaponmod.WeaponModConfig;
import ckathode.weaponmod.WeaponModResources;
import ckathode.weaponmod.item.IItemWeapon;
import ckathode.weaponmod.item.MeleeComponent;
import ckathode.weaponmod.item.RangedComponent;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class GuiOverlayReloaded {

    public static void renderGUIOverlay(PoseStack matrixStack, float partialTicks) {
        if (!WeaponModConfig.get().guiOverlayReloaded) return;

        Minecraft mc = Minecraft.getInstance();
        Player p = mc.player;
        if (p == null) return;

        renderForHand(InteractionHand.MAIN_HAND, p, matrixStack, partialTicks);
        renderForHand(InteractionHand.OFF_HAND, p, matrixStack, partialTicks);
    }

    private static void renderForHand(InteractionHand hand, Player p,
                                      PoseStack matrixStack, float partialTicks) {
        Minecraft mc = Minecraft.getInstance();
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

        f = Mth.clamp(f, 0, 1);
        if (!set || f == 0.0f) return;

        HumanoidArm offHandSide = p.getMainArm().getOpposite();
        Window window = mc.getWindow();
        int x0 = window.getGuiScaledWidth() / 2 + (hand == InteractionHand.OFF_HAND ?
                (offHandSide == HumanoidArm.LEFT ? -120 : 91)
                : -91 - 1 + currentItem * 20);
        int y0 = window.getGuiScaledHeight() + 1;
        int tx = hand == InteractionHand.OFF_HAND ? (offHandSide == HumanoidArm.LEFT ? 24 : 53) : 0;
        int width = hand == InteractionHand.OFF_HAND ? 29 : 24;

        float exactHeight = f * 24;
        int height = (int) exactHeight;
        float partialHeight = exactHeight - height;

        // -90 = at the same level as the hotbar itself
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, WeaponModResources.Gui.OVERLAY);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        GuiComponent.blit(matrixStack, x0, y0 - height, -90, tx, offset + 24 - height, width, height, 256, 256);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, partialHeight);
        GuiComponent.blit(matrixStack, x0, y0 - height - 1, -90, tx, offset + 23 - height, width, 1, 256, 256);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
    }

}
