package org.eu.hanana.reimu.mc.updater.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.VersionChecker;
import net.neoforged.neoforge.client.gui.widget.ModListWidget;
import net.neoforged.neoforge.internal.versions.neoforge.NeoForgeVersion;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.eu.hanana.reimu.mc.updater.core.uitl.ClientUtil;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ModListWidget.ModEntry.class)
public class MixinModListWidget {
    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"
            )
    )
    public void preInitOnStartVersionCheck(GuiGraphics guiGraphics, ResourceLocation atlasLocation, int x, int y, float uOffset, float vOffset, int width, int height, int textureWidth, int textureHeight, @Local(name = "vercheck") VersionChecker.CheckResult vercheck ) {
        ClientUtil.renderUpdateStatusIcon(guiGraphics, x, y, width, height, textureWidth, textureHeight, vercheck);
    }
    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/neoforged/fml/VersionChecker$Status;shouldDraw()Z"
            )
    )
    public boolean preInitOnShouldDrawCheck(VersionChecker.Status instance) {
        return instance==VersionChecker.Status.PENDING||instance==VersionChecker.Status.OUTDATED||instance==VersionChecker.Status.FAILED;
    }
}
