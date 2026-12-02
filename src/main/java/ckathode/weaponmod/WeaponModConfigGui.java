package ckathode.weaponmod;

import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.common.config.ConfigElement;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.fml.client.IModGuiFactory;
import net.minecraftforge.fml.client.config.GuiConfig;

public class WeaponModConfigGui extends GuiConfig {

    @SuppressWarnings("deprecation") // Do not use synced settings!
    public WeaponModConfigGui(GuiScreen parentScreen) {
        this(BalkonsWeaponMod.instance.modConfig.config, parentScreen);
    }

    public WeaponModConfigGui(Configuration config, GuiScreen parentScreen) {
        super(parentScreen,
                config.getCategoryNames().stream().sorted()
                        .map(c -> new ConfigElement(config.getCategory(c)))
                        .collect(Collectors.toList()),
                BalkonsWeaponMod.MOD_ID, false, false,
                BalkonsWeaponMod.MOD_NAME + " configuration");
    }

    @SuppressWarnings("deprecation")
    public static class GuiFactory implements IModGuiFactory {

        @Override
        public void initialize(Minecraft minecraft) {
        }

        @Override
        public boolean hasConfigGui() {
            return true;
        }

        @Override
        public GuiScreen createConfigGui(GuiScreen guiScreen) {
            return new WeaponModConfigGui(guiScreen);
        }

        @Override
        public Class<? extends GuiScreen> mainConfigGuiClass() {
            return null;
        }

        @Override
        public Set<RuntimeOptionCategoryElement> runtimeGuiCategories() {
            return null;
        }

        @Override
        @SuppressWarnings("deprecation")
        public RuntimeOptionGuiHandler getHandlerFor(RuntimeOptionCategoryElement runtimeOptionCategoryElement) {
            return null;
        }

    }

}
