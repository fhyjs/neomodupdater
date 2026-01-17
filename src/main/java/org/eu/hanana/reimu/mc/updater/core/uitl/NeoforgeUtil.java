package org.eu.hanana.reimu.mc.updater.core.uitl;

import net.neoforged.fml.ModList;
import org.eu.hanana.reimu.mc.updater.core.ModInfo;

import java.util.List;
import java.util.stream.Collectors;

public class NeoforgeUtil {
    public static List<ModInfo> genModInfos(boolean hasSha512){
        return ModList.get().getMods().stream().map(modInfo -> {
            try {
                return new ModInfo(modInfo.getModId(),modInfo.getVersion().toString(),null,null,hasSha512?HashUtil.sha512(modInfo.getOwningFile().getFile().getFilePath()):null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }).collect(Collectors.toList());
    }
}
