package org.eu.hanana.reimu.mc.updater.core.finder;

import org.eu.hanana.reimu.mc.updater.core.ModInfo;
import org.eu.hanana.reimu.mc.updater.core.RemoteVerInfo;
import org.jetbrains.annotations.Nullable;

public interface IVersionFinder {
    @Nullable
    RemoteVerInfo find(ModInfo modInfo);
    String getMcVersion();
    String getLoader();
    String getBranch();
}
