package org.eu.hanana.reimu.mc.updater.core.uitl;

public class StringUtil {
    public static String toStanderVersionStr(String vs){
        return vs.replaceFirst("-.*$", "")
                .replaceFirst("\\+.*$", "")
                .replaceAll("[^0-9.]", "")
                .replaceAll("\\.{2,}", ".")   // 多个点压成一个
                .replaceAll("^\\.|\\.$", ""); // 去掉首尾点);
    }
}
