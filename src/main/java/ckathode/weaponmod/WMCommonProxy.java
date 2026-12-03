package ckathode.weaponmod;

import ckathode.weaponmod.network.MsgCannonFire;
import ckathode.weaponmod.network.MsgConfig;
import ckathode.weaponmod.network.MsgExplosion;
import ckathode.weaponmod.network.WMMessagePipeline;
import net.minecraftforge.common.MinecraftForge;

public class WMCommonProxy {

    public void registerEventHandlers() {
        MinecraftForge.EVENT_BUS.register(new WMCommonEventHandler());
    }

    public void registerPackets(WMMessagePipeline pipeline) {
        pipeline.registerPacket(0, MsgCannonFire.class,
                MsgCannonFire::write, MsgCannonFire::read, MsgCannonFire::handle);
        pipeline.registerPacket(1, MsgExplosion.class,
                MsgExplosion::write, MsgExplosion::read, MsgExplosion::handle);
        pipeline.registerPacket(2, MsgConfig.class,
                MsgConfig::write, MsgConfig::read, MsgConfig::handle);
    }

    public void registerRenderersEntity() {
    }

}
