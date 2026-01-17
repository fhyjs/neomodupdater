package org.eu.hanana.reimu.mc.updater.core;

import org.jetbrains.annotations.Nullable;

import java.io.File;

public record ModInfo(String id, String version, @Nullable String updateUrl,@Nullable String file,@Nullable String sha512) {

}
