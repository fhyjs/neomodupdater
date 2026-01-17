package org.eu.hanana.reimu.mc.updater.mixin;

import io.github.tigercrl.nonupdatereloaded.NonUpdateSecurityManager;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NonUpdateSecurityManager.class)
public class MixinNonUpdateSecurityManager {
    @Inject(at=@At("HEAD"),method = {"isBlocked"},cancellable = true)
    public void isBlocked(String host, int port, CallbackInfoReturnable<Boolean> cir){
        StackTraceElement[] stackTrace = Thread.currentThread().getStackTrace();
        for (StackTraceElement stackTraceElement : stackTrace) {
            if (stackTraceElement.getClassName().startsWith("org.eu.hanana.reimu.mc.updater")) {
                cir.setReturnValue(false);
                cir.cancel();
                return;
            }
        }
        if (NeoModUpdater.isChecking()){
            cir.setReturnValue(false);
            cir.cancel();
            return;
        }
    }
}
