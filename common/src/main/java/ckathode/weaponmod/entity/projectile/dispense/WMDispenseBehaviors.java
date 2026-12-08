package ckathode.weaponmod.entity.projectile.dispense;

import ckathode.weaponmod.BalkonsWeaponMod;
import java.util.List;
import net.minecraft.core.dispenser.DispenseBehavior;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

public final class WMDispenseBehaviors {

    public static final ResourceKey<List<DispenseBehavior>> BOLT = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, BalkonsWeaponMod.id("bolt"));
    public static final ResourceKey<List<DispenseBehavior>> BULLET = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, BalkonsWeaponMod.id("bullet"));
    public static final ResourceKey<List<DispenseBehavior>> CANNON_BALL = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, BalkonsWeaponMod.id("cannonball"));
    public static final ResourceKey<List<DispenseBehavior>> DART = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, BalkonsWeaponMod.id("dart"));
    public static final ResourceKey<List<DispenseBehavior>> DYNAMITE = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, BalkonsWeaponMod.id("dynamite"));
    public static final ResourceKey<List<DispenseBehavior>> JAVELIN = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, BalkonsWeaponMod.id("javelin"));
    public static final ResourceKey<List<DispenseBehavior>> SHELL = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, BalkonsWeaponMod.id("shell"));
    public static final ResourceKey<List<DispenseBehavior>> SHOT = ResourceKey.create(
            Registries.DISPENSE_BEHAVIOR, BalkonsWeaponMod.id("shot"));

}
