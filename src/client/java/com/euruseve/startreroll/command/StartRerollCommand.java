package com.euruseve.startreroll.command;

import com.euruseve.startreroll.config.StartRerollConfig;
import com.euruseve.startreroll.config.StartRerollConfig.RerollDelay;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;
import net.minecraft.network.chat.Component;

public class StartRerollCommand {

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) -> {
            dispatcher.register(
                    ClientCommands.literal("startreroll")
                            .then(ClientCommands.literal("always").executes(ctx -> {
                                StartRerollConfig.setDelay(RerollDelay.ALWAYS);
                                ctx.getSource().sendFeedback(Component.literal("[StartReroll] Reroll delay: Always available"));
                                return 1;
                            }))
                            .then(ClientCommands.literal("1min").executes(ctx -> {
                                StartRerollConfig.setDelay(RerollDelay.ONE_MIN);
                                ctx.getSource().sendFeedback(Component.literal("[StartReroll] Reroll delay: 1 minute"));
                                return 1;
                            }))
                            .then(ClientCommands.literal("5min").executes(ctx -> {
                                StartRerollConfig.setDelay(RerollDelay.FIVE_MIN);
                                ctx.getSource().sendFeedback(Component.literal("[StartReroll] Reroll delay: 5 minutes"));
                                return 1;
                            }))
                            .then(ClientCommands.literal("30min").executes(ctx -> {
                                StartRerollConfig.setDelay(RerollDelay.THIRTY_MIN);
                                ctx.getSource().sendFeedback(Component.literal("[StartReroll] Reroll delay: 30 minutes"));
                                return 1;
                            }))
                            .executes(ctx -> {
                                String current = StartRerollConfig.getDelay().label;
                                ctx.getSource().sendFeedback(Component.literal("[StartReroll] Current delay: " + current));
                                return 1;
                            })
            );
        });
    }
}