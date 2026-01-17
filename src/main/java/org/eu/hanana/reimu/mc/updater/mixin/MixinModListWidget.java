package org.eu.hanana.reimu.mc.updater.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.VersionChecker;
import net.neoforged.neoforge.client.gui.widget.ModListWidget;
import net.neoforged.neoforge.internal.versions.neoforge.NeoForgeVersion;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ModListWidget.ModEntry.class)
public class MixinModListWidget {
    @Unique
    private static final ResourceLocation VERSION_CHECK_ICONS = ResourceLocation.fromNamespaceAndPath(NeoModUpdater.MODID, "textures/gui/version_check_icons.png");
    @Redirect(
            method = "render",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphics;blit(Lnet/minecraft/resources/ResourceLocation;IIFFIIII)V"
            )
    )
    public void preInitOnStartVersionCheck(GuiGraphics guiGraphics, ResourceLocation atlasLocation, int x, int y, float uOffset, float vOffset, int width, int height, int textureWidth, int textureHeight, @Local(name = "vercheck") VersionChecker.CheckResult vercheck ) {
        if (vercheck.status()== VersionChecker.Status.PENDING) {
            guiGraphics.setColor(1.0F, 1.0F, 0.6F, 1.0F); // 黄色，带一点亮度
        }else if (vercheck.status()== VersionChecker.Status.OUTDATED) {
            guiGraphics.setColor(0.6F, 1.0F, 0.6F, 1.0F); // G
        }if (vercheck.status()== VersionChecker.Status.FAILED) {
            guiGraphics.setColor(1F, 0.6F, 0.6F, 1.0F); // R
        }
        guiGraphics.blit(VERSION_CHECK_ICONS, x-9,y,24,((System.currentTimeMillis() / 800 & 1) == 1) ? 8 : 0,width,height,textureWidth,textureHeight);
        guiGraphics.setColor(1,1,1,1);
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
