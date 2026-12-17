package dev.nick;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class NickCommand {
    private static final int MAX_LENGTH = 64;

    private NickCommand() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        // No permission requirement on purpose, so it works in singleplayer without cheats.
        dispatcher.register(Commands.literal("nick")
                // /nick reset            (yourself)
                // /nick reset <target>
                .then(Commands.literal("reset")
                        .executes(ctx -> reset(ctx, ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> reset(ctx, EntityArgument.getPlayer(ctx, "target")))))
                // /nick <target> <name>
                .then(Commands.argument("target", EntityArgument.player())
                        .then(Commands.argument("name", StringArgumentType.greedyString())
                                .executes(ctx -> set(ctx,
                                        EntityArgument.getPlayer(ctx, "target"),
                                        StringArgumentType.getString(ctx, "name"))))));
    }

    private static int set(CommandContext<CommandSourceStack> ctx, ServerPlayer target, String raw)
            throws CommandSyntaxException {
        String nick = raw.trim();
        // Allow &c style colour codes
        nick = nick.replaceAll("&([0-9a-fk-orA-FK-OR])", "\u00a7$1");

        if (nick.isEmpty()) {
            ctx.getSource().sendFailure(Component.literal("Nickname can't be empty."));
            return 0;
        }
        if (nick.length() > MAX_LENGTH) {
            ctx.getSource().sendFailure(Component.literal("Nickname is too long (max " + MAX_LENGTH + ")."));
            return 0;
        }

        NickManager.set(target.getUUID(), nick);
        final String shown = nick;
        ctx.getSource().sendSuccess(
                () -> Component.literal("Nickname of " + target.getScoreboardName() + " set to ")
                        .append(Component.literal(shown)),
                false);
        return 1;
    }

    private static int reset(CommandContext<CommandSourceStack> ctx, ServerPlayer target) {
        if (NickManager.get(target.getUUID()) == null) {
            ctx.getSource().sendFailure(Component.literal(target.getScoreboardName() + " has no nickname."));
            return 0;
        }
        NickManager.reset(target.getUUID());
        ctx.getSource().sendSuccess(
                () -> Component.literal("Nickname of " + target.getScoreboardName() + " reset."), false);
        return 1;
    }
}
