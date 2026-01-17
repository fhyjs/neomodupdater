package org.eu.hanana.reimu.mc.updater.command;

import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.Style;
import net.neoforged.fml.ModList;
import net.neoforged.fml.VersionChecker;
import net.neoforged.neoforgespi.language.IModFileInfo;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;
import org.eu.hanana.reimu.mc.updater.core.ModInfo;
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
                ).then(Commands.literal("list").executes(context -> {
                            context.getSource().sendSuccess(()-> Component.translatable("btn.nuc.modupdates.tip",NeoForgeModInfoProvider.getModOutOfDate().size()).append(" (Click)"),true);
                            for (ModInfo modInfo : NeoForgeModInfoProvider.getModOutOfDate().keySet()) {
                                IModFileInfo modFileById = ModList.get().getModFileById(modInfo.id());
                                if (modFileById==null) continue;
                                VersionChecker.CheckResult vercheck = VersionChecker.getResult(modFileById.getMods().getFirst());
                                context.getSource().sendSuccess(()-> Component.literal("  §2%s".formatted(modFileById.getMods().getFirst().getDisplayName())).withStyle(Style.EMPTY.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,Component.literal(vercheck.url()))).withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL,vercheck.url()))),true);
                            }
                            return NeoForgeModInfoProvider.getModOutOfDate().size();
                        }))
                )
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
