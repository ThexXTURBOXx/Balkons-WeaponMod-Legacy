package ckathode.weaponmod;

import ckathode.weaponmod.network.MsgCannonFire;
import ckathode.weaponmod.network.MsgConfig;
import ckathode.weaponmod.network.MsgExplosion;
import ckathode.weaponmod.network.WMMessagePipeline;
import cpw.mods.fml.common.FMLCommonHandler;
import net.minecraftforge.common.MinecraftForge;

public class WMCommonProxy {

    public void registerEventHandlers() {
        WMCommonEventHandler eventHandler = new WMCommonEventHandler();
        MinecraftForge.EVENT_BUS.register(eventHandler);
        FMLCommonHandler.instance().bus().register(eventHandler);
    }

    public void registerPackets(WMMessagePipeline pipeline) {
        pipeline.addDiscriminator(0, MsgConfig.class);
        pipeline.addDiscriminator(1, MsgCannonFire.class);
        pipeline.addDiscriminator(2, MsgExplosion.class);
    }

    public void registerRenderersItem(WeaponModConfig config) {
    }

    public void registerRenderersEntity(WeaponModConfig config) {
    }

    public void registerSounds(WeaponModConfig config) {
    }

}
