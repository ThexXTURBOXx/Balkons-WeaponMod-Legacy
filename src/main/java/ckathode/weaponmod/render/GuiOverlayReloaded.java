package ckathode.weaponmod.render;

import ckathode.weaponmod.BalkonsWeaponMod;
import ckathode.weaponmod.WeaponModResources;
import ckathode.weaponmod.item.IItemWeapon;
import ckathode.weaponmod.item.MeleeComponent;
import ckathode.weaponmod.item.RangedComponent;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumHand;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class GuiOverlayReloaded extends Gui {

    @SubscribeEvent
    public void renderGUIOverlay(RenderGameOverlayEvent.Pre e) {
        if (!BalkonsWeaponMod.instance.config().guiOverlayReloaded ||
            e.getType() != RenderGameOverlayEvent.ElementType.HOTBAR)
            return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        if (p == null) return;

        float partialTicks = e.getPartialTicks();
        renderForHand(EnumHand.MAIN_HAND, p, e.getResolution(), partialTicks);
        renderForHand(EnumHand.OFF_HAND, p, e.getResolution(), partialTicks);
    }

    private void renderForHand(EnumHand hand, EntityPlayer p, ScaledResolution res, float partialTicks) {
        Minecraft mc = Minecraft.getMinecraft();
        int currentItem = p.inventory.currentItem;

        IItemWeapon item = null;
        ItemStack is = hand == EnumHand.OFF_HAND
                ? p.getHeldItemOffhand()
                : p.inventory.getStackInSlot(currentItem);

        if (is != null && is.getItem() instanceof IItemWeapon) item = (IItemWeapon) is.getItem();
        if (item == null) return;

        RangedComponent rc = item.getRangedComponent();
        MeleeComponent mec = item.getMeleeComponent();

        boolean set = false;
        float f = 0;
        int offset = 0;
        if (rc != null) {
            if (p.getActiveHand() == hand) {
                if (RangedComponent.isReloaded(is)) {
                    f = 1.0f;
                    offset = RangedComponent.isReadyToFire(is) ? 48 : 24;
                } else {
                    f = (p.getItemInUseMaxCount() + partialTicks) / (float) rc.getReloadDuration(is);
                }
                set = true;
            }
        } else if (mec != null) {
            if (mec.shouldRenderCooldown()) {
                f = mec.getCooldown(partialTicks);
                set = true;
            }
        }

        f = MathHelper.clamp_float(f, 0, 1);
        if (!set || f == 0.0f) return;

        EnumHandSide offHandSide = p.getPrimaryHand().opposite();
        int x0 = res.getScaledWidth() / 2 + (hand == EnumHand.OFF_HAND ?
                (offHandSide == EnumHandSide.LEFT ? -120 : 91)
                : -91 - 1 + currentItem * 20);
        int y0 = res.getScaledHeight() + 1;
        int tx = hand == EnumHand.OFF_HAND ? (offHandSide == EnumHandSide.LEFT ? 24 : 53) : 0;
        int width = hand == EnumHand.OFF_HAND ? 29 : 24;

        float exactHeight = f * 24;
        int height = (int) exactHeight;
        float partialHeight = exactHeight - height;

        zLevel = -90; // at the same level as the hotbar itself
        mc.getRenderManager().renderEngine.bindTexture(WeaponModResources.Gui.OVERLAY);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x0, y0 - height, tx, offset + 24 - height, width, height);
        GlStateManager.color(1.0F, 1.0F, 1.0F, partialHeight);
        drawTexturedModalRect(x0, y0 - height - 1, tx, offset + 23 - height, width, 1);
    }

}
