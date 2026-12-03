package ckathode.weaponmod.fabric;

import ckathode.weaponmod.BalkonsWeaponMod;
import dev.architectury.utils.Env;
import dev.architectury.utils.EnvExecutor;
import net.fabricmc.api.ModInitializer;

public class BalkonsWeaponModFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        BalkonsWeaponMod.init();
        WMConfigConditionFabric.init();
        PlayerWeaponDataImpl.init();

        EnvExecutor.runInEnv(Env.CLIENT, () -> WMClientEventHandlerFabric::init);
    }

}
