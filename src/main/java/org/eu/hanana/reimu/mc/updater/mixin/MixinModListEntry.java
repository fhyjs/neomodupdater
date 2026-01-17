package org.eu.hanana.reimu.mc.updater.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.terraformersmc.mod_menu.ModMenu;
import com.terraformersmc.mod_menu.gui.widget.entries.ModListEntry;
import com.terraformersmc.mod_menu.util.mod.Mod;
import net.minecraft.client.gui.GuiGraphics;
import net.neoforged.fml.ModList;
import net.neoforged.fml.VersionChecker;
import net.neoforged.neoforgespi.language.IModFileInfo;
import org.checkerframework.checker.units.qual.A;
import org.eu.hanana.reimu.mc.updater.core.NeoForgeModInfoProvider;
import org.eu.hanana.reimu.mc.updater.core.uitl.ClientUtil;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static com.terraformersmc.mod_menu.gui.widget.entries.ModListEntry.COMPACT_ICON_SIZE;
import static com.terraformersmc.mod_menu.gui.widget.entries.ModListEntry.FULL_ICON_SIZE;

@Mixin(ModListEntry.class)
public class MixinModListEntry {
    @Shadow
    @Final
    public Mod mod;

    @Inject(method = {"render"},at= @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/systems/RenderSystem;disableBlend()V"))
    public void onRenderDisableBlend(GuiGraphics guiGraphics, int index, int y, int x, int rowWidth, int rowHeight, int mouseX, int mouseY, boolean hovered, float delta, CallbackInfo ci){
        //var left = (int) (x + (iconSize - this.getSquareIconTexture().getB().width) / 2f);
        //var right = (int) (y + (iconSize - this.getSquareIconTexture().getB().height) / 2f);
        int iconSize = ModMenu.getConfig().COMPACT_LIST.get() ? COMPACT_ICON_SIZE : FULL_ICON_SIZE;
        IModFileInfo modFileById = ModList.get().getModFileById(mod.getId());
        if (modFileById==null) return;
        VersionChecker.CheckResult vercheck = VersionChecker.getResult(modFileById.getMods().getFirst());
        ClientUtil.renderUpdateStatusIcon(guiGraphics,x+iconSize,y, 8, 8, 64, 16, vercheck);
    }
}
