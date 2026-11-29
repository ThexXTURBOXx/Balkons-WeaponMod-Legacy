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
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import org.lwjgl.opengl.GL11;

public class GuiOverlayReloaded extends Gui {

    @SubscribeEvent
    public void renderGUIOverlay(RenderGameOverlayEvent.Pre e) {
        if (!BalkonsWeaponMod.instance.config().guiOverlayReloaded ||
            e.type != RenderGameOverlayEvent.ElementType.HOTBAR)
            return;

        Minecraft mc = Minecraft.getMinecraft();
        EntityPlayer p = mc.thePlayer;
        if (p == null) return;
        int currentItem = p.inventory.currentItem;
        ItemStack is = p.getHeldItem();
        if (is == null) return;
        Item item = is.getItem();
        if (!(item instanceof IItemWeapon)) return;

        RangedComponent rc = ((IItemWeapon) item).getRangedComponent();
        MeleeComponent mec = ((IItemWeapon) item).getMeleeComponent();
        if (is != p.inventory.getStackInSlot(currentItem)) return;

        float partialTicks = e.partialTicks;

        boolean set = false;
        float f = 0;
        int offset = 0;
        if (rc != null) {
            if (RangedComponent.isReloaded(is)) {
                f = 1.0f;
                offset = RangedComponent.isReadyToFire(is) ? 48 : 24;
            } else {
                f = (p.getItemInUseDuration() + partialTicks) / (float) rc.getReloadDuration(is);
            }
            set = true;
        } else if (mec != null) {
            if (mec.shouldRenderCooldown()) {
                f = mec.getCooldown(partialTicks);
                set = true;
            }
        }

        f = MathHelper.clamp_float(f, 0, 1);
        if (!set || f == 0.0f) return;

        ScaledResolution res = e.resolution;
        int x0 = res.getScaledWidth() / 2 - 91 - 1 + currentItem * 20;
        int y0 = res.getScaledHeight() + 1;

        float exactHeight = f * 24;
        int height = (int) exactHeight;
        float partialHeight = exactHeight - height;

        zLevel = -90; // at the same level as the hotbar itself
        mc.getRenderManager().renderEngine.bindTexture(WeaponModResources.Gui.OVERLAY);
        GlStateManager.enableBlend();
        GlStateManager.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawTexturedModalRect(x0, y0 - height, 0, offset + 24 - height, 24, height);
        GlStateManager.color(1.0F, 1.0F, 1.0F, partialHeight);
        drawTexturedModalRect(x0, y0 - height - 1, 0, offset + 23 - height, 24, 1);
    }

}
