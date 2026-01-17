package org.eu.hanana.reimu.mc.updater.core.uitl;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.fml.VersionChecker;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;


public class ClientUtil {
    private static final ResourceLocation VERSION_CHECK_ICONS = ResourceLocation.fromNamespaceAndPath(NeoModUpdater.MODID, "textures/gui/version_check_icons.png");
    public static void renderUpdateStatusIcon(GuiGraphics guiGraphics, int x, int y, int width, int height, int textureWidth, int textureHeight, @Local(name = "vercheck") VersionChecker.CheckResult vercheck ){
        if (vercheck.status()== VersionChecker.Status.PENDING) {
            guiGraphics.setColor(1.0F, 1.0F, 0.6F, 1.0F); // 黄色，带一点亮度
        }else if (vercheck.status()== VersionChecker.Status.OUTDATED) {
            guiGraphics.setColor(0.6F, 1.0F, 0.6F, 1.0F); // G
        }else if (vercheck.status()== VersionChecker.Status.FAILED) {
            guiGraphics.setColor(1F, 0.6F, 0.6F, 1.0F); // R
        }else if (vercheck.status()== VersionChecker.Status.UP_TO_DATE) {
            return;
        }
        guiGraphics.blit(VERSION_CHECK_ICONS, x-9,y,24,((System.currentTimeMillis() / 800 & 1) == 1) ? 8 : 0,width,height,textureWidth,textureHeight);
        guiGraphics.setColor(1,1,1,1);
    }
}
