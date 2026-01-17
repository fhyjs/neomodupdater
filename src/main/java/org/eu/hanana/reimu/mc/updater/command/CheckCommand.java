package org.eu.hanana.reimu.mc.updater.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.DimensionArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import org.checkerframework.checker.units.qual.C;
import org.eu.hanana.reimu.mc.updater.NeoModUpdater;

public class CheckCommand {
    public static ArgumentBuilder<CommandSourceStack, ?> reg(){
        return Commands.literal("check_now")
                .requires(cs -> cs.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(Commands.argument("force", BoolArgumentType.bool()).executes(
                        context -> {
                            if (NeoModUpdater.isChecking()&&!BoolArgumentType.getBool(context,"force")){
                                context.getSource().sendFailure(Component.translatable("toast.nuc.running"));
                                return -1;
                            }
                            NeoModUpdater.neoforgeCheckUpdate().setOnFinish(neoChecker -> context.getSource().sendSuccess(()-> Component.translatable("btn.nuc.modupdates.tip",neoChecker.getOutOfDataMods().size()),true));
                            return 1;
                        }
                ));
    }
}
