package org.eu.hanana.reimu.mc.updater.network;

import com.google.gson.Gson;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.eu.hanana.reimu.mc.updater.config_tasks.GetClientModListTask;
import org.eu.hanana.reimu.mc.updater.core.ModInfo;
import org.eu.hanana.reimu.mc.updater.core.uitl.NeoforgeUtil;

import java.nio.charset.StandardCharsets;
import java.util.*;

public record ModListPacket(List<ModInfo> mods) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<ModListPacket> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(NeoModUpdater.MODID, "mlp"));

    // Each pair of elements defines the stream codec of the element to encode/decode and the getter for the element to encode
    // 'name' will be encoded and decoded as a string
    // 'age' will be encoded and decoded as an integer
    // The final parameter takes in the previous parameters in the order they are provided to construct the payload object
    public static final StreamCodec<ByteBuf, ModListPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.collection(ArrayList::new, new StreamCodec<>() {
                @Override
                public ModInfo decode(ByteBuf buffer) {
                    return new Gson().fromJson(new String(FriendlyByteBuf.readByteArray(buffer), StandardCharsets.UTF_8), ModInfo.class);
                }

                @Override
                public void encode(ByteBuf buffer, ModInfo value) {
                    FriendlyByteBuf.writeByteArray(buffer,new Gson().toJson(value).getBytes(StandardCharsets.UTF_8));
                }
            }),
            ModListPacket::mods,
            ModListPacket::new
    );


    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Handler implements IPayloadHandler<ModListPacket> {
        @Override
        public void handle(ModListPacket payload, IPayloadContext context) {
            if (context.flow().isClientbound()){
                context.reply(new ModListPacket(NeoforgeUtil.genModInfos(false)));
            }else {
                context.finishCurrentTask(GetClientModListTask.TYPE);
            }
        }
    }
}