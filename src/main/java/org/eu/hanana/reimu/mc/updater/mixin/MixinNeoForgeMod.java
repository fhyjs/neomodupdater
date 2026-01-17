package org.eu.hanana.reimu.mc.updater.mixin;

import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForgeMod;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(NeoForgeMod.class)
public class MixinNeoForgeMod {
    @Redirect(
            method = "preInit",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/fml/VersionChecker;startVersionCheck()V"
            )
    )
    public void preInitOnStartVersionCheck() {
        NeoModUpdater.LOGGER.info("Canceled defaule neoforge startVersionCheck()");
    }
}
