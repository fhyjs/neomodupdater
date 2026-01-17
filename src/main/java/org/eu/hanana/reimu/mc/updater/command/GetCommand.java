package org.eu.hanana.reimu.mc.updater.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.eu.hanana.reimu.mc.updater.core.NeoForgeModInfoProvider;

public class GetCommand {
    public static ArgumentBuilder<CommandSourceStack, ?> reg(){
        return Commands.literal("get")
                .requires(cs -> cs.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.literal("out_of_date").executes(
                        context -> {
                            context.getSource().sendSuccess(()-> Component.translatable("btn.nuc.modupdates.tip",NeoForgeModInfoProvider.getModOutOfDate().size()),true);
                            return  NeoForgeModInfoProvider.getModOutOfDate().size();
                        }
                ))
                .then(Commands.literal("is_working").executes(
                        context -> {
                            boolean working = NeoModUpdater.isChecking();
                            context.getSource().sendSuccess(()-> {
                                return Component.translatable(working?"btn.nuc.running":"btn.nuc.no_running");
                            },true);
                            return  working?1:0;
                        }
                ));
    }
}
