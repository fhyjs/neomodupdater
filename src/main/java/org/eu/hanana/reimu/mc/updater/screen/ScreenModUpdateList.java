package org.eu.hanana.reimu.mc.updater.screen;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

@Deprecated
public class ScreenModUpdateList extends Screen {
    public ScreenModUpdateList() {
        super(Component.translatable("btn.nuc.modupdates"));
    }
}
