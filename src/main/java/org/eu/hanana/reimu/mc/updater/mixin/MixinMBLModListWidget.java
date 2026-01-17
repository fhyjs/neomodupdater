package org.eu.hanana.reimu.mc.updater.mixin;

import com.terraformersmc.mod_menu.gui.widget.ModListWidget;
import com.terraformersmc.mod_menu.util.mod.Mod;
import net.neoforged.fml.ModList;
import net.neoforged.fml.VersionChecker;
import net.neoforged.neoforgespi.language.IModFileInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Comparator;
import java.util.List;

@Mixin(ModListWidget.class)
public class MixinMBLModListWidget {
    @Shadow
    private List<Mod> mods;

    @Inject(method = {"filter(Ljava/lang/String;ZZ)V"},at= @At(value = "INVOKE", target = "Lcom/terraformersmc/mod_menu/util/mod/ModSearch;search(Lcom/terraformersmc/mod_menu/gui/ModsScreen;Ljava/lang/String;Ljava/util/List;)Ljava/util/List;"))
    public void onFilterSearch(String searchTerm, boolean refresh, boolean search, CallbackInfo ci){
        this.mods.sort((o1, o2) -> {
            IModFileInfo modFileByIdO1 = ModList.get().getModFileById(o1.getId());
            IModFileInfo modFileByIdO2 = ModList.get().getModFileById(o2.getId());
            if (modFileByIdO1==null) return 0;
            if (modFileByIdO2==null) return 0;
            VersionChecker.CheckResult verCheckO1 = VersionChecker.getResult(modFileByIdO1.getMods().getFirst());
            VersionChecker.CheckResult verCheckO2 = VersionChecker.getResult(modFileByIdO2.getMods().getFirst());
            var o1Upd = verCheckO1.status()!= VersionChecker.Status.UP_TO_DATE;
            var o2Upd = verCheckO2.status()!= VersionChecker.Status.UP_TO_DATE;
            return Boolean.compare(o2Upd,o1Upd);
        });
    }
}
