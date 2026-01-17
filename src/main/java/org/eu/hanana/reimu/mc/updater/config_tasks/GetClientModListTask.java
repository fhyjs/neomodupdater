package org.eu.hanana.reimu.mc.updater.config_tasks;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.network.ConfigurationTask;
import net.neoforged.neoforge.network.configuration.ICustomConfigurationTask;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.eu.hanana.reimu.mc.updater.core.uitl.NeoforgeUtil;
import org.eu.hanana.reimu.mc.updater.network.ModListPacket;

import java.util.function.Consumer;

public record GetClientModListTask(
        net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener listener) implements ICustomConfigurationTask {
    public static final ConfigurationTask.Type TYPE = new ConfigurationTask.Type(ResourceLocation.fromNamespaceAndPath(NeoModUpdater.MODID, "gcmlt"));

    @Override
    public Type type() {
        return TYPE;
    }

    @Override
    public void run(Consumer<CustomPacketPayload> sender) {
        try {
            sender.accept(new ModListPacket(NeoforgeUtil.genModInfos(false)));
        } catch (Exception e) {
            listener().finishCurrentTask(type());
        }
    }
}
