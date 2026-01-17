package org.eu.hanana.reimu.mc.updater.core;

import java.util.List;

public interface IModInfoSourceProvider {
    List<ModInfo> getAllModInfoGetter();

    String getMcVersion();
    void onStartChacking();
    void onStatusChangedCallback(ModInfo modInfo,EnumVersionCheckStatus status,Object extra);

    default void onCheckFinished(NeoChecker neoChecker){
        neoChecker.close();
    }

    String getLoader();
}
